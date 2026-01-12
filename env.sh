#!/bin/bash

# Récupère le chemin absolu du répertoire où se trouve ce script
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Ajoute l'exécutable du compilateur (decac)
export PATH="$PROJECT_ROOT/src/main/bin:$PATH"

# Ajoute les scripts de lancement de tests (test_lex, test_synt, test_context)
export PATH="$PROJECT_ROOT/src/test/script/launchers:$PATH"

# Ajoute les scripts utilitaires de tests
export PATH="$PROJECT_ROOT/src/test/script:$PATH"

# Ajoute le binaire ima
export PATH="$PROJECT_ROOT/global/bin/:$PATH"

echo "Environnement configuré !"
echo "PATH mis à jour avec :"
echo "  - src/main/bin (decac)"
echo "  - src/test/script/launchers (test_lex, test_synt...)"
echo "  - src/test/script"
