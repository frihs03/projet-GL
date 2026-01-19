package fr.ensimag.deca.syntax;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.AutomatedTestDriver;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tree.AbstractProgram;
import java.io.File;
import java.io.IOException;
import org.antlr.v4.runtime.CommonTokenStream;

public class AutomatedTestParser {
    public static void main(String[] args) throws IOException {

        AutomatedTestDriver.run(args, (sourcePath) -> {

            DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(new String[]{sourcePath});
            CommonTokenStream tokens = new CommonTokenStream(lex);
            DecaParser parser = new DecaParser(tokens);

            File file = new File(sourcePath);
            DecacCompiler decacCompiler = new DecacCompiler(new CompilerOptions(), file);
            parser.setDecacCompiler(decacCompiler);

            AbstractProgram prog = parser.parseProgramAndManageErrors(System.err);
            if (prog != null) {
                try {
                    assert (prog.checkAllLocations());
                } catch (DecacInternalError e) {
                    e.printStackTrace();
                }
                prog.prettyPrint(System.out);
            }

        });
    }
}