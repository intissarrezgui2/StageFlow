# StageFlow – Frontend (Angular 21)

Application web de gestion de stages (Étudiant / Entreprise / Admin). Le Frontend communique avec le Backend Spring Boot via l'API REST `http://localhost:8080/api` (authentification JWT).

## Prérequis
- Node.js 20.19+ ou 22 (https://nodejs.org) et npm
- Backend StageFlow démarré sur le port 8080 (avec MySQL)

## Installation et lancement
```bash
npm install
npm start          # équivaut à: ng serve  → http://localhost:4200
```
Autres commandes : `npm run build` (compilation de production), `npm test` (tests unitaires).

## Configuration
L'URL de l'API est dans `src/app/core/config/app-config.ts` (`apiUrl`). Le Backend n'autorise (CORS) que `http://localhost:4200`.

## Structure
- `core/` : configuration, modèles (miroir des DTO du Backend), services HTTP, intercepteurs (`auth` = ajoute le JWT, `error` = lit les messages du Backend), guards (connexion / rôle), utilitaires.
- `features/public/` : accueil, offres, détail d'une offre, connexion, inscription.
- `features/etudiant/` : tableau de bord, candidatures, profil (compétences + CV).
- `features/entreprise/` : tableau de bord, offres (création / modification / clôture / suppression), candidatures reçues, profil.
- `features/admin/` : statistiques, utilisateurs, entreprises, modération des offres, signalements, compétences.
- `shared/components/` : badge, pagination, carte d'offre, toast.

## Fonctionnement de la sécurité
1. `POST /api/auth/login` renvoie un JWT (valable 2 h), stocké dans le `localStorage` (clé `stageflow_session`).
2. `auth.interceptor` ajoute `Authorization: Bearer <jeton>` à chaque requête vers l'API.
3. Sur une réponse 401, la session est fermée et l'utilisateur est renvoyé vers `/connexion`.
4. `roleGuard` masque les espaces selon le rôle ; la vraie protection reste côté Backend (403).

## Comptes de démonstration (Backend local)
| Rôle | Email | Mot de passe |
|---|---|---|
| Admin | admin@stageflow.tn | Admin12345! |
| Étudiant | yasmine@sesame.tn | Test1234 |
| Entreprise (vérifiée) | contact@techtunis.tn | Test1234 |
