package com.GoldFin.goldfin.util;

import com.GoldFin.goldfin.entity.Bill;
import com.GoldFin.goldfin.entity.BillItem;
import com.GoldFin.goldfin.entity.GoldLoan;
import com.GoldFin.goldfin.entity.LoanPayment;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;

/**
 * Generates professional PDF documents (tax invoices and loan receipts) using OpenPDF.
 */
@Service
public class PdfService {

    private static final Color GOLD = new Color(184, 134, 11);
    private static final Color DARK = new Color(33, 37, 41);

    private final CodeGenerator codeGenerator;
    private final String shopName;
    private final String gstNumber;

    public PdfService(CodeGenerator codeGenerator,
                      @Value("${goldfin.business.shop-name}") String shopName,
                      @Value("${goldfin.business.gst-number}") String gstNumber) {
        this.codeGenerator = codeGenerator;
        this.shopName = shopName;
        this.gstNumber = gstNumber;
    }

    public byte[] generateInvoice(Bill bill) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            header(doc, "TAX INVOICE");

            // Customer + invoice meta
            PdfPTable meta = new PdfPTable(2);
            meta.setWidthPercentage(100);
            meta.setSpacingBefore(10);
            String custName = bill.getCustomer() != null ? bill.getCustomer().getName() : "Walk-in Customer";
            String custMobile = bill.getCustomer() != null ? nullSafe(bill.getCustomer().getMobile()) : "";
            meta.addCell(plainCell("Bill To:\n" + custName + "\n" + custMobile));
            meta.addCell(plainCell("Invoice No: " + bill.getInvoiceNumber()
                    + "\nDate: " + bill.getBillDate()
                    + "\nGSTIN: " + gstNumber));
            doc.add(meta);

            // Items table
            PdfPTable table = new PdfPTable(new float[]{0.6f, 3f, 1f, 1.2f, 1.5f, 1.5f});
            table.setWidthPercentage(100);
            table.setSpacingBefore(14);
            for (String h : new String[]{"#", "Item", "Qty", "Wt (g)", "Rate/Making", "Amount"}) {
                table.addCell(headerCell(h));
            }
            int idx = 1;
            for (BillItem it : bill.getItems()) {
                table.addCell(bodyCell(String.valueOf(idx++)));
                table.addCell(bodyCell(it.getDescription()));
                table.addCell(bodyCell(String.valueOf(it.getQuantity())));
                table.addCell(bodyCell(money(it.getWeight())));
                table.addCell(bodyCell(money(it.getRatePerGram()) + " / " + money(it.getMakingCharges())));
                table.addCell(bodyCell(money(it.getLineTotal())));
            }
            doc.add(table);

            // Totals
            PdfPTable totals = new PdfPTable(2);
            totals.setWidthPercentage(45);
            totals.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totals.setSpacingBefore(12);
            totalRow(totals, "Sub Total", bill.getSubTotal());
            totalRow(totals, "Making Charges", bill.getMakingChargesTotal());
            totalRow(totals, "Discount", bill.getDiscount());
            totalRow(totals, "Old Gold", bill.getOldGoldValue());
            totalRow(totals, "GST (" + money(bill.getGstPercent()) + "%)", bill.getGstAmount());
            totalRow(totals, "Grand Total", bill.getGrandTotal());
            totalRow(totals, "Paid", bill.getPaidAmount());
            totalRow(totals, "Balance", bill.getBalance());
            doc.add(totals);

            // QR + footer
            try {
                com.lowagie.text.Image qr = com.lowagie.text.Image.getInstance(
                        codeGenerator.qrCodePng("INVOICE:" + bill.getInvoiceNumber() + ";TOTAL:" + bill.getGrandTotal(), 120));
                qr.scaleToFit(90, 90);
                qr.setSpacingBefore(16);
                doc.add(qr);
            } catch (Exception ignored) {
            }

            Paragraph terms = new Paragraph("Terms & Conditions: Goods once sold will not be taken back. "
                    + "Subject to local jurisdiction.\n\nAuthorized Signature", small());
            terms.setSpacingBefore(20);
            doc.add(terms);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate invoice PDF", e);
        }
    }

    public byte[] generateLoanReceipt(GoldLoan loan, LoanPayment payment) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A5, 30, 30, 30, 30);
            PdfWriter.getInstance(doc, out);
            doc.open();

            header(doc, "GOLD LOAN PAYMENT RECEIPT");

            PdfPTable t = new PdfPTable(2);
            t.setWidthPercentage(100);
            t.setSpacingBefore(12);
            kv(t, "Receipt No", payment.getReceiptNumber());
            kv(t, "Date", String.valueOf(payment.getPaymentDate()));
            kv(t, "Loan No", loan.getLoanNumber());
            kv(t, "Customer", loan.getCustomer() != null ? loan.getCustomer().getName() : "-");
            kv(t, "Payment Type", String.valueOf(payment.getPaymentType()));
            kv(t, "Mode", String.valueOf(payment.getPaymentMode()));
            kv(t, "Principal", money(payment.getPrincipalComponent()));
            kv(t, "Interest", money(payment.getInterestComponent()));
            kv(t, "Penalty", money(payment.getPenaltyComponent()));
            kv(t, "Amount Paid", money(payment.getAmount()));
            kv(t, "Balance After", money(payment.getBalanceAfter()));
            doc.add(t);

            Paragraph sign = new Paragraph("\n\nAuthorized Signature", small());
            sign.setAlignment(Element.ALIGN_RIGHT);
            doc.add(sign);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate loan receipt PDF", e);
        }
    }

    // ---- helpers ----

    private void header(Document doc, String title) throws com.lowagie.text.DocumentException {
        Paragraph name = new Paragraph(shopName, new Font(Font.HELVETICA, 20, Font.BOLD, GOLD));
        name.setAlignment(Element.ALIGN_CENTER);
        doc.add(name);
        Paragraph sub = new Paragraph(title, new Font(Font.HELVETICA, 12, Font.BOLD, DARK));
        sub.setAlignment(Element.ALIGN_CENTER);
        sub.setSpacingAfter(6);
        doc.add(sub);
    }

    private PdfPCell headerCell(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE)));
        c.setBackgroundColor(GOLD);
        c.setPadding(5);
        return c;
    }

    private PdfPCell bodyCell(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, new Font(Font.HELVETICA, 9)));
        c.setPadding(4);
        return c;
    }

    private PdfPCell plainCell(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, new Font(Font.HELVETICA, 10)));
        c.setBorder(0);
        return c;
    }

    private void totalRow(PdfPTable table, String label, BigDecimal value) {
        PdfPCell l = new PdfPCell(new Phrase(label, new Font(Font.HELVETICA, 10, Font.BOLD)));
        l.setBorder(0);
        PdfPCell v = new PdfPCell(new Phrase(money(value), new Font(Font.HELVETICA, 10)));
        v.setBorder(0);
        v.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(l);
        table.addCell(v);
    }

    private void kv(PdfPTable t, String k, String v) {
        PdfPCell kc = new PdfPCell(new Phrase(k, new Font(Font.HELVETICA, 10, Font.BOLD)));
        kc.setBorder(0);
        PdfPCell vc = new PdfPCell(new Phrase(v, new Font(Font.HELVETICA, 10)));
        vc.setBorder(0);
        vc.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.addCell(kc);
        t.addCell(vc);
    }

    private Font small() {
        return new Font(Font.HELVETICA, 8, Font.ITALIC, Color.GRAY);
    }

    private String money(BigDecimal v) {
        return v == null ? "0.00" : v.toPlainString();
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }
}
