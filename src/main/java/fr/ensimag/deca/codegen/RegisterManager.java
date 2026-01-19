package fr.ensimag.deca.codegen;

import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.deca.tools.DecacInternalError;

/**
 * Manages the allocation of General Purpose Registers (R2 to R15).
 * R0 and R1 are reserved for scratch/stack operations.
 */
public class RegisterManager {

    // On commence à 2 car R0 et R1 sont réservés
    private int currentRegIndex = 2;
    private int maxRegIndex = 15;
    private int currentTempStackOffset = 0;
    private int maxTempStackOffset = 0;
    private int maxRegUsed = 1;
    private int maxParameters = 0;

    public RegisterManager() {
    }

    /**
     * Signals an increase in the temporary stack depth, typically due to register spilling.
     * <p>
     * This updates the {@code maxTempStackOffset} high-water mark used to calculate
     * the final stack size for the {@code TSTO} instruction.
     * </p>
     * @author gl17
     */
    public void incrementTempStack() {
        currentTempStackOffset++;
        if (currentTempStackOffset > maxTempStackOffset) {
            maxTempStackOffset = currentTempStackOffset;
        }
    }

    public void decrementTempStack() {
        currentTempStackOffset--;
    }

    public int getMaxTempStackOffset() {
        return maxTempStackOffset;
    }

    public int getCurrentTempStackOffset() {
        return currentTempStackOffset;
    }

    public GPRegister getLastRegister() {
        return Register.getR(maxRegIndex);
    }

    public void setMaxRegisters(int maxRegisters) {
        this.maxRegIndex = maxRegisters - 1;
    }

    /**
     * Records the peak stack space required for outgoing method calls within the current block.
     * <p>
     * The reserved space is calculated as {@code nbArgs + 3}:
     * <ul>
     *   <li>1 word for the implicit {@code this} parameter.</li>
     *   <li>{@code nbArgs} words for the explicit arguments.</li>
     *   <li>2 words for the {@code BSR} instruction overhead (return address and old LB).</li>
     * </ul>
     * This ensures the {@code TSTO} instruction covers the maximum potential stack growth
     * caused by method calls.
     * </p>
     *
     * @param nbArgs Number of explicit arguments passed to the method.
     * @author gl17
     */
    public void updateMaxParameters(int nbArgs) {
        int needed = nbArgs + 3;
        if (needed > maxParameters) {
            maxParameters = needed;
        }
    }

    public int getMaxParameters() {
        return maxParameters;
    }

    /**
     * Allocates a new general-purpose register from the pool (R2 to R15).
     * <p>
     * This method also updates the high-water mark of register usage ({@code maxRegUsed}).
     * This peak value is crucial for determining how many callee-saved registers
     * need to be pushed/popped in the current block's prologue/epilogue.
     * </p>
     *
     * @return The allocated {@link GPRegister}, or {@code null} if the register bank is saturated.
     * @author gl17
     */
    public GPRegister allocateRegister() {
        if (currentRegIndex > maxRegIndex) {
            return null;
        }
        GPRegister reg = Register.getR(currentRegIndex++);
        if (reg.getNumber() > maxRegUsed) {
            maxRegUsed = reg.getNumber();
        }
        return reg;
    }

    public void reset() {
        this.currentRegIndex = 2;
        this.maxRegUsed = 1;
        this.currentTempStackOffset = 0;
        this.maxTempStackOffset = 0;
        this.maxParameters = 0;
    }

    public int getMaxRegisterUsed() {
        return maxRegUsed;
    }

    /**
     * Releases the most recently allocated register.
     * <p>
     * Registers must be freed in the reverse order of their allocation (LIFO strategy).
     * This method decrements the internal availability pointer.
     * </p>
     *
     * @param reg The register to be released.
     * @throws DecacInternalError If the register being freed is not the last one that was allocated.
     * @author gl17
     */
    public void freeRegister(GPRegister reg) {
        if (reg.getNumber() != currentRegIndex - 1) {
            throw new DecacInternalError("Bug RegisterManager : tentative de libérer "
                    + reg + " alors que le courant est R" + (currentRegIndex-1));
        }
        currentRegIndex--;
    }
}