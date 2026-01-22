package fr.ensimag.ima.pseudocode;

import org.apache.commons.lang.Validate;

/**
 * Representation of a label in IMA code. The same structure is used for label
 * declaration (e.g. foo: instruction) or use (e.g. BRA foo).
 *
 * @author Ensimag
 * @date 01/01/2026
 */
public class Label extends Operand {

    @Override
    public String toString() {
        return name;
    }

    public Label(String name) {
        super();
        Validate.isTrue(name.length() <= 1024, "Label name too long, not supported by IMA");
        Validate.isTrue(name.matches("^[a-zA-Z][a-zA-Z0-9_.]*$"), "Invalid label name " + name);
        this.name = name;
    }

    /**
     * Constructor for error labels with an associated message.
     */
    public Label(String name, String errorMessage) {
        this(name);
        this.errorMessage = errorMessage;
    }

    private String name;
    private String errorMessage;

    public String getErrorMessage() {
        return errorMessage;
    }
}
