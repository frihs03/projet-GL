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
import java.util.ArrayList;
import java.util.List;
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

    public static void generate(Path decaFile) {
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

    public static boolean compile(String sourcePath, String destPath) {
        try {
            TestOptions opts = TestOptions.fromFileName(sourcePath);
            CompilerOptions options = new CompilerOptions();
            List<String> args = new ArrayList<>();

            if (opts.registers != 16) {
                args.add("-r");
                args.add(String.valueOf(opts.registers));
            }

            options.parseArgs(args.toArray(new String[0]));

            File sourceFile = new File(sourcePath);
            DecacCompiler compiler = new DecacCompiler(options, sourceFile);
            return !compiler.doCompile(sourcePath, destPath, System.out, System.err);

        } catch (Exception e) {
            System.err.println("Erreur de configuration pour " + sourcePath + ": " + e.getMessage());
            return false;
        }
    }

    public static void executeIma(String assPath, String resPath) throws IOException, InterruptedException {
        String imaPath = System.getenv("IMA_PATH");
        if (imaPath == null) {
            imaPath = "ima";
        }

        TestOptions opts = TestOptions.fromFileName(assPath);

        ProcessBuilder pb;
        if (opts.stackSize != 10000) {
            pb = new ProcessBuilder(imaPath, "-p", String.valueOf(opts.stackSize), assPath);
        } else {
            pb = new ProcessBuilder(imaPath, assPath);
        }

        pb.redirectErrorStream(true);
        pb.redirectOutput(new File(resPath));

        Process p = pb.start();
        boolean finished = p.waitFor(5, TimeUnit.SECONDS);

        if (!finished) {
            p.destroy();
            try (PrintWriter writer = new PrintWriter(new FileOutputStream(resPath, true))) {
                writer.println("\n*** Timeout lors de l'exécution (Boucle infinie ?) ***");
            }
        }
    }
}