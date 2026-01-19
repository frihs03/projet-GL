package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;

/**
 * Abstract class representing a parameter declaration in a method.
 * <p>
 * A parameter declaration consists of a type and an identifier. It is used both
 * to define the method's signature during the second pass of contextual verification
 * and to populate the local environment of the method during the third pass.
 * </p>
 *
 * @author gl17
 */
public abstract class AbstractDeclParam extends Tree {

    /**
     * Pass 2 of semantic analysis.
     * Verifies the parameter's type and participates in the construction
     * of the method's signature.
     *
     * @param compiler The compiler instance.
     * @param currentClass The definition of the class containing the method.
     * @param currentMethod The method declaration this parameter belongs to.
     * @return The verified {@link Type} of the parameter.
     * @throws ContextualError If the parameter type is invalid (e.g., void).
     * @author gl17
     */
    protected abstract Type verifyParamMembers(DecacCompiler compiler, ClassDefinition currentClass, DeclMethod currentMethod) throws ContextualError;

    /**
     * Pass 3 of semantic analysis.
     * Declares the parameter in the method's local environment so it can be
     * used as a variable within the method body.
     *
     * @param compiler The compiler instance.
     * @param envExpParams The local environment of the method being verified.
     * @throws ContextualError If a parameter with the same name is already defined.
     * @author gl17
     */
    protected abstract void verifyParamBody(DecacCompiler compiler, EnvironmentExp envExpParams) throws ContextualError;
}