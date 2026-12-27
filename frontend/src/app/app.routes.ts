import { Routes } from '@angular/router';
import { authGuard, inviteGuard, roleGuard } from './core/guards/auth.guard';

/**
 * Routes de l'application. Chaque page est chargée « à la demande » (lazy loading).
 * Les espaces Étudiant / Entreprise / Admin sont protégés par roleGuard
 * (le Backend vérifie de toute façon le rôle sur chaque requête).
 */
export const routes: Routes = [
  {
    path: '',
    title: 'StageFlow – Accueil',
    loadComponent: () => import('./features/public/home/home').then((m) => m.Home),
  },
  {
    path: 'offres',
    title: 'StageFlow – Offres de stage',
    loadComponent: () => import('./features/public/offres/offres').then((m) => m.Offres),
  },
  {
    path: 'offres/:id',
    title: 'StageFlow – Détail de l’offre',
    loadComponent: () => import('./features/public/offre-detail/offre-detail').then((m) => m.OffreDetail),
  },
  {
    path: 'connexion',
    title: 'StageFlow – Connexion',
    canActivate: [inviteGuard],
    loadComponent: () => import('./features/public/connexion/connexion').then((m) => m.Connexion),
  },
  {
    path: 'inscription',
    title: 'StageFlow – Inscription',
    canActivate: [inviteGuard],
    loadComponent: () => import('./features/public/inscription/inscription').then((m) => m.Inscription),
  },

  /* ------------------------------ Étudiant ------------------------------ */
  {
    path: 'etudiant',
    canActivate: [authGuard, roleGuard(['ETUDIANT'])],
    children: [
      {
        path: '',
        title: 'StageFlow – Espace étudiant',
        loadComponent: () => import('./features/etudiant/dashboard/dashboard').then((m) => m.DashboardEtudiant),
      },
      {
        path: 'candidatures',
        title: 'StageFlow – Mes candidatures',
        loadComponent: () => import('./features/etudiant/candidatures/candidatures').then((m) => m.CandidaturesEtudiant),
      },
      {
        path: 'profil',
        title: 'StageFlow – Mon profil',
        loadComponent: () => import('./features/etudiant/profil/profil').then((m) => m.ProfilEtudiantPage),
      },
    ],
  },

  /* ------------------------------ Entreprise ------------------------------ */
  {
    path: 'entreprise',
    canActivate: [authGuard, roleGuard(['ENTREPRISE'])],
    children: [
      {
        path: '',
        title: 'StageFlow – Espace entreprise',
        loadComponent: () => import('./features/entreprise/dashboard/dashboard').then((m) => m.DashboardEntreprise),
      },
      {
        path: 'offres',
        title: 'StageFlow – Mes offres',
        loadComponent: () => import('./features/entreprise/offres/offres').then((m) => m.OffresEntreprise),
      },
      {
        path: 'offres/nouvelle',
        title: 'StageFlow – Nouvelle offre',
        loadComponent: () => import('./features/entreprise/offre-form/offre-form').then((m) => m.OffreForm),
      },
      {
        path: 'offres/:id/modifier',
        title: 'StageFlow – Modifier l’offre',
        loadComponent: () => import('./features/entreprise/offre-form/offre-form').then((m) => m.OffreForm),
      },
      {
        path: 'candidatures',
        title: 'StageFlow – Candidatures reçues',
        loadComponent: () => import('./features/entreprise/candidatures/candidatures').then((m) => m.CandidaturesEntreprise),
      },
      {
        path: 'profil',
        title: 'StageFlow – Profil de l’entreprise',
        loadComponent: () => import('./features/entreprise/profil/profil').then((m) => m.ProfilEntreprisePage),
      },
    ],
  },

  /* ------------------------------ Admin ------------------------------ */
  {
    path: 'admin',
    canActivate: [authGuard, roleGuard(['ADMIN'])],
    children: [
      {
        path: '',
        title: 'StageFlow – Administration',
        loadComponent: () => import('./features/admin/dashboard/dashboard').then((m) => m.DashboardAdmin),
      },
      {
        path: 'utilisateurs',
        title: 'StageFlow – Utilisateurs',
        loadComponent: () => import('./features/admin/utilisateurs/utilisateurs').then((m) => m.UtilisateursAdmin),
      },
      {
        path: 'entreprises',
        title: 'StageFlow – Entreprises',
        loadComponent: () => import('./features/admin/entreprises/entreprises').then((m) => m.EntreprisesAdmin),
      },
      {
        path: 'offres',
        title: 'StageFlow – Offres',
        loadComponent: () => import('./features/admin/offres/offres').then((m) => m.OffresAdmin),
      },
      {
        path: 'signalements',
        title: 'StageFlow – Signalements',
        loadComponent: () => import('./features/admin/signalements/signalements').then((m) => m.SignalementsAdmin),
      },
      {
        path: 'competences',
        title: 'StageFlow – Compétences',
        loadComponent: () => import('./features/admin/competences/competences').then((m) => m.CompetencesAdmin),
      },
    ],
  },

  { path: '**', redirectTo: '' },
];
