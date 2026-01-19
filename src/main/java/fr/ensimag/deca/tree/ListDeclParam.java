package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Signature;
import fr.ensimag.deca.tools.IndentPrintStream;
import org.apache.log4j.Logger;
import fr.ensimag.deca.context.Type;


public class ListDeclParam extends TreeList<AbstractDeclParam> {
    private static final Logger LOG = Logger.getLogger(ListDeclParam.class);

    protected Signature verifyListParamMembers(DecacCompiler compiler, ClassDefinition currentClass, DeclMethod currentMethod) throws ContextualError {
        // À implémenter plus tard
        Signature signature = new Signature();
        for(AbstractDeclParam param : getList()){
            //verifier les types des parametres
            Type paramType = param.verifyParamMembers(compiler, currentClass, currentMethod);
            signature.add(paramType);
        }
        return signature;
    }

    public void verifyListParamBody(DecacCompiler compiler, EnvironmentExp envExpParams) throws ContextualError {
        for (AbstractDeclParam param : getList()) {
            param.verifyParamBody(compiler, envExpParams);
        }
    }

    @Override
    public void decompile(IndentPrintStream s) {
        int i = 0;
        for (AbstractDeclParam p : getList()) {
            p.decompile(s);
            if (i < getList().size() - 1) {
                s.print(", ");
            }
            i++;
        }
    }
}