package com.GoldFin.goldfin.repository;

import com.GoldFin.goldfin.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("""
            SELECT c FROM Customer c
            WHERE (:q IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR c.mobile LIKE CONCAT('%', :q, '%')
                   OR LOWER(c.email) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<Customer> search(@Param("q") String q, Pageable pageable);

    boolean existsByMobile(String mobile);

    long countByCreatedAtAfter(java.time.LocalDateTime since);

    @Query("SELECT c FROM Customer c WHERE MONTH(c.dateOfBirth) = :month AND DAY(c.dateOfBirth) = :day")
    List<Customer> findBirthdays(@Param("month") int month, @Param("day") int day);

    List<Customer> findTop5ByOrderByCreatedAtDesc();
}
