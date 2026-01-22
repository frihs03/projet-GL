package fr.ensimag.deca.tree;
import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.EnvironmentExp;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.*;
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

    public ListDeclVar getDeclVariables() {
        return declVariables;
    }

    @Override
    public void verifyMain(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify Main: start");
        //environnement des expressions de main
        EnvironmentExp env = new EnvironmentExp(null);
        Bloc bloc = new Bloc(declVariables, insts);
        bloc.verifyBloc(compiler, env, null, compiler.environmentType.VOID);
        LOG.debug("verify Main: end");
    }

    @Override
    public void codeGenMain(DecacCompiler compiler) {
        compiler.addComment("Début du code main");
        compiler.getRegM().reset();

        int globalOffset = compiler.getNextGlobalOffset();
        int vTableSize = globalOffset - 1;

        for (AbstractDeclVar decl : declVariables.getList()) {
            DeclVar var = (DeclVar) decl;
            if (var.getVarName().getVariableDefinition().getOperand() == null) {
                var.getVarName().getVariableDefinition().setOperand(new RegisterOffset(globalOffset, Register.GB));
            }
            globalOffset++;
        }

        declVariables.codeGenListDeclVar(compiler);
        insts.codeGenListInst(compiler);

        if (compiler.getCompilerOptions().getCompileOnly()) {
            return;
        }


        int nbVars = declVariables.size();
        int maxTemp = compiler.getRegM().getMaxTempStackOffset();
        int maxParams = compiler.getRegM().getMaxParameters();
        int totalStack = vTableSize + nbVars + maxTemp + maxParams;

        compiler.addFirst(new ADDSP(vTableSize + nbVars));
        compiler.addFirst(new BOV(LabelErrors.STACK_OVERFLOW));
        compiler.getCodeGenHelper().addFirstTSTO(totalStack, vTableSize, nbVars, maxTemp, maxParams);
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
