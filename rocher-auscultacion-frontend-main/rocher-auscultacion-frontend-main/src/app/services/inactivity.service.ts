
import { Injectable, NgZone, inject } from '@angular/core';
import { BehaviorSubject, fromEvent, merge, Subscription, timer } from 'rxjs';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root',
})
export class InactivityService {
    authservice = inject(AuthService);
  private inactivityTime = 30 * 60 * 1000; // 30 minutos
  //private inactivityTime = 1 * 10 * 1000; // 10 segundos para pruebas

  //private warningTime = 5 * 1000; // 5 segundos para pruebas

  private warningTime = 30 * 1000; // 30 segundos

  private activityEvents$ = merge(
    fromEvent(window, 'mousemove'),
    fromEvent(window, 'mousedown'),
    fromEvent(window, 'keydown'),
    fromEvent(window, 'scroll'),
    fromEvent(window, 'touchstart')
  );

  private warningTimerSub?: Subscription;
  private inactivityTimerSub?: Subscription;

  public showModal$ = new BehaviorSubject<boolean>(false);

  constructor(private ngZone: NgZone) {
    this.ngZone.runOutsideAngular(() => {
      this.activityEvents$.subscribe(() => this.resetTimers());
    });

    this.startInactivityTimer();
  }

  private startInactivityTimer() {
    this.clearTimers();

    this.ngZone.runOutsideAngular(() => {
      this.inactivityTimerSub = timer(this.inactivityTime).subscribe(() => {
        // Tiempo inactivo alcanzado, mostrar modal
        this.ngZone.run(() => this.showModal$.next(true));

        
        this.warningTimerSub = timer(this.warningTime).subscribe(() => {
        
          this.logoutDueToInactivity();
        });
      });
    });
  }

  public resetTimers() {
    if (this.showModal$.value) return; // Si modal activo, no resetear timers

    this.startInactivityTimer();
  }

  public stayActive() {
    this.showModal$.next(false);
    this.startInactivityTimer();
  }

  private clearTimers() {
    this.inactivityTimerSub?.unsubscribe();
    this.warningTimerSub?.unsubscribe();
  }

  public logoutDueToInactivity() {
    this.clearTimers();
    this.showModal$.next(false);
    this.authservice.logout();
  }
}
