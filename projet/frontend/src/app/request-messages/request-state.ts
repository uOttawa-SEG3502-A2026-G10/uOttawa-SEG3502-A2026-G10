import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, inject } from '@angular/core';
import { Router } from '@angular/router';
import { AuthenticationService } from '../authentication-service';

export class RequestState {
  private readonly change = inject(ChangeDetectorRef);
  private readonly router = inject(Router);
  private readonly authentication = inject(AuthenticationService);
  busy = false;
  error: string = this.router.currentNavigation()?.extras.state?.['error'] ?? '';
  notice: string = this.router.currentNavigation()?.extras.state?.['notice'] ?? '';

  async run(action: () => Promise<void>, options: { loginError?: string; preserveNotice?: boolean } = {}) {
    if (this.busy) return;
    this.busy = true;
    this.error = '';
    if (!options.preserveNotice) this.notice = '';
    try {
      await action();
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        this.error = options.loginError ?? 'Votre session a expiré. Reconnectez-vous.';
        if (!options.loginError) {
          this.authentication.clear();
          await this.authentication.refresh().catch(() => undefined);
          await this.router.navigate(['/login'], { state: { error: this.error }, replaceUrl: true });
        }
      } else if (error instanceof HttpErrorResponse) {
        this.error = error.status === 403 ? 'Accès refusé. Rechargez la page si votre session a expiré.'
          : error.error?.detail ?? error.error?.message ?? 'Le service est indisponible. Réessayez.';
      } else {
        this.error = 'La demande n’a pas abouti. Réessayez.';
      }
    } finally {
      this.busy = false;
      this.change.markForCheck();
    }
  }
}
