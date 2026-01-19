package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import java.io.PrintStream;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;
import org.apache.commons.lang.Validate;


public class New extends AbstractExpr{
    private AbstractIdentifier className;
    

    public New ( AbstractIdentifier className ){
        Validate.notNull(className);
        this.className = className;
        
    }
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass)
        throws ContextualError {
        //verifier que le nom est un type
        Type type = className.verifyType(compiler);
        //verifier que le type est bien une classe
        if (!type.isClass()){
            throw new ContextualError(className.getName() + " n'est pas une classe", className.getLocation());
        }
        setType(type);
        return type;
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        // Récupération de la classe
        ClassDefinition classDef = className.getClassDefinition();

        // Taille = nb champs + 1 (pour la VTable)
        int size = classDef.getNumberOfFields() + 1;

        // Allocation
        compiler.addInstruction(new NEW(new ImmediateInteger(size), register));

        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new BOV(LabelErrors.STACK_OVERFLOW));
        }

        // Initialisation du pointeur de VTable
        DAddr vTableAddr = classDef.getOperand();
        compiler.addInstruction(new LEA(vTableAddr, Register.R0));
        compiler.addInstruction(new STORE(Register.R0, new RegisterOffset(0, register)));

        // Appel du constructeur (init.A)
        compiler.addInstruction(new PUSH(register));
        compiler.addInstruction(new BSR(new Label("init." + className.getName().getName())));
        compiler.addInstruction(new POP(register));
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        className.iter(f);
        
    }
        @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        className.prettyPrint(s, prefix, false);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("new ");
        className.decompile(s);
        s.print("()");
    }
}