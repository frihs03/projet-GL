package fr.ensimag.deca;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.apache.log4j.Logger;

/**
 * Main class for the command-line Deca compiler.
 *
 * @author gl17
 * @date 01/01/2026
 */
public class DecacMain {
    private static Logger LOG = Logger.getLogger(DecacMain.class);
    
    public static void main(String[] args) {
        // example log4j message.
        LOG.info("Decac compiler started");
        boolean error = false;
        final CompilerOptions options = new CompilerOptions();
        try {
            options.parseArgs(args);
        } catch (CLIException e) {
            System.err.println("Error during option parsing:\n"
                    + e.getMessage());
            options.displayUsage();
            System.exit(1);
        }

        if (options.getPrintBanner()) {
            System.out.println("Equipe GL17");
            System.exit(0);
        }
        if (options.getSourceFiles().isEmpty()) {
            options.displayUsage();
            System.exit(0);
        }
        if (options.getParallel()) {
            // A FAIRE : instancier DecacCompiler pour chaque fichier à
            // compiler, et lancer l'exécution des méthodes compile() de chaque
            // instance en parallèle. Il est conseillé d'utiliser
            // java.util.concurrent de la bibliothèque standard Java.
            int cores = Runtime.getRuntime().availableProcessors();
            ExecutorService executor = Executors.newFixedThreadPool(cores);
            List<Future<Boolean>> results = new ArrayList<>();

            for (File source : options.getSourceFiles()) {
                // On soumet la tâche de compilation
                Callable<Boolean> task = () -> {
                    DecacCompiler compiler = new DecacCompiler(options, source);
                    return compiler.compile();
                };
                results.add(executor.submit(task));
            }

            executor.shutdown(); // On n'accepte plus de nouvelles tâches

            // On attend la fin et on récupère les résultats
            for (Future<Boolean> result : results) {
                try {
                    if (result.get()) { // Si compile() renvoie true, c'est une erreur
                        error = true;
                    }
                } catch (Exception e) {
                    // Erreur inattendue dans le thread
                    System.err.println("Erreur interne lors de la compilation parallèle : " + e.getMessage());
                    error = true;
                }
            }

        } else {
            for (File source : options.getSourceFiles()) {
                DecacCompiler compiler = new DecacCompiler(options, source);
                if (compiler.compile()) {
                    error = true;
                }
            }
        }
        System.exit(error ? 1 : 0);
    }
}
