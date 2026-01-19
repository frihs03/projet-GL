package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacFatalError;
import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;


/**
 * Declaration of a class (<code>class name extends superClass {members}<code>).
 * 
 * @author gl17
 * @date 01/01/2026
 */
public class DeclClass extends AbstractDeclClass {
    private final AbstractIdentifier className;
    private final AbstractIdentifier superClass;
    private final ListDeclField fields;
    private final ListDeclMethod methods;

    public DeclClass(AbstractIdentifier className,
                 AbstractIdentifier superClass,
                 ListDeclField fields,
                 ListDeclMethod methods) {
    this.className = className;
    this.superClass = superClass;
    this.fields = fields;
    this.methods = methods;
    }

    public AbstractIdentifier getClassName() {
        return className;
    }

@Override
    protected void verifyClass(DecacCompiler compiler) throws ContextualError {

        TypeDefinition superTypeDef = compiler.environmentType.defOfType(superClass.getName());

        if (superTypeDef == null) {
            throw new ContextualError("la classe mère " + superClass.getName() + " est inconnue", superClass.getLocation());
        }

        if (!superTypeDef.isClass()) {
            throw new ContextualError(superClass.getName() + " n'est pas une classe", superClass.getLocation());
        }

        ClassDefinition superDef = (ClassDefinition) superTypeDef ;

        if (compiler.environmentType.defOfType(className.getName())!= null){
             throw new ContextualError("la classe " + className.getName() + " est déjà définie", className.getLocation());
        }
        superClass.setDefinition(superDef);
        superClass.setType(superDef.getType());

        ClassType classType = new ClassType(className.getName(), className.getLocation(), superDef);
        ClassDefinition classDef = classType.getDefinition();

        compiler.environmentType.declareClass(className.getName(), classDef);
        className.setDefinition(classDef);
        className.setType(classType);
    }

    @Override
    protected void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError {
        ClassDefinition classDef = (ClassDefinition) className.getDefinition();
        classDef.cacheParentManagement();
        fields.verifyListDeclFieldMembers(compiler,classDef);
        methods.verifyListDeclMethodMembers(compiler,classDef);
    }
    
    @Override
    protected void verifyClassBody(DecacCompiler compiler) throws ContextualError {
        ClassDefinition classDef = (ClassDefinition) className.getDefinition();
        if (classDef == null) {
            throw new ContextualError("la Classe " + className.getName() + "n'existe pas",className.getLocation());
        }
        fields.verifyListDeclFieldBody(compiler,classDef);
        methods.verifyListDeclMethodBody(compiler,classDef);
    }

    /**
     * Extrait l'offset d'un opérande de définition de manière sûre.
     */
    private int getOffset(ClassDefinition def) {
        DAddr operand = def.getOperand();
        return ((RegisterOffset) operand).getOffset();
    }

    @Override
    protected void codeGenDeclClass(DecacCompiler compiler) {
        String name = className.getName().getName();
        compiler.addComment("Construction de la table des methodes de " + name);

        // 1. Récupération des définitions
        ClassDefinition classDef = this.className.getClassDefinition();
        ClassDefinition superDef = this.superClass.getClassDefinition();

        // 2. Récupération des adresses (calculées par Program en Passe 1)
        DAddr addressClass = classDef.getOperand();
        DAddr addressSuper = superDef.getOperand();

        int offsetClass = getOffset(classDef);
        int offsetSuper = getOffset(superDef);

        // 3. Lien vers la super-classe (offset 0)
        // LEA adresse_super, R0
        compiler.addInstruction(new LEA(addressSuper, Register.R0));
        // STORE R0, adresse_classe
        compiler.addInstruction(new STORE(Register.R0, addressClass));

        // 4. Copie des méthodes héritées
        // On copie la table du père dans celle du fils (sauf le lien super déjà  fait)
        int nbSuperMethods = superDef.getNumberOfMethods();
        for (int i = 1; i <= nbSuperMethods; i++) {
            // LOAD offset_super + i (GB), R0
            compiler.addInstruction(new LOAD(new RegisterOffset(offsetSuper + i, Register.GB), Register.R0));
            // STORE R0, offset_classe + i (GB)
            compiler.addInstruction(new STORE(Register.R0, new RegisterOffset(offsetClass + i, Register.GB)));
        }
        methods.codeGenListDeclMethod(compiler, classDef);
    }


