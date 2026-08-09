# ACM

[![CI](https://github.com/N0thyTVOff/ACM/actions/workflows/ci.yml/badge.svg)](https://github.com/N0thyTVOff/ACM/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/N0thyTVOff/ACM?display_name=tag&sort=semver)](https://github.com/N0thyTVOff/ACM/releases)
[![Licence AGPL-3.0](https://img.shields.io/github/license/N0thyTVOff/ACM)](LICENSE)
[![Issues](https://img.shields.io/github/issues/N0thyTVOff/ACM)](https://github.com/N0thyTVOff/ACM/issues)

ACM est un plugin Paper en français qui analyse les comportements de jeu visibles par le serveur,
applique une politique de pack de ressources approuvé et aide les administrateurs à réagir aux
signaux de triche sans dépendre d'un composant installé chez le joueur.

> [!IMPORTANT]
> Un plugin serveur ne peut pas lire la liste réelle des mods ou packs locaux, ni prouver qu'un
> client est intact. Une freecam purement visuelle n'émet aucun signal fiable au serveur. ACM ne
> promet donc jamais une détection absolue : il contrôle uniquement les effets observables.

## État du projet

La version source est **1.0.0**. Le socle fournit déjà :

- détection tolérante des déplacements horizontaux et verticaux anormaux ;
- détection et annulation configurable des interactions de blocs hors portée ;
- score de risque cumulatif avec décroissance temporelle ;
- alertes console et administrateurs, avec expulsion optionnelle ;
- distribution et obligation facultative d'un pack serveur identifié par SHA-1 ;
- commandes `/acm status`, `/acm inspect <joueur>` et `/acm reload` ;
- permissions `acm.admin`, `acm.alerts` et `acm.bypass`.

La détection de nouveaux comportements, les profils par monde et l'amélioration des diagnostics
sont des pistes prévues, pas des fonctionnalités annoncées comme terminées.

## Compatibilité

| Élément | Cible |
| --- | --- |
| Serveur | Paper 26.1 à 26.2 |
| API de compilation | Paper `26.2.build.111-stable` |
| API minimale déclarée | `26.1` |
| Java | 25 |
| 26.3 Snapshot 7 | À valider quand Paper publiera une API correspondante |

Paper 26.3 n'est pas encore publié au moment de la création du projet. Toute compatibilité avec
une snapshot doit être testée sur une instance jetable, jamais sur un monde de production.

## Démarrage rapide

1. Installez Java 25 et un serveur Paper compatible.
2. Téléchargez `ACM-<version>.jar` depuis les [releases](https://github.com/N0thyTVOff/ACM/releases).
3. Placez le JAR dans `plugins/`, puis démarrez le serveur.
4. Arrêtez le serveur et adaptez `plugins/ACM/config.yml`.
5. Redémarrez et exécutez `/acm status` en tant qu'opérateur.

La procédure complète, le pack obligatoire et les sauvegardes sont détaillés dans
[INSTALLATION.md](INSTALLATION.md).

## Développement

```bash
./gradlew spotlessApply  # formater
./gradlew quality        # lint, analyse, tests, couverture, audit et build
./gradlew test           # tests unitaires
./gradlew build          # produire build/libs/ACM-<version>.jar
```

Sous Windows, remplacez `./gradlew` par `gradlew.bat`. Aucun secret ni variable d'environnement
n'est nécessaire. Voir [le guide de développement](docs/DEVELOPMENT.md) et
[l'architecture](docs/ARCHITECTURE.md).

## Configuration essentielle

Les seuils par défaut sont volontairement prudents et l'expulsion est désactivée. Avant toute
sanction automatique, observez les alertes sur votre serveur réel et adaptez les seuils.

Pour imposer un pack approuvé, renseignez dans `config.yml` une URL HTTPS directe, son empreinte
SHA-1 et `required: true`. Cela impose le pack envoyé par le serveur mais ne révèle pas les autres
packs présents sur le poste du joueur.

## Contributions

Les issues publiques sont bienvenues. La politique choisie réserve la réalisation et la fusion des
pull requests au mainteneur `@N0thyTVOff`. GitHub permet néanmoins techniquement à quiconque de
proposer une PR depuis un fork ; cela n'accorde aucun droit d'écriture, de fusion ou d'accès aux
secrets. Consultez [CONTRIBUTING.md](CONTRIBUTING.md).

## Releases groupées

Chaque changement fonctionnel est fusionné séparément par squash dans `main`. Release Please garde
ensuite **une seule** PR `chore(main): release X.Y.Z` à jour avec toutes les PR fusionnées. Tant que
le mainteneur ne fusionne pas cette Release PR, aucun tag, aucune GitHub Release et aucun JAR de
release ne sont produits. Sa fusion manuelle autorise Release Please à créer le tag et la release ;
la CI est alors rejouée sur ce tag et le JAR validé est joint à la release.

Release Please utilise un secret GitHub Actions nommé `RELEASE_PLEASE_TOKEN`, car GitHub couple
l'autorisation de créer et celle d'approuver des PR avec le `GITHUB_TOKEN`. Pour conserver
l'interdiction d'approbation par les workflows, le mainteneur doit créer un jeton finement limité au
seul dépôt ACM, avec uniquement **Contents: Read and write** et **Pull requests: Read and write**, puis
l'enregistrer dans **Settings → Secrets and variables → Actions**. Sa valeur ne doit jamais être
communiquée dans une issue, une PR ou un chat.

## Sécurité

Ne publiez jamais une vulnérabilité dans une issue. Utilisez le signalement privé indiqué dans
[SECURITY.md](SECURITY.md). ACM complète les protections de Paper ; il ne remplace ni les
sauvegardes, ni les mises à jour, ni l'anti-Xray natif de Paper.

## Licence

Copyright 2026 N0thyTVOff. Distribué sous [GNU AGPL-3.0](LICENSE). Le crédit et l'URL du dépôt
officiel figurent dans [NOTICE](NOTICE). Minecraft et PaperMC ne sont pas affiliés à ce projet.
