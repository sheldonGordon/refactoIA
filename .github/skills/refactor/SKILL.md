---
name: refactor
description: 'Refactoring ciblé de code Java pour améliorer sa maintenabilité sans modifier son comportement. Couvre notamment l’extraction de méthodes, le renommage, la décomposition des méthodes et classes trop grandes, la sûreté des types, les défauts de conception et les patrons de conception. À utiliser pour des améliorations progressives plutôt qu’une réécriture complète.'
license: MIT
---

# Refactoring Java

Adapté de [refactor](https://github.com/github/awesome-copilot/tree/main/skills/refactor), publié par GitHub sous licence MIT (voir `LICENSE`).

## Présentation

Améliorer la structure et la lisibilité du code sans modifier son comportement observable. Le refactoring est une évolution progressive, pas une révolution. Utiliser ce skill pour améliorer le code existant, non pour le réécrire entièrement.

Le refactoring peut aussi se pratiquer au quotidien, avant une évolution pour la faciliter ou après pour améliorer la clarté du code. Un plan formel n'est pas systématiquement nécessaire pour une modification ciblée ; distinguer le refactoring de l'évolution fonctionnelle.

Les techniques citées sont indicatives et non exhaustives ; consulter si nécessaire le [catalogue de refactorings de Martin Fowler](https://refactoring.com/catalog/).

## Quand l’utiliser

- Le code est difficile à comprendre ou à maintenir.
- Les méthodes ou les classes sont trop grandes.
- Des défauts de conception doivent être corrigés.
- La structure du code rend l’ajout de fonctionnalités difficile.
- L’utilisateur demande de nettoyer, refactorer ou améliorer le code.

## Principes du refactoring

### Règles essentielles

1. **Préserver le comportement des appelants** : modifier la structure interne sans changer les résultats, exceptions, effets de bord, ordre des opérations ou autres comportements observables. Préserver les contrats exposés, notamment signatures, constructeurs, champs publics et leur mutabilité, ainsi que la compatibilité source et binaire lorsqu'elle est pertinente. Prendre aussi en compte les appelants externes possibles ; signaler ce qui ne peut pas être vérifié.
2. **Procéder par petites étapes** : partir d'un état de référence testé, effectuer de petites transformations et vérifier après chacune que le logiciel reste fonctionnel et que son comportement est préservé.
3. **Utiliser le contrôle de version** : travailler à partir d’un état connu et conserver des étapes sûres ; créer des commits ou une branche uniquement à la demande de l’utilisateur.
4. **S’appuyer sur les tests** : avant de modifier un comportement non couvert, ajouter des tests de caractérisation lorsque c’est possible.
5. **Faire une chose à la fois** : ne pas mélanger le refactoring avec des changements de fonctionnalité.

Un changement de contrat public ou de comportement des appelants n'est pas un refactoring préservant le comportement. S'il paraît nécessaire, le présenter séparément avec ses impacts et des solutions compatibles, puis obtenir un accord explicite avant de l'effectuer. Une simple demande de refactoring ne vaut pas autorisation de rupture.

### Quand ne pas refactorer

- Le code fonctionne et ne devrait plus évoluer : évaluer d’abord l’intérêt réel du changement.
- Le code est critique et n’est pas testé : ajouter d’abord des tests.
- Le délai est trop court pour effectuer les vérifications nécessaires.
- Le seul motif est de changer le code, sans objectif précis.

## Défauts de conception courants et pistes de correction

### 1. Méthode trop longue

Extraire des méthodes ciblées dont les noms décrivent les étapes, en conservant leur ordre et leurs effets de bord.

```java
void traiter(Dossier dossier) {
    verifier(dossier);
    calculer(dossier);
    enregistrer(dossier);
}
```

### 2. Code dupliqué

Extraire la logique réellement commune dans une méthode partagée. Vérifier les différences entre les cas avant de les regrouper.

### 3. Classe trop grande

Séparer les responsabilités cohérentes dans des classes adaptées, sans multiplier les abstractions inutilement ni modifier les contrats existants.

### 4. Liste de paramètres trop longue

Regrouper les paramètres liés dans un objet dédié ; envisager un constructeur progressif pour les constructions complexes. Préserver les signatures existantes pour les appelants, par exemple par délégation.

### 5. Méthode trop dépendante d’un autre objet

Envisager de déplacer le comportement vers l’objet qui possède les données utilisées, lorsque cela améliore la cohésion.

### 6. Usage excessif de types primitifs

Envisager des types métier explicites pour les concepts qui le justifient. Ne pas ajouter de validation ni rejeter des valeurs auparavant acceptées sans demande de changement de comportement.

### 7. Nombres et chaînes sans explication

Remplacer les valeurs difficiles à comprendre par des constantes nommées ou des énumérations lorsque cela convient.

```java
private static final int DELAI_MAXIMUM_JOURS = 30;
```

### 8. Conditions imbriquées

Utiliser des clauses de garde ou décomposer les conditions, en préservant l’ordre des vérifications et les résultats.

```java
if (dossier == null) {
    return false;
}
if (!dossier.estValide()) {
    return false;
}
return traiter(dossier);
```

### 9. Code mort

Supprimer les méthodes, imports et blocs de code commentés réellement inutilisés après avoir vérifié les usages, y compris les usages indirects ou externes.

### 10. Couplage excessif entre classes

Préférer une interface claire aux accès répétés à la structure interne d’un autre objet, sans déplacer des responsabilités de manière artificielle.

## Extraction de méthode

Identifier un bloc cohérent, lui donner un nom explicite, puis l’extraire en conservant les entrées, les sorties et l’ordre des effets de bord. Vérifier les appelants et exécuter les tests concernés.

```java
// Avant
void afficherRapport(Rapport rapport) {
    System.out.println("Rapport");
    System.out.println(rapport.getTitre());
    System.out.println(rapport.getContenu());
}

// Après
void afficherRapport(Rapport rapport) {
    afficherEnTete(rapport);
    System.out.println(rapport.getContenu());
}

private void afficherEnTete(Rapport rapport) {
    System.out.println("Rapport");
    System.out.println(rapport.getTitre());
}
```

## Amélioration de la sûreté des types

Utiliser les types Java, interfaces, génériques et énumérations pertinents pour rendre les contrats plus explicites. Traiter les valeurs potentiellement nulles selon les conventions du projet et préserver les comportements existants. Éviter les conversions non vérifiées et les types bruts lorsqu’une alternative sûre existe. Respecter la version de Java configurée.

## Patrons de conception

### Stratégie

Envisager le patron stratégie pour isoler des variantes de comportement lorsque cela simplifie réellement le code. Préserver toutes les branches existantes et leur sélection.

### Chaîne de responsabilité

Envisager une chaîne de responsabilité pour décomposer des traitements successifs lorsque cela apporte de la clarté. Préserver l’ordre, les effets de bord et la manière dont les erreurs sont collectées ou propagées.

Ne pas introduire un patron uniquement pour remplacer quelques conditions simples.

## Étapes du refactoring

1. **Préparer** : comprendre l’état du projet et vérifier les tests existants ; ajouter des tests de caractérisation si nécessaire.
2. **Identifier** : repérer le défaut à traiter, comprendre le comportement et planifier le changement.
3. **Refactorer** : réaliser un petit changement à la fois et exécuter les vérifications ciblées entre les étapes.
4. **Vérifier** : exécuter les tests pertinents, effectuer les contrôles manuels nécessaires et vérifier les performances lorsque le changement peut les affecter.
5. **Nettoyer** : mettre à jour les commentaires et la documentation concernés, puis effectuer la validation finale avec les outils du projet.

## Liste de vérification

### Qualité du code

- [ ] Les méthodes restent compréhensibles et ont une responsabilité claire.
- [ ] Les duplications pertinentes ont été supprimées.
- [ ] Les noms des variables, méthodes et classes sont explicites.
- [ ] Les valeurs difficiles à interpréter sont nommées.
- [ ] Le code réellement mort a été supprimé.

### Structure

- [ ] Les éléments liés sont regroupés.
- [ ] Les limites entre modules ou classes sont claires.
- [ ] Les dépendances restent cohérentes et sans cycle introduit par le changement.

### Sûreté des types

- [ ] Les contrats publics utilisent des types adaptés.
- [ ] Les types bruts et conversions non vérifiées sont évités ou justifiés.
- [ ] Les valeurs potentiellement nulles sont traitées selon les conventions du projet.

### Tests

- [ ] Le code refactoré est couvert par des tests pertinents.
- [ ] Les cas limites importants sont couverts.
- [ ] Les tests pertinents réussissent.

## Opérations courantes

| Opération | Description |
|-----------|-------------|
| Extraire une méthode | Transformer un fragment de code en méthode |
| Extraire une classe | Déplacer un comportement dans une nouvelle classe |
| Extraire une interface | Définir une interface à partir d’une implémentation |
| Intégrer une méthode | Déplacer le corps d’une méthode chez son appelant |
| Intégrer une classe | Déplacer le comportement d’une classe chez son utilisateur |
| Remonter une méthode | Déplacer une méthode vers une superclasse |
| Descendre une méthode | Déplacer une méthode vers une sous-classe |
| Renommer une méthode ou une variable | Améliorer la clarté des noms |
| Introduire un objet paramètre | Regrouper des paramètres liés |
| Remplacer une condition par du polymorphisme | Utiliser le polymorphisme à la place de conditions |
| Remplacer une valeur magique par une constante | Donner un nom explicite à une valeur |
| Décomposer une condition | Séparer des conditions complexes |
| Consolider des conditions | Regrouper des conditions équivalentes |
| Utiliser des clauses de garde | Remplacer des conditions imbriquées par des sorties anticipées |
| Introduire un objet nul | Représenter explicitement une absence lorsque c’est approprié |
| Remplacer un code de type par une classe ou une énumération | Rendre le type plus explicite |
| Remplacer l’héritage par la délégation | Utiliser la composition plutôt que l’héritage lorsque cela convient |
