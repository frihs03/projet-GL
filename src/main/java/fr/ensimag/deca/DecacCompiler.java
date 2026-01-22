package fr.ensimag.deca;

import fr.ensimag.deca.codegen.CodeGenHelper;
import fr.ensimag.deca.codegen.LabelGenerator;
import fr.ensimag.deca.codegen.RegisterManager;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tools.DecaObjectFile;
import fr.ensimag.deca.tools.DecaObjectLoader;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.*;
import fr.ensimag.ima.pseudocode.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.apache.log4j.Logger;

/**
 * Decac compiler instance.
 *
 * This class is to be instantiated once per source file to be compiled. It
 * contains the meta-data used for compiling (source file name, compilation
 * options) and the necessary utilities for compilation (symbol tables, abstract
 * representation of target file, ...).
 *
 * It contains several objects specialized for different tasks. Delegate methods
 * are used to simplify the code of the caller (e.g. call
 * compiler.addInstruction() instead of compiler.getProgram().addInstruction()).
 *
 * @author gl17
 */
public class DecacCompiler {

    private static final Logger LOG = Logger.getLogger(DecacCompiler.class);
    
    /**
     * Portable newline character.
     */
    private static final String nl = System.getProperty("line.separator", "\n");
    private final RegisterManager regM = new RegisterManager();
    private final LabelGenerator labelGenerator = new LabelGenerator();
    private Label currentReturnLabel;
    private final CodeGenHelper codeGenHelper = new CodeGenHelper(this);
    public final EnvironmentType environmentType;

    // NOUVEAU : Pour gérer l'offset des variables globales après les VTables
    private int nextGlobalOffset = 1; // 1 par défaut (si pas d'objet, on commence à 1(GB))

    public int getNextGlobalOffset() {
        return nextGlobalOffset;
    }

    public void setNextGlobalOffset(int nextGlobalOffset) {
        this.nextGlobalOffset = nextGlobalOffset;
    }

    public CodeGenHelper getCodeGenHelper() {
        return codeGenHelper;
    }

    public RegisterManager getRegM() {
        return regM;
    }
    public LabelGenerator getLabelGenerator() {
        return this.labelGenerator;
    }

    public DecacCompiler(CompilerOptions compilerOptions, File source) {
        this(compilerOptions, source, new SymbolTable());
    }

    public DecacCompiler(CompilerOptions compilerOptions, File source, SymbolTable symbolTable) {
        super();
        this.compilerOptions = compilerOptions;
        this.source = source;
        this.symbolTable = symbolTable;
        this.environmentType = new EnvironmentType(this);
    }

    public void setCurrentReturnLabel(Label label) {
        this.currentReturnLabel = label;
    }

    /**
     * Updates the compiler's environment with an existing one.
     * This allows multiple compiler instances to share the same type definitions.
     */
    public void setEnvironmentType(EnvironmentType env) {
        // Note: You might need to make envTypes field protected/accessible in EnvironmentType
        this.environmentType.getMap().putAll(env.getMap());
    }

    public Label getCurrentReturnLabel() {
        return this.currentReturnLabel;
    }

    /**
     * Synchronizes this compiler's environment with another one.
     * <p>
     * This is essential for the two-pass mixed compilation mode, ensuring
     * that all classes defined in other source files are visible during
     * contextual verification.
     * </p>
     *
     * @param env The environment to import definitions from.
     */
    public void importEnvironment(EnvironmentType env) {
        this.environmentType.getMap().putAll(env.getMap());
    }

    /**
     * Source file associated with this compiler instance.
     */
    public File getSource() {
        return source;
    }

