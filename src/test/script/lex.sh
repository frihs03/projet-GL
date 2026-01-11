#! /bin/bash

# On charge la librairie (le . est équivalent à 'source')
. "$(dirname "$0")"/test_lib.sh

echo "=== LANCEMENT DES TESTS BASH DU LEXER ==="

PROGRAMME="test_lex"

run_test_suite "$PROGRAMME" "src/test/deca/syntax/valid/lexer"

run_test_suite "$PROGRAMME" "src/test/deca/syntax/invalid/lexer"

print_summary

echo "=== FIN DES TESTS BASH DU LEXER ==="