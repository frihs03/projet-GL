package fr.ensimag.deca.context;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.syntax.AbstractDecaLexer;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tree.AbstractProgram;
import fr.ensimag.deca.tree.LocationException;
import java.io.File;
import java.io.IOException;
import org.antlr.v4.runtime.CommonTokenStream;

public class ManualTestContext {
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Usage: java ManualTestContext <fichier.deca>");
            return;
        }

        DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(args);
        CommonTokenStream tokens = new CommonTokenStream(lex);
        DecaParser parser = new DecaParser(tokens);

        DecacCompiler compiler = new DecacCompiler(new CompilerOptions(), new File(args[0]));
        parser.setDecacCompiler(compiler);

        AbstractProgram prog = parser.parseProgramAndManageErrors(System.err);
        if (prog != null) {
            try {
                prog.verifyProgram(compiler);
                assert(prog.checkAllLocations());
                assert(prog.checkAllDecorations());
            } catch (LocationException e) {
                e.display(System.err);
            }
            prog.prettyPrint(System.out);
        }
    }
}