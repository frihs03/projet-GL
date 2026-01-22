package fr.ensimag.deca.codegen;

import fr.ensimag.ima.pseudocode.Label;

/**
 * Centralized repository for global assembly labels related to execution errors.
 *
 * @author gl17
 * @date 14/01/2026
 */
public class LabelErrors {
    public static final Label STACK_OVERFLOW    = new Label("stack_overflow", "Erreur : Débordement de la pile");
    public static final Label NULL_DEREFERENCE  = new Label("null_dereference", "Erreur : Déréférence d'un objet null");
    public static final Label DIV_BY_ZERO       = new Label("division_by_zero", "Erreur : Division par zéro");
    public static final Label ARITH_OVERFLOW    = new Label("arithmetic_overflow", "Erreur : Débordement arithmétique (flottants)");
    public static final Label CAST_ERROR        = new Label("cast_error", "Erreur : trans-typage (cast) invalide");
    public static final Label IO_ERROR          = new Label("io_error", "Erreur : Entrée/Sortie invalide");
    public static final Label HEAP_OVERFLOW     = new Label("heap_overflow", "Erreur : Allocation impossible, tas plein");
}