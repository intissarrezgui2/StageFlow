import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { LABEL_ROLE } from '../../core/models/enums';
import { AuthService } from '../../core/services/auth.service';

interface LienMenu {
  libelle: string;
  chemin: string;
  exact?: boolean;
}

/** Barre de navigation : les liens changent selon le rôle de l'utilisateur connecté. */
@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly libelleRole = LABEL_ROLE;
  protected readonly menuOuvert = signal(false);

  protected readonly liens = computed<LienMenu[]>(() => {
    switch (this.auth.role()) {
      case 'ETUDIANT':
        return [
          { libelle: 'Offres', chemin: '/offres' },
          { libelle: 'Tableau de bord', chemin: '/etudiant', exact: true },
          { libelle: 'Mes candidatures', chemin: '/etudiant/candidatures' },
          { libelle: 'Mon profil', chemin: '/etudiant/profil' },
        ];
      case 'ENTREPRISE':
        return [
          { libelle: 'Tableau de bord', chemin: '/entreprise', exact: true },
          { libelle: 'Mes offres', chemin: '/entreprise/offres' },
          { libelle: 'Candidatures', chemin: '/entreprise/candidatures' },
          { libelle: 'Mon profil', chemin: '/entreprise/profil' },
        ];
      case 'ADMIN':
        return [
          { libelle: 'Tableau de bord', chemin: '/admin', exact: true },
          { libelle: 'Utilisateurs', chemin: '/admin/utilisateurs' },
          { libelle: 'Entreprises', chemin: '/admin/entreprises' },
          { libelle: 'Offres', chemin: '/admin/offres' },
          { libelle: 'Signalements', chemin: '/admin/signalements' },
          { libelle: 'Compétences', chemin: '/admin/competences' },
        ];
      default:
        return [
          { libelle: 'Accueil', chemin: '/', exact: true },
          { libelle: 'Offres', chemin: '/offres' },
        ];
    }
  });

  protected basculerMenu(): void {
    this.menuOuvert.update((ouvert) => !ouvert);
  }

  protected fermerMenu(): void {
    this.menuOuvert.set(false);
  }

  protected deconnecter(): void {
    this.auth.deconnecter();
    this.fermerMenu();
    this.router.navigateByUrl('/');
  }
}
