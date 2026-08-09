# Contribuer à ACM

Les rapports de bug, demandes de fonctionnalité, faux positifs et rapports de compatibilité sont
bienvenus via les formulaires d'issues. Recherchez d'abord les doublons et ne publiez aucun secret,
adresse privée, journal contenant des jetons ou vulnérabilité exploitable.

## Gouvernance

La politique du projet réserve l'implémentation et la fusion des pull requests au mainteneur
`@N0thyTVOff`. Un dépôt public permet malgré tout techniquement de proposer une PR depuis un fork ;
une telle PR n'accorde aucun accès en écriture, aux secrets ou à la fusion. Les workflows de forks
restent sans secrets et leur première exécution nécessite l'approbation du mainteneur selon les
réglages GitHub disponibles.

## Travail du mainteneur

1. Créer ou sélectionner une issue.
2. Ouvrir une branche courte depuis `main`.
3. Utiliser des commits et un titre de PR Conventional Commits (`feat:`, `fix:`, `docs:`, `test:`,
   `refactor:`, `build:`, `ci:`, `chore:`, `perf:` ou `revert:`).
4. Commencer le sujet par une minuscule et signaler une rupture avec `!` ou `BREAKING CHANGE:`.
5. Exécuter `./gradlew quality`, ouvrir la PR et attendre le check agrégé `CI`.
6. Fusionner uniquement par squash avec le titre de la PR comme message final.

## Release Please

Les PR fonctionnelles restent séparées. Après leur fusion, Release Please ouvre ou actualise une
unique PR `chore(main): release X.Y.Z`. Deux, trois ou davantage de changements peuvent ainsi être
regroupés. Ne fermez et ne fusionnez pas automatiquement cette PR. Tant qu'elle reste ouverte, il
n'existe ni tag, ni GitHub Release, ni JAR publié. Sa fusion manuelle autorise la création de la
release et le workflow de tag qui valide puis joint le JAR.

Une PR créée avec `GITHUB_TOKEN` peut ne pas déclencher la CI automatiquement. Dans ce cas, lancez
manuellement le workflow **CI** sur la branche de la Release PR avant toute fusion.

Le secret `RELEASE_PLEASE_TOKEN` est nécessaire pour créer ou actualiser cette PR tout en laissant
le `GITHUB_TOKEN` incapable d'approuver des PR. Utilisez un jeton finement limité au dépôt ACM, avec
seulement les permissions `Contents: Read and write` et `Pull requests: Read and write`. Enregistrez-le
dans les secrets GitHub Actions, surveillez son expiration et ne copiez jamais sa valeur dans les logs.
