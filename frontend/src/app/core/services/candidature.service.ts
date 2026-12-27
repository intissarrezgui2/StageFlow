import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../config/app-config';
import { Candidature } from '../models/models';

/** API réelle : /api/candidatures */
@Injectable({ providedIn: 'root' })
export class CandidatureService {
  private readonly http = inject(HttpClient);
  private readonly url = `${APP_CONFIG.apiUrl}/candidatures`;

  /** GET : toutes les candidatures (admin). */
  getAll(): Observable<Candidature[]> {
    return this.http.get<Candidature[]>(this.url);
  }

  /** GET : les candidatures d'un étudiant (page « Mes candidatures »). */
  getByEtudiant(etudiantId: number): Observable<Candidature[]> {
    return this.http.get<Candidature[]>(`${this.url}/etudiant/${etudiantId}`);
  }

  /** GET : les candidatures reçues pour une offre (entreprise propriétaire). */
  getByOffre(offreId: number): Observable<Candidature[]> {
    return this.http.get<Candidature[]>(`${this.url}/offre/${offreId}`);
  }

  /**
   * POST : postuler à une offre.
   * Erreurs : 403 (autre compte), 404 (offre introuvable),
   * 409 (offre fermée OU déjà postulé : le message du Backend précise lequel).
   */
  postuler(etudiantId: number, offreId: number): Observable<Candidature> {
    return this.http.post<Candidature>(this.url, { etudiantId, offreId });
  }

  /** PATCH : accepter une candidature en attente (entreprise). */
  accepter(id: number): Observable<Candidature> {
    return this.http.patch<Candidature>(`${this.url}/${id}/accepter`, {});
  }

  /** PATCH : refuser une candidature en attente (entreprise). */
  refuser(id: number): Observable<Candidature> {
    return this.http.patch<Candidature>(`${this.url}/${id}/refuser`, {});
  }

  /** PATCH : annuler une candidature en attente (étudiant). */
  annuler(id: number): Observable<Candidature> {
    return this.http.patch<Candidature>(`${this.url}/${id}/annuler`, {});
  }
}
