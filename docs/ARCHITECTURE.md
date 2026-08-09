# Architecture

ACM sépare les règles testables de l'API Paper :

```text
src/main/java/io/github/n0thytvoff/acm/
├── domain/          analyses pures et score de risque
├── application/     orchestration des alertes et sanctions
├── infrastructure/  lecture et validation de config.yml
├── presentation/    listeners Paper et commande /acm
└── AcmPlugin.java   composition et cycle de vie
```

## Flux d'une détection

Un listener filtre d'abord les situations légitimes connues. Il transforme ensuite l'événement Paper
en donnée métier, puis l'analyseur pur produit éventuellement une `Detection`. `ViolationService`
cumule ses points dans `RiskLedger`, alerte les opérateurs et applique uniquement la sanction
explicitement configurée.

## Invariants

- Le domaine ne dépend jamais de Bukkit ou Paper.
- Une détection repose sur un effet observable par le serveur.
- Les exemptions sont évaluées avant l'analyse.
- Un signal isolé ne provoque pas d'expulsion avec la configuration par défaut.
- Une configuration invalide échoue explicitement et ne doit pas produire de valeurs silencieuses.
- Le JAR ne contient aucune bibliothèque d'exécution tierce ; Paper fournit l'API.

## Limites de confiance

Le statut du pack est déclaré par le protocole Minecraft. Il permet d'imposer le pack serveur, pas
d'inventorier le disque du joueur. De même, une caméra locale sans action distante n'est pas visible.
Les futurs contrôles doivent préserver cette distinction dans le code, les messages et la documentation.
