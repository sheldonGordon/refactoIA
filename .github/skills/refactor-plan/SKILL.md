---
name: refactor-plan
description: 'Créer un plan concret avant un refactoring Java portant sur plusieurs fichiers. À utiliser pour planifier, séquencer, délimiter ou exécuter un refactoring ; toujours analyser le projet, présenter le plan et attendre une confirmation avant de modifier le code.'
---

# Plan de refactoring Java

Adapté de [refactor-plan](https://github.com/github/awesome-copilot/tree/main/skills/refactor-plan), publié par GitHub sous licence MIT (voir `LICENSE`).

Créer un plan détaillé avant toute modification de code pour un refactoring Java.

Les techniques citées sont indicatives et non exhaustives ; consulter si nécessaire le [catalogue de refactorings de Martin Fowler](https://refactoring.com/catalog/).

## Consignes

1. Ne modifier aucun fichier pendant la préparation du plan.
2. Analyser le code afin de comprendre l’état actuel du projet. Lire suffisamment de code, de tests, de configuration et de documentation pour que le plan soit spécifique au projet.
3. Identifier les fichiers concernés, les limites de responsabilité, les dépendances et les éventuels couplages indirects.
   Identifier les appelants connus et les contrats exposés, y compris les usages externes possibles.
   Prévoir la préservation des signatures, constructeurs et champs publics, de leur mutabilité et, lorsque pertinent, de la compatibilité source et binaire.
   Prévoir des tests des résultats, exceptions, effets de bord, ordre des opérations et autres comportements observables ; signaler les usages externes ou garanties qui ne peuvent pas être vérifiés.
   Consulter `../refactor/SKILL.md` pour comparer les pistes pertinentes et justifier les choix retenus ou écartés, sans imposer de patron de conception.
4. Vérifier la version de Java configurée dans le projet et veiller à ce que le plan respecte cette contrainte.
5. Organiser les changements dans un ordre sûr : établir d'abord un état de référence testé et ajouter les tests de caractérisation nécessaires, puis prévoir de petites transformations et leur nettoyage.
6. Prévoir des vérifications adaptées après chaque petite transformation pour garder le logiciel fonctionnel et détecter tout changement de comportement, ainsi que des vérifications entre les phases et une commande de validation finale adaptées aux outils configurés dans le projet.
7. Inclure des étapes de retour arrière ou de récupération pour les phases les plus risquées.
8. Présenter le plan complet selon le format ci-dessous.
9. Après le plan, s’arrêter et demander confirmation avant de commencer. Même si l’utilisateur a demandé l’implémentation, présenter d’abord le plan et attendre sa confirmation, sauf s’il a explicitement demandé de poursuivre sans relecture.
10. Exécuter uniquement la phase approuvée. À la fin de chaque phase, effectuer les vérifications prévues, résumer les changements et leurs résultats, indiquer le numéro et l’objectif de la phase suivante, puis demander explicitement confirmation avant de la commencer. Une réponse comme « on continue » approuve seulement la prochaine phase proposée, pas toutes les phases restantes.
11. Si une phase est incomplète ou si une vérification échoue, le signaler et ne pas la présenter comme terminée. Ne pas passer à la phase suivante sans avoir informé l’utilisateur et obtenu son accord.
12. Après la dernière phase et la validation finale, annoncer que le plan est terminé. Présenter toute amélioration hors du plan comme une proposition distincte, sans l’entreprendre sans accord.
13. Si l’utilisateur demande explicitement d’exécuter plusieurs phases ou tout le plan sans interruption, respecter la portée de son autorisation et signaler les blocages éventuels.
14. Si la demande est trop ambiguë pour établir un plan sûr, poser des questions de clarification concises au lieu de modifier des fichiers.

Un changement de contrat public ou de comportement des appelants n'est pas un refactoring préservant le comportement. Si un tel changement paraît nécessaire, le distinguer explicitement du refactoring, présenter ses impacts et des solutions compatibles, puis obtenir un accord explicite avant de le planifier ou de l'effectuer. Une simple demande de refactoring ne vaut pas autorisation de rupture.

## Format de sortie

```markdown
## Plan de refactoring : [titre]

### État actuel
[Brève description du fonctionnement actuel]

### État cible
[Brève description du fonctionnement attendu après le refactoring]

### Fichiers concernés
| Fichier | Type de changement | Dépendances |
|---------|-------------------|-------------|
| chemin | modifier/créer/supprimer | dépend de X / nécessaire à Y |

### Plan d’exécution

#### Phase 1 : État de référence
- [ ] Étape 1.1 : Vérifier les tests existants et ajouter les tests de caractérisation nécessaires.
- Vérification : [commande de test configurée dans le projet]

#### Phase 2 : Refactoring
- [ ] Étape 2.1 : [petite transformation] dans `Fichier.java`
- Vérification : [comment vérifier le comportement après cette transformation]

#### Phase 3 : Vérification
- [ ] Étape 3.1 : Vérifier les comportements concernés et les appelants.
- Vérification : [commande de test configurée dans le projet]

#### Phase 4 : Nettoyage
- [ ] Supprimer le code obsolète
- [ ] Mettre à jour la documentation

### Plan de retour arrière
En cas de problème :
1. [Étape pour annuler le changement]
2. [Étape pour annuler le changement]

### Risques
- [Problème potentiel et mesure d’atténuation]
```

Terminer en demandant : **« Puis-je commencer la phase 1 ? »**

À la fin de chaque phase, sauf la dernière, demander : **« La phase [numéro] est terminée. Puis-je commencer la phase [numéro suivant] : [objectif] ? »**
