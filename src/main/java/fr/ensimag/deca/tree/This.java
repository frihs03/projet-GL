package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

import java.io.PrintStream;

/**
 *
 * @author gl17
 * @date 01/01/2026
 */
public class This extends AbstractExpr {

    private boolean implicit;

    public This(boolean implicit) {
        this.implicit = implicit;
    }

    public boolean isImplicit() {
        return implicit;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,ClassDefinition currentClass) 
        throws ContextualError {
        //This n'apparait pas dans le programme principal
        if (currentClass == null){
            throw new ContextualError ("'this' ne peut pas être utilisé dans le main",getLocation());
        }
        Type thisType = currentClass.getType();

        setType(thisType);
        return thisType;
    }

    @Override
    public void codeGenBool(DecacCompiler compiler, boolean b, Label label) {
       
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        compiler.addInstruction(new LOAD(new RegisterOffset(-2, Register.LB), register));
        
    }

    @Override
    public void decompile(IndentPrintStream s) {
        if (!implicit) {
            s.print("this");
        }
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

    @Override
    String prettyPrintNode() {
        return "This (" + implicit + ")";
    }

}
