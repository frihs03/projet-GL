package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.REM;
import fr.ensimag.ima.pseudocode.instructions.SUB;

/**
 *
 * @author gl17
 * @date 01/01/2026
 */
public class Modulo extends AbstractOpArith {

    public Modulo(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //verifier les types droites et gauches
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);
        //les 2 doivent etre de type int
        if (!leftType.isInt() || !rightType.isInt()){
            throw new ContextualError("opération modulo réservée aux entiers",getLocation());
        }
        setType(compiler.environmentType.INT);
        return compiler.environmentType.INT;

    }

    @Override
    protected void mnemo(DecacCompiler compiler, DVal left, GPRegister right) {
        compiler.addInstruction(new REM(left, right));
    }


    @Override
    protected String getOperatorName() {
        return "%";
    }

}
