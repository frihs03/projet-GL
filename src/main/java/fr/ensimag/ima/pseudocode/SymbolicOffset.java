package fr.ensimag.ima.pseudocode;

/**
 * Represents an offset that must be resolved by the Linker.
 * <p>
 * Instead of a concrete integer, it uses a symbolic name (e.g., "VTABLE:A").
 * </p>
 *
 * @author gl17
 * @date 14/01/2026
 */
public class SymbolicOffset extends Operand {
    private String symbolName;
    private int shift = 0;

    public SymbolicOffset(String symbolName) {
        this.symbolName = symbolName;
    }

    public SymbolicOffset(String symbolName, int shift) {
        this.symbolName = symbolName;
        this.shift = shift;
    }

    public String getSymbolName() {return this.symbolName;}
    public int getShift() {
        return shift;
    }

    @Override
    public String toString() {
        if (shift == 0) {
            return "offset(" + symbolName + ")";
        } else {
            // Format: offset(SYM) + 1
            return "offset(" + symbolName + ") + " + shift;
        }
    }
}