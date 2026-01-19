package fr.ensimag.deca.codegen;

import fr.ensimag.ima.pseudocode.Label;

/**
 * Centralized repository for global assembly labels related to execution errors.
 *
 * @author gl17
 * @date 14/01/2026
 */
public class LabelErrors {
    public static final Label STACK_OVERFLOW    = new Label("stack_overflow");
    public static final Label NULL_DEREFERENCE  = new Label("null_dereference");
    public static final Label DIV_BY_ZERO       = new Label("division_by_zero");
    public static final Label ARITH_OVERFLOW    = new Label("arithmetic_overflow");
    public static final Label CAST_ERROR        = new Label("cast_error");
    public static final Label IO_ERROR          = new Label("io_error");
    public static final Label HEAP_OVERFLOW     = new Label("heap_overflow");
}