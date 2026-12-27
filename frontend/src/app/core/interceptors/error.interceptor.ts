import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ApiError } from '../models/api-error';

/** Forme des erreurs JSON du Backend : { status, message, errors? } */
interface CorpsErreur {
  status?: number;
  message?: string;
  errors?: Record<string, string>;
}

/** Message de secours quand le Backend n'a pas renvoyé de corps JSON lisible. */
function messagePourStatut(status: number): string {
  switch (status) {
    case 0:
      return 'Impossible de joindre le serveur. Vérifiez que le Backend est lancé.';
    case 400:
      return 'Les données envoyées sont invalides. Vérifiez le formulaire.';
    case 401:
      return 'Vous devez vous connecter pour effectuer cette action.';
    case 403:
      return "Vous n'avez pas le droit d'effectuer cette action.";
    case 404:
      return 'Élément introuvable.';
    case 409:
      return "Action impossible dans l'état actuel (doublon, élément fermé ou déjà traité).";
    case 413:
      return 'Le fichier est trop volumineux.';
    case 415:
      return 'Ce type de fichier est refusé.';
    default:
      return status >= 500 ? 'Erreur du serveur. Réessayez plus tard.' : 'Une erreur est survenue.';
  }
}

function lireCorps(erreur: HttpErrorResponse): CorpsErreur | null {
  const corps: unknown = erreur.error;
  if (corps !== null && typeof corps === 'object' && !(corps instanceof Blob)) {
    return corps as CorpsErreur;
  }
  return null;
}

/**
 * Le Backend renvoie toujours { status, message } (et "errors" pour la validation).
 * Cet intercepteur transforme chaque erreur HTTP en ApiError avec le message du Backend.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) =>
  next(req).pipe(
    catchError((erreur: HttpErrorResponse) => {
      const corps = lireCorps(erreur);
      const message = corps?.message?.trim() ? corps.message : messagePourStatut(erreur.status);
      return throwError(() => new ApiError(erreur.status, message, corps?.errors ?? {}));
    }),
  );
