package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.ClassType;
import java.io.PrintStream;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;
import org.apache.commons.lang.Validate;


public class Cast extends AbstractExpr{
    private AbstractIdentifier type;
    private AbstractExpr expr;

    public Cast ( AbstractIdentifier type , AbstractExpr expr){
        Validate.notNull(type);
        Validate.notNull(expr);
        this.type = type;
        this.expr = expr;
    }
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass)
        throws ContextualError {
        //type cible
        Type targetType = type.verifyType(compiler);
        //type de l'expression
        Type exprType = expr.verifyExpr(compiler, localEnv, currentClass);

        if (exprType.isVoid()) {
            throw new ContextualError("conversion de type impossible",getLocation());
        }

        ClassType exprClass;
        ClassType returnClass;

        boolean compatible = false;

        // Règle Cast (Poly p.76)
        if (targetType.isClass() && exprType.isClass()) {
            // Upcast (compatible par affectation) ou Downcast (besoin d'un check dynamique)
            if (compiler.environmentType.subtype(exprType, targetType) ||
                    compiler.environmentType.subtype(targetType, exprType)) {
                compatible = true;
            }
        }
        else if (targetType.isFloat() && exprType.isInt()) {
            // Conversion Int -> Float (compatible)
            compatible = true;
        }
        else if (targetType.isInt() && exprType.isFloat()) {
            // Conversion Float -> Int (perte de précision, mais valide syntaxiquement)
            compatible = true;
        }
        else if (targetType.sameType(exprType)) {
            // Identité
            compatible = true;
        }
        else if (targetType.isClass() && exprType.isNull()) {
            // Cast de null vers une classe
            compatible = true;
        }

        if (!compatible) {
            throw new ContextualError("Conversion de type invalide entre " + exprType + " et " + targetType, getLocation());
        }

        setType(targetType);
        return targetType;
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        type.iter(f);
        expr.iter(f);
    }
        @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        expr.prettyPrint(s, prefix, true);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("(");
        type.decompile(s);
        s.print(")(");
        expr.decompile(s);
        s.print(")");
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        Type exprType = expr.getType();
        Type targetType = getType();

        expr.codeGenExpr(compiler, register);

        if (exprType.sameType(targetType)) {
            return;
        }

        if (targetType.isFloat() && exprType.isInt()) {
            compiler.addInstruction(new FLOAT(register, register));
            return;
        }
        if (targetType.isInt() && exprType.isFloat()) {
            compiler.addInstruction(new INT(register, register));
            return;
        }

        if (!compiler.getCompilerOptions().getNoCheck() && targetType.isClass() && exprType.isClass()) {

            if (compiler.environmentType.subtype(exprType, targetType)) {
                return;
            }

            Label endOfCast = compiler.getLabelGenerator().newLabel("cast_final_success");

            compiler.addInstruction(new CMP(new NullOperand(), register));
            compiler.addInstruction(new BEQ(endOfCast));

            compiler.getCodeGenHelper().executeWithManagedRegister((comp, regTable) -> {
                Label castInternalSuccess = comp.getLabelGenerator().newLabel("cast_internal_success");
                DAddr targetVTableAddr = type.getClassDefinition().getOperand();
                comp.addInstruction(new LEA(targetVTableAddr, Register.R0));
                comp.addInstruction(new LOAD(new RegisterOffset(0, register), regTable));
                comp.getCodeGenHelper().generateVTableSearch(regTable, Register.R0,
                        castInternalSuccess, LabelErrors.CAST_ERROR);
                comp.addLabel(castInternalSuccess);
            });
            compiler.addLabel(endOfCast);


        }
    }
}