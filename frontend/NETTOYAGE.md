# Nettoyage des données de test (StageFlow)

**Rien n'est supprimé automatiquement.** Ce fichier liste ce que les tests ont créé et propose des commandes SQL à lancer SEULEMENT si tu es d'accord.

## 0. Sauvegarde obligatoire avant tout
Dans PowerShell (adapte le chemin de mysqldump si besoin) :
```
mysqldump -u root -p stageflow_db > E:\StageFlow\sauvegarde_stageflow.sql
```

## 1. Données créées par les tests du Frontend (sans danger à supprimer)
| Donnée | Détail |
|---|---|
| Étudiant `frontend1@sesame.tn` | 3 candidatures (Java, Marketing, Offre valide), 1 signalement, éventuellement un CV |
| Entreprise `entreprise1@test.tn` (Test Corp.) | Aucune offre |
| Offre « Stage Test Frontend modifie » | Clôturée, sans candidature |

Données **modifiées** (pas créées) : statuts de candidatures sur « Offre valide » et « Stage Développement Java », signalement de « Stage Marketing Digital » (traité), compétence « Docker » ajoutée (utile, tu peux la garder).
Donnée **supprimée** pendant les tests : l'offre « Stage Marketing Tunis » (refusée, sans candidature).

### Aperçu (lecture seule, MySQL Workbench, base stageflow_db)
```sql
SELECT id, email FROM utilisateur WHERE email IN ('frontend1@sesame.tn','entreprise1@test.tn');
SELECT id, titre, statut FROM offre_stage WHERE titre = 'Stage Test Frontend modifie';
SELECT id, cv_path FROM etudiant WHERE id IN (SELECT id FROM utilisateur WHERE email = 'frontend1@sesame.tn');
```

### Suppression (après sauvegarde et aperçu)
```sql
START TRANSACTION;

-- Offre de test
DELETE FROM offre_competence WHERE offre_id IN (SELECT id FROM offre_stage WHERE titre = 'Stage Test Frontend modifie');
DELETE FROM signalement      WHERE offre_id IN (SELECT id FROM offre_stage WHERE titre = 'Stage Test Frontend modifie');
DELETE FROM candidature      WHERE offre_id IN (SELECT id FROM offre_stage WHERE titre = 'Stage Test Frontend modifie');
DELETE FROM offre_stage      WHERE titre = 'Stage Test Frontend modifie';

-- Étudiant de test
DELETE FROM signalement        WHERE utilisateur_id IN (SELECT id FROM utilisateur WHERE email = 'frontend1@sesame.tn');
DELETE FROM candidature        WHERE etudiant_id    IN (SELECT id FROM utilisateur WHERE email = 'frontend1@sesame.tn');
DELETE FROM etudiant_competence WHERE etudiant_id   IN (SELECT id FROM utilisateur WHERE email = 'frontend1@sesame.tn');
DELETE FROM etudiant           WHERE id             IN (SELECT id FROM utilisateur WHERE email = 'frontend1@sesame.tn');
DELETE FROM utilisateur        WHERE email = 'frontend1@sesame.tn';

-- Entreprise de test
DELETE FROM entreprise  WHERE id IN (SELECT id FROM utilisateur WHERE email = 'entreprise1@test.tn');
DELETE FROM utilisateur WHERE email = 'entreprise1@test.tn';

-- Vérifie qu'il n'y a pas d'erreur, puis : COMMIT;   (pour annuler : ROLLBACK;)
```
Si Workbench refuse (mode « safe updates ») : menu Edit > Preferences > SQL Editor > décocher « Safe Updates », reconnecte-toi.
Supprime ensuite le fichier PDF du CV dans `E:\StageFlow\Backend\uploads\cv\` (le nom est la valeur `cv_path` de l'aperçu).

## 2. Données des anciens tests Backend (à décider avec toi, rien de prêt à supprimer)
- Comptes : `nouveau@sesame.tn`, `pirate@sesame.tn`, `annule@sesame.tn` (utiles pour montrer des cas d'erreur, ou à retirer).
- Offres de test et candidatures liées (offres 3, 17, 18, 21, 22, 23 et candidatures 5, 8, 9 : leurs statuts ont été modifiés pendant les tests). Avant de décider, regarde-les avec :
```sql
SELECT id, titre, statut, entreprise_id FROM offre_stage ORDER BY id;
SELECT id, etudiant_id, offre_id, statut FROM candidature ORDER BY id;
```
- Tables vides inutilisées `stage` et `notification` (facultatif).

## 3. À garder pour la démonstration
`admin@stageflow.tn`, `yasmine@sesame.tn` (avec CV), `contact@techtunis.tn`, `contact@innovsoft.tn`, offres publiées (Offre valide, Stage Développement Java, Stage Marketing Digital), compétences Java, Angular, Spring, Docker.
