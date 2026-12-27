import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { APP_CONFIG } from '../config/app-config';
import {
  OffreRequest,
  OffreStage,
  PageResultat,
  ParamsPage,
  RechercheOffres,
} from '../models/models';

/** API réelle : /api/offres */
@Injectable({ providedIn: 'root' })
export class OffreService {
  private readonly http = inject(HttpClient);
  private readonly url = `${APP_CONFIG.apiUrl}/offres`;

  /**
   * GET /api/offres/recherche : offres PUBLIEES, non expirées (liste publique).
   * Les filtres vides sont ignorés. La pagination vient des en-têtes X-Total-Count, etc.
   */
  rechercher(filtres: RechercheOffres, pagination: ParamsPage): Observable<PageResultat<OffreStage>> {
    let params = this.paramsPage(pagination);
    if (filtres.domaine?.trim()) params = params.set('domaine', filtres.domaine.trim());
    if (filtres.localisation?.trim()) params = params.set('localisation', filtres.localisation.trim());
    if (filtres.competenceId != null) params = params.set('competenceId', filtres.competenceId);
    return this.http
      .get<OffreStage[]>(`${this.url}/recherche`, { params, observe: 'response' })
      .pipe(map((reponse) => this.versPage(reponse, pagination)));
  }

  /** GET /api/offres : TOUTES les offres, tous statuts, quand l'appelant est ADMIN (sinon liste publique). */
  toutesLesOffres(pagination: ParamsPage): Observable<PageResultat<OffreStage>> {
    const params = this.paramsPage(pagination);
    return this.http
      .get<OffreStage[]>(this.url, { params, observe: 'response' })
      .pipe(map((reponse) => this.versPage(reponse, pagination)));
  }

  /** GET : une offre par son identifiant (une offre publiée reste consultable directement). */
  getById(id: number): Observable<OffreStage> {
    return this.http.get<OffreStage>(`${this.url}/${id}`);
  }

  /** POST : créer une offre (statut EN_ATTENTE ; 403 si l'entreprise n'est pas encore VERIFIEE). */
  creer(offre: OffreRequest): Observable<OffreStage> {
    return this.http.post<OffreStage>(this.url, offre);
  }

  /** PUT : modifier une offre (le Backend remplace tous les champs, sauf les compétences). */
  modifier(id: number, offre: OffreRequest): Observable<OffreStage> {
    return this.http.put<OffreStage>(`${this.url}/${id}`, offre);
  }

  /** DELETE : supprimer une offre (409 si elle a déjà des candidatures). */
  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  /** PUT : remplacer la liste des compétences requises. */
  definirCompetences(id: number, competenceIds: number[]): Observable<OffreStage> {
    return this.http.put<OffreStage>(`${this.url}/${id}/competences`, { competenceIds });
  }

  /** PATCH : publier une offre en attente (admin). */
  publier(id: number): Observable<OffreStage> {
    return this.http.patch<OffreStage>(`${this.url}/${id}/publier`, {});
  }

  /** PATCH : refuser une offre en attente (admin). */
  refuser(id: number): Observable<OffreStage> {
    return this.http.patch<OffreStage>(`${this.url}/${id}/refuser`, {});
  }

  /** PATCH : clôturer une offre publiée (entreprise propriétaire). */
  cloturer(id: number): Observable<OffreStage> {
    return this.http.patch<OffreStage>(`${this.url}/${id}/cloturer`, {});
  }

  /* ----------------------------- interne ----------------------------- */

  private paramsPage(pagination: ParamsPage): HttpParams {
    let params = new HttpParams().set('page', pagination.page).set('size', pagination.size);
    if (pagination.tri) params = params.set('tri', pagination.tri);
    if (pagination.ordre) params = params.set('ordre', pagination.ordre);
    return params;
  }

  private versPage(reponse: HttpResponse<OffreStage[]>, pagination: ParamsPage): PageResultat<OffreStage> {
    const elements = reponse.body ?? [];
    const total = Number(reponse.headers.get('X-Total-Count') ?? elements.length);
    const totalPages = Number(reponse.headers.get('X-Total-Pages') ?? 1);
    return {
      elements,
      total: Number.isFinite(total) ? total : elements.length,
      totalPages: Number.isFinite(totalPages) ? totalPages : 1,
      page: pagination.page,
      size: pagination.size,
    };
  }
}
