package fr.ensimag.deca.codegen;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.syntax.AbstractDecaLexer;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tools.ManualTestDriver;
import fr.ensimag.deca.tree.AbstractProgram;
import fr.ensimag.deca.tree.LocationException;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;
import org.antlr.v4.runtime.CommonTokenStream;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * Driver pour tester l'exécution réelle du code généré.
 * Compile, lance 'ima' et affiche le résultat (pour comparaison avec .res).
 */
public class ManualTestCodeGen {

    public static void main(String[] args) throws IOException {
        // Désactivation des logs pour ne pas polluer la sortie comparée
        Logger.getRootLogger().setLevel(Level.OFF);

        ManualTestDriver.run(args, ".res", (sourcePath) -> {
            File sourceFile = new File(sourcePath);
            String baseName = sourcePath.substring(0, sourcePath.lastIndexOf('.'));
            Path assPath = Paths.get(baseName + ".tmp.ass");

            try {
                DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(new String[]{sourcePath});
                CommonTokenStream tokens = new CommonTokenStream(lex);
                DecaParser parser = new DecaParser(tokens);
                DecacCompiler compiler = new DecacCompiler(new CompilerOptions(), sourceFile);
                parser.setDecacCompiler(compiler);

                AbstractProgram prog = parser.parseProgramAndManageErrors(System.err);
                if (prog == null) return;

                prog.verifyProgram(compiler);

                prog.codeGenProgram(compiler);
                String assembly = compiler.displayIMAProgram();

                Files.writeString(assPath, assembly);

                ProcessBuilder pb = new ProcessBuilder("ima", assPath.toString());
                pb.redirectErrorStream(true); // Fusionne stdout et stderr
                Process process = pb.start();

                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println(line);
                    }
                }

                if (!process.waitFor(5, TimeUnit.SECONDS)) {
                    process.destroy();
                    System.err.println("ERREUR : Timeout lors de l'exécution de ima");
                }

            } catch (LocationException e) {
                e.display(System.err);
            } catch (Exception e) {
                System.err.println("Erreur inattendue : " + e.getMessage());
            } finally {
                Files.deleteIfExists(assPath);
            }
        });
    }
}