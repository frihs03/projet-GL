package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;

import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.instructions.*;
import org.apache.commons.lang.Validate;

/**
 * Operator "instanceof".
 *
 * @author gl17
 * @date 15/01/2026
 */
public class InstanceOf extends AbstractExpr {
    private AbstractExpr expression;
    private AbstractIdentifier typeIdentifier;

    public InstanceOf(AbstractExpr expression, AbstractIdentifier typeIdentifier) {
        Validate.notNull(typeIdentifier);
        this.expression = expression;
        this.typeIdentifier = typeIdentifier;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass) throws ContextualError {
       
        Type typeExpr = expression.verifyExpr(compiler, localEnv, currentClass);
        Type typeCheck = typeIdentifier.verifyType(compiler);

        if (!typeCheck.isClass()) {
            throw new ContextualError("L'opérande de droite de instanceof doit être un type de classe", typeIdentifier.getLocation());
        }

        if (!typeExpr.isClass() && !typeExpr.isNull()) {
            throw new ContextualError("L'opérande de gauche de instanceof doit être un objet ou null", expression.getLocation());
        }

        //type de l'expression
        setType(compiler.environmentType.BOOLEAN);
        return compiler.environmentType.BOOLEAN ;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("(");
        expression.decompile(s);
        s.print(" instanceof ");
        typeIdentifier.decompile(s);
        s.print(")");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        expression.prettyPrint(s, prefix, false);
        typeIdentifier.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        expression.iter(f);
        typeIdentifier.iter(f);
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        expression.codeGenExpr(compiler, register);

        compiler.getCodeGenHelper().executeWithManagedRegister((comp, regTable) -> {
            Label internalOk = comp.getLabelGenerator().newLabel("instance_ok");
            Label internalEnd = comp.getLabelGenerator().newLabel("instance_end");

            comp.addInstruction(new LOAD(0, Register.R0));

            comp.addInstruction(new CMP(new NullOperand(), register));
            comp.addInstruction(new BEQ(internalEnd));

            DAddr targetVAddr = typeIdentifier.getClassDefinition().getOperand();
            comp.addInstruction(new LEA(targetVAddr, Register.R1));
            comp.addInstruction(new LOAD(new RegisterOffset(0, register), regTable));

            comp.getCodeGenHelper().generateVTableSearch(regTable, Register.R1, internalOk, internalEnd);

            comp.addLabel(internalOk);
            comp.addInstruction(new LOAD(1, Register.R0));

            comp.addLabel(internalEnd);
        });
        compiler.addInstruction(new LOAD(Register.R0, register));
    }

    @Override
    protected void codeGenBool(DecacCompiler compiler, boolean branch, Label target) {
        compiler.getCodeGenHelper().executeWithManagedRegister((comp, reg) -> {
            codeGenExpr(comp, reg);
            comp.addInstruction(new LOAD(reg, Register.R0));
        });

        compiler.addInstruction(new CMP(1, Register.R0));
        if (branch) {
            compiler.addInstruction(new BEQ(target));
        } else {
            compiler.addInstruction(new BNE(target));
        }
    }
}