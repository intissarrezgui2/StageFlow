import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { APP_CONFIG } from '../config/app-config';
import { ApiError } from '../models/api-error';
import { AuthService } from '../services/auth.service';
import { ToastService } from '../services/toast.service';

/**
 * Ajoute « Authorization: Bearer <jeton> » à chaque appel vers l'API,
 * et déconnecte l'utilisateur si le Backend répond 401 (jeton expiré ou compte désactivé).
 * Doit être placé AVANT errorInterceptor dans app.config.ts.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const toast = inject(ToastService);

  const token = auth.token();
  const requete =
    token && req.url.startsWith(APP_CONFIG.apiUrl)
      ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : req;

  return next(requete).pipe(
    catchError((erreur: unknown) => {
      if (token && erreur instanceof ApiError && erreur.status === 401) {
        auth.deconnecter();
        toast.error('Votre session a expiré. Reconnectez-vous.');
        void router.navigateByUrl('/connexion');
      }
      return throwError(() => erreur);
    }),
  );
};
