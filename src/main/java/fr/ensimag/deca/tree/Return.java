package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.Label;
import java.io.PrintStream;
import fr.ensimag.deca.context.ClassType;


import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import org.apache.commons.lang.Validate;

/**
 *
 * @author gl17
 * @date 01/01/2026
 */
public class Return extends AbstractInst {

    private AbstractExpr rtrn;

    public AbstractExpr getReturn() {
        return rtrn;
    }

    public Return(AbstractExpr rtrn) {
        Validate.notNull(rtrn);
        this.rtrn = rtrn;
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        compiler.getCodeGenHelper().executeWithManagedRegister((comp, reg) -> {
            rtrn.codeGenExpr(comp, reg);
            comp.addInstruction(new LOAD(reg, fr.ensimag.ima.pseudocode.Register.R0));
        });
        compiler.addInstruction(new BRA(compiler.getCurrentReturnLabel()));
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        if(returnType.isVoid()){
            if (currentClass == null){
                throw new ContextualError("return type ne doit pas etre utilise en main ",getLocation());
            }else{
            throw new ContextualError("on ne peut pas retourner un type void",getLocation());
            }
        }
        AbstractExpr expr = rtrn.verifyRValue(compiler,localEnv,currentClass,returnType);
        // //si les types sont égaux
        // if (exprType.sameType(returnType)){
        //     return;
        // }
        // // cas float et int 
        // if (returnType.isFloat()&& exprType.isInt()){
        //     rtrn = new ConvFloat(rtrn);
        //     rtrn.verifyExpr(compiler , localEnv , currentClass);
        //     return ;
        // }
        // //cas subtype
        // if (exprType.isNull() && returnType.isClass()){
        //     return ;
        // }
        // if (exprType.isClass() && returnType.isClass())
        // {
        //     ClassType exprClass = exprType.asClassType("return expression not classe", getLocation());
        //     ClassType returnClass = returnType.asClassType("return type non classe", getLocation());
        //     if (exprClass.isSubClassOf(returnClass)){
        //         return;
        //     }
        // }
        // //sinon
        // throw new ContextualError("type de retour incompatible",getLocation());
        
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("return ");
        rtrn.decompile(s);
        s.print(";");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        rtrn.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        rtrn.prettyPrint(s, prefix, false);
    
    }

}