package fr.ensimag.deca.tools;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * Classe utilitaire qui gère la mécanique des tests de comparaison (fichiers, redirection, mismatch).
 */
public class ManualTestDriver {

    // Interface fonctionnelle : C'est le "bloc de code" spécifique (Lexer ou Parser)
    public interface TestAction {
        void execute(String sourcePath) throws Exception;
    }

    /**
     * Version par défaut qui utilise l'extension .lis (pour Lex/Synt/Context)
     */
    public static void run(String[] args, TestAction action) throws IOException {
        run(args, ".lis", action);
    }

    public static void run(String[] args, String extension, TestAction action) throws IOException {
        if (args.length == 0) {
            System.err.println("Usage: java ManualTest... <filename.deca>");
            System.exit(1);
        }

        Logger.getRootLogger().setLevel(Level.OFF);

        String inputPath = args[0];
        String baseName = inputPath.endsWith(".deca") ?
                inputPath.substring(0, inputPath.length() - 5) : inputPath;

        Path actualOutputFile = Paths.get(baseName + ".tmp_res");
        Path witnessFile = Paths.get(baseName + "_temoin" + extension);
        System.out.println(witnessFile.toAbsolutePath());
        // Code 1 : Fichier témoin manquant
        if (!Files.exists(witnessFile)) {
            System.exit(1);
        }

        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        try (PrintStream fileOut = new PrintStream(new FileOutputStream(actualOutputFile.toFile()))) {
            // Redirection
            System.setOut(fileOut);
            System.setErr(fileOut);

            try {
                action.execute(inputPath);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }

        } finally {
            // Restauration
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        // Comparaison
        long mismatch = Files.mismatch(actualOutputFile, witnessFile);
        Files.deleteIfExists(actualOutputFile);

        if (mismatch != -1L) {
            System.exit(2);
        }
    }
}