# Changelog

Toutes les modifications notables de ce projet sont documentées ici.
Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/)
et le projet respecte le [versionnement sémantique](https://semver.org/lang/fr/).

## [Non publié]

### Ajouté
- Methode rechercher() dans `IncidentService`
- Test de la recherche dans `IncidentServiceTest`
- Ajout Commentaire, test
- Statistiques par local : nombre d'incidents ouverts, temps moyen de résolution (en heures) et poste le plus signalé (`GET /api/statistiques/locaux` et `GET /api/statistiques/locaux/{id}`)
### Modifié
- lister() de `IncidentController` peut maintenant prendre des criteres de recherches non obligatoire.

### Corrigé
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