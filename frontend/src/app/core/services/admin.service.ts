import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../config/app-config';
import { Role, StatutSignalement, StatutVerification } from '../models/enums';
import { Signalement, StatistiquesAdmin, UtilisateurAdmin } from '../models/models';

/** API réelle : /api/admin/** (réservée au rôle ADMIN) */
@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly url = `${APP_CONFIG.apiUrl}/admin`;

  statistiques(): Observable<StatistiquesAdmin> {
    return this.http.get<StatistiquesAdmin>(`${this.url}/statistiques`);
  }

  /* ----- Entreprises ----- */

  entreprises(statut?: StatutVerification | ''): Observable<UtilisateurAdmin[]> {
    let params = new HttpParams();
    if (statut) params = params.set('statut', statut);
    return this.http.get<UtilisateurAdmin[]>(`${this.url}/entreprises`, { params });
  }

  verifierEntreprise(id: number): Observable<UtilisateurAdmin> {
    return this.http.patch<UtilisateurAdmin>(`${this.url}/entreprises/${id}/verifier`, {});
  }

  refuserEntreprise(id: number): Observable<UtilisateurAdmin> {
    return this.http.patch<UtilisateurAdmin>(`${this.url}/entreprises/${id}/refuser`, {});
  }

  /* ----- Utilisateurs ----- */

  utilisateurs(role?: Role | ''): Observable<UtilisateurAdmin[]> {
    let params = new HttpParams();
    if (role) params = params.set('role', role);
    return this.http.get<UtilisateurAdmin[]>(`${this.url}/utilisateurs`, { params });
  }

  activer(id: number): Observable<UtilisateurAdmin> {
    return this.http.patch<UtilisateurAdmin>(`${this.url}/utilisateurs/${id}/activer`, {});
  }

  desactiver(id: number): Observable<UtilisateurAdmin> {
    return this.http.patch<UtilisateurAdmin>(`${this.url}/utilisateurs/${id}/desactiver`, {});
  }

  /* ----- Signalements ----- */

  signalements(statut?: StatutSignalement | ''): Observable<Signalement[]> {
    let params = new HttpParams();
    if (statut) params = params.set('statut', statut);
    return this.http.get<Signalement[]>(`${this.url}/signalements`, { params });
  }

  /** retirerOffre = true : l'offre signalée passe en REFUSEE et disparaît de la liste publique. */
  traiterSignalement(id: number, retirerOffre: boolean): Observable<Signalement> {
    const params = new HttpParams().set('retirerOffre', retirerOffre);
    return this.http.patch<Signalement>(`${this.url}/signalements/${id}/traiter`, {}, { params });
  }

  rejeterSignalement(id: number): Observable<Signalement> {
    return this.http.patch<Signalement>(`${this.url}/signalements/${id}/rejeter`, {});
  }
}
