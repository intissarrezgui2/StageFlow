import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiError } from '../../../core/models/api-error';
import { COULEUR_STATUT_VERIFICATION, LABEL_STATUT_VERIFICATION } from '../../../core/models/enums';
import { Entreprise, OffreStage } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { EntrepriseService } from '../../../core/services/entreprise.service';
import { Badge } from '../../../shared/components/badge/badge';

/** Tableau de bord entreprise : statut de vérification et résumé des offres. */
@Component({
  selector: 'app-dashboard-entreprise',
  imports: [RouterLink, Badge],
  templateUrl: './dashboard.html',
})
export class DashboardEntreprise implements OnInit {
  private readonly entrepriseService = inject(EntrepriseService);
  private readonly auth = inject(AuthService);

  protected readonly libelleVerif = LABEL_STATUT_VERIFICATION;
  protected readonly couleurVerif = COULEUR_STATUT_VERIFICATION;
  protected readonly profil = signal<Entreprise | null>(null);
  protected readonly offres = signal<OffreStage[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');

  protected readonly nb = (statut: OffreStage['statut']) => this.offres().filter((o) => o.statut === statut).length;
  protected readonly total = computed(() => this.offres().length);

  ngOnInit(): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    forkJoin({
      profil: this.entrepriseService.getById(utilisateur.id),
      offres: this.entrepriseService.getOffres(utilisateur.id),
    }).subscribe({
      next: ({ profil, offres }) => {
        this.profil.set(profil);
        this.offres.set(offres);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }
}
