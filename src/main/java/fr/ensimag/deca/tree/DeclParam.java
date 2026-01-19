package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import java.io.PrintStream;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;


public class DeclParam extends AbstractDeclParam {

    private AbstractIdentifier type;
    private AbstractIdentifier name;

    public DeclParam(AbstractIdentifier type, AbstractIdentifier name) {
        this.type = type;
        this.name = name;
    }

    @Override
    protected Type verifyParamMembers(
            DecacCompiler compiler,
            ClassDefinition currentClass,
            DeclMethod currentMethod
    ) throws ContextualError {
        Type paramType = type.verifyType(compiler);
        if (paramType.isVoid()){
            throw new ContextualError("un paramètre ne peut pas être de type void", type.getLocation());
        }
        return paramType;
    }

    @Override
    protected void verifyParamBody(
            DecacCompiler compiler,
            EnvironmentExp envExpParams
    ) throws ContextualError {
        Type t = type.verifyType(compiler);
        if (t.isVoid()){
            throw new ContextualError("un paramètre ne peut pas être de type void", type.getLocation());
        }
        ParamDefinition paramDef = new ParamDefinition(t, name.getLocation());
        try {
            envExpParams.declare(name.getName(), paramDef);
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError("Paramètre " + name.getName() + " déjà défini", name.getLocation());
        }
        name.setDefinition(paramDef);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        type.decompile(s);
        s.print(" ");
        name.decompile(s);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        name.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        type.iter(f);
        name.iter(f);
    }

    /**
     * Fixe l'emplacement mémoire du paramètre pour la génération de code.
     * @param offset L'offset négatif par rapport à LB (ex: -3)
     */
    public void codeGenParam(int offset) {
        // On récupère la définition créée en partie B et on lui donne son adresse physique
        name.getExpDefinition().setOperand(new RegisterOffset(offset, Register.LB));
    }

}
