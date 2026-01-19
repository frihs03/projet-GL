package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.DecacFatalError;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.SymbolTable;

/**
 * Abstract class representing the implementation body of a method.
 * <p>
 * This class serves as a base for both standard Deca method bodies (containing
 * declarations and instructions) and native assembly bodies (defined with the
 * {@code asm} keyword).
 * </p>
 *
 * @author gl17
 */
public abstract class AbstractMethodBody extends Tree {

    /**
     * Generates the assembly code for the method's implementation.
     * <p>
     * For a standard body, this includes managing the activation record (stack)
     * and local variables. For an assembly body, it dumps the raw code provided
     * by the user.
     * </p>
     *
     * @param compiler The compiler instance.
     * @param currentClass The definition of the class the method belongs to.
     * @param methodName The symbol of the method name (used for label generation).
     * @param type The return type of the method.
     * @throws DecacFatalError If an error occurs during code generation.
     * @author gl17
     */
    protected abstract void codeGenMethodBody(DecacCompiler compiler, ClassDefinition currentClass, SymbolTable.Symbol methodName, Type type) throws DecacFatalError;

    /**
     * Pass 3 of semantic analysis.
     * Verifies the internal logic of the method body.
     * <p>
     * This includes checking local variable declarations and verifying each
     * instruction for type consistency and accessibility rules.
     * </p>
     *
     * @param compiler The compiler instance.
     * @param localEnv The local environment (parameters and parent class scope).
     * @param currentClass The definition of the class the method belongs to.
     * @param returnType The type that must be returned by the method.
     * @throws ContextualError If the body contains semantic errors.
     * @throws DecacFatalError If a fatal system error occurs.
     * @author gl17
     */
    protected abstract void verifyMethodBody(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass, Type returnType) throws ContextualError, DecacFatalError;
}