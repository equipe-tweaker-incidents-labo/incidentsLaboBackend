# incidents-labo-api — Backend

![Backend CI](https://github.com/equipe-tweaker-incidents-labo/incidentsLaboBackend/actions/workflows/ci.yaml/badge.svg)

API REST pour signaler les postes informatiques défectueux dans les labos du département et suivre
les incidents jusqu'à leur résolution.

On est partis du code fourni, qui avait des bogues et des code smells. On a corrigé les bogues,
réusiné le code, ajouté des fonctionnalités du backlog et mis en place la CI/CD jusqu'au déploiement
sur AKS. Le frontend React est dans un dépôt séparé, avec son propre pipeline et sa propre image.

## Démarrer le projet

Il faut Java 25.

```bash
./mvnw spring-boot:run
```

L'API démarre sur `http://localhost:8080` et le Swagger est sur
`http://localhost:8080/swagger-ui.html`.

Les données sont en mémoire. Quelques locaux, postes et incidents sont chargés au démarrage, et tout
est perdu quand on arrête l'application.

## Tests

```bash
./mvnw verify
```

Lance les tests unitaires et les tests d'intégration (`ApiIntegrationTest`, qui appelle l'API en
HTTP), puis génère le rapport de couverture JaCoCo dans `target/site/jacoco/index.html`.

## Architecture

Le code est séparé en couches : `controller` → `service` → `repository`.

