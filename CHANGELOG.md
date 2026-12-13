# Changelog

Toutes les modifications notables de ce projet sont documentées ici.
Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/)
et le projet respecte le [versionnement sémantique](https://semver.org/lang/fr/).

## [1.1.0] - 2026-12-13

### Ajouté
- Historique des changements de statut, avec la date et l'heure de chaque transition (`GET /api/incidents/{id}/historique`)
- Recherche et filtrage des incidents par local, statut, priorité et plage de dates (`GET /api/incidents?localId=&statut=&priorite=&dateDebut=&dateFin=`)
- Statistiques par local : nombre d'incidents ouverts, temps moyen de résolution (en heures) et poste le plus signalé (`GET /api/statistiques/locaux` et `GET /api/statistiques/locaux/{id}`)
- Commentaires horodatés sur un incident (`GET` et `POST /api/incidents/{id}/commentaires`)
- Manifestes Kubernetes (Deployment, Service, ConfigMap, Secret, Ingress) et chart Helm
- Déploiement automatique sur AKS avec Helm quand on pousse sur `main`

### Modifié
- `lister()` de `IncidentController` accepte maintenant des critères de recherche optionnels, sans paramètre la réponse est la même qu'avant

### Corrigé
- Changement de statut sans `nouveauStatut` : erreur 400 au lieu de 409
- Le message d'une transition refusée indique la vraie transition (ex. `Transition interdite : OUVERT vers RESOLU`) au lieu de toujours dire que l'incident est fermé
- Le nom du technicien est aussi formaté à la création et à la modification d'un incident
- Assigner un technicien à un incident déjà en cours n'ajoute plus de fausse ligne dans l'historique
- Création d'un poste sans `localId` : erreur 400 au lieu de 404
- Création d'un poste ou changement d'état sans `etat` : refusé avec une erreur 400
- Temps moyen de résolution des statistiques calculé correctement avec le fuseau horaire
- Suppression d'import inutile

## [1.0.0] - 2026-12-10

### Ajouté
- Pipeline CI : build, tests, couverture JaCoCo et analyse SonarCloud
- Image Docker et scan Trivy avec release sur Github automatique sur tag et publication GHCR


### Modifié
- Primitive Obsession et Magic Numbers : statut et priorité deviennent des enums (`Statut`, `Priorite`)
- Duplicated Code : repository générique `RepositoryEnMemoire`
- Maps non typées : remplacées par des DTO (`record`) et gestion centralisée des erreurs HTTP
- Long Method : `assignerTechnicien` découpée, journalisation via SLF4J

### Corrigé
- Création ou modification d'un incident sur un poste inexistant (404 au lieu d'accepter)
- Transitions de statut interdites (ex. FERME vers OUVERT) refusées avec un 409
- Assigner un technicien à un incident RESOLU ou FERME ne change plus son statut
- Nom du technicien mal formaté (« jean-luc  TREMBLAY » donne maintenant « Jean-luc Tremblay »)
- `posteId` absent : erreur 400 au lieu d'une erreur 500
- Suppression d'un poste ou d'un local ayant des dépendances refusée (plus d'incidents orphelins)

### Sécurité
- Mise à jour de Spring Boot vers 4.1.3 pour corriger 7 vulnérabilités critiques (Tomcat, Spring MVC) détectées par Trivy 