import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiError } from '../../../core/models/api-error';
import {
  COULEUR_STATUT_VERIFICATION,
  LABEL_ROLE,
  LABEL_STATUT_VERIFICATION,
  Role,
} from '../../../core/models/enums';
import { UtilisateurAdmin } from '../../../core/models/models';
import { AdminService } from '../../../core/services/admin.service';
import { ToastService } from '../../../core/services/toast.service';
import { Badge } from '../../../shared/components/badge/badge';

/** Gestion des utilisateurs : filtre par rôle, activation / désactivation. */
@Component({
  selector: 'app-utilisateurs-admin',
  imports: [FormsModule, Badge],
  templateUrl: './utilisateurs.html',
})
export class UtilisateursAdmin implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly toast = inject(ToastService);

  protected readonly libelleRole = LABEL_ROLE;
  protected readonly libelleVerif = LABEL_STATUT_VERIFICATION;
  protected readonly couleurVerif = COULEUR_STATUT_VERIFICATION;
  protected readonly utilisateurs = signal<UtilisateurAdmin[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly enCours = signal<number | null>(null);
  protected role: Role | '' = '';

  ngOnInit(): void {
    this.charger();
  }

  protected charger(): void {
    this.chargement.set(true);
    this.erreur.set('');
    this.adminService.utilisateurs(this.role).subscribe({
      next: (liste) => {
        this.utilisateurs.set(liste);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  protected basculer(u: UtilisateurAdmin): void {
    const action = u.actif ? 'Désactiver' : 'Activer';
    if (!window.confirm(`${action} le compte de ${u.prenom} ${u.nom} (${u.email}) ?`)) return;
    this.enCours.set(u.id);
    const requete$ = u.actif ? this.adminService.desactiver(u.id) : this.adminService.activer(u.id);
    requete$.subscribe({
      next: (maj) => {
        this.utilisateurs.update((l) => l.map((x) => (x.id === maj.id ? maj : x)));
        this.enCours.set(null);
        this.toast.success(maj.actif ? 'Compte activé.' : 'Compte désactivé.');
      },
      error: (e: ApiError) => {
        this.enCours.set(null);
        this.toast.error(e.message);
      },
    });
  }
}
