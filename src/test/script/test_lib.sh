#!/bin/bash

# Auteur : gl17
# Description : Librairie de fonctions pour les tests du compilateur Deca
# Ce script est destiné à être "sourcé" par les autres scripts de test.

# 1. Configuration de l'environnement
# On recule de 3 dossiers pour revenir à la racine du projet
REPO_ROOT="$(dirname "$0")"/../../..
cd "$REPO_ROOT" || exit 1

# Ajout des launchers au PATH pour trouver test_lex, test_parser, decac...
PATH=./src/test/script/launchers:"$PATH"

# Couleurs
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Initialisation des compteurs globaux
NB_OK=0
NB_ECHEC=0
NB_SKIP=0

# ==============================================================================
# Fonction : run_test_file
# Description : Lance un executable sur un fichier et vérifie le code de retour.
# Paramètres :
#   $1 : L'executable à lancer (ex: test_lex, test_parser, decac)
#   $2 : Le fichier .deca à tester
# ==============================================================================
run_test_file() {
    executable=$1
    fichier=$2

    # On récupère juste le nom du fichier pour l'affichage
    nom_fichier=$(basename "$fichier")

    echo "Programme: $executable | Chemin: $fichier"

    # Exécution de la commande (on cache la sortie)
    $executable "$fichier" > /dev/null 2>&1
    res_code=$?

    if [ $res_code -eq 0 ]; then
        echo -e "  $nom_fichier : ${GREEN}OK${NC}"
        NB_OK=$((NB_OK + 1))
    elif [ $res_code -eq 1 ]; then
        echo -e "  $nom_fichier : ${YELLOW}SKIP${NC} Fichier témoin inexistant"
        NB_SKIP=$((NB_SKIP + 1))
    else
        echo -e "  $nom_fichier : ${RED}ECHEC${NC} Comportement non conforme au témoin"
        NB_ECHEC=$((NB_ECHEC + 1))
    fi
}

# ==============================================================================
# Fonction : run_test_suite
# Description : Parcourt un dossier et lance les tests sur tous les .deca
# Paramètres :
#   $1 : L'executable à lancer (ex: test_lex)
#   $2 : Le dossier racine à tester
# ==============================================================================
run_test_suite() {
    executable=$1
    dossier=$2

    if [ ! -d "$dossier" ]; then
        echo "  ${RED}Attention : Le dossier $dossier n'existe pas.${NC}"
        return
    fi

#     # Pour JACOCO
#     N=12
#     # On utilise find pour la récursivité
#     # On redirige vers une boucle while read pour gérer les espaces dans les noms
#     while read -r fichier; do
#            # On limite le nombre de jobs en parallèle pour ne pas saturer la RAM/CPU
#            ((i=i%N)); ((i++==0)) && wait
#
#                # On lance run_test_file en arrière-plan
#                # On redirige vers /dev/null pour éviter de polluer la console
#                run_test_file "$executable" "$fichier" > /dev/null 2>&1 &
#
#            done < <(find "$dossier" -name "*.deca" | sort)
#
#             # On attend que tous les derniers tests soient finis
#            wait
    while read -r fichier; do
            run_test_file "$executable" "$fichier"
        done < <(find "$dossier" -name "*.deca" | sort)

}

print_summary() {
    local total=$((NB_OK + NB_ECHEC + NB_SKIP))
    echo ""
    echo "========================================"
    echo "Rapport de test"
    echo "========================================"
    echo -e "  Succès    : ${GREEN}$NB_OK${NC} / $total"
    echo -e "  Échecs    : ${RED}$NB_ECHEC${NC}"
    if [ $NB_SKIP -gt 0 ]; then
        echo -e "  Ignorés   : ${YELLOW}$NB_SKIP${NC} (Pas de témoin)"
    fi
    echo "========================================"

    # On retourne un code erreur si au moins un test a échoué
    if [ $NB_ECHEC -gt 0 ]; then
        exit 1
    fi
}
