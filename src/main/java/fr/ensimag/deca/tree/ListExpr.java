package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.Signature;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.util.Iterator;

/**
 * List of expressions (eg list of parameters).
 *
 * @author gl17
 * @date 01/01/2026
 */
public class ListExpr extends TreeList<AbstractExpr> {


    @Override
    public void decompile(IndentPrintStream s) {
        boolean first = true;
        for (AbstractExpr expr: getList()){
            if (!first){
                s.print(",");
            }
            expr.decompile(s);
            first = false;
        }
    }

    public void verifyRValueStar(DecacCompiler compiler , EnvironmentExp localEnv , ClassDefinition currentClass , Signature sig)
    throws ContextualError {

        if (this.size() != sig.size()) {
            throw new ContextualError("Nombre d'arguments invalide dans l'appel de méthode", this.getLocation());
        }

        Iterator<AbstractExpr> iterExpr = this.iterator();
        for (int i = 0; i < sig.size(); i++) {
            Type expectedType = sig.paramNumber(i);
            AbstractExpr expr = iterExpr.next();

            // On vérifie que l'expression est compatible (RValue) avec le type attendu
            // Cela gère le sous-typage et la conversion Int -> Float
            AbstractExpr checkedExpr = expr.verifyRValue(compiler, localEnv, currentClass, expectedType);

            // Mise à jour de l'expression dans l'arbre
            this.set(i, checkedExpr);
        }



    }
}
