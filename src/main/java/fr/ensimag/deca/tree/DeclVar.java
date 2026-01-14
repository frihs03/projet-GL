package fr.ensimag.deca.tree;
import fr.ensimag.deca.context.VariableDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.DAddr;
import org.apache.commons.lang.Validate;

/**
 * @author gl17
 * @date 01/01/2026
 */
public class DeclVar extends AbstractDeclVar {

    
    final private AbstractIdentifier type;
    final private AbstractIdentifier varName;
    final private AbstractInitialization initialization;

    public DeclVar(AbstractIdentifier type, AbstractIdentifier varName, AbstractInitialization initialization) {
        Validate.notNull(type);
        Validate.notNull(varName);
        Validate.notNull(initialization);
        this.type = type;
        this.varName = varName;
        this.initialization = initialization;
    }

    @Override
    protected void verifyDeclVar(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        Type t= type.verifyType(compiler);

        if (t.isVoid()) {
            throw new ContextualError("impossible de déclarer une variable de type void", getLocation());
        }

        VariableDefinition def = new VariableDefinition(t,getLocation());
        try{
            localEnv.declare(varName.getName(),def);
        }catch (EnvironmentExp.DoubleDefException e){
            throw new ContextualError("identificateur déja déclaré",getLocation());
        }
        //décoration
        varName.setDefinition(def);
        varName.setType(t);
        initialization.verifyInitialization(compiler, t, localEnv, currentClass);

    }

    
    @Override
    public void decompile(IndentPrintStream s) {
        type.decompile(s);
        s.print(" ");
        varName.decompile(s);
        initialization.decompile(s);
        s.print(";");
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
        type.iter(f);
        varName.iter(f);
        initialization.iter(f);
    }
    
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        varName.prettyPrint(s, prefix, false);
        initialization.prettyPrint(s, prefix, true);
    }

    @Override
    protected void codeGenDeclVar(DecacCompiler compiler) {
        DAddr addr = varName.getExpDefinition().getOperand();
        initialization.codeGenInit(compiler, addr);
    }

    public AbstractIdentifier getVarName() {
        return varName;
    }
}
