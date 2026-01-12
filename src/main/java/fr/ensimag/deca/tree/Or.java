package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.Label;

/**
 *
 * @author gl17
 * @date 01/01/2026
 */
public class Or extends AbstractOpBool {

    public Or(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public void codeGenBool(DecacCompiler compiler, boolean branchOn, Label target) {
        if (branchOn) {
            codeGenCascade(compiler, true, target);
        } else {
            codeGenStep(compiler, false, target);
        }
    }

    @Override
    protected String getOperatorName() {
        return "||";
    }


}
