package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;
import org.apache.commons.lang.Validate;

import fr.ensimag.deca.tools.SymbolTable;

import java.io.PrintStream;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;




public class MethodBody extends AbstractMethodBody {
    private ListDeclVar declVariables;
    private ListInst insts;

    public MethodBody(ListDeclVar declVariables, ListInst insts) {
        Validate.notNull(declVariables);
        Validate.notNull(insts);
        this.declVariables = declVariables;
        this.insts = insts;
    }

    @Override
    protected void verifyMethodBody(
            DecacCompiler compiler,
            EnvironmentExp localEnv,
            ClassDefinition currentClass,
            Type returnType
    ) throws ContextualError {
        //declVariables.verifyListDeclVariable(compiler, localEnv, currentClass);
        //insts.verifyListInst(compiler, localEnv, currentClass, returnType);
        Bloc bloc = new Bloc(declVariables , insts);
        bloc.verifyBloc(compiler , localEnv , currentClass ,returnType) ;
    }

    @Override
    protected void codeGenMethodBody(
            DecacCompiler compiler,
            ClassDefinition currentClass,
            SymbolTable.Symbol methodName,
            Type returnType
    ) {
        String name = methodName.getName();
        compiler.addComment("Code de la méthode " + name);
        compiler.getRegM().reset();

        // Récupération des étiquettes
        ExpDefinition def = currentClass.getMembers().get(methodName);
        MethodDefinition methodDef = (MethodDefinition) def;
        Label methodLabel = methodDef.getLabel();

        String endLabelName = "end." + currentClass.getType().getName().getName() + "." + methodName.getName();
        Label endLabel = new Label(endLabelName);

        compiler.addLabel(methodLabel);
        compiler.setCurrentReturnLabel(endLabel);

        IMAProgram bodyBuffer = new IMAProgram();
        IMAProgram mainFile = compiler.swapProgram(bodyBuffer);

        // Génération du corps
        int localIndex = 1;
        for (AbstractDeclVar decl : declVariables.getList()) {
            DeclVar var = (DeclVar) decl;
            var.getVarName().getVariableDefinition().setOperand(new RegisterOffset(localIndex, Register.LB));
            var.codeGenDeclVar(compiler);
            localIndex++;
        }

        insts.codeGenListInst(compiler);

        if (!returnType.isVoid()) {
            compiler.addInstruction(new WSTR("Erreur : sortie de la méthode " + currentClass.getType().getName()
                    + "." + methodName + " sans instruction return"));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
        }

        // Épilogue (Fin de méthode)
        compiler.addLabel(endLabel);

        // Restauration des registres (POP) : De maxRegUsed vers R2
        int maxRegUsed = compiler.getRegM().getMaxRegisterUsed();
        for (int i = maxRegUsed; i >= 2; i--) {
            compiler.addInstruction(new POP(Register.getR(i)));
        }

        // Nettoyage des variables locales
        int nbVars = declVariables.size();
        if (nbVars > 0) {
            compiler.addInstruction(new SUBSP(new ImmediateInteger(nbVars)));
        }

        compiler.addInstruction(new RTS());

        compiler.swapProgram(mainFile);

        // Prologue
        int maxTemp = compiler.getRegM().getMaxTempStackOffset();
        int nbSavedRegs = (maxRegUsed >= 2) ? (maxRegUsed - 2 + 1) : 0;
        int maxParameters = compiler.getRegM().getMaxParameters();
        int totalStack = nbVars + maxTemp + nbSavedRegs + maxParameters;

        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.getCodeGenHelper().addTSTO(totalStack, 0, nbVars, maxTemp, maxParameters, nbSavedRegs);
            compiler.addInstruction(new BOV(LabelErrors.STACK_OVERFLOW));
        }
        // Réservation variables locales
        if (nbVars > 0) {
            compiler.addInstruction(new ADDSP(nbVars));
        }

        for (int i = 2; i <= maxRegUsed; i++) {
            compiler.addInstruction(new PUSH(Register.getR(i)));
        }

        compiler.appendToCurrentProgram(bodyBuffer);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        declVariables.prettyPrint(s, prefix, false);
        insts.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        declVariables.iter(f);
        insts.iter(f);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.println("{");
        s.indent();
        declVariables.decompile(s);
        insts.decompile(s);
        s.unindent();
        s.print("}");
    }

    /**
     * Node is a container, no specific location needed.
     */
    @Override
    protected void checkLocation() {
        // nothing
    }




}