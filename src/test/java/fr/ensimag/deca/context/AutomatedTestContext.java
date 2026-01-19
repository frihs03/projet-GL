package fr.ensimag.deca.context;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.syntax.AbstractDecaLexer;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tools.AutomatedTestDriver;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tree.AbstractProgram;
import fr.ensimag.deca.tree.LocationException;

import java.io.IOException;
import org.antlr.v4.runtime.CommonTokenStream;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * Driver to test the contextual analysis (together with lexer/parser)
 * 
 * @author Ensimag
 * @date 01/01/2026
 */
public class AutomatedTestContext {
    public static void main(String[] args) throws IOException {
        Logger.getRootLogger().setLevel(Level.DEBUG);


        AutomatedTestDriver.run(args, (sourcePath) -> {

            DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(new String[]{sourcePath});
            CommonTokenStream tokens = new CommonTokenStream(lex);
            DecaParser parser = new DecaParser(tokens);
            DecacCompiler compiler = new DecacCompiler(new CompilerOptions(), null);
            parser.setDecacCompiler(compiler);
            AbstractProgram prog = parser.parseProgramAndManageErrors(System.err);
            if (prog == null) {
                return;
            }
            try {
                prog.verifyProgram(compiler);
                assert(prog.checkAllLocations());
                assert(prog.checkAllDecorations());
            } catch (LocationException e) {
                e.display(System.err);
                return;
            } catch (DecacInternalError e) {
                e.printStackTrace();
                return;
            }
            prog.prettyPrint(System.out);

        });
    }
}
