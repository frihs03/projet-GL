package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;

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
    protected void mnemo(DecacCompiler compiler, DVal rightOperand, GPRegister leftOperand) {
        compiler.addInstruction(new CMP(rightOperand, leftOperand));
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

    @Override
    protected void codeGenBool(DecacCompiler compiler, boolean branch, Label target) {
        GPRegister rLeft = compiler.getRegM().allocateRegister();
        boolean spilled = false;

        if (rLeft == null) {
            rLeft = compiler.getRegM().getLastRegister();
            compiler.getRegM().incrementTempStack();
            compiler.addInstruction(new PUSH(rLeft));
            spilled = true;
        }

        getLeftOperand().codeGenExpr(compiler, rLeft);
        this.codeGenBinaryOp(compiler, rLeft, getRightOperand());

        if (spilled) {
            compiler.addInstruction(new POP(rLeft));
            compiler.getRegM().decrementTempStack();
        } else {
            compiler.getRegM().freeRegister(rLeft);
        }
        if (branch) {
            compiler.addInstruction(this.getBranchInstruction(target));
        } else {
            compiler.addInstruction(this.getInverseBranchInstruction(target));
        }
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {

        Label trueLabel = compiler.getLabelGenerator().newLabel("cmp_true");
        Label endLabel = compiler.getLabelGenerator().newLabel("cmp_end");

        this.codeGenBool(compiler, true, trueLabel);

        compiler.addInstruction(new LOAD(0, register));
        compiler.addInstruction(new BRA(endLabel));

        compiler.addLabel(trueLabel);
        compiler.addInstruction(new LOAD(1, register));

        compiler.addLabel(endLabel);
    }

    protected abstract Instruction getBranchInstruction(Label l);
    protected abstract Instruction getInverseBranchInstruction(Label l);

}
