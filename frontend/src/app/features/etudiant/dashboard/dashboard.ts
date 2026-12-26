import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import { COULEUR_STATUT_CANDIDATURE, LABEL_STATUT_CANDIDATURE } from '../../../core/models/enums';
import { Candidature } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { CandidatureService } from '../../../core/services/candidature.service';
import { Badge } from '../../../shared/components/badge/badge';

/** Tableau de bord étudiant : résumé de ses candidatures. */
@Component({
  selector: 'app-dashboard-etudiant',
  imports: [RouterLink, DatePipe, Badge],
  templateUrl: './dashboard.html',
})
export class DashboardEtudiant implements OnInit {
  private readonly candidatureService = inject(CandidatureService);
  protected readonly auth = inject(AuthService);

  protected readonly libelle = LABEL_STATUT_CANDIDATURE;
  protected readonly couleur = COULEUR_STATUT_CANDIDATURE;
  protected readonly candidatures = signal<Candidature[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');

  protected readonly total = computed(() => this.candidatures().length);
  protected readonly enAttente = computed(() => this.candidatures().filter((c) => c.statut === 'EN_ATTENTE').length);
  protected readonly acceptees = computed(() => this.candidatures().filter((c) => c.statut === 'ACCEPTEE').length);
  protected readonly refusees = computed(() => this.candidatures().filter((c) => c.statut === 'REFUSEE').length);
  protected readonly recentes = computed(() =>
    [...this.candidatures()].sort((a, b) => b.id - a.id).slice(0, 5),
  );

  ngOnInit(): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    this.candidatureService.getByEtudiant(utilisateur.id).subscribe({
      next: (liste) => {
        this.candidatures.set(liste);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }
}
