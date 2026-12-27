import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../config/app-config';
import { Competence } from '../models/models';

/** API réelle : /api/competences */
@Injectable({ providedIn: 'root' })
export class CompetenceService {
  private readonly http = inject(HttpClient);
  private readonly url = `${APP_CONFIG.apiUrl}/competences`;

  /** GET : lire toutes les compétences. */
  getAll(): Observable<Competence[]> {
    return this.http.get<Competence[]>(this.url);
  }

  /** GET : lire une compétence. */
  getById(id: number): Observable<Competence> {
    return this.http.get<Competence>(`${this.url}/${id}`);
  }

  /** POST : créer une compétence (409 si le nom existe déjà). */
  creer(nom: string): Observable<Competence> {
    return this.http.post<Competence>(this.url, { nom });
  }
}
