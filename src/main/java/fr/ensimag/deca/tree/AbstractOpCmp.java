package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 *
 * @author gl17
 * @date 01/01/2026
 */
public abstract class AbstractOpCmp extends AbstractBinaryExpr {

    public AbstractOpCmp(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        // Vérifier les opérandes
        Type LType = getLeftOperand().verifyExpr(compiler,localEnv,currentClass);
        Type RType = getRightOperand().verifyExpr(compiler,localEnv,currentClass);

        // Vérifier qu'ils sont de type num
        if ((LType.isInt() || LType.isFloat()) && (RType.isInt() || RType.isFloat())) {
            // Si on compare un int et un float, on insère une conversion implicite
            if (LType.isInt() && RType.isFloat()) {
                setLeftOperand(new ConvFloat(getLeftOperand()));
                getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
            } else if (LType.isFloat() && RType.isInt()) {
                setRightOperand(new ConvFloat(getRightOperand()));
                getRightOperand().verifyExpr(compiler, localEnv, currentClass);
            }

            Type resultType = compiler.environmentType.BOOLEAN;
            setType(resultType);
            return resultType;
        }

        throw new ContextualError("Opérateur '" + getOperatorName() + "' incompatible avec les types "
                + LType + " et " + RType, getLeftOperand().getLocation());
    }

}
