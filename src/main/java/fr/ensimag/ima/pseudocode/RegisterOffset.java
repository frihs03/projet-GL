package fr.ensimag.ima.pseudocode;

/**
 * Operand representing a register indirection with offset, e.g. 42(R3).
 *
 * @author Ensimag
 * @date 01/01/2026
 */
public class RegisterOffset extends DAddr {
    public int getOffset() {
        return offset;
    }
    public Register getRegister() {
        return register;
    }
    private int offset = 0;
    private SymbolicOffset symbolicOffset;
    private final Register register;
    public RegisterOffset(int offset, Register register) {
        super();
        this.offset = offset;
        this.register = register;
    }
    /**
     * Constructor for symbolic offsets used in relocatable code.
     */
    public RegisterOffset(SymbolicOffset symbolicOffset, Register register) {
        super();
        this.symbolicOffset = symbolicOffset;
        this.register = register;
    }

    /**
     * Creates a new RegisterOffset shifted by i.
     * Works for both concrete integers and symbolic offsets.
     *
     * @param i The shift amount.
     * @return A new RegisterOffset instance.
     */
    public RegisterOffset plus(int i) {
        if (symbolicOffset != null) {
            int newShift = symbolicOffset.getShift() + i;
            SymbolicOffset newSym = new SymbolicOffset(symbolicOffset.getSymbolName(), newShift);
            return new RegisterOffset(newSym, this.getRegister());
        } else {
            return new RegisterOffset(this.offset + i, this.getRegister());
        }
    }

    @Override
    public String toString() {
        if (symbolicOffset != null) {
            return symbolicOffset + "(" + register + ")";
        }
        return offset + "(" + register + ")";
    }
}
