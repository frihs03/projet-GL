package fr.ensimag.deca.syntax;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Lexer")
public class TestLexer {

    /**
     * Méthode utilitaire pour transformer une chaîne en liste de tokens.
     */
    private List<Token> getTokens(String input) {
        DecaLexer lexer = new DecaLexer(CharStreams.fromString(input));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        return tokens.getTokens();
    }

    /**
     * Vérifie qu'un seul token du type attendu est généré (plus le EOF).
     */
    private void assertSingleToken(String input, int expectedTokenType) {
        List<Token> tokens = getTokens(input);
        // Le dernier token est toujours EOF (End Of File)
        assertEquals(expectedTokenType, tokens.get(0).getType(), "Type de token incorrect pour : " + input);
        assertEquals(DecaLexer.EOF, tokens.get(1).getType());
    }

    @Test
    void testKeywords() {
        assertSingleToken("class", DecaLexer.CLASS);
        assertSingleToken("extends", DecaLexer.EXTENDS);
        assertSingleToken("if", DecaLexer.IF);
        assertSingleToken("else", DecaLexer.ELSE);
        assertSingleToken("while", DecaLexer.WHILE);
        assertSingleToken("return", DecaLexer.RETURN);
        assertSingleToken("new", DecaLexer.NEW);
        assertSingleToken("this", DecaLexer.THIS);
        assertSingleToken("null", DecaLexer.NULL);
        assertSingleToken("instanceof", DecaLexer.INSTANCEOF);
    }

    @Test
    void testOperators() {
        assertSingleToken("!", DecaLexer.EXCLAM);
        assertSingleToken("+", DecaLexer.PLUS);
        assertSingleToken("-", DecaLexer.MINUS);
        assertSingleToken("*", DecaLexer.TIMES);
        assertSingleToken("/", DecaLexer.SLASH);
        assertSingleToken("%", DecaLexer.PERCENT);
        assertSingleToken("==", DecaLexer.EQUALS);
        assertSingleToken("!=", DecaLexer.NEQ);
        assertSingleToken("<", DecaLexer.LT);
        assertSingleToken("<=", DecaLexer.LEQ);
        assertSingleToken("&&", DecaLexer.AND);
        assertSingleToken("||", DecaLexer.OR);
    }

    @Test
    void testIdentifiers() {
        assertSingleToken("monVariable", DecaLexer.IDENT);
        assertSingleToken("_temp", DecaLexer.IDENT);
        assertSingleToken("var123", DecaLexer.IDENT);
    }

    @Test
    void testIntLiteral() {
        assertSingleToken("42", DecaLexer.INT);
        assertSingleToken("0", DecaLexer.INT);
    }

    @Test
    void testFloatLiteral() {
        assertSingleToken("3.14", DecaLexer.FLOAT);
        assertSingleToken("1.0e-5", DecaLexer.FLOAT);
        assertSingleToken("0x1.0p1", DecaLexer.FLOAT);
        assertSingleToken("1.5", DecaLexer.FLOAT);
    }

    @Test
    void testStringLiteral() {
        List<Token> tokens = getTokens("\"Ceci est une string\"");
        assertEquals(DecaLexer.STRING, tokens.getFirst().getType());
        assertEquals("\"Ceci est une string\"", tokens.getFirst().getText());
    }

    @Test
    void testComments() {
        List<Token> tokensLine = getTokens("// Commentaire ligne");
        assertEquals(DecaLexer.EOF, tokensLine.getFirst().getType());

        List<Token> tokensBlock = getTokens("/* Commentaire \n multi-ligne */");
        assertEquals(DecaLexer.EOF, tokensBlock.getFirst().getType());
    }

    @Test
    void testComplexSequence() {
        // Test d'une ligne de code complète
        String input = "if (x >= 0) { return 1; }";
        List<Token> tokens = getTokens(input);

        assertEquals(DecaLexer.IF, tokens.get(0).getType());
        assertEquals(DecaLexer.OPARENT, tokens.get(1).getType());
        assertEquals(DecaLexer.IDENT, tokens.get(2).getType());
        assertEquals(DecaLexer.GEQ, tokens.get(3).getType());
        assertEquals(DecaLexer.INT, tokens.get(4).getType());
        assertEquals(DecaLexer.CPARENT, tokens.get(5).getType());
        assertEquals(DecaLexer.OBRACE, tokens.get(6).getType());
        assertEquals(DecaLexer.RETURN, tokens.get(7).getType());
        assertEquals(DecaLexer.INT, tokens.get(8).getType());
        assertEquals(DecaLexer.SEMI, tokens.get(9).getType());
        assertEquals(DecaLexer.CBRACE, tokens.get(10).getType());
    }
}