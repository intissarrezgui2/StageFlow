import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import {
  COULEUR_STATUT_SIGNALEMENT,
  LABEL_STATUT_SIGNALEMENT,
  StatutSignalement,
} from '../../../core/models/enums';
import { Signalement } from '../../../core/models/models';
import { AdminService } from '../../../core/services/admin.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';

/** Signalements d'offres : traiter (avec ou sans retrait de l'offre) ou rejeter. */
@Component({
  selector: 'app-signalements-admin',
  imports: [RouterLink, DatePipe, FormsModule, Badge],
  templateUrl: './signalements.html',
})
export class SignalementsAdmin implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly toast = inject(ToastService);

  protected readonly libelle = LABEL_STATUT_SIGNALEMENT;
  protected readonly couleur = COULEUR_STATUT_SIGNALEMENT;
  protected readonly signalements = signal<Signalement[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly enCours = signal<number | null>(null);
  protected statut: StatutSignalement | '' = 'EN_ATTENTE';

  ngOnInit(): void {
    this.charger();
  }

  protected charger(): void {
    this.chargement.set(true);
    this.erreur.set('');
    this.adminService.signalements(this.statut).subscribe({
      next: (liste) => {
        this.signalements.set(liste);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  protected traiter(s: Signalement, retirerOffre: boolean): void {
    const message = retirerOffre
      ? `Traiter le signalement ET retirer l'offre « ${s.offreTitre} » de la liste publique ?`
      : 'Marquer le signalement comme traité (l\'offre reste visible) ?';
    if (!window.confirm(message)) return;
    this.enCours.set(s.id);
    this.adminService.traiterSignalement(s.id, retirerOffre).subscribe({
      next: () => this.terminer(retirerOffre ? 'Signalement traité, offre retirée.' : 'Signalement traité.'),
      error: (e: ApiError) => this.echec(e),
    });
  }

  protected rejeter(s: Signalement): void {
    if (!window.confirm('Rejeter ce signalement ?')) return;
    this.enCours.set(s.id);
    this.adminService.rejeterSignalement(s.id).subscribe({
      next: () => this.terminer('Signalement rejeté.'),
      error: (e: ApiError) => this.echec(e),
    });
  }

  private terminer(message: string): void {
    this.enCours.set(null);
    this.toast.success(message);
    this.charger();
  }

  private echec(e: ApiError): void {
    this.enCours.set(null);
    this.toast.error(e.message);
  }
}
