#! /bin/bash
. "$(dirname "$0")"/test_lib.sh
PATH=./src/test/script/launchers:"$PATH"

echo "=== LANCEMENT DES TESTS DU PARSER ==="
PROGRAMME="test_synt"
# invalid
run_test_suite "$PROGRAMME" "src/test/deca/syntax/invalid"
# valid
run_test_suite "$PROGRAMME" "src/test/deca/syntax/valid"
# sommaire
print_summary
echo "=== FIN DES TESTS DU PARSER ==="
