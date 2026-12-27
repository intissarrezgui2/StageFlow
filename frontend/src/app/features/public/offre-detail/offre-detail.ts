import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  COULEUR_STATUT_OFFRE,
  LABEL_STATUT_OFFRE,
  LABEL_TYPE_STAGE,
} from '../../../core/models/enums';
import { ApiError } from '../../../core/models/api-error';
import { OffreStage } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { CandidatureService } from '../../../core/services/candidature.service';
import { OffreService } from '../../../core/services/offre.service';
import { SignalementService } from '../../../core/services/signalement.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';

/** Détail d'une offre. Un étudiant connecté peut postuler ou signaler l'offre. */
@Component({
  selector: 'app-offre-detail',
  imports: [RouterLink, DatePipe, FormsModule, Badge],
  templateUrl: './offre-detail.html',
})
export class OffreDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly offreService = inject(OffreService);
  private readonly candidatureService = inject(CandidatureService);
  private readonly signalementService = inject(SignalementService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);

  protected readonly libelleType = LABEL_TYPE_STAGE;
  protected readonly libelleStatut = LABEL_STATUT_OFFRE;
  protected readonly couleurStatut = COULEUR_STATUT_OFFRE;

  protected readonly offre = signal<OffreStage | null>(null);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly envoi = signal(false);
  protected readonly aPostule = signal(false);
  protected readonly afficheSignalement = signal(false);
  protected readonly dejaSignale = signal(false);
  protected motif = '';

  protected readonly estEtudiant = computed(() => this.auth.role() === 'ETUDIANT');
  protected readonly retourConnexion = computed(() => ({ retour: `/offres/${this.offre()?.id ?? ''}` }));

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isInteger(id) || id <= 0) {
      this.erreur.set('Offre introuvable.');
      this.chargement.set(false);
      return;
    }
    this.offreService.getById(id).subscribe({
      next: (offre) => {
        this.offre.set(offre);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  protected postuler(): void {
    const offre = this.offre();
    const utilisateur = this.auth.user();
    if (!offre || !utilisateur) return;
    if (!window.confirm(`Postuler à l'offre « ${offre.titre} » ?`)) return;
    this.envoi.set(true);
    this.candidatureService.postuler(utilisateur.id, offre.id).subscribe({
      next: () => {
        this.aPostule.set(true);
        this.envoi.set(false);
        this.toast.success('Votre candidature a été envoyée.');
      },
      error: (e: ApiError) => {
        // 409 : déjà postulé ou offre fermée ; le message du Backend explique lequel
        if (e.status === 409) this.aPostule.set(true);
        this.envoi.set(false);
        this.toast.error(e.message);
      },
    });
  }

  protected signaler(): void {
    const offre = this.offre();
    const motif = this.motif.trim();
    if (!offre) return;
    if (!motif) {
      this.toast.error('Indiquez le motif du signalement.');
      return;
    }
    this.envoi.set(true);
    this.signalementService.signaler(offre.id, motif).subscribe({
      next: () => {
        this.dejaSignale.set(true);
        this.afficheSignalement.set(false);
        this.envoi.set(false);
        this.motif = '';
        this.toast.success("Merci, l'offre a été signalée à l'administrateur.");
      },
      error: (e: ApiError) => {
        this.envoi.set(false);
        this.toast.error(e.message);
      },
    });
  }
}
