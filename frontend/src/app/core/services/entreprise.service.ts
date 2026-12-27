import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../config/app-config';
import {
  Entreprise,
  EtudiantResume,
  InscriptionEntreprise,
  OffreStage,
  ProfilEntreprise,
} from '../models/models';

/** API réelle : /api/entreprises */
@Injectable({ providedIn: 'root' })
export class EntrepriseService {
  private readonly http = inject(HttpClient);
  private readonly url = `${APP_CONFIG.apiUrl}/entreprises`;

  /** GET : profil complet (propriétaire ou admin). */
  getById(id: number): Observable<Entreprise> {
    return this.http.get<Entreprise>(`${this.url}/${id}`);
  }

  /** POST : inscription publique (statut EN_ATTENTE de vérification ; 409 si l'email existe). */
  creer(inscription: InscriptionEntreprise): Observable<Entreprise> {
    return this.http.post<Entreprise>(this.url, inscription);
  }

  /** PUT : modifier le profil (envoyer le profil COMPLET). */
  modifier(id: number, profil: ProfilEntreprise): Observable<Entreprise> {
    return this.http.put<Entreprise>(`${this.url}/${id}`, profil);
  }

  /** GET : toutes les offres de l'entreprise, tous statuts confondus. */
  getOffres(id: number): Observable<OffreStage[]> {
    return this.http.get<OffreStage[]>(`${this.url}/${id}/offres`);
  }

  /** GET : les étudiants qui ont postulé aux offres de l'entreprise. */
  getCandidats(id: number): Observable<EtudiantResume[]> {
    return this.http.get<EtudiantResume[]>(`${this.url}/${id}/candidats`);
  }

  /** GET : télécharger le CV d'un candidat (404 s'il n'en a pas). */
  telechargerCvCandidat(id: number, etudiantId: number): Observable<Blob> {
    return this.http.get(`${this.url}/${id}/candidats/${etudiantId}/cv`, { responseType: 'blob' });
  }
}
