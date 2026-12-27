import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import { COULEUR_STATUT_OFFRE, LABEL_STATUT_OFFRE } from '../../../core/models/enums';
import { OffreStage } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { EntrepriseService } from '../../../core/services/entreprise.service';
import { OffreService } from '../../../core/services/offre.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';

/** Mes offres : tous statuts. Actions : modifier, clôturer, supprimer. */
@Component({
  selector: 'app-offres-entreprise',
  imports: [RouterLink, DatePipe, Badge],
  templateUrl: './offres.html',
})
export class OffresEntreprise implements OnInit {
  private readonly entrepriseService = inject(EntrepriseService);
  private readonly offreService = inject(OffreService);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  protected readonly libelle = LABEL_STATUT_OFFRE;
  protected readonly couleur = COULEUR_STATUT_OFFRE;
  protected readonly offres = signal<OffreStage[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly enCours = signal<number | null>(null);

  ngOnInit(): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    this.entrepriseService.getOffres(utilisateur.id).subscribe({
      next: (liste) => {
        this.offres.set([...liste].sort((a, b) => b.id - a.id));
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  protected cloturer(o: OffreStage): void {
    if (!window.confirm(`Clôturer l'offre « ${o.titre} » ? Elle n'acceptera plus de candidatures.`)) return;
    this.enCours.set(o.id);
    this.offreService.cloturer(o.id).subscribe({
      next: (maj) => {
        this.offres.update((l) => l.map((x) => (x.id === maj.id ? maj : x)));
        this.enCours.set(null);
        this.toast.success('Offre clôturée.');
      },
      error: (e: ApiError) => {
        this.enCours.set(null);
        this.toast.error(e.message);
      },
    });
  }

  protected supprimer(o: OffreStage): void {
    if (!window.confirm(`Supprimer définitivement l'offre « ${o.titre} » ?`)) return;
    this.enCours.set(o.id);
    this.offreService.supprimer(o.id).subscribe({
      next: () => {
        this.offres.update((l) => l.filter((x) => x.id !== o.id));
        this.enCours.set(null);
        this.toast.success('Offre supprimée.');
      },
      error: (e: ApiError) => {
        this.enCours.set(null);
        this.toast.error(e.message);
      },
    });
  }
}
