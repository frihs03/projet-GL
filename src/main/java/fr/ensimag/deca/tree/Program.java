package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

/**
 * Deca complete program (class definition plus main block)
 *
 * @author gl17
 * @date 01/01/2026
 */
public class Program extends AbstractProgram {
    private static final Logger LOG = Logger.getLogger(Program.class);
    
    public Program(ListDeclClass classes, AbstractMain main) {
        Validate.notNull(classes);
        Validate.notNull(main);
        this.classes = classes;
        this.main = main;
    }
    public ListDeclClass getClasses() {
        return classes;
    }
    public AbstractMain getMain() {
        return main;
    }
    private ListDeclClass classes;
    private AbstractMain main;

    @Override
    public void verifyProgram(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify program: start");
        classes.verifyListClass(compiler);
        classes.verifyListClassMembers(compiler);
        classes.verifyListClassBody(compiler);
        main.verifyMain(compiler);
        LOG.debug("verify program: end");

    }

    @Override
    public void codeGenProgram(DecacCompiler compiler) {
        int offset = 1;
        ClassDefinition objectDef = compiler.environmentType.OBJECT.getDefinition();;
        MethodDefinition equalsDef = compiler.environmentType.EQUALS_DEF;

        Label objectEqualsLabel = equalsDef.getLabel();
        if (objectDef.getOperand() == null) {
            objectDef.setOperand(new RegisterOffset(offset, Register.GB));
        }
        DAddr vTableObjectAddr = objectDef.getOperand();
        offset += 1 + objectDef.getNumberOfMethods();

        for (AbstractDeclClass element : classes.getList()) {
            DeclClass declClass = (DeclClass) element;
            ClassDefinition classDef = declClass.getClassName().getClassDefinition();

            if (classDef.getOperand() == null) {
                classDef.setOperand(new RegisterOffset(offset, Register.GB));
            }
            offset += 1 + classDef.getNumberOfMethods();
        }
        compiler.setNextGlobalOffset(offset);

        compiler.addComment("Construction des tables des methodes");
        compiler.addComment("Construction de la table des methodes de Object");

        compiler.addInstruction(new LOAD(new NullOperand(), Register.R0));
        compiler.addInstruction(new STORE(Register.R0, vTableObjectAddr));
        compiler.addInstruction(new LOAD(new LabelOperand(objectEqualsLabel), Register.R0));
        compiler.addInstruction(new STORE(Register.R0, new RegisterOffset(2, Register.GB)));

        classes.codeGenListDeclClass(compiler);
        main.codeGenMain(compiler);
        compiler.addFirst(new Line("Début du programme"));
        compiler.addInstruction(new HALT());

        addErrorLabels(compiler);

        compiler.addComment("Code des méthodes et initialisation des champs");
        classes.codeGenListDeclClassBody(compiler);

        codeGenObjectEquals(compiler, objectEqualsLabel);
    }

    private void codeGenObjectEquals(DecacCompiler compiler, Label objectEqualsLabel){
        compiler.addComment("Code de la methode equals");
        compiler.addLabel(objectEqualsLabel);
        compiler.addInstruction(new LOAD(new RegisterOffset(-2, Register.LB), Register.R0));
        compiler.addInstruction(new CMP(new RegisterOffset(-3, Register.LB), Register.R0));
        compiler.addInstruction(new SEQ(Register.R0));
        compiler.addInstruction(new RTS());
    }

    private void addErrorLabels(DecacCompiler compiler) {
        compiler.addComment("Labels d'erreur globaux");

        compiler.addLabel(LabelErrors.NULL_DEREFERENCE);
        compiler.addInstruction(new WSTR("Erreur : Déréférence d'un objet null"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());

        compiler.addLabel(LabelErrors.STACK_OVERFLOW);
        compiler.addInstruction(new WSTR("Erreur : Débordement de la pile"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());

        compiler.addLabel(LabelErrors.DIV_BY_ZERO);
        compiler.addInstruction(new WSTR("Erreur : Division par zéro"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());

        compiler.addLabel(LabelErrors.ARITH_OVERFLOW);
        compiler.addInstruction(new WSTR("Erreur : Débordement arithmétique (flottants)"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());

        compiler.addLabel(LabelErrors.CAST_ERROR);
        compiler.addInstruction(new WSTR("Erreur : trans-typage (cast) invalide"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());

        compiler.addLabel(LabelErrors.IO_ERROR);
        compiler.addInstruction(new WSTR("Erreur : Entrée/Sortie invalide"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());

        compiler.addLabel(LabelErrors.HEAP_OVERFLOW);
        compiler.addInstruction(new WSTR("Erreur : Allocation impossible, tas plein"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());
    }

    @Override
    public void decompile(IndentPrintStream s) {
        getClasses().decompile(s);
        getMain().decompile(s);
    }
    
    @Override
    protected void iterChildren(TreeFunction f) {
        classes.iter(f);
        main.iter(f);
    }
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        classes.prettyPrint(s, prefix, false);
        main.prettyPrint(s, prefix, true);
    }
}
