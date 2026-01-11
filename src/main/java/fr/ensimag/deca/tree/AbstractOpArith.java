package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 * Arithmetic binary operations (+, -, /, ...)
 * 
 * @author gl17
 * @date 01/01/2026
 */
public abstract class AbstractOpArith extends AbstractBinaryExpr {

    public AbstractOpArith(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //verifier les operandes
        Type LType = getLeftOperand().verifyExpr(compiler,localEnv,currentClass);
        Type RType = getRightOperand().verifyExpr(compiler,localEnv,currentClass);
        //verifier qu'ils sont de type num
        if (!((LType.isInt()||LType.isFloat()) && (RType.isInt() || RType.isFloat()))){
            throw new ContextualError("Type des varaibles ne sont pas compatibles avec les opérations arithmétiques",getLeftOperand().getLocation());
        }
        //determiner le type du résultat
        Type resultType;
        if(LType.isFloat() || RType.isFloat()){
            resultType = compiler.environmentType.FLOAT;
        }else{
            resultType = compiler.environmentType.INT;
        }
        setType(resultType);
        return resultType;
    }
}
