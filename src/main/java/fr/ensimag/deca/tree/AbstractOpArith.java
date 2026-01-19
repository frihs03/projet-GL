package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;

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
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        if (!((leftType.isInt() || leftType.isFloat()) && (rightType.isInt() || rightType.isFloat()))) {
            throw new ContextualError("Opération arithmétique invalide sur des types non numériques", getLocation());
        }

        if (leftType.isFloat() && rightType.isInt()) {
            AbstractExpr convRight = new ConvFloat(getRightOperand());
            convRight.setLocation(getRightOperand().getLocation());
            convRight.verifyExpr(compiler, localEnv, currentClass);
            setRightOperand(convRight);


            setType(compiler.environmentType.FLOAT);
            return compiler.environmentType.FLOAT;

        } else if (leftType.isInt() && rightType.isFloat()) {
            AbstractExpr convLeft = new ConvFloat(getLeftOperand());
            convLeft.setLocation(getRightOperand().getLocation());
            convLeft.verifyExpr(compiler, localEnv, currentClass);
            setLeftOperand(convLeft);

            setType(compiler.environmentType.FLOAT);
            return compiler.environmentType.FLOAT;

        } else if (leftType.isFloat() && rightType.isFloat()) {
            // Cas : Float op Float
            setType(compiler.environmentType.FLOAT);
            return compiler.environmentType.FLOAT;

        } else {
            // Cas : Int op Int
            setType(compiler.environmentType.INT);
            return compiler.environmentType.INT;
        }
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        getLeftOperand().codeGenExpr(compiler, register);
        codeGenBinaryOp(compiler, register, getRightOperand());
    }

    @Override
    protected abstract void mnemo(DecacCompiler compiler, DVal right, GPRegister left);

    /**
     * Génère l'instruction de branchement en cas d'overflow.
     * @param compiler Le compilateur
     * @param errorLabel Le label vers lequel sauter (ex: "arithmetic_overflow")
     */
    protected void checkOverflow(DecacCompiler compiler, Label errorLabel) {
        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new BOV(errorLabel));
        }
    }

    /**
     * Vérifie le débordement si l'opération est flottante.
     * @param compiler Le compilateur
     */
    protected void checkFloatOverflow(DecacCompiler compiler) {
        if (getType().isFloat() && !compiler.getCompilerOptions().getNoCheck()) {
            checkOverflow(compiler, LabelErrors.ARITH_OVERFLOW);
        }
    }
}
