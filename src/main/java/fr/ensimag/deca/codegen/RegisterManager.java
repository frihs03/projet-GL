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

    public RegisterManager() {
    }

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

    public GPRegister getLastRegister() {
        return Register.getR(maxRegIndex);
    }

    public void setMaxRegisters(int maxRegisters) {
        this.maxRegIndex = maxRegisters - 1;
    }

    /**
     * Demande un registre libre.
     * @return Un registre GPRegister si disponible, ou null si on doit spiller.
     */
    public GPRegister allocateRegister() {
        if (currentRegIndex > maxRegIndex) {
            return null;
        }
        return Register.getR(currentRegIndex++);
    }

    /**
     * Libère le dernier registre alloué.
     * On doit libérer dans l'ordre inverse de l'allocation (LIFO).
     */
    public void freeRegister(GPRegister reg) {
        if (reg.getNumber() != currentRegIndex - 1) {
            throw new DecacInternalError("Bug RegisterManager : tentative de libérer "
                    + reg + " alors que le courant est R" + (currentRegIndex-1));
        }
        currentRegIndex--;
    }

    /**
     * Utile pour savoir si on a des registres sans en allouer un.
     */
    public boolean hasFreeRegister() {
        return currentRegIndex <= maxRegIndex;
    }
}