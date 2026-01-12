package fr.ensimag.deca.codegen;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.syntax.AbstractDecaLexer;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tree.AbstractProgram;
import fr.ensimag.deca.tree.LocationException;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;

import org.antlr.v4.runtime.CommonTokenStream;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * Générateur de témoins d'exécution (.res) pour l'étape de génération de code.
 */
public class MakeWitnessCodeGen {

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Usage: java MakeWitnessCodeGen <dossier_ou_fichier>");
            System.exit(1);
        }

        Logger.getRootLogger().setLevel(Level.OFF);

        Path root = Paths.get(args[0]);

        if (Files.isDirectory(root)) {
            Files.walk(root)
                    .filter(p -> p.toString().endsWith(".deca"))
                    .filter(p -> !p.toString().contains("_temoin"))
                    .filter(p -> !p.toString().contains("interactive")) // On ignore les tests interactifs ln2_fct
                    .filter(p -> !p.toString().contains("ln2_fct")) // Temporaire pour sans objet
                    .filter(p -> !p.toString().contains("doc")) // Temporaire pour sans objet
                    .forEach(MakeWitnessCodeGen::generate);
        } else {
            generate(root);
        }
    }

    private static void generate(Path decaFile) {
        String fileName = decaFile.getFileName().toString();

        Path assPath = decaFile.resolveSibling(fileName.replace(".deca", ".ass"));
        Path witnessPath = decaFile.resolveSibling(fileName.replace(".deca", "_temoin.res"));

        System.out.println("Génération du témoin : " + witnessPath);

        try {
            Files.deleteIfExists(assPath);
            if (!compile(decaFile.toString(), assPath.toString())) {
                System.err.println("Échec de compilation pour " + decaFile);
                return;
            }

            executeIma(assPath.toString(), witnessPath.toString());

        } catch (Exception e) {
            System.err.println("Erreur lors de la génération pour " + decaFile + " : " + e.getMessage());
        } finally {
            try {
                Files.deleteIfExists(assPath);
            } catch (IOException e) {
            }
        }
    }

    private static boolean compile(String sourcePath, String destPath) {
        try {
            DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(new String[]{sourcePath});
            CommonTokenStream tokens = new CommonTokenStream(lex);
            DecaParser parser = new DecaParser(tokens);
            DecacCompiler compiler = new DecacCompiler(new CompilerOptions(), null);
            parser.setDecacCompiler(compiler);

            AbstractProgram prog = parser.parseProgramAndManageErrors(System.err);
            if (prog == null) return false;

            prog.verifyProgram(compiler);
            prog.codeGenProgram(compiler);

            try (PrintWriter writer = new PrintWriter(destPath)) {
                writer.print(compiler.displayIMAProgram());
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void executeIma(String assPath, String resPath) throws IOException, InterruptedException {
        String imaPath = System.getenv("IMA_PATH");
        if (imaPath == null) {
            // Valeur par défaut si la variable d'environnement n'est pas fixée
            // Adaptez ce chemin à votre configuration
            imaPath = "ima";
        }
        ProcessBuilder pb = new ProcessBuilder(imaPath, assPath);

        pb.redirectOutput(new File(resPath));
        pb.redirectError(new File(resPath));

        Process p = pb.start();
        boolean finished = p.waitFor(5, TimeUnit.SECONDS); // Timeout de sécurité

        if (!finished) {
            p.destroy();
            try (PrintWriter writer = new PrintWriter(new FileOutputStream(resPath, true))) {
                writer.println("\n*** Timeout lors de l'exécution ***");
            }
        }
    }
}