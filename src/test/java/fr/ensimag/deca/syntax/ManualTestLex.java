package fr.ensimag.deca.syntax;

import fr.ensimag.deca.tools.ManualTestDriver;

import java.io.IOException;

public class ManualTestLex {
    public static void main(String[] args) throws IOException {
        // On appelle le driver en lui passant la logique spécifique (Lambda)
        ManualTestDriver.run(args, (sourcePath) -> {

            // Logique spécifique Lexer
            DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(new String[]{sourcePath});
            lex.debugTokenStream();

        });
    }
}