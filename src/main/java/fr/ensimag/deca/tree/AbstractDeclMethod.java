package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.DecacFatalError;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.SymbolTable;

/**
 * Abstract class representing a method declaration within a Deca class.
 * <p>
 * A method declaration is composed of a return type, an identifier, a list of parameters,
 * and a body (which can be either a standard {@link MethodBody} or a {@link MethodAsmBody}).
 * </p>
 * <p>
 * This class is responsible for orchestrating the three main stages of a method's life:
 * <ul>
 *   <li><b>Contextual Analysis (Pass 2):</b> Defining the method's signature and managing its
 *       placement (index) in the class hierarchy, including override compatibility checks.</li>
 *   <li><b>Contextual Analysis (Pass 3):</b> Triggering the recursive verification of the
 *       method's internal instructions and local variables.</li>
 *   <li><b>Code Generation:</b> Generating the physical assembly code and ensuring the
 *       proper initialization of the Virtual Method Table (VTable) during program startup.</li>
 * </ul>
 * </p>
 *
 * @author gl17
 */
public abstract class AbstractDeclMethod extends Tree {
    /**
     * Gets the symbol of the method name.
     *
     * @return The {@link SymbolTable.Symbol} associated with this method.
     * @author gl17
     */
    public abstract SymbolTable.Symbol getName();

    /**
     * Gets the identifier node of the method.
     *
     * @return The {@link AbstractIdentifier} of the method.
     * @author gl17
     */
    public abstract AbstractIdentifier getIdentifier();

    /**
     * Pass 2 of semantic analysis.
     * Verifies the method's signature (return type and parameters) and
     * adds its definition to the class environment.
     * Also handles method override checks (signature and return type compatibility).
     *
     * @param compiler The compiler instance.
     * @param currentClass The definition of the class containing this method.
     * @throws ContextualError If the signature is invalid or override rules are violated.
     * @author gl17
     */
    public abstract void verifyMethodMembers(DecacCompiler compiler, ClassDefinition currentClass) throws ContextualError;

    /**
     * Pass 3 of semantic analysis.
     * Verifies the internal consistency of the method, including local variable
     * declarations and instructions.
     *
     * @param compiler The compiler instance.
     * @param localEnv The environment containing parameters and local variables.
     * @param currentClass The definition of the class containing this method.
     * @throws ContextualError If any instruction or declaration is semantically incorrect.
     * @throws DecacFatalError If a fatal error occurs during verification.
     * @author gl17
     */
    public abstract void verifyMethodBody(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError, DecacFatalError;

    /**
     * Generates the assembly code for the method's body.
     * This includes the label definition, stack management (prologue/epilogue),
     * and the generation of all internal instructions.
     *
     * @param compiler The compiler instance.
     * @param currentClass The definition of the class containing this method.
     * @throws DecacFatalError If an inconsistency occurs during code generation.
     * @author gl17
     */
    public abstract void codeGenMethod(DecacCompiler compiler, ClassDefinition currentClass)throws DecacFatalError;

    /**
     * Generates the assembly code to fill the class's Virtual Method Table (VTable).
     * This is called during the static initialization phase of the program (Pass 1 of CodeGen).
     * It writes the code label of this method into the corresponding entry in the VTable.
     *
     * @param compiler The compiler instance.
     * @param classDef The definition of the class whose VTable is being constructed.
     * @author gl17
     */
    protected abstract void codeGenDeclMethodTable(DecacCompiler compiler, ClassDefinition classDef);
}