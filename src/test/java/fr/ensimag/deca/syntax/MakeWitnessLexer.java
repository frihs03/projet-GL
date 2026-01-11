package fr.ensimag.deca.syntax;

import java.io.*;
import java.nio.file.*;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;

public class MakeWitnessLexer {

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Usage: java MakeWitnessLexer <dossier_ou_fichier>");
            System.exit(1);
        }

        // On désactive les logs pour ne pas polluer les fichiers témoins
        Logger.getRootLogger().setLevel(Level.OFF);

        Path root = Paths.get(args[0]);

        if (Files.isDirectory(root)) {
            // On parcourt récursivement tous les fichiers .deca
            Files.walk(root)
                    .filter(p -> p.toString().endsWith(".deca"))
                    .filter(p -> !p.toString().contains("_temoin")) // On ne traite pas les témoins déjà existants
                    .forEach(p -> generate(p));
        } else {
            generate(root);
        }
    }

    private static void generate(Path decaFile) {
        String sourcePath = decaFile.toString();
        String witnessPath = sourcePath.replace(".deca", "_temoin.lis");

        System.out.println("Génération du témoin : " + witnessPath);

        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        try (PrintStream fileOut = new PrintStream(new FileOutputStream(witnessPath))) {
            // On détourne TOUT (Out et Err) vers le même fichier témoin
            System.setOut(fileOut);
            System.setErr(fileOut);

            try {
                DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(new String[]{sourcePath});
                lex.debugTokenStream();
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }

        } catch (IOException e) {
            originalErr.println("Erreur système sur " + sourcePath + " : " + e.getMessage());
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }
}
