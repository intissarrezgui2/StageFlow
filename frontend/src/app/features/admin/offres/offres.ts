import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import { COULEUR_STATUT_OFFRE, LABEL_STATUT_OFFRE } from '../../../core/models/enums';
import { OffreStage } from '../../../core/models/models';
import { OffreService } from '../../../core/services/offre.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';
import { Pagination } from '../../../shared/components/pagination/pagination';

const TAILLE_PAGE = 10;

/** Modération des offres : toutes les offres, publier ou refuser celles en attente. */
@Component({
  selector: 'app-offres-admin',
  imports: [RouterLink, DatePipe, Badge, Pagination],
  templateUrl: './offres.html',
})
export class OffresAdmin implements OnInit {
  private readonly offreService = inject(OffreService);
  private readonly toast = inject(ToastService);

  protected readonly libelle = LABEL_STATUT_OFFRE;
  protected readonly couleur = COULEUR_STATUT_OFFRE;
  protected readonly offres = signal<OffreStage[]>([]);
  protected readonly page = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly total = signal(0);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly enCours = signal<number | null>(null);

  ngOnInit(): void {
    this.charger(0);
  }

  protected charger(page: number): void {
    this.chargement.set(true);
    this.erreur.set('');
    this.offreService.toutesLesOffres({ page, size: TAILLE_PAGE, tri: 'id', ordre: 'desc' }).subscribe({
      next: (r) => {
        this.offres.set(r.elements);
        this.page.set(r.page);
        this.totalPages.set(r.totalPages);
        this.total.set(r.total);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  protected decider(o: OffreStage, action: 'publier' | 'refuser'): void {
    const verbe = action === 'publier' ? 'Publier' : 'Refuser';
    if (!window.confirm(`${verbe} l'offre « ${o.titre} » ?`)) return;
    this.enCours.set(o.id);
    const requete$ = action === 'publier' ? this.offreService.publier(o.id) : this.offreService.refuser(o.id);
    requete$.subscribe({
      next: (maj) => {
        this.offres.update((l) => l.map((x) => (x.id === maj.id ? maj : x)));
        this.enCours.set(null);
        this.toast.success(action === 'publier' ? 'Offre publiée.' : 'Offre refusée.');
      },
      error: (e: ApiError) => {
        this.enCours.set(null);
        this.toast.error(e.message);
      },
    });
  }
}
