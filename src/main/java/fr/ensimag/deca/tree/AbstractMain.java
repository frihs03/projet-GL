package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;

/**
 * Main block of a Deca program.
 *
 * @author gl17
 * @date 01/01/2026
 */
public abstract class AbstractMain extends Tree {

    public abstract void codeGenMain(DecacCompiler compiler);


    /**
     * Implements non-terminal "main" of [SyntaxeContextuelle] in pass 3 
     */
    public abstract void verifyMain(DecacCompiler compiler) throws ContextualError;
}
