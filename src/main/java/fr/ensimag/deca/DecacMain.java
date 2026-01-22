package fr.ensimag.deca;

import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.linker.DecacLinker;
import fr.ensimag.deca.tools.DecaObjectFile;
import fr.ensimag.deca.tools.DecaObjectLoader;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.deca.tree.AbstractProgram;
import fr.ensimag.deca.tree.LocationException;
import fr.ensimag.deca.tree.Program;

import java.io.File;
import java.util.*;
import java.util.concurrent.*;

import org.apache.log4j.Logger;

/**
 * Main class for the Deca compiler.
 * <p>
 * This version focuses on stability for the Linker extension:
 * 1. Standard mode: parallel independent compilation.
 * 2. Mixed mode: multi-pass compilation for interconnected files.
 * </p>
 *
 * @author gl17
 * @date 14/01/2026
 */
public class DecacMain {
    private static final Logger LOG = Logger.getLogger(DecacMain.class);

    public static void main(String[] args) {
        LOG.info("Decac compiler started");
        final CompilerOptions options = new CompilerOptions();
        try {
            options.parseArgs(args);
        } catch (CLIException e) {
            System.err.println("CLI Error: " + e.getMessage());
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

        List<File> sources = new ArrayList<>();
        List<File> objects = new ArrayList<>();
        Set<String> explicitNames = new HashSet<>();

        for (File f : options.getSourceFiles()) {
            File resolved = resolveFilePath(f, options.getIncludePaths());
            explicitNames.add(resolved.getName());

            if (resolved.getName().endsWith(".deca")) {
                sources.add(resolved);
            } else if (resolved.getName().endsWith(".decaobj")) {
                objects.add(resolved);
            }
        }

        for (File dep : options.getDependencies()) {
            objects.add(resolveFilePath(dep, options.getIncludePaths()));
        }

        Set<String> sourceBases = new HashSet<>();
        for (File s : sources) {
            sourceBases.add(s.getName().replace(".deca", ""));
        }

        objects.removeIf(obj -> sourceBases.contains(obj.getName().replace(".decaobj", "")));

        boolean error = false;

        if (options.getLink() || options.getCompileOnly()) {
            error = executeMixedCompilation(options, sources, objects, explicitNames);
        } else {
            if (!objects.isEmpty()) {
                System.err.println("Erreur : L'utilisation de fichiers .decaobj nécessite l'option -l ou -c.");
                System.exit(1);
            }
            error = executeStandardParallelCompilation(options, sources);
        }

        System.exit(error ? 1 : 0);
    }

    /**
     * Resolves the actual path of a file provided via the command line.
     * <p>
     * This method implements a "Search Path" mechanism, similar to the one found in
     * industrial compilers like GCC or javac. It first checks if the file exists
     * relative to the current working directory. If not found, it iterates through
     * the list of directories provided via the -I option to find a match.
     * </p>
     *
     * @param f           The file reference to resolve (can be a simple name or a path).
     * @param searchPaths The list of directories (Include Paths) to search in.
     * @return The resolved {@link File} object pointing to an existing file if found;
     *         otherwise, returns the original file reference so that downstream
     *         logic can report the "file not found" error correctly.
     * @author gl17
     */
    private static File resolveFilePath(File f, List<File> searchPaths) {
        if (f.exists()) {
            return f;
        }
        for (File path : searchPaths) {
            File candidate = new File(path, f.getName());
            if (candidate.exists()) {
                return candidate.getAbsoluteFile();
            }
        }
        return f.getAbsoluteFile();
    }

    /**
     * Executes the Smart Mixed Compilation and Linking process (Project Mode).
     * <p>
     * This method orchestrates a multi-pass compilation pipeline to support modularity
     * and resolve cross-file dependencies (including circular inheritance) without
     * the need for source-level includes.
     * </p>
     *
     * <b>Pipeline Phases:</b>
     * <ul>
     *   <li><b>Initialization:</b> Loads pre-compiled binary dependencies (.decaobj)
     *       into a global type environment.</li>
     *   <li><b>Phase A (Parsing):</b> Parses all provided source files (.deca) into
     *       Abstract Syntax Trees (AST).</li>
     *   <li><b>Phase B (Iterative Pass 1):</b> Performs class declarations across
     *       all modules. Uses a fixed-point algorithm to resolve inheritance
     *       hierarchies regardless of file order.</li>
     *   <li><b>Phase C (Pass 2):</b> Verifies class members (fields and methods)
     *       globally, synchronizing signatures between all units of compilation.</li>
     *   <li><b>Phase D (Pass 3 & CodeGen):</b> Verifies method bodies and the
     *       main block, then generates relocatable object files (.decaobj).</li>
     *   <li><b>Phase E (Linking):</b> Consolidates objects into final executable
     *       assembly files (.ass) for each explicitly requested target.</li>
     * </ul>
     *
     * @param options The compiler options (e.g., -l, -I).
     * @param sources The list of source files (.deca) to compile.
     * @param dependencies The list of binary object files (.decaobj) to link with.
     * @param explicitNames The set of file names provided directly via CLI,
     *                      used to filter which files should generate a final .ass.
     * @return true if an error occurred during any phase, false otherwise.
     * @author gl17
     */
    private static boolean executeMixedCompilation(CompilerOptions options, List<File> sources, List<File> dependencies, Set<String> explicitNames) {
        SymbolTable globalSymbolTable = new SymbolTable();
        DecacCompiler globalCollector = new DecacCompiler(options, null, globalSymbolTable);
        List<DecaObjectFile> pool = new ArrayList<>();

        for (File dep : dependencies) {
            try {
                DecaObjectFile obj = DecaObjectLoader.load(dep, globalSymbolTable);
                pool.add(obj);
                for (var entry : obj.getExportedClasses().entrySet()) {
                    try { globalCollector.environmentType.declareClass(globalCollector.createSymbol(entry.getKey()), entry.getValue()); } catch (Exception e) {}
                }
            } catch (Exception e) {
                System.err.println("Erreur de l'éditeur de liens : Échec du chargement de " + dep.getName() + " (" + e.getMessage() + ")");
                return true;
            }
        }

        List<AbstractProgram> parsedPrograms = new ArrayList<>();
        List<DecacCompiler> compilers = new ArrayList<>();
        for (File source : sources) {
            DecacCompiler compiler = new DecacCompiler(options, source, globalSymbolTable);
            try {
                compiler.getRegM().setMaxRegisters(options.getRegisters());
                AbstractProgram prog = compiler.doLexingAndParsing(source.getAbsolutePath(), System.err);
                if (prog == null) return true;
                parsedPrograms.add(prog);
                compilers.add(compiler);
            } catch (Exception e) { return true; }
        }

        List<Integer> remaining = new ArrayList<>();
        for (int i = 0; i < parsedPrograms.size(); i++) remaining.add(i);
        int lastSize = -1;
        while (!remaining.isEmpty() && remaining.size() != lastSize) {
            lastSize = remaining.size();
            Iterator<Integer> it = remaining.iterator();
            while (it.hasNext()) {
                int idx = it.next();
                compilers.get(idx).importEnvironment(globalCollector.environmentType);
                try {
                    if (parsedPrograms.get(idx) instanceof Program p) p.getClasses().verifyListClass(compilers.get(idx));
                    globalCollector.importEnvironment(compilers.get(idx).environmentType);
                    it.remove();
                } catch (Exception ignored) {
                    // Exception is intentionally ignored during the iterative pass.
                    // If a class mother is not yet defined, we wait for the next iteration.
                    // Real errors will be caught and reported after the loop finishes.
                }
            }
        }
        if (!remaining.isEmpty()) {
            System.err.println("Erreur contextuelle : Cycle d'héritage non résolu ou classe mère manquante.");
            return true;
        }

        for (DecacCompiler c : compilers) c.importEnvironment(globalCollector.environmentType);

        for (DecaObjectFile obj : pool) {
            for (var link : obj.getParentLinks().entrySet()) {
                var child = (ClassDefinition) globalCollector.environmentType.defOfType(globalSymbolTable.create(link.getKey()));
                var parent = (ClassDefinition) globalCollector.environmentType.defOfType(globalSymbolTable.create(link.getValue()));
                if (child != null && parent != null) { child.setSuperClass(parent); child.getMembers().setParentEnvironment(parent.getMembers()); }
            }
            for (var cd : obj.getExportedClasses().values()) globalCollector.resolveMethodTypes(cd);
        }

        for (int i = 0; i < sources.size(); i++) {
            try {
                if (parsedPrograms.get(i) instanceof Program p) {
                    p.getClasses().verifyListClassMembers(compilers.get(i));
                    globalCollector.importEnvironment(compilers.get(i).environmentType);
                }
            } catch (Exception e) {return true;}
        }

        for (DecacCompiler c : compilers) c.importEnvironment(globalCollector.environmentType);
        List<DecaObjectFile> newlyGenerated = new ArrayList<>();

        for (int i = 0; i < sources.size(); i++) {
            DecacCompiler compiler = compilers.get(i);
            try {
                AbstractProgram prog = parsedPrograms.get(i);
                if (prog instanceof Program p) {
                    p.getClasses().verifyListClassBody(compiler);
                    p.getMain().verifyMain(compiler);
                }
                String objPath = sources.get(i).getAbsolutePath().replace(".deca", ".decaobj");
                newlyGenerated.add(compiler.compileToObject(prog, objPath));
            } catch (LocationException e) {
                e.display(System.err);
                return true;
            }  catch (Exception e) {
                System.err.println("Erreur lors de la génération de code pour " + sources.get(i).getName() + " : " + e.getMessage());
                return true;
            }
        }

        if (options.getVerification() || options.getCompileOnly()) return false;

        DecacLinker linker = new DecacLinker();
        List<DecaObjectFile> totalPool = new ArrayList<>(pool);
        totalPool.addAll(newlyGenerated);

        boolean linkedSomething = false;

        for (DecaObjectFile obj : totalPool) {
            if (obj.getOriginFile() == null) {
                continue;
            }

            if (obj.hasMainBlock() && explicitNames.contains(obj.getOriginFile().getName())) {

                String sourcePath = obj.getOriginFile().getAbsolutePath();
                String outputName = sourcePath.replaceAll("\\.deca(obj)?$", ".ass");

                List<DecaObjectFile> targetDependencies = new ArrayList<>();
                targetDependencies.add(obj);

                for (DecaObjectFile other : totalPool) {
                    if (other != obj && !other.hasMainBlock()) {
                        targetDependencies.add(other);
                    }
                }

                LOG.info("Linking target: " + outputName);
                if (linker.linkObjects(targetDependencies, outputName)) {
                    linkedSomething = true;
                }
            }
        }

        if (!linkedSomething && !options.getCompileOnly()) {
            LOG.warn("Aucune cible exécutable (Main) trouvée dans les fichiers fournis. Aucun fichier .ass généré.");
        }

        return false;
    }

    private static boolean executeStandardParallelCompilation(CompilerOptions options, List<File> sources) {
        boolean error = false;
        if (options.getParallel() && sources.size() > 1) {
            ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
            List<Future<Boolean>> results = new ArrayList<>();
            for (File s : sources) results.add(executor.submit(() -> new DecacCompiler(options, s).compile()));
            executor.shutdown();
            for (Future<Boolean> r : results) {
                try {
                    if (r.get()) {
                        error = true;
                    }
                } catch (Exception e) {
                    error = true; }
            }
        } else {
            for (File s : sources) {
                if (new DecacCompiler(options, s).compile()) {
                    error = true;
                }
            }
        }
        return error;
    }
}