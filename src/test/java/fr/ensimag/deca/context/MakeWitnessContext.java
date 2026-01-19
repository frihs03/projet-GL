package fr.ensimag.deca.context;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.syntax.AbstractDecaLexer;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tree.AbstractProgram;
import fr.ensimag.deca.tree.LocationException;
import java.io.IOException;
import java.io.File;
import java.io.*;
import java.nio.file.*;

import org.antlr.v4.runtime.CommonTokenStream;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;


public class MakeWitnessContext {

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Usage: java MakeWitnessContext <dossier_ou_fichier>");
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
                DecaLexer lex = AbstractDecaLexer.createLexerFromArgs(new String []{sourcePath});
                CommonTokenStream tokens = new CommonTokenStream(lex);
                DecaParser parser = new DecaParser(tokens);

                DecacCompiler decacCompiler = new DecacCompiler(new CompilerOptions(), null);
                parser.setDecacCompiler(decacCompiler);
                AbstractProgram prog = parser.parseProgramAndManageErrors(System.err);
                if (prog == null) {
                    return ;
                }
                try {
                    prog.verifyProgram(decacCompiler);
                    assert(prog.checkAllLocations());
                    assert(prog.checkAllDecorations());
                } catch (LocationException e) {
                    e.display(System.err);
                    return;
                } catch (DecacInternalError e) {
                    System.setErr(originalErr);
                    e.printStackTrace();
                    return;
                }
                prog.prettyPrint(System.out);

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
