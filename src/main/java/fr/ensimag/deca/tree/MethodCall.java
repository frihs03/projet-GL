package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.Signature;
import fr.ensimag.deca.tree.This;
import java.io.PrintStream;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;
import org.apache.commons.lang.Validate;


public class MethodCall extends AbstractExpr{

    private AbstractExpr object;
    private AbstractIdentifier methodName ;
    private ListExpr arguments ;


    public MethodCall (  AbstractExpr object , AbstractIdentifier methodName , ListExpr arguments){
        Validate.notNull(object);
        Validate.notNull(methodName);
        Validate.notNull(arguments);
        this.object = object;
        this.methodName = methodName;
        this.arguments = arguments;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass)
        throws ContextualError {
        Type objectType = object.verifyExpr(compiler, localEnv, currentClass);
        if (! (objectType.isClass())) {
            throw new ContextualError("Appel de méthode sur un type non classe ",getLocation());
        }

        ClassType classType = objectType.asClassType("L'objet n'est pas une classe", getLocation());
        ClassDefinition classDef = classType.getDefinition(); 
        EnvironmentExp members = classDef.getMembers();
        ExpDefinition def = members.get(methodName.getName());

        if (def == null) {
            throw new ContextualError("La méthode " + methodName.getName() + " n'est pas définie dans la classe " + classDef.getType().getName(), methodName.getLocation());
        }

        if (!(def.isMethod())) {
            throw new ContextualError("L'identificateur " + methodName.getName() + " n'est pas une méthode", methodName.getLocation());
        }

        MethodDefinition methodDef = (MethodDefinition) def ;
        Signature sig = methodDef.getSignature();
        Type returnType = methodDef.getType();

        methodName.setDefinition(methodDef);
        methodName.setType(returnType);

        arguments.verifyRValueStar(compiler, localEnv, currentClass, sig) ;

        setType(returnType);
        return returnType;
        }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        int nbParams = arguments.size();
        compiler.getRegM().updateMaxParameters(nbParams);

        compiler.addInstruction(new ADDSP(nbParams + 1));

        compiler.getCodeGenHelper().evalAndStore(
                object::codeGenExpr,
                new RegisterOffset(0, Register.SP)
        );

        int index = 1;
        for (AbstractExpr arg : arguments.getList()) {
            final int currentOffset = -index;
            compiler.getCodeGenHelper().evalAndStore(
                    arg::codeGenExpr,
                    new RegisterOffset(currentOffset, Register.SP)
            );
            index++;
        }

        compiler.addInstruction(new LOAD(new RegisterOffset(0, Register.SP), Register.R0));

        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new CMP(new NullOperand(), Register.R0));
            compiler.addInstruction(new BEQ(LabelErrors.NULL_DEREFERENCE));
        }

        compiler.addInstruction(new LOAD(new RegisterOffset(0, Register.R0), Register.R0));
        int methodIndex = methodName.getMethodDefinition().getIndex();
        compiler.addInstruction(new BSR(new RegisterOffset(methodIndex, Register.R0)));

        compiler.addInstruction(new SUBSP(nbParams + 1));

        if (!register.equals(Register.R0)) {
            compiler.addInstruction(new LOAD(Register.R0, register));
        }
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        object.iter(f);
        methodName.iter(f);
        arguments.iter(f);
        
    }
    
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        object.prettyPrint(s, prefix, false);
        methodName.prettyPrint(s, prefix, false);
        arguments.prettyPrint(s, prefix, true);
        
    }

    @Override
    public void decompile(IndentPrintStream s) {
        if (!(object instanceof This && object.isImplicit())) {
            object.decompile(s);
            s.print(".");
        }
        methodName.decompile(s);
        s.print("(");
        arguments.decompile(s);
        s.print(")");
    }
}