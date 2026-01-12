package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;
import java.util.function.BiConsumer;

import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import org.apache.commons.lang.Validate;

/**
 * Binary expressions.
 *
 * @author gl17
 * @date 01/01/2026
 */
public abstract class AbstractBinaryExpr extends AbstractExpr {

    public AbstractExpr getLeftOperand() {
        return leftOperand;
    }

    public AbstractExpr getRightOperand() {
        return rightOperand;
    }

    protected void setLeftOperand(AbstractExpr leftOperand) {
        Validate.notNull(leftOperand);
        this.leftOperand = leftOperand;
    }

    protected void setRightOperand(AbstractExpr rightOperand) {
        Validate.notNull(rightOperand);
        this.rightOperand = rightOperand;
    }

    private AbstractExpr leftOperand;
    private AbstractExpr rightOperand;

    public AbstractBinaryExpr(AbstractExpr leftOperand,
            AbstractExpr rightOperand) {
        Validate.notNull(leftOperand, "left operand cannot be null");
        Validate.notNull(rightOperand, "right operand cannot be null");
        Validate.isTrue(leftOperand != rightOperand, "Sharing subtrees is forbidden");
        this.leftOperand = leftOperand;
        this.rightOperand = rightOperand;
    }


    @Override
    public void decompile(IndentPrintStream s) {
        s.print("(");
        getLeftOperand().decompile(s);
        s.print(" " + getOperatorName() + " ");
        getRightOperand().decompile(s);
        s.print(")");
    }

    abstract protected String getOperatorName();

    @Override
    protected void iterChildren(TreeFunction f) {
        leftOperand.iter(f);
        rightOperand.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        leftOperand.prettyPrint(s, prefix, false);
        rightOperand.prettyPrint(s, prefix, true);
    }

    /**
     * Generates the assembly instruction for this binary operation.
     * <p>
     * Example: ADD for Plus, SUB for Minus, CMP for comparisons.
     * </p>
     *
     * @param compiler The compiler instance
     * @param leftOperand     The left operand (already computed in a register)
     * @param rightOperand    The right operand (DVal: can be a register or an immediate value)
     */
    protected void mnemo(DecacCompiler compiler, DVal rightOperand, GPRegister leftOperand){
        throw new UnsupportedOperationException("Mnemo non supporté pour cet opérateur");
    }

    /**
     * Generic code generation for binary operations.
     * <p>
     * This method handles:
     * 1. DVal optimization (immediate values).
     * 2. Register allocation for the right operand.
     * 3. Stack spilling if no registers are available.
     * 4. Calling the abstract {@code mnemo} method to generate the specific instruction.
     * </p>
     *
     * @param compiler  The compiler instance
     * @param leftReg   The register containing the evaluated left operand
     * @param rightExpr The expression for the right operand (not yet evaluated)
     */
    protected void codeGenBinaryOp(DecacCompiler compiler, GPRegister leftReg, AbstractExpr rightExpr) {
        DVal dvalRight = dval(rightExpr);

        if (dvalRight != null) {
            this.mnemo(compiler, dvalRight, leftReg);
            return;
        }

        GPRegister rightReg = compiler.getRegM().allocateRegister();

        if (rightReg != null) {
            rightExpr.codeGenExpr(compiler, rightReg);
            this.mnemo(compiler, rightReg, leftReg);
            compiler.getRegM().freeRegister(rightReg);

        } else {
            GPRegister r0 = Register.R0;

            compiler.addInstruction(new PUSH(leftReg));        // Save Left value on stack
            rightExpr.codeGenExpr(compiler, leftReg);          // Calculate Right into Left's register (reuse)
            compiler.addInstruction(new LOAD(leftReg, r0));    // Move result to R0
            compiler.addInstruction(new POP(leftReg));         // Restore Left value

            this.mnemo(compiler, r0, leftReg);
        }
    }

    /**
     * Génère un code de type "Sauter si l'un ou l'autre vaut 'val'"
     * Exemple : A || B avec val=true. Si A est vrai, on saute. Sinon si B est vrai, on saute.
     */
    protected void codeGenCascade(DecacCompiler compiler, boolean val, Label target) {
        getLeftOperand().codeGenBool(compiler, val, target);
        getRightOperand().codeGenBool(compiler, val, target);
    }

    /**
     * Génère un code de type "Sauter seulement si les deux valent 'val'"
     * Exemple : A && B avec val=true. Si A est faux, on abandonne. Si A est vrai, on teste B.
     */
    protected void codeGenStep(DecacCompiler compiler, boolean val, Label target) {
        Label fin = compiler.getLabelGenerator().newLabel("end_op_bool");
        getLeftOperand().codeGenBool(compiler, !val, fin);
        getRightOperand().codeGenBool(compiler, val, target);

        compiler.addLabel(fin);
    }

}
