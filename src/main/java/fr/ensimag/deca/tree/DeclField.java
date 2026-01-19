package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;

import java.io.PrintStream;

import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;


public class DeclField extends AbstractDeclField {

    private Visibility visibility;
    private AbstractIdentifier type;
    private AbstractIdentifier name;
    private AbstractInitialization init;

    public DeclField(
            Visibility visibility,
            AbstractIdentifier type,
            AbstractIdentifier name,
            AbstractInitialization init
    ) {
        this.visibility = visibility;
        this.type = type;
        this.name = name;
        this.init = init;
    }

    @Override
    protected void verifyFieldMembers(
            DecacCompiler compiler,
            ClassDefinition currentClass
    ) throws ContextualError {
        Type fieldType = type.verifyType(compiler);
        type.setType(fieldType);
        //on peut pas avoir un champ void
        if (fieldType.isVoid()){
            throw new ContextualError("un champ ne peut pas être de type Void", type.getLocation());
        }
        ClassDefinition superClass = currentClass.getSuperClass();
        //on peut pas écraser le nom de la méthode pour créer un champ
        if (superClass != null){
            ExpDefinition superDef = superClass.getMembers().get(name.getName());
            if (superDef != null && superDef.isMethod()){
                throw new ContextualError("L'identificateur " + name.getName() + " est déjà utilisé par une méthode dans une super-classe", name.getLocation());
            }
        }
        int index = currentClass.getNumberOfFields() + 1;
        currentClass.incNumberOfFields();
        //créer la definition du champ
        FieldDefinition fieldDef = new FieldDefinition(fieldType,name.getLocation(),visibility,currentClass,index);
        try{
            currentClass.getMembers().declare(name.getName(),fieldDef);
        }catch (EnvironmentExp.DoubleDefException e){
            ExpDefinition existingDef = currentClass.getMembers().get(name.getName());
            assert(existingDef != null);
            String nature = existingDef.isMethod() ? "une méthode" : "un champ";
            throw new ContextualError("L'identificateur " + name.getName()
                    + " est déjà défini dans cette classe comme " + nature, name.getLocation());
        }
        name.setDefinition(fieldDef);
        name.setType(fieldType);

    }

    @Override
    protected void verifyFieldBody(
            DecacCompiler compiler,
            EnvironmentExp localEnv,
            ClassDefinition currentClass
    ) throws ContextualError {
        init.verifyInitialization(compiler,type.getType(),localEnv,currentClass);
    }

    @Override
    protected void codeGenDeclField(DecacCompiler compiler) {
        compiler.addInstruction(new LOAD(new RegisterOffset(-2, Register.LB), Register.R1));
        int index = this.name.getFieldDefinition().getIndex();
        this.init.codeGenInit(compiler, new RegisterOffset(index, Register.R1));
    }

    @Override
    public void decompile(IndentPrintStream s) {
        if (visibility == Visibility.PROTECTED){
            s.print("protected ");
        }
        type.decompile(s);
        s.print(" ");
        name.decompile(s);
        init.decompile(s);
        s.print(";");
        
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        name.prettyPrint(s, prefix, init == null);
        if (init != null) {
            init.prettyPrint(s, prefix, true);
        }
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        type.iter(f);
        name.iter(f);
        if (init != null) {
            init.iter(f);
        }
    }
    @Override
    String prettyPrintNode() {
        if (visibility == Visibility.PROTECTED){
            return ("[visibility=PROTECTED] DeclField");
        }
        return ("[visibility=PUBLIC] DeclField");
    }

}

