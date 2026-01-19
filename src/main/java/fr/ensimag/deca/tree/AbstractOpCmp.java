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
        Instruction inst = branch ? getBranchInstruction(target) : getInverseBranchInstruction(target);

        // On délègue au Helper qui gère l'ordre CMP/POP/Branch
        compiler.getCodeGenHelper().evalCompareAndBranch(
                getLeftOperand()::codeGenExpr,
                getRightOperand()::codeGenExpr,
                this::mnemo,
                inst
        );
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {

        Label trueLabel = compiler.getLabelGenerator().newLabel("cmp_true");
        Label endLabel = compiler.getLabelGenerator().newLabel("cmp_end");

        this.codeGenBool(compiler, true, trueLabel);

        compiler.getCodeGenHelper().loadBooleanResult(register, trueLabel, endLabel);
    }

    protected abstract Instruction getBranchInstruction(Label l);
    protected abstract Instruction getInverseBranchInstruction(Label l);

}