    /**
     * Compilation options (e.g. when to stop compilation, number of registers
     * to use, ...).
     */
    public CompilerOptions getCompilerOptions() {
        return compilerOptions;
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#add(fr.ensimag.ima.pseudocode.AbstractLine)
     */
    public void add(AbstractLine line) {
        program.add(line);
    }

    /**
     * @see fr.ensimag.ima.pseudocode.IMAProgram#addComment(java.lang.String)
     */
    public void addComment(String comment) {
        program.addComment(comment);
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#addLabel(fr.ensimag.ima.pseudocode.Label)
     */
    public void addLabel(Label label) {
        program.addLabel(label);
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#addInstruction(fr.ensimag.ima.pseudocode.Instruction)
     */
    public void addInstruction(Instruction instruction) {
        program.addInstruction(instruction);
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#addInstruction(fr.ensimag.ima.pseudocode.Instruction,
     * java.lang.String)
     */
    public void addInstruction(Instruction instruction, String comment) {
        program.addInstruction(instruction, comment);
    }

    public void addFirst(Instruction instruction) {
        program.addFirst(instruction);
    }

    public void addFirst(Instruction instruction, String comment) {
        program.addFirst(instruction, comment);
    }

    public void addFirst(Line l) {
        program.addFirst(l);
    }
    
    /**
     * @see 
     * fr.ensimag.ima.pseudocode.IMAProgram#display()
     */
    public String displayIMAProgram() {
        return program.display();
    }
    
    private final CompilerOptions compilerOptions;
    private final File source;
    /**
     * The main program. Every instruction generated will eventually end up here.
     */
    private IMAProgram program = new IMAProgram();
 

    /** The global environment for types (and the symbolTable) */
    public SymbolTable symbolTable;

    public Symbol createSymbol(String name) {
        return symbolTable.create(name);
    }
    //ajout de getter
    public SymbolTable getSymbolTable(){
        return symbolTable;
    }

    /**
     * Temporarily replaces the current assembly program buffer with a new one.
     * <p>
     * This method is a core architectural utility designed for <b>instruction buffering</b>.
     * It allows the compiler to redirect the generated assembly flow to a temporary
     * {@link IMAProgram} instead of the main output file.
     * </p>
     * <p>
     * <b>Rationale:</b> In the IMA abstract machine, certain instructions such as {@code TSTO}
     * (stack reservation) or {@code PUSH} (register preservation) must be placed at the
     * very beginning of a code block (Main, Method, or Init). However, the exact values for
     * these instructions are only known <i>after</i> the entire body of the block has been
     * generated.
     * </p>
     * <p>
     * <b>Usage Pattern:</b>
     * <ol>
     *   <li>Call {@code swapProgram(new IMAProgram())} to start buffering.</li>
     *   <li>Generate the body of the block (instructions will be stored in the buffer).</li>
     *   <li>Call {@code swapProgram(original)} to restore the main flow.</li>
     *   <li>Generate the prologue (TSTO, PUSH) in the main flow using the statistics collected.</li>
     *   <li>Append the buffer to the main flow using {@link #appendToCurrentProgram(IMAProgram)}.</li>
     * </ol>
     * </p>
     *
     * @param newProgram The new {@link IMAProgram} instance to use as the current instruction buffer.
     * @return The previous {@link IMAProgram} instance, which must be restored later to ensure code continuity.
     * @author gl17
     */
    public IMAProgram swapProgram(IMAProgram newProgram) {
        IMAProgram old = this.program;
        this.program = newProgram;
        return old;
    }

    public void appendToCurrentProgram(IMAProgram other) {
        this.program.append(other);
    }

    /**
     * Run the compiler (parse source file, generate code)
     *
     * @return true on error
     */
    public boolean compile() {
        String sourceFile = source.getAbsolutePath();
        String destFile = null;
        int lastDot = sourceFile.lastIndexOf('.');
        String extension = compilerOptions.getCompileOnly() ? ".decaobj" : ".ass";
        if (lastDot != -1) {
            destFile = sourceFile.substring(0, lastDot) + extension;
        } else {
            destFile = sourceFile + extension;
        }
        PrintStream err = System.err;
        PrintStream out = System.out;
        LOG.debug("Compiling file " + sourceFile + " to assembly file " + destFile);
        try {
            return doCompile(sourceFile, destFile, out, err);
        } catch (LocationException e) {
            e.display(err);
            return true;
        } catch (DecacFatalError e) {
            err.println(e.getMessage());
            return true;
        } catch (StackOverflowError e) {
            LOG.debug("stack overflow", e);
            err.println("Stack overflow while compiling file " + sourceFile + ".");
            return true;
        } catch (Exception e) {
            LOG.fatal("Exception raised while compiling file " + sourceFile
                    + ":", e);
            err.println("Internal compiler error while compiling file " + sourceFile + ", sorry.");
            return true;
        } catch (AssertionError e) {
            LOG.fatal("Assertion failed while compiling file " + sourceFile
                    + ":", e);
            err.println("Internal compiler error while compiling file " + sourceFile + ", sorry.");
            return true;
        }
    }

    /**
     * Internal function that does the job of compiling (i.e. calling lexer,
     * verification and code generation).
     *
     * @param sourceName name of the source (deca) file
     * @param destName name of the destination (assembly) file
     * @param out stream to use for standard output (output of decac -p)
     * @param err stream to use to display compilation errors
     *
     * @return true on error
     */
    public boolean doCompile(String sourceName, String destName,
                             PrintStream out, PrintStream err)
            throws DecacFatalError, LocationException {

        this.regM.setMaxRegisters(compilerOptions.getRegisters());
        loadDependencies();
        AbstractProgram prog = doLexingAndParsing(sourceName, err);

        if (prog == null) {
            LOG.info("Parsing failed");
            return true;
        }

        assert(prog.checkAllLocations());

        if (compilerOptions.getParse()){
            prog.decompile(out);
            return false;
        }

        // Etape B
        prog.verifyProgram(this);
        assert(prog.checkAllDecorations());

        if (compilerOptions.getVerification()) {
            return false;
        }

        if (compilerOptions.getCompileOnly()) {
            DecaObjectFile obj = compileToObject(prog, destName);
            return obj == null;
        }

        prog.codeGenProgram(this);
        LOG.debug("Generated assembly code:" + nl + program.display());
        LOG.info("Output file assembly file is: " + destName);

        FileOutputStream fstream = null;
        try {
            fstream = new FileOutputStream(destName);
        } catch (FileNotFoundException e) {
            throw new DecacFatalError("Failed to open output file: " + e.getLocalizedMessage());
        }

        LOG.info("Writing assembler file ...");

        program.display(new PrintStream(fstream));
        LOG.info("Compilation of " + sourceName + " successful.");
        return false;
    }

    /**
     * Compiles the source into two separate segments: class methods and main block.
     *
     * @param prog The decorated AST.
     * @param destName Output path.
     * @return true on error.
     */
    public DecaObjectFile compileToObject(AbstractProgram prog, String destName) throws DecacFatalError {
        this.program = new IMAProgram();
        DecaObjectFile objectFile = new DecaObjectFile();
        objectFile.setOriginFile(this.source);

        Program p = (Program) prog;

        this.prepareSymbolicLayout(p);

        IMAProgram vTableBuffer = new IMAProgram();
        IMAProgram original = this.swapProgram(vTableBuffer);

        p.getClasses().codeGenListDeclClass(this);

        objectFile.setVTableInstructions(vTableBuffer);
        this.swapProgram(original);

        IMAProgram methodsBuffer = new IMAProgram();
        this.swapProgram(methodsBuffer);

        p.getClasses().codeGenListDeclClassBody(this);

        objectFile.setMethodInstructions(methodsBuffer);
        this.swapProgram(original);

        // 4. Generate Main Block (Section .code_main)
        if (!(p.getMain() instanceof fr.ensimag.deca.tree.EmptyMain)) {
            IMAProgram mainBuffer = new IMAProgram();
            this.swapProgram(mainBuffer);

            p.getMain().codeGenMain(this);

            objectFile.setMainInstructions(mainBuffer);

            this.swapProgram(original);
        }

        // 5. Export Class Metadata
        for (AbstractDeclClass decl : p.getClasses().getList()) {
            DeclClass c = (DeclClass) decl;
            objectFile.addExportedClass(c.getClassName().getName().toString(),
                    c.getClassName().getClassDefinition());
        }

        if (destName != null) {
            try (FileOutputStream fstream = new FileOutputStream(destName)) {
                objectFile.dump(new PrintStream(fstream));
            } catch (IOException e) {
                throw new DecacFatalError("Impossible d'écrire dans le fichier: " + e.getMessage());
            }
        }


        return objectFile;
    }

    /**
     * Prepares the symbolic layout for the linker.
     * <p>
     * Assigns a {@link SymbolicOffset} to every class (local or imported) and
     * every global variable. This ensures {@code getOperand()} never returns null.
     * </p>
     *
     * @param prog The program AST.
     */
    public void prepareSymbolicLayout(AbstractProgram prog) {
        for (TypeDefinition def : this.environmentType.getMap().values()) {
            if (def.isClass() && ((ClassDefinition) def).getOperand() == null) {
                String name = def.getType().getName().getName();
                ((ClassDefinition) def).setOperand(new RegisterOffset(new SymbolicOffset("VTABLE:" + name), Register.GB));
            }
        }

        if (!(prog instanceof Program)) return;
        Program p = (Program) prog;

        int currentOffset = 1;
        ClassDefinition objectDef = this.environmentType.OBJECT.getDefinition();
        if (objectDef.getOperand() == null) {
            objectDef.setOperand(new RegisterOffset(new SymbolicOffset("VTABLE:Object"), Register.GB));
        }
        currentOffset += 1 + objectDef.getNumberOfMethods();

        for (AbstractDeclClass decl : p.getClasses().getList()) {
            DeclClass c = (DeclClass) decl;
            ClassDefinition def = c.getClassName().getClassDefinition();
            String className = c.getClassName().getName().toString();
            def.setOperand(new RegisterOffset(new SymbolicOffset("VTABLE:" + className), Register.GB));

            ClassDefinition superDef = def.getSuperClass();
            while (superDef != null) {
                if (superDef.getOperand() == null) {
                    String superName = superDef.getType().getName().toString();
                    superDef.setOperand(new RegisterOffset(new SymbolicOffset("VTABLE:" + superName), Register.GB));
                }
                superDef = superDef.getSuperClass();
            }
        }
        this.setNextGlobalOffset(currentOffset);
        if (p.getMain() instanceof Main mainBlock) {
            for (AbstractDeclVar decl : mainBlock.getDeclVariables().getList()) {
                DeclVar var = (DeclVar) decl;
                String varName = var.getVarName().getName().toString();

                var.getVarName().getVariableDefinition().setOperand(
                        new RegisterOffset(new SymbolicOffset("VAR:" + varName), Register.GB)
                );
            }
        }
    }

    /**
     * Loads object file dependencies into the current compiler environment.
     * <p>
     * This method resolves the inheritance hierarchy by mapping symbolic superclass names
     * to actual ClassDefinitions found in the EnvironmentType.
     * </p>
     *
     * @throws DecacFatalError If a dependency cannot be loaded or a parent class is missing.
     */
    public void loadDependencies() throws DecacFatalError {
        List<DecaObjectFile> loadedObjects = new ArrayList<>();

        for (File dep : compilerOptions.getDependencies()) {
            try {
                DecaObjectFile obj = DecaObjectLoader.load(dep, this.symbolTable);
                loadedObjects.add(obj);

                for (Map.Entry<String, ClassDefinition> entry : obj.getExportedClasses().entrySet()) {
                    Symbol classSymbol = this.createSymbol(entry.getKey());
                    ClassDefinition def = entry.getValue();

                    if (def.getOperand() == null) {
                        def.setOperand(new RegisterOffset(new SymbolicOffset("VTABLE:" + entry.getKey()), Register.GB));
                    }

                    if (this.environmentType.defOfType(classSymbol) == null) {
                        this.environmentType.declareClass(classSymbol, entry.getValue());
                    }
                }
            } catch (Exception e) {
                throw new DecacFatalError("Failed to load " + dep.getName() + ": " + e.getMessage());
            }
        }

        for (DecaObjectFile obj : loadedObjects) {
            for (Map.Entry<String, String> link : obj.getParentLinks().entrySet()) {
                ClassDefinition child = (ClassDefinition) this.environmentType.defOfType(createSymbol(link.getKey()));
                ClassDefinition parent = (ClassDefinition) this.environmentType.defOfType(createSymbol(link.getValue()));
                if (parent != null) {
                    child.setSuperClass(parent);
                    child.getMembers().setParentEnvironment(parent.getMembers());
                }
            }
            for (ClassDefinition cd : obj.getExportedClasses().values()) {
                resolveMethodTypes(cd);
            }
        }
    }


    /**
     * Resolves all types (return and params) of methods loaded from a dependency.
     * This is required for Pass 3 verification of the consuming file.
     */
    public void resolveMethodTypes(ClassDefinition classDef) {
        for (ExpDefinition exp : classDef.getMembers().getMap().values()) {
            if (exp.isMethod()) {
                MethodDefinition mDef = (MethodDefinition) exp;

                // 1. Resolve return type
                Symbol retSym = mDef.getType().getName();
                TypeDefinition retDef = this.environmentType.defOfType(retSym);
                if (retDef == null) {
                    throw new DecacInternalError("Linker Error: Unknown return type " + retSym + " in class " + classDef.getType().getName());
                }
                mDef.setType(retDef.getType());

                // 2. Resolve parameters
                List<Type> args = mDef.getSignature().getArgs();
                for (int i = 0; i < args.size(); i++) {
                    Symbol paramSym = args.get(i).getName();
                    TypeDefinition paramDef = this.environmentType.defOfType(paramSym);
                    if (paramDef == null) {
                        throw new DecacInternalError("Linker Error: Unknown parameter type " + paramSym + " in method " + mDef.getLabel());
                    }
                    args.set(i, paramDef.getType());
                }
            }
        }
    }


    /**
     * Build and call the lexer and parser to build the primitive abstract
     * syntax tree.
     *
     * @param sourceName Name of the file to parse
     * @param err Stream to send error messages to
     * @return the abstract syntax tree
     * @throws DecacFatalError When an error prevented opening the source file
     * @throws DecacInternalError When an inconsistency was detected in the
     * compiler.
     * @throws LocationException When a compilation error (incorrect program)
     * occurs.
     */
    protected AbstractProgram doLexingAndParsing(String sourceName, PrintStream err)
            throws DecacFatalError, DecacInternalError {
        DecaLexer lex;
        try {
            lex = new DecaLexer(CharStreams.fromFileName(sourceName));
        } catch (IOException ex) {
            throw new DecacFatalError("Failed to open input file: " + ex.getLocalizedMessage());
        }
        lex.setDecacCompiler(this);
        CommonTokenStream tokens = new CommonTokenStream(lex);
        DecaParser parser = new DecaParser(tokens);
        parser.setDecacCompiler(this);
        return parser.parseProgramAndManageErrors(err);
    }


}
