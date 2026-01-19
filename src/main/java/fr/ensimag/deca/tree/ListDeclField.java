package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

public class ListDeclField extends TreeList<AbstractDeclField> {

    public void verifyListDeclFieldMembers(DecacCompiler compiler,
                                   ClassDefinition classDef)
            throws ContextualError {
        for (AbstractDeclField field: getList()){
            field.verifyFieldMembers(compiler, classDef);
        }
    }

    public void verifyListDeclFieldBody(DecacCompiler compiler,
                                ClassDefinition classDef)
            throws ContextualError {
        EnvironmentExp classEnv = classDef.getMembers();
        for (AbstractDeclField field: getList()){
            field.verifyFieldBody(compiler, classEnv, classDef);
        }
    }
   @Override
    public void decompile(IndentPrintStream s) {
         for (AbstractDeclField field: getList()){
            field.decompile(s);
            s.println();
        }
        
    }

    protected void codeGenListDeclField(DecacCompiler compiler) {
        for (AbstractDeclField f : getList()) {
            f.codeGenDeclField(compiler);
        }
    }
}
