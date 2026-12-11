---
name: refactor-plan
description: 'Créer un plan concret avant un refactoring Java portant sur plusieurs fichiers. À utiliser pour planifier, séquencer, délimiter ou exécuter un refactoring ; toujours analyser le projet, présenter le plan et attendre une confirmation avant de modifier le code.'
---

# Plan de refactoring Java

Adapté de [refactor-plan](https://github.com/github/awesome-copilot/tree/main/skills/refactor-plan), publié par GitHub sous licence MIT (voir `LICENSE`).

Créer un plan détaillé avant toute modification de code pour un refactoring Java.

## Consignes

1. Ne modifier aucun fichier pendant la préparation du plan.
2. Analyser le code afin de comprendre l’état actuel du projet. Lire suffisamment de code, de tests, de configuration et de documentation pour que le plan soit spécifique au projet.
3. Identifier les fichiers concernés, les limites de responsabilité, les dépendances et les éventuels couplages indirects.
4. Vérifier la version de Java configurée dans le projet et veiller à ce que le plan respecte cette contrainte.
5. Organiser les changements dans un ordre sûr. Privilégier les contrats et les types, puis les implémentations, les appelants, les tests et enfin le nettoyage.
6. Inclure des vérifications entre les phases et une commande de validation finale adaptées aux outils configurés dans le projet.
7. Inclure des étapes de retour arrière ou de récupération pour les phases les plus risquées.
8. Présenter le plan complet selon le format ci-dessous.
9. Après le plan, s’arrêter et demander confirmation avant de commencer. Même si l’utilisateur a demandé l’implémentation, présenter d’abord le plan et attendre sa confirmation, sauf s’il a explicitement demandé de poursuivre sans relecture.
10. Si la demande est trop ambiguë pour établir un plan sûr, poser des questions de clarification concises au lieu de modifier des fichiers.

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

#### Phase 1 : Contrats et types
- [ ] Étape 1.1 : [action] dans `Fichier.java`
- Vérification : [comment vérifier que cela fonctionne]

#### Phase 2 : Implémentation
- [ ] Étape 2.1 : [action] dans `Fichier.java`
- Vérification : [comment vérifier]

#### Phase 3 : Tests
- [ ] Étape 3.1 : Mettre à jour les tests dans `FichierTest.java`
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
