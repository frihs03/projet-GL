package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.ima.pseudocode.GPRegister;

/**
 * Conversion of an int into a float. Used for implicit conversions.
 * 
 * @author gl17
 * @date 01/01/2026
 */
public class ConvFloat extends AbstractUnaryExpr {
    public ConvFloat(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass)throws ContextualError {
        Type operandType = getOperand().verifyExpr(compiler, localEnv, currentClass);
        assert operandType.isInt();

        Type floatType = compiler.environmentType.FLOAT;
        setType(floatType);
        setLocation(getOperand().getLocation());

        return floatType;
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        getOperand().codeGenExpr(compiler, register);
        compiler.addInstruction(new fr.ensimag.ima.pseudocode.instructions.FLOAT(register, register));
    }


    @Override
    protected String getOperatorName() {
        return "/* conv float */";
    }

}