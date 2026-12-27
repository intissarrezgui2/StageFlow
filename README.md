# StageFlow

Plateforme web de gestion des stages (Université SESAME), réalisée en équipe de 3.
Elle met en relation les **étudiants** et les **entreprises** : l'étudiant consulte les offres et postule,
l'entreprise reçoit les candidatures et les accepte ou les refuse, l'**administrateur** vérifie les entreprises
et modère les offres.

## Technologies

| Partie | Technologies |
|---|---|
| Frontend | Angular 21, TypeScript |
| Backend | Java 21, Spring Boot 4, Spring Security (JWT), Spring Data JPA |
| Base de données | MySQL 8 |

## Fonctionnalités

- **Étudiant** : recherche d'offres avec filtres, tri et pagination ; candidature et annulation ; signalement d'une offre ;
  profil avec compétences et dépôt de CV (PDF, 5 Mo maximum).
- **Entreprise** : création, modification, clôture et suppression de ses offres ; candidatures reçues ;
  acceptation ou refus ; téléchargement des CV.
- **Administrateur** : statistiques ; vérification des entreprises ; publication ou refus des offres ;
  traitement des signalements ; activation ou désactivation des comptes ; gestion des compétences.
- **Sécurité** : connexion par jeton JWT (2 heures), trois rôles, contrôle des droits côté serveur,
  messages d'erreur clairs affichés dans l'interface.

## Structure

```
StageFlow/
├── Backend/    API REST Spring Boot (controller → service → repository → MySQL)
└── frontend/   Application Angular (espaces public, étudiant, entreprise, admin)
```

## Lancer le projet en local

1. Démarrer **MySQL 8** (la base `stageflow_db` est créée automatiquement).
2. **Backend** : dans `Backend/`, copier `application-local.properties.example` sous le nom
   `application-local.properties`, y mettre une clé JWT (32 caractères minimum) et un mot de passe administrateur,
   puis lancer `StageflowBackendApplication` (ou `.\mvnw.cmd spring-boot:run`). L'API écoute sur `http://localhost:8080`.
3. **Frontend** : dans `frontend/`, lancer `npm install` puis `npm start`, et ouvrir `http://localhost:4200`.

Les détails sont dans [Backend/README.md](Backend/README.md) et [frontend/README.md](frontend/README.md).

> Le fichier `application-local.properties` et le dossier `uploads/` (CV déposés) sont ignorés par Git :
> ils ne doivent jamais être envoyés sur GitHub.
