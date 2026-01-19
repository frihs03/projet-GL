package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.InlinePortion;
import fr.ensimag.ima.pseudocode.Label;
import org.apache.commons.lang.Validate;

import fr.ensimag.deca.tools.SymbolTable;

import java.io.PrintStream;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;




public class MethodAsmBody extends AbstractMethodBody {
    private final String asmCode;

    public MethodAsmBody(String asmCode) {
        this.asmCode= asmCode;
    }

    @Override
    protected void verifyMethodBody(
            DecacCompiler compiler,
            EnvironmentExp localEnv,
            ClassDefinition currentClass,
            Type returnType
    ) throws ContextualError {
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
        ExpDefinition def = currentClass.getMembers().get(methodName);
        MethodDefinition methodDef = (MethodDefinition) def;
        Label methodLabel = methodDef.getLabel();
        compiler.addLabel(methodLabel);
        String rawAsm = asmCode.substring(1, asmCode.length() - 1);
        rawAsm = rawAsm.replace("\\\"", "\"").replace("\\\\", "\\");
        compiler.add(new InlinePortion(rawAsm));
    }
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
    }

    @Override
    protected void iterChildren(TreeFunction f) {
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("asm(");
        s.print(asmCode); // asmCode contient déjà les guillemets via le lexer/parser
        s.print(");");
    }

    @Override
    String prettyPrintNode() {
        String content = asmCode.substring(1, asmCode.length() - 1);
        String cleanAsm = content.replaceAll("\\s+", " ").trim();
        if (cleanAsm.length() > 50) {
            cleanAsm = cleanAsm.substring(0, 47) + "...";
        }
        return "MethodAsmBody (" + cleanAsm + ")";
    }


}