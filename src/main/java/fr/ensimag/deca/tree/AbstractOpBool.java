package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.Label;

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
