package fr.ensimag.deca;

import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * User-specified options influencing the compilation.
 *
 * @author gl17
 * @date 01/01/2026
 */
public class CompilerOptions {
    public static final int QUIET = 0;
    public static final int INFO  = 1;
    public static final int DEBUG = 2;
    public static final int TRACE = 3;
    public int getDebug() {
        return debug;
    }

    public boolean getParallel() {
        return parallel;
    }

    public boolean getPrintBanner() {
        return printBanner;
    }

    public boolean getParse(){
        return parse;
    }

    public boolean getNoCheck() {
        return noCheck;
    }

    public boolean getVerification() {
        return verification;
    }

    public boolean getCompileOnly() {
        return compileOnly;
    }

    public int getRegisters() {
        return registers;
    }
    
    public List<File> getSourceFiles() {
        return Collections.unmodifiableList(sourceFiles);
    }

    private int debug = 0;
    private boolean parallel = false;
    private boolean printBanner = false;
    private boolean parse = false;
    private boolean verification = false;
    private boolean noCheck = false;
    private boolean compileOnly = false;
    private boolean link = false;
    private int registers = 16;
    private List<File> sourceFiles = new ArrayList<File>();
    private List<File> dependencies = new ArrayList<>();
    List<File> includePaths = new ArrayList<>();

    public List<File> getDependencies() {
        return dependencies;
    }

    public boolean getLink(){
        return link;
    }

    public List<File> getIncludePaths() {
        return includePaths;
    }
    
    public void parseArgs(String[] args) throws CLIException {
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            switch (arg) {
                case "-b":
                    printBanner = true;
                    break;
                case "-p":
                    parse = true;
                    break;
                case "-v":
                    verification = true;
                    break;
                case "-n":
                    noCheck = true;
                    break;
                case "-c":
                    compileOnly = true;
                    break;
                case "-deps":
                    // Consomme tous les arguments suivants jusqu'à trouver une option ou la fin
                    while (i + 1 < args.length && !args[i + 1].startsWith("-")) {
                        dependencies.add(new File(args[++i]));
                    }
                    break;
                case "-I":
                    if (i + 1 < args.length) {
                        includePaths.add(new File(args[++i]));
                    } else {
                        throw new CLIException("L'option -I attend un chemin de répertoire.");
                    }
                    break;
                case "-l":
                    link = true;
                    break;
                case "-r":
                    i++;
                    if (i >= args.length) {
                        throw new CLIException("L'option -r attend un argument entier.");
                    }
                    try {
                        registers = Integer.parseInt(args[i]);
                        if (registers < 4 || registers > 16) {
                            throw new CLIException("Le nombre de registres doit être compris entre 4 et 16.");
                        }
                    } catch (NumberFormatException e) {
                        throw new CLIException("L'argument de -r doit être un entier.");
                    }
                    break;
                case "-d":
                    debug++;
                    break;
                case "-P":
                    parallel = true;
                    break;
                default:
                    if (arg.startsWith("-")) {
                        throw new CLIException("Option inconnue : " + arg);
                    }
                    sourceFiles.add(new File(arg));
                    break;
            }
        }

        if (parse && verification) {
            throw new CLIException("Les options -p et -v sont incompatibles.");
        }

        if (link && parallel) {
            throw new CLIException("L'option -l est incompatible avec -P (le linkage est séquentiel).");
        }

        Logger logger = Logger.getRootLogger();
        // map command-line debug option to log4j's level.
        switch (getDebug()) {
            case QUIET: break; // keep default
            case INFO:
                logger.setLevel(Level.INFO); break;
            case DEBUG:
                logger.setLevel(Level.DEBUG); break;
            case TRACE:
                logger.setLevel(Level.TRACE); break;
            default:
                logger.setLevel(Level.ALL); break;
        }
        logger.info("Application-wide trace level set to " + logger.getLevel());

        boolean assertsEnabled = false;
        assert assertsEnabled = true;
        if (assertsEnabled) {
            logger.info("Java assertions enabled");
        } else {
            logger.info("Java assertions disabled");
        }
    }

    protected void displayUsage() {
        System.out.println("Usage: decac [[-p | -v | -l] [-n] [-r X] [-d]* [-P] <fichier deca>...] | [-b]");
        System.out.println("  -b (banner)      : affiche une bannière indiquant le nom de l'équipe");
        System.out.println("  -p (parse)       : arrête decac après l'étape de construction de l'arbre et affiche la décompilation");
        System.out.println("  -v (verification): arrête decac après l'étape de vérifications (ne produit aucune sortie en l'absence d'erreur)");
        System.out.println("  -c (compile only): génère un fichier objet (.decaobj) pour édition de liens ultérieure");
        System.out.println("  -l (link)        : active l'édition de liens pour traiter les fichiers sources et objets comme un projet");
        System.out.println("  -n (no check)    : supprime les tests à l'exécution (débordement, null, etc.)");
        System.out.println("  -r X (registers) : limite les registres banalisés disponibles à R0 ... R{X-1} (4 <= X <= 16)");
        System.out.println("  -d (debug)       : active les traces de debug (répéter pour plus de détails)");
        System.out.println("  -P (parallel)    : lance la compilation des fichiers en parallèle");
    }
}
