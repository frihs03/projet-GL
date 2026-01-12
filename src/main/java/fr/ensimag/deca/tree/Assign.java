package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.Definition;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.STORE;

/**
 * Assignment, i.e. lvalue = expr.
 *
 * @author gl17
 * @date 01/01/2026
 */
public class Assign extends AbstractBinaryExpr {

    @Override
    public AbstractLValue getLeftOperand() {
        // The cast succeeds by construction, as the leftOperand has been set
        // as an AbstractLValue by the constructor.
        return (AbstractLValue)super.getLeftOperand();
    }

    public Assign(AbstractLValue leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected void codeGenExpr(DecacCompiler compiler, GPRegister register) {
        this.getRightOperand().codeGenExpr(compiler, register);

        AbstractLValue leftOp = this.getLeftOperand();

        if (leftOp instanceof Identifier id) {
            DAddr addr = id.getExpDefinition().getOperand();
            compiler.addInstruction(new STORE(register, addr));
        }
        // TODO : Plus tard (Partie Objet), il faudra gérer le cas où leftOp est une Selection (a.x)
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        //verifier que l'expr à gauche soit un lvalue
        if (!(getLeftOperand() instanceof AbstractLValue)){
            throw new ContextualError("l'expression à gauche n'est pas un lvalue",getLeftOperand().getLocation());
        }
        //verifier le type gauche
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        //verifier l'expr droite
        AbstractExpr rightExpr = getRightOperand().verifyRValue(compiler, localEnv, currentClass, leftType);

        setRightOperand(rightExpr);//si jamais verifyRvalue a remplacé la valeur de droite(int->float)
        setType(leftType);
        return leftType;
    }


    @Override
    protected String getOperatorName() {
        return "=";
    }

    @Override
    public void decompile(IndentPrintStream s) {
        getLeftOperand().decompile(s);
        s.print(" " + getOperatorName() + " ");
        getRightOperand().decompile(s);
    }

}
