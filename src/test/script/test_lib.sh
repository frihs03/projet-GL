#! /bin/sh

# Auteur : gl17
# Description : Librairie de fonctions pour les tests du compilateur Deca
# Ce script est destiné à être "sourcé" par les autres scripts de test.

# 1. Configuration de l'environnement
# On recule de 3 dossiers pour revenir à la racine du projet
REPO_ROOT="$(dirname "$0")"/../../..
cd "$REPO_ROOT" || exit 1

# Ajout des launchers au PATH pour trouver test_lex, test_synt, decac...
PATH=./src/test/script/launchers:"$PATH"

# Couleurs
RED='\033[0;31m'
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m'

# ==============================================================================
# Fonction : run_test_file
# Description : Lance un executable sur un fichier et vérifie le code de retour.
# Paramètres :
#   $1 : L'executable à lancer (ex: test_lex, test_synt, decac)
#   $2 : Le fichier .deca à tester
#   $3 : Le résultat attendu ("valid" ou "invalid")
# ==============================================================================
run_test_file() {
    executable=$1
    fichier=$2
    attendu=$3

    # On récupère juste le nom du fichier pour l'affichage
    nom_fichier=$(basename "$fichier")

    echo "Programme: $executable | Chemin: $fichier | Attendu: $attendu"

    # Exécution de la commande (on cache la sortie)
    if $executable "$fichier" > /dev/null 2>&1; then
        res_code=0
    else
        res_code=1
    fi

    # Vérification du résultat
    if [ "$attendu" = "valid" ]; then
        if [ $res_code -eq 0 ]; then
            echo "  $nom_fichier : ${GREEN}OK${NC}"
        else
            echo "  $nom_fichier : ${RED}ECHEC${NC} (Erreur inattendue)"
            exit 1
        fi
    elif [ "$attendu" = "invalid" ]; then
        if [ $res_code -ne 0 ]; then
            echo "  $nom_fichier : ${GREEN}OK${NC} (Erreur bien détectée)"
        else
            echo "  $nom_fichier : ${RED}ECHEC${NC} (Le programme aurait dû échouer)"
            exit 1
        fi
    fi
}

# ==============================================================================
# Fonction : run_test_suite
# Description : Parcourt un dossier et lance les tests sur tous les .deca
# Paramètres :
#   $1 : L'executable à lancer (ex: test_lex)
#   $2 : Le dossier racine à tester
#   $3 : Le type de test ("valid" ou "invalid")
# ==============================================================================
run_test_suite() {
    executable=$1
    dossier=$2
    attendu=$3

    if [ ! -d "$dossier" ]; then
        echo "  ${RED}Attention : Le dossier $dossier n'existe pas.${NC}"
        return
    fi

    # On utilise find pour la récursivité
    # On redirige vers une boucle while read pour gérer les espaces dans les noms
    find "$dossier" -name "*.deca" | while read -r fichier; do
        run_test_file "$executable" "$fichier" "$attendu"
    done

    # Comme le pipe crée un sous-processus, si un exit 1 a eu lieu dedans,
    # on veut le propager. C'est un détail technique shell, mais important.
    if [ $? -ne 0 ]; then exit 1; fi
}