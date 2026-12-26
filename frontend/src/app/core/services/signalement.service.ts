import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { APP_CONFIG } from '../config/app-config';
import { Signalement } from '../models/models';

/** API réelle : /api/signalements (étudiant) */
@Injectable({ providedIn: 'root' })
export class SignalementService {
  private readonly http = inject(HttpClient);

  /** POST : signaler une offre publiée (409 si déjà signalée par cet étudiant). */
  signaler(offreId: number, motif: string): Observable<Signalement> {
    return this.http.post<Signalement>(`${APP_CONFIG.apiUrl}/signalements`, { offreId, motif });
  }
}
