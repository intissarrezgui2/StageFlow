import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiError } from '../../../core/models/api-error';
import {
  COULEUR_STATUT_VERIFICATION,
  LABEL_STATUT_VERIFICATION,
  StatutVerification,
} from '../../../core/models/enums';
import { UtilisateurAdmin } from '../../../core/models/models';
import { AdminService } from '../../../core/services/admin.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';

/** Vérification des entreprises : filtre par statut, vérifier / refuser. */
@Component({
  selector: 'app-entreprises-admin',
  imports: [FormsModule, Badge],
  templateUrl: './entreprises.html',
})
export class EntreprisesAdmin implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly toast = inject(ToastService);

  protected readonly libelle = LABEL_STATUT_VERIFICATION;
  protected readonly couleur = COULEUR_STATUT_VERIFICATION;
  protected readonly entreprises = signal<UtilisateurAdmin[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly enCours = signal<number | null>(null);
  protected statut: StatutVerification | '' = 'EN_ATTENTE';

  ngOnInit(): void {
    this.charger();
  }

  protected charger(): void {
    this.chargement.set(true);
    this.erreur.set('');
    this.adminService.entreprises(this.statut).subscribe({
      next: (liste) => {
        this.entreprises.set(liste);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  protected decider(e: UtilisateurAdmin, action: 'verifier' | 'refuser'): void {
    const verbe = action === 'verifier' ? 'Vérifier' : 'Refuser';
    if (!window.confirm(`${verbe} l'entreprise « ${e.nomEntreprise ?? e.email} » ?`)) return;
    this.enCours.set(e.id);
    const requete$ =
      action === 'verifier' ? this.adminService.verifierEntreprise(e.id) : this.adminService.refuserEntreprise(e.id);
    requete$.subscribe({
      next: (maj) => {
        // Si un filtre est actif, l'entreprise change de statut : on recharge la liste
        this.enCours.set(null);
        this.toast.success(maj.statutVerification === 'VERIFIEE' ? 'Entreprise vérifiée.' : 'Entreprise refusée.');
        this.charger();
      },
      error: (err: ApiError) => {
        this.enCours.set(null);
        this.toast.error(err.message);
      },
    });
  }
}
