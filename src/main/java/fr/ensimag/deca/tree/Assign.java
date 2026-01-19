package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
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
            ExpDefinition def = id.getExpDefinition();

            if (def.isField()) {
                // Cas : affectation d'un champ implicite (ex: val = 1)
                FieldDefinition fieldDef = (FieldDefinition) def;
                // On utilise executeWithManagedRegister pour avoir un registre temporaire pour 'this'
                compiler.getCodeGenHelper().executeWithManagedRegister((comp, regThis) -> {
                    // Charger 'this'
                    comp.addInstruction(new LOAD(new RegisterOffset(-2, Register.LB), regThis));
                    // Stocker la valeur (qui est dans registre) dans le champ
                    comp.addInstruction(new STORE(register, new RegisterOffset(fieldDef.getIndex(), regThis)));
                });
            } else {
                // Cas : variable locale ou paramètre
                DAddr addr = def.getOperand();
                compiler.addInstruction(new STORE(register, addr));
            }
        } else if (leftOp instanceof Selection selection) {
            compiler.getCodeGenHelper().executeWithManagedRegister((comp, regObject) -> {
                selection.getExpr().codeGenExpr(comp, regObject);

                if (!comp.getCompilerOptions().getNoCheck()) {
                    comp.addInstruction(new CMP(new NullOperand(), regObject));
                    comp.addInstruction(new BEQ(LabelErrors.NULL_DEREFERENCE));
                }

                int fieldIndex = selection.getId().getFieldDefinition().getIndex();
                comp.addInstruction(new STORE(register, new RegisterOffset(fieldIndex, regObject)));
            });
        }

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
