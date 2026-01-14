package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.*;

/**
 *
 * @author gl17
 * @date 01/01/2026
 */
public class Divide extends AbstractOpArith {
    public Divide(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return "/";
    }

    @Override
    protected void mnemo(DecacCompiler compiler, DVal left, GPRegister right) {
        if (this.getType().isInt()) {
            compiler.addInstruction(new QUO(left, right));
            checkOverflow(compiler, "division_by_zero");
        } else {
            compiler.addInstruction(new DIV(left, right));
            checkFloatOverflow(compiler);
        }

        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new BOV(
                    new Label("division_by_zero")));
        }
    }
}
