package fr.ensimag.deca.codegen;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;

/**
 * Helper class providing strategies for code generation,
 * specifically handling register spilling and resource management.
 *
 * @author gl17
 */
public class CodeGenHelper {

    private final DecacCompiler compiler;
    private final RegisterManager regM;

    /**
     * Functional interface to bridge the 'protected' access of codeGenExpr.
     */
    @FunctionalInterface
    public interface ExprCodeGenerator {
        void generate(DecacCompiler compiler, GPRegister targetReg);
    }

    /**
     * Functional interface to generate a specific binary instruction (ADD, SUB, CMP, etc.).
     */
    @FunctionalInterface
    public interface MnemoGenerator {
        void apply(DecacCompiler compiler, DVal rightOperand, GPRegister leftOperand);
    }

    public CodeGenHelper(DecacCompiler compiler) {
        this.compiler = compiler;
        this.regM = compiler.getRegM();
    }

    /**
     * Adjusts a memory address if it is relative to the Stack Pointer (SP) to compensate
     * for stack growth during register spilling.
     * <p>
     * In the IMA machine, the stack grows towards higher addresses. When a register spill
     * occurs (via a {@code PUSH} instruction), the SP register is incremented. Consequently,
     * an offset previously calculated relative to SP (e.g., {@code 0(SP)}) will point to
     * a different physical memory location after the spill.
     * </p>
     * <p>
     * This method detects such SP-relative addresses and decrements their offset by the
     * number of words added to the stack between {@code offsetBefore} and {@code offsetAfter},
     * ensuring the instruction still targets the correct data.
     * </p>
     *
     * @param addr The original memory address (might be SP, GB, or LB relative).
     * @param offsetBefore The temporary stack depth before the potential spill.
     * @param offsetAfter The temporary stack depth after the potential spill.
     * @return A new {@link RegisterOffset} with an adjusted offset if the address was SP-relative;
     *         otherwise, the original {@code addr}.
     * @author gl17
     */
    private DAddr adjustAddrIfSpRelative(DAddr addr, int offsetBefore, int offsetAfter) {
        if (addr instanceof RegisterOffset regOff) {
            if (regOff.getRegister().equals(Register.SP)) {
                int shift = offsetAfter - offsetBefore;
                return new RegisterOffset(regOff.getOffset() - shift, Register.SP);
            }
        }
        return addr;
    }

    /**
     * Evaluates an expression and stores the result at the given address.
     * Automatically handles register spilling if all registers are busy.
     *
     * @param generator Action that calls the protected codeGenExpr.
     * @param addr Destination memory address.
     */
    public void evalAndStore(ExprCodeGenerator generator, DAddr addr) {
        int stackBefore = regM.getCurrentTempStackOffset();
        executeWithManagedRegister((comp, reg) -> {
            int stackAfter = regM.getCurrentTempStackOffset();
            generator.generate(comp, reg);
            DAddr finalAddr = adjustAddrIfSpRelative(addr, stackBefore, stackAfter);
            comp.addInstruction(new STORE(reg, finalAddr));
        });
    }

    /**
     * Manages code generation for binary operations with spilling strategy.
     * Strategy: If no register is free, PUSH the partial result (left) to
     * use its register for the right operand evaluation.
     *
     * @param rightGenerator Action to evaluate the right operand.
     * @param leftReg Register already containing the left operand's result.
     * @param mnemo The specific instruction to apply.
     */
    public void evalBinaryOp(ExprCodeGenerator rightGenerator, GPRegister leftReg, MnemoGenerator mnemo) {
        GPRegister rightReg = regM.allocateRegister();

        if (rightReg != null) {
            rightGenerator.generate(compiler, rightReg);
            mnemo.apply(compiler, rightReg, leftReg);
            regM.freeRegister(rightReg);
        } else {
            GPRegister rBorrowed = regM.getLastRegister();
            regM.incrementTempStack();
            compiler.addInstruction(new PUSH(rBorrowed));
            rightGenerator.generate(compiler, rBorrowed);
            compiler.addInstruction(new LOAD(rBorrowed, Register.R0));
            compiler.addInstruction(new POP(rBorrowed));
            regM.decrementTempStack();
            mnemo.apply(compiler, Register.R0, leftReg);
        }
    }

    /**
     * Gère spécifiquement les comparaisons booléennes avec saut pour éviter la corruption des flags.
     * Stratégie : Si spill, on restaure la pile AVANT la comparaison finale en utilisant R0.
     *
     * @param leftGen Générateur pour l'opérande gauche
     * @param rightGen Générateur pour l'opérande droit
     * @param cmpMnemo L'instruction de comparaison (ex: CMP)
     * @param branchInst L'instruction de saut (ex: BEQ, BNE)
     */
    public void evalCompareAndBranch(ExprCodeGenerator leftGen,
                                     ExprCodeGenerator rightGen,
                                     MnemoGenerator cmpMnemo,
                                     Instruction branchInst) {
        GPRegister reg = regM.allocateRegister();
        boolean spilled = false;

        if (reg == null) {
            reg = regM.getLastRegister();
            regM.incrementTempStack();
            compiler.addInstruction(new PUSH(reg));
            spilled = true;
        }

        leftGen.generate(compiler, reg);

        if (spilled) {
            compiler.addInstruction(new LOAD(reg, Register.R0));
            compiler.addInstruction(new POP(reg));
            regM.decrementTempStack();
            this.evalBinaryOp(rightGen, Register.R0, cmpMnemo);
        } else {
            this.evalBinaryOp(rightGen, reg, cmpMnemo);
            regM.freeRegister(reg);
        }

        compiler.addInstruction(branchInst);
    }

