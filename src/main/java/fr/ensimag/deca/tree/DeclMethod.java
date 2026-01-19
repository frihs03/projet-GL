package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.DecacFatalError;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.LabelOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;


import java.io.PrintStream;

public class DeclMethod extends AbstractDeclMethod {

    private AbstractIdentifier returnType;
    private AbstractIdentifier name;
    private ListDeclParam params;
    private AbstractMethodBody body;

    public DeclMethod(
            AbstractIdentifier returnType,
            AbstractIdentifier name,
            ListDeclParam params,
            AbstractMethodBody body
    ) {
        this.returnType = returnType;
        this.name = name;
        this.params = params;
        this.body = body;
    }

    @Override
    public void verifyMethodMembers(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError {
        Type returnT = returnType.verifyType(compiler);
        returnType.setType(returnT);
        Signature signature = params.verifyListParamMembers(compiler, currentClass, this);
        ExpDefinition superDef = null;

        if (currentClass.getSuperClass() != null) {
            superDef = currentClass.getSuperClass().getMembers().get(name.getName());
        }

        int index;
        if (superDef != null) {
            if (!superDef.isMethod()) {
                throw new ContextualError("L'identificateur " + name.getName() + " est déjà utilisé par un champ dans une méthode super-classe", name.getLocation());
            }

            MethodDefinition superMethod = (MethodDefinition) superDef;


            if (!signature.equals(superMethod.getSignature())) {
                throw new ContextualError("Signature incompatible lors de la redéfinition de la méthode " + name.getName(), name.getLocation());
            }

            Type superReturnType = superMethod.getType();
            if (!compiler.environmentType.subtype(returnT, superReturnType)) {
                throw new ContextualError("Type de retour incompatible : " + returnT + " n'est pas un sous-type de " + superReturnType, name.getLocation());
            }

            index = superMethod.getIndex();

        } else {
            index = currentClass.incNumberOfMethods();
        }

        String labelName = "code." + currentClass.getType().getName().getName() + "." + name.getName().getName();
        Label methodLabel = new Label(labelName);

        MethodDefinition defmethod = new MethodDefinition(returnT, getLocation(), signature, index);
        defmethod.setLabel(methodLabel);

        currentClass.setMethodLabel(index, methodLabel);

        try {
            currentClass.getMembers().declare(name.getName(), defmethod);
        } catch (EnvironmentExp.DoubleDefException e) {
            ExpDefinition existingDef = currentClass.getMembers().get(name.getName());
            assert(existingDef != null);
            String nature = existingDef.isMethod() ? "une méthode" : "un champ";
            throw new ContextualError("L'identificateur " + name.getName()
                    + " est déjà défini dans cette classe comme " + nature, name.getLocation());
        }

        name.setDefinition(defmethod);
        name.setType(returnT);
    }

    @Override
    public void verifyMethodBody(
            DecacCompiler compiler,
            EnvironmentExp localEnv,
            ClassDefinition currentClass
    ) throws ContextualError ,DecacFatalError{
        EnvironmentExp methodEnv = new EnvironmentExp(localEnv);

        // 2. Ajout des paramètres dans cet environnement
        params.verifyListParamBody(compiler, methodEnv);

        // 3. Vérification du corps avec cet environnement complet
        body.verifyMethodBody(
                compiler,
                methodEnv,
                currentClass,
                returnType.getType()
        );
        

    }

    @Override
    public void codeGenMethod(
            DecacCompiler compiler,
            ClassDefinition currentClass
    ) throws DecacFatalError {
        int paramOffset = -3;
        for (AbstractDeclParam p : params.getList()) {
            DeclParam param = (DeclParam) p;
            param.codeGenParam(paramOffset);
            paramOffset--;
        }

        body.codeGenMethodBody(
        compiler,
        currentClass,
        name.getName(),
        returnType.getType()
    );

    }

    @Override
    public void codeGenDeclMethodTable(DecacCompiler compiler, ClassDefinition classDef) {
        MethodDefinition methodDefinition = this.name.getMethodDefinition();
        int methodIndex = methodDefinition.getIndex();

        RegisterOffset classAddr = (RegisterOffset) classDef.getOperand();
        int classOffset = classAddr.getOffset();

        RegisterOffset addrInTable = new RegisterOffset(classOffset + methodIndex, Register.GB);

        Label methodLabel = methodDefinition.getLabel();

        // Génération : LOAD Label, R0 -> STORE R0, Table
        compiler.addInstruction(new LOAD(new LabelOperand(methodLabel), Register.R0));
        compiler.addInstruction(new STORE(Register.R0, addrInTable));
    }

    @Override
    public void decompile(IndentPrintStream s) {
        returnType.decompile(s);
        s.print(" ");
        name.decompile(s);
        s.print("(");
        params.decompile(s);
        s.print(") ");
        body.decompile(s);
    }
    @Override
    public AbstractIdentifier getIdentifier() {
        return name;
    }
    @Override
    public Symbol getName() {
        return name.getName();
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        returnType.prettyPrint(s, prefix, false);
        name.prettyPrint(s, prefix, false);
        params.prettyPrint(s, prefix, false);
        body.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        returnType.iter(f);
        name.iter(f);
        params.iter(f);
        body.iter(f);
    }
}
