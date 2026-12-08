import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthenticationService, Session } from './authentication-service';

export function requireRole(allowed: (session: Session) => boolean): CanActivateFn {
  return async (_route, state) => {
    const authentication = inject(AuthenticationService);
    const router = inject(Router);
    const session = await authentication.load().catch(() => null);
    if (!session?.email) {
      return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
    }
    return allowed(session) || router.createUrlTree(['/hikes']);
  };
}
