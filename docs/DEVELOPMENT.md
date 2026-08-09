# Développement

## Environnement

Installez un JDK 25. Le wrapper Gradle télécharge la version de Gradle épinglée et vérifie son URL ;
aucune installation globale de Gradle n'est nécessaire.

```bash
./gradlew spotlessApply
./gradlew quality
```

`quality` exécute format-check, Checkstyle, SpotBugs, compilation stricte, tests JUnit 5, couverture
JaCoCo du domaine (minimum 80 %), audit des dépendances d'exécution et build.

## Tester sur Paper

Construisez avec `./gradlew build`, copiez le JAR de `build/libs/` dans une instance Paper jetable et
utilisez un monde de test. Les snapshots peuvent corrompre les mondes : ne réutilisez jamais une
sauvegarde de production. Testez au minimum connexion, téléportation, vol autorisé, potions, véhicules,
pack accepté/refusé, interactions limites et recharge de configuration.

## Ajouter un contrôle

1. Créez une donnée et un analyseur purs dans `domain/`.
2. Couvrez les seuils, limites et valeurs invalides par tests unitaires.
3. Ajoutez un listener fin dans `presentation/` avec les exemptions nécessaires.
4. Faites passer le résultat par `ViolationService` ; ne sanctionnez jamais directement dans l'analyseur.
5. Documentez ce que le serveur observe réellement et les faux positifs connus.

## Dépendances

Paper reste `compileOnly`. Toute nouvelle dépendance d'exécution modifie le contenu et la surface
d'attaque du JAR : elle exige une justification, une revue de licence et l'adaptation de l'audit.
