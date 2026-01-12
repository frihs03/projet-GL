package fr.ensimag.deca.codegen;

import fr.ensimag.ima.pseudocode.Label;
import java.util.HashMap;
import java.util.Map;

/**
 * Generateur de labels uniques pour la generation de code.
 * Permet d'avoir des labels lisibles comme "else.3", "while.5", etc.
 */
public class LabelGenerator {

    // Map pour stocker le compteur courant pour chaque préfixe
    private final Map<String, Integer> counters = new HashMap<>();

    /**
     * Genere un nouveau label unique avec le prefixe donne.
     * Exemple : newLabel("else") retournera "else.0" au premier appel,
     * puis "else.1", etc.
     */
    public Label newLabel(String prefix) {
        // On recupere le compteur actuel, ou 0 s'il n'existe pas encore
        int count = counters.getOrDefault(prefix, 0);

        // On genere le label
        Label l = new Label(prefix + "." + count);

        // On incremente pour la prochaine fois
        counters.put(prefix, count + 1);

        return l;
    }
}