    /**
     * Executes a code generation action while ensuring a register is available,
     * automatically handling the spilling strategy if the register bank is full.
     * <p>
     * Logic flow:
     * 1. Attempt to allocate a free register from the {@link RegisterManager}.
     * 2. If no registers are available, it "borrows" the last register (R15),
     *    saves its current content to the stack (PUSH), and marks the spill.
     * 3. Executes the provided {@code action}.
     * 4. Upon completion, it either restores the borrowed register (POP)
     *    or releases the allocated one back to the manager.
     * </p>
     *
     * @param action The code generation logic (lambda or method reference) to execute.
     * @author gl17
     */
    public void executeWithManagedRegister(ExprCodeGenerator action) {
        GPRegister reg = regM.allocateRegister();
        boolean spilled = false;

        if (reg == null) {
            reg = regM.getLastRegister();
            regM.incrementTempStack();
            compiler.addInstruction(new PUSH(reg));
            spilled = true;
        }

        action.generate(compiler, reg);

        if (spilled) {
            compiler.addInstruction(new POP(reg));
            regM.decrementTempStack();
        } else {
            regM.freeRegister(reg);
        }
    }

    /**
     * Finalizes a boolean expression evaluation by generating the LOAD 0 / LOAD 1 sequence.
     * Assumes that the 'true' branch jumps to trueLabel, and the 'false' branch falls through here.
     *
     * @param register The target register for the boolean value (0 or 1).
     * @param trueLabel The label where the code jumps if the condition is true.
     * @param endLabel The label marking the end of the boolean evaluation block.
     */
    public void loadBooleanResult(GPRegister register, Label trueLabel, Label endLabel) {
        compiler.addInstruction(new LOAD(0, register));
        compiler.addInstruction(new BRA(endLabel));

        compiler.addLabel(trueLabel);
        compiler.addInstruction(new LOAD(1, register));

        compiler.addLabel(endLabel);
    }

    /**
     * Generates a loop that traverses the VTable hierarchy to check if an object
     * is an instance of a target class.
     *
     * @param vTableReg Register containing the VTable pointer to check (will be updated).
     * @param targetVTableReg Register containing the target class VTable pointer.
     * @param successLabel Label to jump to if a match is found.
     * @param failureLabel Label to jump to if we reach the end of the hierarchy (Object).
     */
    public void generateVTableSearch(GPRegister vTableReg, GPRegister targetVTableReg,
                                     Label successLabel, Label failureLabel) {
        Label loop = compiler.getLabelGenerator().newLabel("vtable_search_loop");
        compiler.addLabel(loop);

        compiler.addInstruction(new CMP(targetVTableReg, vTableReg));
        compiler.addInstruction(new BEQ(successLabel));

        compiler.addInstruction(new LOAD(new RegisterOffset(0, vTableReg), vTableReg));

        compiler.addInstruction(new CMP(new NullOperand(), vTableReg));
        compiler.addInstruction(new BNE(loop));

        compiler.addInstruction(new BRA(failureLabel));
    }

    /**
     * Generates and prepends a TSTO instruction at the very beginning of the assembly file.
     * This is specifically used for the Main block to ensure the stack is large enough
     * to hold the Method Tables (VTables) and global variables before execution starts.
     *
     * @param total The total stack size to check.
     * @param vTable Size allocated for all class VTables.
     * @param vars Number of global variables declared in the main block.
     * @param temp Maximum depth reached by the temporary stack (spilling).
     * @param params Maximum space required for method call arguments and context.
     * @author gl17
     */
    public void addFirstTSTO(int total, int vTable, int vars, int temp, int params) {
        String comment = String.format(
                "TSTO: %d = %d (VTables) + %d (Vars) + %d (Temp) + %d (Params)",
                total, vTable, vars, temp, params
        );;
        compiler.addFirst(new TSTO(total), comment);
    }

    /**
     * Generates and appends a TSTO instruction to the current instruction list.
     * Typically used at the beginning of method bodies or initialization sub-routines.
     *
     * @param total The total stack size required for this specific block.
     * @param vTable Usually 0 for methods, as VTables are globally allocated.
     * @param vars Number of local variables declared in the block.
     * @param temp Maximum depth of the temporary stack within this block.
     * @param params Maximum space needed for outgoing method calls.
     * @param saved Number of registers pushed to the stack for preservation (callee-saved).
     * @author gl17
     */
    public void addTSTO(int total, int vTable, int vars, int temp, int params, int saved) {
        String comment = String.format(
                "TSTO: %d = %d (VTables) + %d (Vars) + %d (Temp) + %d (Params) + %d (SavedRegs)",
                total, vTable, vars, temp, params, saved
        );
        compiler.addInstruction(new TSTO(total), comment);
    }
}