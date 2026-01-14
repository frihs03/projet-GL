package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.CMP;

/**
 *
 * @author gl17
 * @date 01/01/2026
 */
public abstract class AbstractOpBool extends AbstractBinaryExpr {

    public AbstractOpBool(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        String opName = getOperatorName().equals("&&") ? "and" : "or";
        Label endLabel = compiler.getLabelGenerator().newLabel("end_" + opName);

        getLeftOperand().codeGenExpr(compiler, register);

        int skipValue = getOperatorName().equals("&&") ? 0 : 1;

        compiler.addInstruction(new CMP(skipValue, register));
        compiler.addInstruction(new BEQ(endLabel));

        getRightOperand().codeGenExpr(compiler, register);

        compiler.addLabel(endLabel);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //verifier les operandes
        Type LType = getLeftOperand().verifyExpr(compiler,localEnv,currentClass);
        Type RType = getRightOperand().verifyExpr(compiler,localEnv,currentClass);
        //verifier qu'ils sont de type bool
        if (!(LType.isBoolean() && RType.isBoolean())){
            throw new ContextualError("Les variables ne sont pas de Types Boolean",getLeftOperand().getLocation());
        }
        //return the type
        Type resultType = compiler.environmentType.BOOLEAN;
        setType(resultType);
        return resultType;
    }


}
