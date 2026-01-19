package fr.ensimag.deca.codegen;

import fr.ensimag.deca.tools.AutomatedTestDriver;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * Driver pour tester l'exécution réelle du code généré.
 * Réutilise la logique de compilation de MakeWitnessCodeGen.
 */
public class AutomatedTestCodeGen {

    public static void main(String[] args) throws IOException {
        Logger.getRootLogger().setLevel(Level.OFF);

        AutomatedTestDriver.run(args, ".res", (sourcePath) -> {
            Path assPath = Paths.get(sourcePath.replace(".deca", ".tmp.ass"));

            try {
                if (!MakeWitnessCodeGen.compile(sourcePath, assPath.toString())) {
                    return;
                }
                if (Files.exists(assPath)) {
                    executeImaToStdout(assPath.toString());
                }

            } catch (Exception e) {
                System.err.println("Erreur fatale : " + e.getMessage());
            } finally {
                // 4. Nettoyage
                Files.deleteIfExists(assPath);
            }
        });
    }

    /**
     * Exécute ima et redirige la sortie vers System.out pour que le Driver puisse comparer.
     * C'est une variante de MakeWitnessCodeGen.executeIma qui n'écrit pas dans un fichier.
     */
    private static void executeImaToStdout(String assPath) throws IOException, InterruptedException {
        String imaPath = System.getenv("IMA_PATH");
        if (imaPath == null) imaPath = "ima";

        TestOptions opts = TestOptions.fromFileName(assPath);

        ProcessBuilder pb;
        if (opts.stackSize != 10000) {
            pb = new ProcessBuilder(imaPath, "-p", String.valueOf(opts.stackSize), assPath);
        } else {
            pb = new ProcessBuilder(imaPath, assPath);
        }

        pb.redirectErrorStream(true);
        Process p = pb.start();

        if (assPath.contains("interactive")) {
            String dummyInput = assPath.toLowerCase().contains("read_float") ? "3.14\n" : "42\n";
            try (OutputStream os = p.getOutputStream()) {
                os.write(dummyInput.getBytes());
                os.flush();
            }
        }

        try (InputStream is = p.getInputStream()) {
            int c;
            while ((c = is.read()) != -1) {
                System.out.write(c);
            }
        }

        if (!p.waitFor(5, TimeUnit.SECONDS)) {
            p.destroy();
            System.out.println("\n*** Timeout lors de l'exécution ***");
        }
    }
}