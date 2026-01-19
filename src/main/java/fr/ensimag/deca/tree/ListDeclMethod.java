package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.DecacFatalError;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;

public class ListDeclMethod extends TreeList<AbstractDeclMethod> {

    public void verifyListDeclMethodMembers(DecacCompiler compiler,
                                   ClassDefinition classDef)
            throws ContextualError {
        for (AbstractDeclMethod method: getList()){
            method.verifyMethodMembers(compiler,classDef);
        }
    }

    public void verifyListDeclMethodBody(DecacCompiler compiler,
                                         ClassDefinition classDef)
            throws ContextualError {
        EnvironmentExp classEnv = classDef.getMembers();
        for (AbstractDeclMethod method: getList()){
            try {
                // Appel de verifyMethodBody (Passe 3) et non verifyMethodMembers (Passe 2)
                method.verifyMethodBody(compiler, classEnv, classDef);
            } catch (DecacFatalError e) {
                throw new DecacInternalError("Erreur fatale inattendue lors de la vérification des méthodes", e);
            }
        }
    }

    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclMethod method: getList()){
            method.decompile(s);
            s.println();
        }
    }

    protected void codeGenListDeclMethod(DecacCompiler compiler, ClassDefinition classDef) {
        for (AbstractDeclMethod method : getList()) {
            method.codeGenDeclMethodTable(compiler, classDef);
        }
    }
}
