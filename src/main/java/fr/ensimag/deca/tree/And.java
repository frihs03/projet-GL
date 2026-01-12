package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;

/**
 *
 * @author gl17
 * @date 01/01/2026
 */
public class And extends AbstractOpBool {

    public And(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public void codeGenBool(DecacCompiler compiler, boolean branchOn, Label target) {
        if (branchOn) {
            codeGenStep(compiler, true, target);
        } else {
            codeGenCascade(compiler, false, target);
        }
    }

    @Override
    protected String getOperatorName() {
        return "&&";
    }

    @Override
    protected void mnemo(DecacCompiler compiler, DVal left, GPRegister right) {

    }


}
