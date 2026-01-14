package fr.ensimag.deca.syntax;

import java.io.IOException;

public class ManualTestLexer {
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Usage: java ManualTestLex <fichier.deca>");
            return;
        }

        // On crée le lexer et on affiche le flux de tokens
        DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(args);
        lex.debugTokenStream();
    }
}