package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.BOV;

import java.io.PrintStream;

/**
 * Empty main Deca program
 *
 * @author gl17
 * @date 01/01/2026
 */
public class EmptyMain extends AbstractMain {
    @Override
    protected void verifyMain(DecacCompiler compiler) throws ContextualError {
    }

    @Override
    protected void codeGenMain(DecacCompiler compiler) {
        compiler.addComment("Main vide");
        compiler.getRegM().reset();
        int vTableSize = compiler.getNextGlobalOffset() - 1;
        int totalStack = vTableSize;

        if (totalStack > 0) {
            compiler.addFirst(new ADDSP(vTableSize));

            if (!compiler.getCompilerOptions().getNoCheck()) {
                compiler.addFirst(new BOV(LabelErrors.STACK_OVERFLOW));
                compiler.getCodeGenHelper().addFirstTSTO(totalStack, vTableSize, 0, 0, 0);
            }
        }
    }

    /**
     * Contains no real information => nothing to check.
     */
    @Override
    protected void checkLocation() {
        // nothing
    }
    
    @Override
    public void decompile(IndentPrintStream s) {
        // no main program => nothing
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }
}
