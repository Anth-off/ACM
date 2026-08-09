# Installation d'ACM

## Prérequis

- Java 25 ;
- Paper 26.1 ou 26.2 ;
- accès administrateur aux fichiers et à la console du serveur ;
- une sauvegarde récente des mondes et de la configuration.

Paper 26.3 Snapshot 7 n'a pas encore d'API Paper publiée. Ne copiez pas ACM sur une snapshot non
validée en production.

## Installation

1. Arrêtez proprement le serveur.
2. Sauvegardez le dossier du serveur.
3. Téléchargez le JAR depuis la page Releases du dépôt officiel.
4. Vérifiez que le fichier porte un nom comme `ACM-1.0.0.jar`.
5. Copiez-le dans `plugins/` et démarrez Paper.
6. Vérifiez la présence de `plugins/ACM/config.yml` et du message d'activation dans la console.
7. Exécutez `/acm status` avec la permission `acm.admin`.

## Pack de ressources approuvé

ACM n'embarque aucun pack. Hébergez votre ZIP sur une URL HTTPS directe, calculez son SHA-1 hors du
serveur, puis configurez :

```yaml
resource-pack:
  url: "https://exemple.invalid/pack.zip"
  sha1: "0123456789abcdef0123456789abcdef01234567"
  required: true
  prompt: "Ce pack est obligatoire."
  kick-on-decline: true
```

La valeur d'exemple est factice. Une empreinte SHA-1 n'est pas un secret, mais elle doit correspondre
exactement au ZIP téléchargé. Rechargez avec `/acm reload`. Si la configuration est invalide, ACM la
refuse et conserve les contrôles déjà actifs.

## Mise en service progressive

Laissez d'abord `enforcement.kick-enabled: false`, observez les alertes, documentez les faux positifs
et adaptez les seuils. Activez une sanction automatique seulement après validation sur votre propre
population et vos mécaniques de jeu.

## Mise à jour et retour arrière

Arrêtez Paper, sauvegardez `plugins/ACM/`, remplacez le JAR, puis redémarrez. Pour revenir en arrière,
restaurez ensemble l'ancien JAR et sa configuration sauvegardée. Ne remplacez jamais un JAR pendant
que le serveur tourne.
