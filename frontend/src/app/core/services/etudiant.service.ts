import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../config/app-config';
import { Etudiant, InscriptionEtudiant, ProfilEtudiant } from '../models/models';

/** API réelle : /api/etudiants */
@Injectable({ providedIn: 'root' })
export class EtudiantService {
  private readonly http = inject(HttpClient);
  private readonly url = `${APP_CONFIG.apiUrl}/etudiants`;

  /** GET : profil complet (l'étudiant lui-même ou l'admin). */
  getById(id: number): Observable<Etudiant> {
    return this.http.get<Etudiant>(`${this.url}/${id}`);
  }

  /** POST : inscription publique (409 si l'email existe déjà). */
  creer(inscription: InscriptionEtudiant): Observable<Etudiant> {
    return this.http.post<Etudiant>(this.url, inscription);
  }

  /** PUT : modifier le profil (envoyer le profil COMPLET). */
  modifier(id: number, profil: ProfilEtudiant): Observable<Etudiant> {
    return this.http.put<Etudiant>(`${this.url}/${id}`, profil);
  }

  /** PUT : remplacer la liste des compétences de l'étudiant. */
  definirCompetences(id: number, competenceIds: number[]): Observable<Etudiant> {
    return this.http.put<Etudiant>(`${this.url}/${id}/competences`, { competenceIds });
  }

  /** POST multipart : déposer ou remplacer le CV (PDF, 5 Mo max). Renvoie le profil mis à jour. */
  ajouterCv(id: number, fichier: File): Observable<Etudiant> {
    const donnees = new FormData();
    donnees.append('fichier', fichier);
    return this.http.post<Etudiant>(`${this.url}/${id}/cv`, donnees);
  }

  /** GET : télécharger son CV (PDF). */
  telechargerCv(id: number): Observable<Blob> {
    return this.http.get(`${this.url}/${id}/cv`, { responseType: 'blob' });
  }

  /** DELETE : supprimer son CV (204). */
  supprimerCv(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}/cv`);
  }
}
