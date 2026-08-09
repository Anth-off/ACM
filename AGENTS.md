# Consignes pour les agents Codex

## Architecture

- `domain/` : Java pur, sans Bukkit ; analyses et score de risque.
- `application/` : orchestration des alertes et sanctions.
- `infrastructure/` : validation de configuration.
- `presentation/` : événements Paper et commandes.
- `src/main/resources/` : métadonnées et valeurs par défaut non sensibles.

## Validation obligatoire

Exécuter `./gradlew quality` (ou `gradlew.bat quality` sous Windows) avant livraison. Utiliser
`spotlessApply` pour formater. Le build final est `build/libs/ACM-<version>.jar`.

## Conventions et tests

Java 25 strict, format Google Java Format, Conventional Commits en français. Toute règle métier doit
rester indépendante de Paper et être testée, notamment aux seuils et sur les entrées invalides. La
couverture du domaine ne doit pas descendre sous 80 %. Ne masquer aucun avertissement sans justification.

## Invariants sensibles

- Ne jamais prétendre détecter la liste réelle des mods/packs ou une freecam sans effet serveur.
- Ne jamais sanctionner sur un signal non documenté ou contourner `ViolationService`.
- Conserver Paper en `compileOnly` et éviter toute dépendance d'exécution inutile.
- Ne jamais inscrire de secret, token, IP privée, donnée joueur ou chemin local dans Git.
- `config.yml` et `.env.example` ne contiennent que des exemples factices.
- `RELEASE_PLEASE_TOKEN` est uniquement un secret GitHub Actions ; ne jamais le lire ni l'afficher.
- Conserver le texte officiel de `LICENSE` intact et le crédit dans `NOTICE`.

## Autorisation requise

Ne pas rendre le dépôt public, publier/fusionner une PR, créer une release, un tag ou un déploiement,
modifier l'historique, ajouter un collaborateur, désactiver une protection ou demander la valeur d'un
secret sans autorisation explicite du propriétaire. Après le commit initial, tout changement doit passer
par une branche et une PR.
