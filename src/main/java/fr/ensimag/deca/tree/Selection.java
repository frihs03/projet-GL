package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.Definition;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.VariableDefinition;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.context.TypeDefinition;
import fr.ensimag.deca.tree.Visibility;


import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;


public class Selection extends AbstractLValue {
    private AbstractExpr expr;
    private AbstractIdentifier id ;

    public Selection ( AbstractExpr expr , AbstractIdentifier id){
        Validate.notNull(expr);
        Validate.notNull(id);
        this.expr = expr;
        this.id = id;
    }

    public AbstractIdentifier getId() {
        return id;
    }

    public AbstractExpr getExpr() {
        return expr;
    }

    public Definition getDefinition() {
        return id.getDefinition();
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass)
        throws ContextualError {
            Type exprType=expr.verifyExpr(compiler, localEnv , currentClass);
            if(!exprType.isClass()){
                throw new ContextualError ("l'opérande à gauche dans la selection doit être une méthode ou un attribut",expr.getLocation());
            }
        assert exprType instanceof ClassType;

        ClassType classType =(ClassType) exprType;
        ClassDefinition classDef =classType.getDefinition();
        Type fieldType = id.verifyExpr(compiler,classDef.getMembers(),classDef);
        
        if (!id.getDefinition().isField()){
            throw new ContextualError ("l'Opérande à droite doit être un champ",id.getLocation());
        }

        FieldDefinition fd =id.getFieldDefinition();
        assert null !=fd;
        if (fd.getVisibility() == Visibility.PROTECTED){

            if (currentClass== null){
                throw new ContextualError("On ne peut pas accèder à un champs de visibilité protected dans le main",getLocation());
            }

            ClassDefinition fieldClass =fd.getContainingClass();
                ClassType currentClassType = currentClass.getType() ;
                ClassType fieldDeclClassType = fieldClass.getType() ;
        

                boolean cond1 = currentClassType.isSubClassOf( fieldDeclClassType) || currentClassType.sameType(fieldDeclClassType) ;
                boolean cond2 =  classType.isSubClassOf( currentClassType) || classType.sameType(currentClassType) ;


            if ( (!cond1) || (!cond2)  ){
                throw new ContextualError("On ne peut pas accèder à un champs de visibilité protected si les classes ne sont pas liées", getLocation());
            }

        }
        setType(fieldType);
        return fieldType ;
    
    
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        expr.codeGenExpr(compiler, register);

        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new CMP(new NullOperand(), register));
            compiler.addInstruction(new BEQ(LabelErrors.NULL_DEREFERENCE));
        }

        int index = id.getFieldDefinition().getIndex();

        compiler.addInstruction(new LOAD(new RegisterOffset(index, register), register));
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        expr.iter(f);
        id.iter(f);
    }
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        expr.prettyPrint(s, prefix, false);
        id.prettyPrint(s, prefix, true);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        if (!(expr instanceof This && expr.isImplicit())) {
            expr.decompile(s);
            s.print(".");
        }
        id.decompile(s);
    }
}