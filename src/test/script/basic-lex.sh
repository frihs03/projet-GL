#! /bin/sh

# On charge la librairie (le . est équivalent à 'source')
. "$(dirname "$0")"/test_lib.sh

echo "=== LANCEMENT DES TESTS DU LEXER ==="

PROGRAMME="test_lex"

run_test_suite "$PROGRAMME" "src/test/deca/lexer/valid" "valid"

run_test_suite "$PROGRAMME" "src/test/deca/lexer/invalid" "invalid"

run_test_suite "$PROGRAMME" "src/test/deca/syntax/valid" "valid"

echo ""
echo "TESTS SUR D'AUTRES FICHIERS:"

run_test_file "$PROGRAMME" "src/test/deca/syntax/invalid/chaine_incomplete.deca" "invalid"

echo "=== FIN DES TESTS DU LEXER ==="