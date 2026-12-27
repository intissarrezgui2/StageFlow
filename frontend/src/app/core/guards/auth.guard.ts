import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Role } from '../models/enums';
import { AuthService } from '../services/auth.service';

/** Page réservée aux utilisateurs connectés. */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.token() !== null
    ? true
    : router.createUrlTree(['/connexion'], { queryParams: { retour: state.url } });
};

/**
 * Page réservée à certains rôles. Exemple : roleGuard(['ENTREPRISE'])
 * NB : c'est un confort d'affichage. La vraie protection reste côté Backend (403).
 */
export const roleGuard =
  (rolesAutorises: Role[]): CanActivateFn =>
  (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (auth.token() === null) {
      return router.createUrlTree(['/connexion'], { queryParams: { retour: state.url } });
    }
    const role = auth.role();
    return role !== null && rolesAutorises.includes(role) ? true : router.createUrlTree(['/']);
  };

/** Pages « connexion » et « inscription » : inutiles si on est déjà connecté. */
export const inviteGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.token() === null ? true : router.parseUrl(auth.urlAccueil());
};
