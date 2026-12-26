import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import { COULEUR_STATUT_CANDIDATURE, LABEL_STATUT_CANDIDATURE } from '../../../core/models/enums';
import { Candidature } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { CandidatureService } from '../../../core/services/candidature.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';

/** « Mes candidatures » : liste et annulation (uniquement tant qu'elle est EN_ATTENTE). */
@Component({
  selector: 'app-candidatures-etudiant',
  imports: [RouterLink, DatePipe, Badge],
  templateUrl: './candidatures.html',
})
export class CandidaturesEtudiant implements OnInit {
  private readonly candidatureService = inject(CandidatureService);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  protected readonly libelle = LABEL_STATUT_CANDIDATURE;
  protected readonly couleur = COULEUR_STATUT_CANDIDATURE;
  protected readonly candidatures = signal<Candidature[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly enCours = signal<number | null>(null);

  ngOnInit(): void {
    this.charger();
  }

  private charger(): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    this.candidatureService.getByEtudiant(utilisateur.id).subscribe({
      next: (liste) => {
        this.candidatures.set([...liste].sort((a, b) => b.id - a.id));
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  protected annuler(c: Candidature): void {
    if (!window.confirm(`Annuler votre candidature à « ${c.offre.titre} » ?`)) return;
    this.enCours.set(c.id);
    this.candidatureService.annuler(c.id).subscribe({
      next: (maj) => {
        this.candidatures.update((liste) => liste.map((x) => (x.id === maj.id ? maj : x)));
        this.enCours.set(null);
        this.toast.success('Candidature annulée.');
      },
      error: (e: ApiError) => {
        this.enCours.set(null);
        this.toast.error(e.message);
      },
    });
  }
}
