#! /bin/sh

# Test de l'interface en ligne de commande de decac.

echo "=== LANCEMENT DES TESTS DE L'INTERFACE CLI ==="

PATH=$(pwd)/src/main/bin:"$PATH"

echo "Test 1 : decac -b"
decac_moins_b=$(decac -b)

if [ "$?" -ne 0 ]; then
    echo "ERREUR: decac -b a termine avec un status different de zero."
    exit 1
fi
if [ "$decac_moins_b" = "" ]; then
    echo "ERREUR: decac -b n'a produit aucune sortie"
    exit 1
fi
echo "OK : decac -b fonctionne."

echo "Test 2 : decac sans argument (doit afficher l'usage)"
usage=$(decac)
if [ -z "$usage" ]; then
    echo "ERREUR: decac sans argument ne produit aucune sortie"
    exit 1
fi
echo "OK : Usage affiche."

echo "Test 3 : Incompatibilite -p et -v"
# On s'attend à une erreur (exit status 1)
decac -p -v > /dev/null 2>&1
if [ "$?" -eq 0 ]; then
    echo "ERREUR: decac a accepte -p et -v simultanement."
    exit 1
fi
echo "OK : Incompatibilite detectee."

echo "Test 4 : decac -r avec valeur hors plage (3 ou 17)"
decac -r 3 dummy.deca > /dev/null 2>&1
if [ "$?" -eq 0 ]; then
    echo "ERREUR: decac a accepte -r 3 (min 4)."
    exit 1
fi
decac -r 17 dummy.deca > /dev/null 2>&1
if [ "$?" -eq 0 ]; then
    echo "ERREUR: decac a accepte -r 17 (max 16)."
    exit 1
fi
echo "OK : Validation des registres (-r) fonctionnelle."

echo "Test 5 : decac -p (doit decompiler sans erreur)"
test_file="src/test/deca/syntax/valid/lexer/all_tokens.deca"
if [ -f "$test_file" ]; then
    decac -p "$test_file" > /dev/null
    if [ "$?" -ne 0 ]; then
        echo "ERREUR: decac -p a echoue sur un fichier valide."
        exit 1
    fi
    echo "OK : decac -p sur fichier valide."
fi

echo "Test 6 : decac -v (silence si valide)"
if [ -f "$test_file" ]; then
    output_v=$(decac -v "$test_file")
    if [ -n "$output_v" ]; then
        echo "ERREUR: decac -v a produit une sortie sur un fichier valide."
        exit 1
    fi
    echo "OK : decac -v silencieux sur fichier valide."
fi

echo "Test 7 : decac avec fichier inexistant"
decac "non_existent_file.deca" > /dev/null 2>&1
if [ "$?" -eq 0 ]; then
    echo "ERREUR: decac a renvoye un status 0 sur un fichier inexistant."
    exit 1
fi
echo "OK : Fichier inexistant gere."

echo "--------------------------------------------------"
echo "TOUS LES TESTS DE L'INTERFACE CLI ONT REUSSI."
echo "--------------------------------------------------"
exit 0