    @Override
    protected void codeGenDeclClassBody(DecacCompiler compiler) {
        String classNameStr = this.className.getName().getName();
        compiler.addComment("Initialisation des champs de " + classNameStr);
        Label initLabel = new Label("init." + classNameStr);
        compiler.addLabel(initLabel);

        // Buffering
        IMAProgram bodyBuffer = new IMAProgram();
        IMAProgram mainFile = compiler.swapProgram(bodyBuffer);

        compiler.getRegM().reset();

        // Sauvegarde registres si besoin (TSTO #0 pour l'instant)
        // (En général init utilise R0 et R1 qui sont scratch, donc pas besoin de push sauf si expressions complexes)

        // Appel de l'initialisation de la super-classe (sauf si c'est Object)
        if (!this.superClass.getName().getName().equals("Object")) {
            compiler.addInstruction(new LOAD(new RegisterOffset(-2, Register.LB), Register.R1));
            compiler.addInstruction(new PUSH(Register.R1));
            String superName = this.superClass.getName().getName();
            compiler.addInstruction(new BSR(new Label("init." + superName)));
            compiler.addInstruction(new SUBSP(1));
        }

        // Initialisation des champs
        fields.codeGenListDeclField(compiler);

        compiler.swapProgram(mainFile);

        // Récupération des stats du RegisterManager
        int maxTemp = compiler.getRegM().getMaxTempStackOffset();
        int maxRegUsed = compiler.getRegM().getMaxRegisterUsed();
        int maxParams = compiler.getRegM().getMaxParameters(); // Crucial si on appelle super ou une méthode
        int nbSavedRegs = (maxRegUsed >= 2) ? (maxRegUsed - 2 + 1) : 0;

        // Note : init n'a pas de variables locales déclarées (ADDSP #0), donc nbVars = 0.
        int totalStack = maxTemp + nbSavedRegs + maxParams;

        // Génération du prologue
        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.getCodeGenHelper().addTSTO(totalStack, 0, 0, maxTemp, maxParams, nbSavedRegs);
            compiler.addInstruction(new BOV(LabelErrors.STACK_OVERFLOW));
        }

        // Sauvegarde des registres
        for (int i = 2; i <= maxRegUsed; i++) {
            compiler.addInstruction(new PUSH(Register.getR(i)));
        }

        // 5. INJECTION DU CORPS
        compiler.appendToCurrentProgram(bodyBuffer);

        // 6. ÉPILOGUE
        // Restauration des registres
        for (int i = maxRegUsed; i >= 2; i--) {
            compiler.addInstruction(new POP(Register.getR(i)));
        }

        compiler.addInstruction(new RTS());

        for (AbstractDeclMethod m : methods.getList()) {
            try {
                m.codeGenMethod(compiler, (ClassDefinition) className.getDefinition());
            } catch (DecacFatalError e) {
                throw new DecacInternalError("Erreur fatale lors de la génération des méthodes", e);
            }
        }


    }
    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class ");
        className.decompile(s);
        s.print(" extends ");
        superClass.decompile(s);
        s.println(" {");
        s.indent();
        fields.decompile(s);
        methods.decompile(s);
        s.unindent();
        s.println("}");
    }



    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        className.prettyPrint(s,prefix,false);
        superClass.prettyPrint(s,prefix,false);
        fields.prettyPrint(s,prefix,false);
        methods.prettyPrint(s,prefix,true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
       className.iterChildren(f);
       superClass.iterChildren(f);
       fields.iterChildren(f);
       methods.iterChildren(f);
    }

}
