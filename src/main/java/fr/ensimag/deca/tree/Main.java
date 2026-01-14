package fr.ensimag.deca.tree;
import fr.ensimag.deca.context.EnvironmentExp;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Line;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.TSTO;
import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

/**
 * @author gl17
 * @date 01/01/2026
 */
public class Main extends AbstractMain {
    private static final Logger LOG = Logger.getLogger(Main.class);
    
    private ListDeclVar declVariables;
    private ListInst insts;
    public Main(ListDeclVar declVariables,
            ListInst insts) {
        Validate.notNull(declVariables);
        Validate.notNull(insts);
        this.declVariables = declVariables;
        this.insts = insts;
    }

    @Override
    protected void verifyMain(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify Main: start");
        //environnement des expressions de main
        EnvironmentExp env = new EnvironmentExp(null);
        declVariables.verifyListDeclVariable(compiler, env, null);
        insts.verifyListInst(compiler, env, null, null);
        // A FAIRE: Appeler méthodes "verify*" de ListDeclVarSet et ListInst.
        // Vous avez le droit de changer le profil fourni pour ces méthodes
        // (mais ce n'est à priori pas nécessaire).
        LOG.debug("verify Main: end");
    }

    @Override
    protected void codeGenMain(DecacCompiler compiler) {
        compiler.addComment("Beginning of main instructions:");



        int offset = 1;
        for (AbstractDeclVar decl : declVariables.getList()) {
            DeclVar var = (DeclVar) decl;
            var.getVarName().getVariableDefinition().setOperand(new RegisterOffset(offset, Register.GB));
            offset++;
        }

        declVariables.codeGenListDeclVar(compiler);
        insts.codeGenListInst(compiler);

        int nbVars = declVariables.size();
        int maxTemp = compiler.getRegM().getMaxTempStackOffset();
        int stackNeeded = nbVars + maxTemp;

        String detailedComment = maxTemp + " (temporary & params on stack) + "
                + nbVars + " (variables) + 0 (registers)";

        compiler.addFirst(new Line("Main program"));
        compiler.addFirst(new ADDSP(nbVars));
        compiler.addFirst(new BOV(new Label("stack_overflow")));
        compiler.addFirst(new TSTO(stackNeeded), detailedComment);
        compiler.addFirst(new Line("start main program"));
    }
    
    @Override
    public void decompile(IndentPrintStream s) {
        s.println("{");
        s.indent();
        declVariables.decompile(s);
        insts.decompile(s);
        s.unindent();
        s.println("}");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        declVariables.iter(f);
        insts.iter(f);
    }
 
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        declVariables.prettyPrint(s, prefix, false);
        insts.prettyPrint(s, prefix, true);
    }
}
