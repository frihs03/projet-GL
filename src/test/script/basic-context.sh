#! /bin/bash
. "$(dirname "$0")"/test_lib.sh
PATH=./src/test/script/launchers:"$PATH"

echo "=== LANCEMENT DES TESTS DU CONTEXT ==="
PROGRAMME="test_context"
# invalid
run_test_suite "$PROGRAMME" "src/test/deca/context/invalid"
# valid
run_test_suite "$PROGRAMME" "src/test/deca/context/valid"
# sommaire
print_summary
echo "=== FIN DES TESTS DU CONTEXT ==="