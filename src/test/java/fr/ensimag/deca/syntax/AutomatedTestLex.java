package fr.ensimag.deca.syntax;

import fr.ensimag.deca.tools.AutomatedTestDriver;

import java.io.IOException;

public class AutomatedTestLex {
    public static void main(String[] args) throws IOException {
        // On appelle le driver en lui passant la logique spécifique (Lambda)
        AutomatedTestDriver.run(args, (sourcePath) -> {

            // Logique spécifique Lexer
            DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(new String[]{sourcePath});
            lex.debugTokenStream();

        });
    }
}