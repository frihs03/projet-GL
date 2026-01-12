#! /bin/bash


. "$(dirname "$0")"/test_lib.sh
PATH=./src/test/script/launchers:"$PATH"

echo "=== LANCEMENT DES TESTS DU CODEGEN ==="
PROGRAMME="test_codegen.sh"
# perf
run_test_suite "$PROGRAMME" "src/test/deca/codegen/perf"
# valid
run_test_suite "$PROGRAMME" "src/test/deca/codegen/valid"
# sommaire
print_summary
echo "=== FIN DES TESTS DU CODEGEN ==="