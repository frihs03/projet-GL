# Projet Compilateur Deca - Équipe GL17

Bienvenue sur le dépôt du compilateur **Decac**, développé dans le cadre du projet Génie Logiciel de l'Ensimag (Janvier 2026). Ce compilateur traduit des programmes sources écrits en langage **Deca** (un sous-ensemble simplifié de Java) vers l'assembleur de la machine abstraite **IMA**.

## Fonctionnalités Implémentées

Notre compilateur est complet et respecte l'intégralité de la spécification ("La Bible"), y compris l'extension Objet.

### Architecture Technique
*   **Parsing** : Analyse syntaxique robuste avec ANTLR 4.
*   **Sémantique (Passe B)** :
    *   Vérification complète des types et des signatures.
    *   Gestion de l'héritage, de la redéfinition (Override) et de la visibilité `protected`.
    *   Décoration complète de l'AST avec liens sémantiques.
*   **Génération de Code (Passe C)** :
    *   **Gestion optimisée des registres** : Allocation dynamique et spilling (sauvegarde temporaire sur la pile) automatique via un `RegisterManager` centralisé.
    *   **Sécurité** : Protection contre les débordements de pile (`TSTO` calculé au mot près) et les accès invalides (`null dereference`, `division by zero`, `heap overflow`).
    *   **VTable** : Implémentation complète des tables de méthodes virtuelles pour le polymorphisme.
    *   **Compatibilité** : Support des méthodes natives en assembleur (`asm`).

### Points Forts / Bonus
*   **Tests Automatisés** : Base de tests exhaustive couvrant 81% du code (Rapport JaCoCo).
*   **Parallélisme** : Les tests d'intégration sont exécutés en parallèle pour une validation rapide.
*   **Architecture Modulaire** : Utilisation du pattern `CodeGenHelper` pour factoriser la logique complexe d'assemblage (spilling, sauts conditionnels).

## Installation et Utilisation

### Pré-requis
*   Java 21 (ou supérieur)
*   Maven 3.6+
*   L'interpréteur `ima` (fourni dans `tools/bin`, assurez-vous qu'il est exécutable)

### Compilation du projet
```bash
# Compiler les sources et générer le .jar
mvn package
```

```bash
# Compiler un fichier Deca
decac mon_fichier.deca

# Compiler avec vérification désactivée (plus rapide)
decac -n mon_fichier.deca

# Compiler avec limitation de registres (pour tester le spilling)
decac -r 4 mon_fichier.deca
```

```bash
ima mon_fichier.ass
```

## Validation

Nous avons mis en place une chaîne de validation rigoureuse :

* Tests d'Intégration : mvn test / mvn verify (lance la compilation et l'exécution sur ~300 fichiers de test).

* Couverture de Code : Le rapport JaCoCo est généré dans target/site/jacoco/index.html.