import { Component, OnDestroy } from '@angular/core';
import { InactivityService } from '../../services/inactivity.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-inactividad-modal',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './inactividad-modal.component.html',
  styleUrl: './inactividad-modal.component.css',
})
export class InactividadModalComponent implements OnDestroy {
  showModal = false;
  countdown = 5; // segundos prueba
  private intervalId: any;

  constructor(private inactivityService: InactivityService) {
    this.inactivityService.showModal$.subscribe(val => {
      this.showModal = val;
      if (val) {
        this.startCountdown();
      } else {
        this.stopCountdown();
      }
    });
  }

  startCountdown() {
    this.countdown = 5;////PRUEBA
    this.intervalId = setInterval(() => {
      this.countdown--;
      if (this.countdown <= 0) {
        this.inactivityService.logoutDueToInactivity();
        this.stopCountdown();
      }
    }, 1000);
  }

  stopCountdown() {
    if (this.intervalId) {
      clearInterval(this.intervalId);
      this.intervalId = null;
    }
  }

  stayActive() {
    this.inactivityService.stayActive();
    this.stopCountdown();
  }

  ngOnDestroy() {
    this.stopCountdown();
  }
}
