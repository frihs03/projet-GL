package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;

import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.instructions.*;
import org.apache.commons.lang.Validate;

/**
 * Expression, i.e. anything that has a value.
 *
 * @author gl17
 * @date 01/01/2026
 */
public abstract class AbstractExpr extends AbstractInst {
    /**
     * @return true if the expression does not correspond to any concrete token
     * in the source code (and should be decompiled to the empty string).
     */
    boolean isImplicit() {
        return false;
    }

    /**
     * Get the type decoration associated to this expression (i.e. the type computed by contextual verification).
     */
    public Type getType() {
        return type;
    }

    protected void setType(Type type) {
        Validate.notNull(type);
        this.type = type;
    }
    private Type type;

    @Override
    protected void checkDecoration() {
        if (getType() == null) {
            throw new DecacInternalError("Expression " + decompile() + " has no Type decoration");
        }
    }

    /**
     * Verify the expression for contextual error.
     * 
     * implements non-terminals "expr" and "lvalue" 
     *    of [SyntaxeContextuelle] in pass 3
     *
     * @param compiler  (contains the "env_types" attribute)
     * @param localEnv
     *            Environment in which the expression should be checked
     *            (corresponds to the "env_exp" attribute)
     * @param currentClass
     *            Definition of the class containing the expression
     *            (corresponds to the "class" attribute)
     *             is null in the main bloc.
     * @return the Type of the expression
     *            (corresponds to the "type" attribute)
     */
    public abstract Type verifyExpr(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError;

    /**
     * Verify the expression in right hand-side of (implicit) assignments 
     * 
     * implements non-terminal "rvalue" of [SyntaxeContextuelle] in pass 3
     *
     * @param compiler  contains the "env_types" attribute
     * @param localEnv corresponds to the "env_exp" attribute
     * @param currentClass corresponds to the "class" attribute
     * @param expectedType corresponds to the "type1" attribute            
     * @return this with an additional ConvFloat if needed...
     */
    public AbstractExpr verifyRValue(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass, 
            Type expectedType)
            throws ContextualError {
        Type actualType = verifyExpr(compiler, localEnv, currentClass);
        //si même type
        if (actualType.sameType(expectedType)) {
            return this;
        }
        //conversion int -> float
        if (actualType.isInt() && expectedType.isFloat()) {
            ConvFloat conversion = new ConvFloat(this);
            conversion.verifyExpr(compiler, localEnv, currentClass);
            return conversion;
        }
        //cas subtype
        if (actualType.isNull() && expectedType.isClass()){
             return this ;
        }
        if (actualType.isClass() && expectedType.isClass())
        {
            ClassType exprClass = actualType.asClassType("return expression not classe", getLocation());
            ClassType returnClass = expectedType.asClassType("return type non classe", getLocation());
            if (exprClass.isSubClassOf(returnClass)){
                return this ;
            }
        }
        // Tous les autres cas sont interdits
        throw new ContextualError("Type incompatible : impossible de convertir "
                + actualType + " en " + expectedType, this.getLocation());
    }
    
    
    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        verifyExpr(compiler, localEnv, currentClass);
    }

    /**
     * Verify the expression as a condition, i.e. check that the type is
     * boolean.
     *
     * @param localEnv
     *            Environment in which the condition should be checked.
     * @param currentClass
     *            Definition of the class containing the expression, or null in
     *            the main program.
     */
    void verifyCondition(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type t = verifyExpr(compiler, localEnv, currentClass);
        if(!t.isBoolean()){ 
            throw new ContextualError("la condition n'est pas de type boolean",getLocation());
            }
        } 

    /**
     * Generate code to print the expression
     *
     * @param compiler
     */
    protected void codeGenPrint(DecacCompiler compiler, boolean printHex) {
        GPRegister registreDeCalcul = compiler.getRegM().allocateRegister();
        codeGenExpr(compiler, registreDeCalcul);
        compiler.addInstruction(new LOAD(registreDeCalcul, Register.R1));
        if (getType().isInt()) {
            compiler.addInstruction(new WINT());
        } else if (getType().isFloat()) {
            if (printHex) {
                compiler.addInstruction(new WFLOATX());
            } else {
                compiler.addInstruction(new WFLOAT());
            }
        }
        compiler.getRegM().freeRegister(registreDeCalcul);
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        GPRegister reg = compiler.getRegM().allocateRegister(); // Va renvoyer R2 et incrémenter à 3
        codeGenExpr(compiler, reg);
        compiler.getRegM().freeRegister(reg);
    }

    /**
     * Generates code to evaluate the expression and stores the result in the provided register.
     *
     * @param compiler The compiler
     * @param register The register where the result should be stored (e.g., R0, R2...)
     */
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        // Par défaut, on ne sait pas faire (pour les classes pas encore codées)
        throw new UnsupportedOperationException("codeGenExpr not implemented for " + this.getClass().getSimpleName());
    }

    /**
     * Generates code to evaluate the expression as a boolean condition.
     *
     * @param compiler The compiler
     * @param branch   If true, jumps if the expression is true.
     * If false, jumps if the expression is false.
     * @param target   The label to jump to if the condition is met.
     */
    protected void codeGenBool(DecacCompiler compiler, boolean branch, Label target) {
        GPRegister reg = Register.getR(2); // Ou allouer un registre
        this.codeGenExpr(compiler, reg);

        // 2. On compare à 0
        compiler.addInstruction(new CMP(0, reg));

        // 3. On branche
        if (branch) {
            // Si on veut sauter quand c'est VRAI (donc reg != 0)
            compiler.addInstruction(new BNE(target));
        } else {
            // Si on veut sauter quand c'est FAUX (donc reg == 0)
            compiler.addInstruction(new BEQ(target));
        }
    }

    /**
     * Helper method to convert an expression to a direct value (DVal) if possible.
     * Avoids using a register if the value is an immediate integer, float, or variable.
     *
     * @param expr The expression to analyze
     * @return The DVal corresponding to the expression, or null if it requires calculation.
     */
    protected DVal dval(AbstractExpr expr) {
        if (expr instanceof IntLiteral) {
            return new ImmediateInteger(((IntLiteral) expr).getValue());
        }
        if (expr instanceof FloatLiteral) {
            return new ImmediateFloat(((FloatLiteral) expr).getValue());
        }
        if (expr instanceof Identifier) {
            return ((Identifier) expr).getExpDefinition().getOperand();
        }
        if (expr instanceof BooleanLiteral) {
            return new ImmediateInteger(((BooleanLiteral) expr).getValue() ? 1 : 0);
        }

        return null;
    }
    

    @Override
    protected void decompileInst(IndentPrintStream s) {
        decompile(s);
        s.print(";");
    }

    @Override
    protected void prettyPrintType(PrintStream s, String prefix) {
        Type t = getType();
        if (t != null) {
            s.print(prefix);
            s.print("type: ");
            s.print(t);
            s.println();
        }
    }
}
