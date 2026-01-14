package fr.ensimag.deca.syntax;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.AbstractProgram;
import java.io.File;
import java.io.IOException;
import org.antlr.v4.runtime.CommonTokenStream;

public class ManualTestSyntax {
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Usage: java ManualTestSyntax <fichier.deca>");
            return;
        }

        DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(args);
        CommonTokenStream tokens = new CommonTokenStream(lex);
        DecaParser parser = new DecaParser(tokens);

        DecacCompiler compiler = new DecacCompiler(new CompilerOptions(), new File(args[0]));
        parser.setDecacCompiler(compiler);

        AbstractProgram prog = parser.parseProgramAndManageErrors(System.err);
        if (prog != null) {
            prog.prettyPrint(System.out);
        }
    }
}