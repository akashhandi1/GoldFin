import {
  AfterViewInit, Component, ElementRef, Input, OnChanges, OnDestroy, ViewChild,
} from '@angular/core';
import { Chart, ChartConfiguration, ChartType, registerables } from 'chart.js';

Chart.register(...registerables);

/**
 * Lightweight reusable Chart.js wrapper (no extra Angular charting dependency).
 */
@Component({
  selector: 'app-chart',
  standalone: true,
  template: '<canvas #canvas></canvas>',
  styles: [':host{display:block;position:relative;width:100%;height:100%}'],
})
export class ChartComponent implements AfterViewInit, OnChanges, OnDestroy {
  @Input() type: ChartType = 'line';
  @Input() labels: string[] = [];
  @Input() data: number[] = [];
  @Input() label = '';
  @Input() colors: string[] = ['#d4af37'];

  @ViewChild('canvas', { static: true }) canvas!: ElementRef<HTMLCanvasElement>;
  private chart?: Chart;

  ngAfterViewInit(): void {
    this.render();
  }

  ngOnChanges(): void {
    if (this.chart) {
      this.render();
    }
  }

  private render(): void {
    this.chart?.destroy();
    const isPie = this.type === 'pie' || this.type === 'doughnut';
    const palette = ['#d4af37', '#6366f1', '#10b981', '#ef4444', '#f59e0b', '#3b82f6', '#8b5cf6'];

    const config: ChartConfiguration = {
      type: this.type,
      data: {
        labels: this.labels,
        datasets: [{
          label: this.label,
          data: this.data,
          backgroundColor: isPie ? palette : this.gradientOr(this.colors[0]),
          borderColor: isPie ? '#fff' : this.colors[0],
          borderWidth: isPie ? 2 : 2,
          fill: this.type === 'line',
          tension: 0.4,
          pointRadius: 3,
        }],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: isPie, position: 'bottom' },
        },
        scales: isPie ? {} : {
          y: { beginAtZero: true, grid: { color: 'rgba(150,150,150,0.12)' } },
          x: { grid: { display: false } },
        },
      },
    };
    this.chart = new Chart(this.canvas.nativeElement, config);
  }

  private gradientOr(color: string): any {
    const ctx = this.canvas.nativeElement.getContext('2d');
    if (!ctx) return color;
    const g = ctx.createLinearGradient(0, 0, 0, 240);
    g.addColorStop(0, color + 'aa');
    g.addColorStop(1, color + '10');
    return g;
  }

  ngOnDestroy(): void {
    this.chart?.destroy();
  }
}
