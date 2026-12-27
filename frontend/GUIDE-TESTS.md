# Guide de tests Frontend StageFlow (dans l'ordre)

Préparation : Backend lancé (port 8080, MySQL démarré) puis `npm install` et `npm start` → http://localhost:4200

| # | Action | Résultat attendu |
|---|---|---|
| 0 | `npm start` | Compilation sans erreur, page d'accueil sans bloc « Test de connexion » |
| 1 | Accueil | 3 dernières offres réelles (ex. 13, 14, 23) |
| 2 | Menu « Offres » | Liste paginée (6 par page), filtres domaine / ville / compétence, tri |
| 3 | Cliquer une offre | Détail ; « Connectez-vous… pour postuler » si non connecté |
| 4 | Inscription étudiant (nouvel email, mdp ≥ 8) | Redirection `/connexion` + toast succès ; email existant → message 409 |
| 5 | Inscription entreprise | Compte créé, statut « En attente » |
| 6 | Connexion mauvais mdp | « Email ou mot de passe incorrect » |
| 7 | Connexion yasmine@sesame.tn / Test1234 | Redirection `/etudiant`, menu étudiant |
| 8 | Détail d'une offre publiée → Postuler | Confirmation, toast ; 2e fois → « Vous avez déjà postulé… » |
| 9 | Signaler une offre (motif) | Toast succès ; 2e fois → 409 |
| 10 | `/etudiant/candidatures` | Liste ; « Annuler » seulement sur EN_ATTENTE |
| 11 | `/etudiant/profil` | Modifier infos, cocher compétences, déposer un PDF, télécharger, supprimer ; .txt → « Seuls les fichiers PDF… » |
| 12 | Déconnexion, connexion contact@techtunis.tn | `/entreprise`, badge « Vérifiée » |
| 13 | Mes offres → Nouvelle offre | Créée « En attente » (compétences enregistrées) |
| 14 | Modifier / Clôturer (offre publiée) / Supprimer | Mise à jour ; suppression avec candidatures → 409 |
| 15 | Candidatures reçues | Choisir offre, Accepter / Refuser, bouton CV |
| 16 | Profil entreprise | Modification OK ; site web sans `http` refusé |
| 17 | Connexion contact@innovsoft.tn (REFUSEE) → créer une offre | Message 403 du Backend |
| 18 | Connexion admin@stageflow.tn / Admin12345! | `/admin` : statistiques |
| 19 | Admin → Entreprises | Vérifier / Refuser, filtre statut |
| 20 | Admin → Offres | Toutes les offres, Publier / Refuser les EN_ATTENTE, pagination |
| 21 | Admin → Signalements | Retirer l'offre / Traiter / Rejeter |
| 22 | Admin → Utilisateurs | Filtre rôle, Désactiver / Activer (pas pour les admins) |
| 23 | Admin → Compétences | Ajouter ; doublon → 409 |
| 24 | Compte désactivé → connexion | « Compte désactivé » |
| 25 | Étudiant tape `/admin` dans l'URL | Retour à l'accueil |
| 26 | Supprimer le jeton (F12 → Application → localStorage) ou attendre 2 h | Retour à la connexion |

## Si un test échoue
- **Erreur de compilation** : copier le message complet (fichier + ligne) et me l'envoyer.
- **« Impossible de joindre le serveur » / erreur CORS** : Backend arrêté, ou frontend pas sur le port 4200.
- **401 partout après connexion** : `JWT_SECRET` différent entre deux lancements ; se reconnecter.
- **403 à la création d'offre** : entreprise non VERIFIEE (étape 19).
- **404 au téléchargement du CV** : le fichier PDF n'existe plus dans `uploads/cv` : le redéposer.
- **Liste vide d'offres** : aucune offre PUBLIEE non expirée (vérifier dateLimite).