| Package | Rôle |
|---|---|
| `model` | Entités (`Local`, `Poste`, `Incident`, `Commentaire`, `ChangementStatut`) et enums (`Statut`, `Priorite`, `EtatPoste`) |
| `dto` | Records pour les requêtes et réponses (`IncidentDto`, `StatutDto`, `CriteresRechercheDto`, etc.) |
| `repository` | Stockage en mémoire, tous les repositories héritent de `RepositoryEnMemoire<T>` |
| `service` | Logique métier et validations |
| `controller` | Endpoints REST |
| `exception` | Exceptions métier et `GestionnaireErreurs` (`@RestControllerAdvice`) |
| `config` | `HorlogeConfig`, qui fournit le `Clock` (pratique pour fixer l'heure dans les tests) |

Les erreurs sont toutes gérées au même endroit, dans `GestionnaireErreurs` :

| Exception | Code HTTP |
|---|---|
| `RessourceIntrouvableException` | 404 |
| `IllegalArgumentException` (donnée manquante ou invalide) | 400 |
| `IllegalStateException` (action interdite, ex. transition de statut) | 409 |

Cycle de vie d'un incident, défini dans l'enum `Statut` :

```
OUVERT → ASSIGNE → EN_COURS → RESOLU → FERME
                      ↑          |
                      └──────────┘  (réouverture)
```

Un incident `FERME` ne peut plus être modifié.

## Endpoints

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/locaux` | Liste des locaux |
| GET | `/api/locaux/{id}` | Détail d'un local |
| POST | `/api/locaux` | Créer un local |
| PUT | `/api/locaux/{id}` | Modifier un local |
| DELETE | `/api/locaux/{id}` | Supprimer un local (refusé s'il contient des postes) |
| GET | `/api/postes?localId=` | Liste des postes, filtre optionnel par local |
| GET | `/api/postes/{id}` | Détail d'un poste |
| POST | `/api/postes` | Créer un poste |
| PATCH | `/api/postes/{id}/etat` | Changer l'état d'un poste |
| DELETE | `/api/postes/{id}` | Supprimer un poste (refusé s'il a des incidents) |
| GET | `/api/incidents` | Liste des incidents, avec filtres optionnels |
| GET | `/api/incidents/{id}` | Détail d'un incident |
| POST | `/api/incidents` | Signaler un incident |
| PUT | `/api/incidents/{id}` | Modifier un incident |
| PATCH | `/api/incidents/{id}/statut` | Changer le statut |
| PATCH | `/api/incidents/{id}/assigner` | Assigner un technicien |
| DELETE | `/api/incidents/{id}` | Supprimer un incident |
| GET | `/api/incidents/{id}/delai-cible?heuresEcoulees=` | Délai cible de résolution selon la priorité |
| GET | `/api/incidents/{id}/historique` | Historique des changements de statut |
| GET | `/api/incidents/{id}/commentaires` | Commentaires d'un incident |
| POST | `/api/incidents/{id}/commentaires` | Ajouter un commentaire |
| GET | `/api/statistiques/locaux` | Statistiques de tous les locaux |
| GET | `/api/statistiques/locaux/{id}` | Statistiques d'un local |

## Bogues corrigés

| # | Bogue | Correction |
|---|---|---|
| 1 | On pouvait créer ou modifier un incident sur un poste qui n'existe pas | Le poste est vérifié, sinon 404 |
| 2 | Un incident fermé pouvait encore être modifié | Refusé avec un 409 |
| 3 | Les transitions de statut interdites passaient (ex. `FERME` → `OUVERT`) | Les transitions permises sont dans `Statut`, les autres donnent un 409 |
| 4 | Assigner un technicien changeait le statut même si l'incident était déjà en cours ou résolu | Le statut passe à `ASSIGNE` seulement si l'incident est `OUVERT` |
| 5 | Le nom du technicien n'était pas normalisé (`"  alexandre   TANGUAY "`) | `NomTechnicien.formater` enlève les espaces en trop et met les majuscules (`"Alexandre Tanguay"`) |
| 6 | Un `posteId` absent donnait une erreur 500 | Les champs sont validés avant de chercher le poste, donc 400 |
| 7 | Supprimer un local ou un poste laissait des postes ou des incidents orphelins | La suppression est refusée s'il reste des éléments liés |

Les corrections 1 à 6 sont marquées par un commentaire `Bogue N` dans `IncidentService` et chacune a
ses tests.

On a aussi corrigé quelques petits bogues trouvés en relisant le code :

- un changement de statut sans `nouveauStatut` donnait 409, maintenant 400 ;
- le message d'une transition refusée disait toujours « incident fermé », il indique maintenant la
  vraie transition (`Transition interdite : OUVERT vers RESOLU`) ;
- le nom du technicien envoyé à la création ou à la modification d'un incident n'était pas formaté ;
- assigner un technicien à un incident déjà en cours ajoutait une fausse ligne dans l'historique ;
- créer un poste sans `localId` donnait un 404 au lieu d'un 400, et un poste sans `etat` était
  accepté.

## Code smells réusinés

| Smell | Où | Réusinage |
|---|---|---|
| Primitive Obsession | Le statut et la priorité étaient des `String` libres | Enums `Statut` et `Priorite`, `Statut` contient aussi ses transitions permises |
| Magic Numbers | Calcul du délai cible avec des nombres en dur (`* 2`, `/ 2`, plafonds) | Les valeurs sont nommées dans l'enum `Priorite` (multiplicateur, diviseur, plafond) |
| Duplicated Code | Les repositories répétaient le même code (`Map`, compteur d'id, `save`, `findById`) | Classe générique `RepositoryEnMemoire<T extends Identifiable>` |
| Maps non typées | Les controllers recevaient des `Map<String, Object>` | DTO en `record` |
| Long Method | `assignerTechnicien` faisait tout dans une seule méthode, avec un `System.out.println` | Méthode découpée et journalisation avec SLF4J |

Le comportement est le même qu'avant : les tests existants passent toujours, et les tests
d'intégration vérifient les réponses de l'API.

## Fonctionnalités ajoutées

**Historique des changements de statut**
Chaque transition est enregistrée avec sa date et son heure (`ChangementStatut`), y compris la
création de l'incident. On le consulte avec `GET /api/incidents/{id}/historique`.

**Filtrage et recherche**
`GET /api/incidents` accepte des paramètres optionnels qu'on peut combiner :

```
GET /api/incidents?localId=1&statut=OUVERT&priorite=HAUTE&dateDebut=2026-12-01&dateFin=2026-12-31
```

Les dates sont au format `AAAA-MM-JJ`. Sans paramètre, tous les incidents sont retournés comme avant.

**Statistiques par local**
Nombre d'incidents ouverts, temps moyen de résolution en heures et poste le plus signalé, avec
`GET /api/statistiques/locaux` ou `GET /api/statistiques/locaux/{id}`.

**Commentaires sur un incident**
Un technicien ou un étudiant peut ajouter un commentaire horodaté. L'auteur et le contenu sont
obligatoires.

```json
POST /api/incidents/1/commentaires
{ "auteur": "Jean Tremblay", "contenu": "J'ai changé le câble, à suivre" }
```

**SemVer**
Ces fonctionnalités ajoutent des endpoints sans briser ceux qui existaient (le filtrage est
optionnel, donc `GET /api/incidents` répond pareil sans paramètre). C'est donc une version
**mineure** : `1.0.0` → `1.1.0`.

## Pipeline CI/CD

Le workflow est dans `.github/workflows/ci.yaml`. Il roule sur les push et les PR vers `main` et
`develop`, et sur les tags `vX.Y.Z`.

1. **Build, tests et analyse** : compilation Maven, tests, rapport JaCoCo publié en artefact et
   analyse SonarCloud.
2. **Image Docker** (sur push seulement) : l'image est construite, scannée avec Trivy, puis poussée
   sur GHCR seulement si le scan passe :
   `ghcr.io/equipe-tweaker-incidents-labo/incidents-labo-backend`
3. **Release GitHub** (sur un tag `v*`) : crée la release avec le `.jar` et le contenu du CHANGELOG.
4. **Déploiement AKS** (sur `main`) : connexion à Azure par OIDC, puis `helm upgrade` avec l'image
   du commit.

Secrets et variables GitHub utilisés : `SONAR_TOKEN`, `SONAR_ORGANIZATION`, `SONAR_PROJECT_KEY`,
`AZURE_CLIENT_ID`, `AZURE_TENANT_ID`, `AZURE_SUBSCRIPTION_ID`.

Pour faire une release :

```bash
git tag v1.1.0
git push origin v1.1.0
```

## Déploiement

### Docker

Le `Dockerfile` copie le `.jar` déjà compilé, il faut donc builder avant :

```bash
./mvnw package -DskipTests
docker build -t incidents-labo-backend .
docker run -p 8080:8080 incidents-labo-backend
```

Ou avec l'image publiée :

```bash
docker run -p 8080:8080 ghcr.io/equipe-tweaker-incidents-labo/incidents-labo-backend:latest
```

### Kubernetes (AKS)

Se connecter au cluster :

```bash
az login
az aks get-credentials --resource-group rg-6245166-aci --name aks-incidents
```

Avec Helm (c'est ce que la CI utilise) :

```bash
helm upgrade --install incidents-backend ./helm/incidents-backend -n equipe07
kubectl rollout status deployment/incidents-backend -n equipe07
```

On peut choisir la version de l'image avec `--set image.tag=1.1.0`. Les autres valeurs (replicas,
port, host de l'ingress) sont dans `helm/incidents-backend/values.yaml`.

Sans Helm, avec les manifestes :

```bash
kubectl apply -f k8s/ -n equipe07
```

Le dossier `k8s/` contient le Deployment, le Service (ClusterIP), le ConfigMap, le Secret et
l'Ingress (nginx, chemin `/api`).

Pour vérifier :

```bash
kubectl get pods -n equipe07
kubectl get ingress -n equipe07
```

## Gitflow

- `main` pour la production, `develop` pour l'intégration
- Branches `feature/<nom>`, `fix/<nom>`, `release/<version>` et `hotfix/<nom>`
- Pas de push direct sur `main` ni sur `develop` : tout passe par une PR revue par un coéquipier,
  avec la CI verte
- Le `CHANGELOG.md` est mis à jour à chaque release
