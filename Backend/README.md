# StageFlow : Backend

API REST de la plateforme de gestion des stages (Université SESAME).
Elle met en relation les étudiants et les entreprises : l'étudiant consulte les offres et postule,
l'entreprise consulte les candidatures et les accepte ou les refuse, l'administrateur modère.
Après acceptation, l'entreprise contacte l'étudiant par email : la suite se passe en dehors de l'application.

**Technologies** : Java 21, Spring Boot 4.1.2, Spring Security (JWT HS256), Spring Data JPA, MySQL 8, Maven.
Le Frontend (Angular) tourne sur `http://localhost:4200` et appelle cette API sur `http://localhost:8080`.

## 1. Installation et lancement (en local)

**Prérequis** : JDK 21, MySQL 8 démarré (utilisateur `root`, mot de passe `root` par défaut), IntelliJ IDEA, Postman.

1. **Créer la configuration locale** : dans le dossier du projet (à côté de `pom.xml`), copier le fichier
   `application-local.properties.example` sous le nom `application-local.properties.of`, puis y mettre une clé JWT
   (32 caractères minimum) et un mot de passe administrateur. Ce fichier est ignoré par Git : il ne part jamais sur GitHub.
   Sans lui (et sans variables d'environnement), l'application refuse de démarrer.
2. **Lancer** (depuis le dossier du projet) :
   - IntelliJ : ouvrir `StageflowBackendApplication` et cliquer sur Run, ou
   - PowerShell : `.\mvnw.cmd spring-boot:run`
3. L'API écoute sur `http://localhost:8080`. La base `stageflow_db` et ses tables sont créées automatiquement.
   Un compte administrateur est créé au premier démarrage (email `admin@stageflow.tn`, mot de passe = celui de votre
   `application-local.properties.of`). Les CV déposés sont rangés dans le dossier `uploads/cv` du projet.

Construire un JAR (sans lancer le test par défaut, qui démarre toute l'application sur la vraie base) :

```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\backend-0.0.1-SNAPSHOT.jar
```

(À lancer depuis le dossier du projet pour que `application-local.properties.of` soit trouvé.)

## 2. Configuration

Toutes les valeurs ont un défaut de développement, **sauf `JWT_SECRET` et `ADMIN_PASSWORD`** qui n'ont aucune valeur par défaut
dans les fichiers versionnés. Elles viennent de `application-local.properties.of` (développement) ou de variables d'environnement.

| Variable | Rôle | Défaut |
|---|---|---|
| `JWT_SECRET` | clé de signature des jetons (32 caractères minimum) | **aucun, obligatoire** |
| `ADMIN_PASSWORD` | mot de passe de l'admin (lu seulement à la création du compte) | **aucun, obligatoire** |
| `ADMIN_EMAIL` | email de l'admin | `admin@stageflow.tn` |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | connexion MySQL | MySQL local, `root` / `root` |
| `JWT_EXPIRATION_MINUTES` | durée de vie d'un jeton | `120` |
| `CORS_ORIGINS` | adresses du Frontend autorisées, séparées par des virgules | `http://localhost:4200` |
| `CV_DIR` | dossier de stockage des CV | `uploads/cv` |
| `SHOW_SQL` | afficher les requêtes SQL dans la console | `true` |

Le profil `prod` (`SPRING_PROFILES_ACTIVE=prod`) rend aussi `DB_PASSWORD` et `CORS_ORIGINS` obligatoires et coupe l'affichage SQL.
Déploiement en ligne : hors périmètre de la V1. Si un jour : HTTPS obligatoire (le jeton circule dans l'en-tête
`Authorization`), utilisateur MySQL dédié, sauvegarde de la base et de `uploads/`.

**À ne jamais commiter** : `application-local.properties.of`, `uploads/`, `target/`, `.idea/`, tout fichier contenant un mot de passe.

## 3. Comment ça marche (pour la présentation)

- **Couches** : `controller` (reçoit les requêtes HTTP, renvoie du JSON) → `service` (règles métier) → `repository`
  (requêtes JPA vers MySQL) → base `stageflow_db`. Les `dto` définissent ce qui sort vers Angular, `Entités` sont les tables.
- **Connexion** : Angular envoie `POST /api/auth/login`. Le serveur vérifie le mot de passe (BCrypt) et renvoie un **jeton JWT**
  signé (valable 2 h) contenant l'id (`uid`) et le rôle de l'utilisateur.
- **Requêtes suivantes** : Angular ajoute `Authorization: Bearer <jeton>` à chaque appel (un intercepteur HTTP le fait automatiquement).
  À chaque requête, Spring Security vérifie la signature, l'expiration et que le compte est toujours actif, puis applique les règles de
  `SecurityConfig` (qui peut appeler quelle route) et de `Autorisations` (le propriétaire de la ressource, ou l'admin).
- **CORS** : le navigateur n'autorise Angular (`localhost:4200`) à appeler l'API (`localhost:8080`) que si l'API l'autorise
  explicitement : c'est le rôle de `CorsConfig`.
- **Erreurs** : toujours en JSON `{ "status": 409, "message": "..." }` (voir plus bas).

## 4. Rôles et règles métier

- **ETUDIANT** : gère son profil, ses compétences et son CV (PDF, 5 Mo max), consulte les offres, postule, annule sa candidature, signale une offre.
- **ENTREPRISE** : gère son profil, crée, modifie et clôture ses offres, consulte les candidats, accepte ou refuse.
- **ADMIN** : vérifie ou refuse les entreprises, publie ou refuse les offres, active ou désactive les comptes, traite les signalements, consulte les statistiques.

Règles importantes :

- Une entreprise doit être **VERIFIEE** par l'admin pour créer une offre (sinon 403 avec message explicite).
- Cycle d'une offre : `EN_ATTENTE` → `PUBLIEE` ou `REFUSEE` (par l'admin) ; `PUBLIEE` → `CLOTUREE` (par l'entreprise).
- La liste publique des offres ne montre que les offres `PUBLIEE`, dont la date limite n'est pas dépassée et dont l'entreprise est active.
  Une offre publiée reste consultable directement par son identifiant.
- Une candidature n'est possible que sur une offre ouverte, une seule fois par offre. Cycle : `EN_ATTENTE` → `ACCEPTEE`, `REFUSEE` ou `ANNULEE`.
- **Un étudiant peut annuler sa candidature en attente même si l'offre est clôturée.**
- Un compte désactivé ne peut plus se connecter et ses jetons existants sont refusés immédiatement.
- Un signalement traité peut retirer l'offre signalée (`?retirerOffre=true` : l'offre passe en `REFUSEE`).

## 5. Authentification

`POST /api/auth/login` avec `{"email": "...", "motDePasse": "..."}` renvoie :
`{ "token": "...", "type": "Bearer", "expiresIn": 7200, "utilisateur": { "id", "email", "role", "nom", "prenom" } }`.
Les requêtes protégées envoient `Authorization: Bearer <token>`. Les mots de passe sont hachés avec BCrypt.

## 6. Résumé de l'API

**Public (sans jeton)**

| Méthode | URL | Rôle |
|---|---|---|
| POST | `/api/auth/login` | connexion |
| POST | `/api/etudiants`, `/api/entreprises` | inscription |
| GET | `/api/competences`, `/api/competences/{id}` | compétences |
| GET | `/api/offres`, `/api/offres/recherche`, `/api/offres/{id}` | offres visibles |

**Utilisateur connecté** : `GET /api/auth/me` ; `GET /api/entreprises/{id}` (profil complet pour le propriétaire et l'admin,
**résumé public** pour tous les autres : `id`, `nomEntreprise`, `description`, `secteur`, `localisation`, `siteWeb`).

**Étudiant (propriétaire du compte, ou admin)**

| Méthode | URL |
|---|---|
| GET, PUT, DELETE | `/api/etudiants/{id}` |
| PUT | `/api/etudiants/{id}/competences` (`{"competenceIds":[1,2]}`) |
| POST, GET, DELETE | `/api/etudiants/{id}/cv` (POST en multipart, champ `fichier`) |
| GET | `/api/candidatures/etudiant/{etudiantId}` |
| POST | `/api/candidatures` (`{"etudiantId":..,"offreId":..}`, rôle ETUDIANT) |
| PATCH | `/api/candidatures/{id}/annuler` |
| POST | `/api/signalements` (`{"offreId":..,"motif":".."}`, rôle ETUDIANT) |

**Entreprise (propriétaire du compte, ou admin)**

| Méthode | URL |
|---|---|
| PUT, DELETE | `/api/entreprises/{id}` |
| GET | `/api/entreprises/{id}/offres`, `/candidats`, `/candidats/{etudiantId}`, `/candidats/{etudiantId}/cv` |
| POST | `/api/offres` (rôle ENTREPRISE) |
| PUT, DELETE | `/api/offres/{id}` |
| PUT | `/api/offres/{id}/competences` |
| PATCH | `/api/offres/{id}/cloturer` |
| GET | `/api/candidatures/offre/{offreId}` |
| PATCH | `/api/candidatures/{id}/accepter`, `/refuser` |
| GET | `/api/candidatures/{id}` (aussi l'étudiant auteur) |

**Admin**

| Méthode | URL |
|---|---|
| GET | `/api/etudiants`, `/api/entreprises`, `/api/candidatures` |
| POST | `/api/competences` |
| PATCH | `/api/offres/{id}/publier`, `/api/offres/{id}/refuser` |
| GET | `/api/admin/statistiques`, `/api/admin/entreprises`, `/api/admin/utilisateurs`, `/api/admin/signalements` |
| PATCH | `/api/admin/entreprises/{id}/verifier`, `/refuser` |
| PATCH | `/api/admin/utilisateurs/{id}/activer`, `/desactiver` |
| PATCH | `/api/admin/signalements/{id}/traiter` (`?retirerOffre=true` facultatif), `/rejeter` |

Toute autre route est refusée par défaut.

## 7. Formats de réponse principaux

**Offre** (liste publique, détail, création, modification, offres d'une entreprise, et dans les candidatures) :
`id, titre, description, domaine, typeStage, duree, localisation, dateLimite, statut, entreprise {id, nomEntreprise, description, secteur, localisation, siteWeb}, competencesRequises [{id, nom}]`.

**Candidature** (toutes les routes `/api/candidatures/...`) :
`id, dateCandidature, statut, etudiant, offre` où `offre` est une Offre (ci-dessus) et `etudiant` est :
`id, nom, prenom, email, telephone, formation, etablissement, niveau, ville, competences [{id, nom}], aUnCv`.
Le CV se télécharge par `/api/entreprises/{id}/candidats/{etudiantId}/cv` (404 si `aUnCv` est `false`).
Les routes `/api/entreprises/{id}/candidats` et `/candidats/{etudiantId}` renvoient le même objet `etudiant`.

**Profil de l'étudiant** (`/api/etudiants/{id}`, réservé à lui-même et à l'admin) : l'étudiant complet, avec `cvPath` (nom interne du fichier, non modifiable par le client).

## 8. Format des erreurs

Toutes les erreurs sont en JSON, y compris 401 et 403 : `{ "status": 409, "message": "Cet email est déjà utilisé" }`.
Une erreur de validation (400) ajoute le détail par champ : `{ "status": 400, "message": "Données invalides", "errors": { "champ": "message" } }`.

## 9. Pagination et tri des offres

`GET /api/offres` et `GET /api/offres/recherche` acceptent (tous optionnels) : `page` (dès 0), `size` (1 à 50, défaut 10),
`tri` (`id`, `titre`, `dateLimite`, `duree`), `ordre` (`asc`, `desc`). Sans `page` ni `size`, la liste complète est renvoyée.
Le corps reste un tableau JSON ; les infos de pagination sont dans les en-têtes `X-Total-Count`, `X-Total-Pages`, `X-Page`, `X-Size`.

## 10. Changements d'API à reporter dans Angular

1. **Erreurs** : lire `message` (et `errors` pour la validation) dans le corps JSON de chaque erreur.
2. **Connexion** : la réponse contient `token` (et non `accessToken`).
3. **Offres** : `offre.entreprise` ne contient plus que `id`, `nomEntreprise`, `description`, `secteur`, `localisation`, `siteWeb`
   (plus d'`email`, `nom`, `prenom`, `role`, `actif`, `statut`).
4. **`GET /api/entreprises/{id}`** : deux formes selon l'appelant (profil complet pour le propriétaire et l'admin, résumé public sinon).
5. **Candidatures** : nouveau format (section 7). Disparus : `messageMotivation`, et dans `etudiant` : `role`, `actif`, `cvPath`. Nouveau : `etudiant.aUnCv`.
6. **Pagination** : en-têtes `X-*` (déjà exposés par le CORS).
7. **Offres expirées** ou d'une entreprise désactivée : absentes de la liste publique.

## 11. Comportements connus et limites (V1)

- Une entreprise peut modifier le contenu d'une offre déjà publiée sans nouvelle validation de l'admin.
- Une entreprise voit encore le profil d'un étudiant dont la candidature est annulée (tant qu'une candidature existe).
- Pas de changement de mot de passe ni d'email, pas de réinitialisation par email, pas de limitation des tentatives de connexion.
- Pas de notifications, de messagerie ni de suivi de stage : hors V1.
- Un jeton reste valable jusqu'à son expiration, sauf si le compte est désactivé.
- Le test par défaut `StageflowBackendApplicationTests` démarre l'application sur la base locale : utiliser `-DskipTests` pour construire.
