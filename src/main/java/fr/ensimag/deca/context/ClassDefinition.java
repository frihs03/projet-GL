package fr.ensimag.deca.context;

import fr.ensimag.deca.tree.Location;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.Label;
import org.apache.commons.lang.Validate;

import java.util.HashMap;
import java.util.Map;

/**
 * Definition of a class.
 *
 * @author gl17
 * @date 01/01/2026
 */
public class ClassDefinition extends TypeDefinition {

    private DAddr operand;
    private final Map<Integer, Label> methodLabels = new HashMap<>();

    public void setMethodLabel(int index, Label label) {
        methodLabels.put(index, label);
    }

    public void setSuperClass(ClassDefinition superClass) {
        this.superClass = superClass;
    }

    public Map<Integer, Label> getMethodLabels() {
        return methodLabels;
    }


    public void setOperand(DAddr operand) {
        this.operand = operand;
    }

    public DAddr getOperand() {
        return operand;
    }


    public void setNumberOfFields(int numberOfFields) {
        this.numberOfFields = numberOfFields;
    }

    public int getNumberOfFields() {
        return numberOfFields;
    }

    public void incNumberOfFields() {
        this.numberOfFields++;
    }

    public int getNumberOfMethods() {
        return numberOfMethods;
    }

    public void setNumberOfMethods(int n) {
        Validate.isTrue(n >= 0);
        numberOfMethods = n;
    }
    
    public int incNumberOfMethods() {
        numberOfMethods++;
        return numberOfMethods;
    }

    private int numberOfFields = 0;
    private int numberOfMethods = 0;
    
    @Override
    public boolean isClass() {
        return true;
    }
    
    @Override
    public ClassType getType() {
        // Cast succeeds by construction because the type has been correctly set
        // in the constructor.
        return (ClassType) super.getType();
    }

    public ClassDefinition getSuperClass() {
        return superClass;
    }

    private final EnvironmentExp members;
    private ClassDefinition superClass;

    public EnvironmentExp getMembers() {
        return members;
    }

    public ClassDefinition(ClassType type, Location location, ClassDefinition superClass) {
        super(type, location);
        EnvironmentExp parent = (superClass != null) ? superClass.getMembers() : null;
        this.members = new EnvironmentExp(parent);
        this.superClass = superClass;
    }

    /**
     * Synchronise les compteurs et la table des méthodes à partir de la super-classe.
     * Doit être appelé au début de la Passe 2.
     */
    public void cacheParentManagement() {
        if (superClass != null) {
            // On hérite des labels de méthodes du père
            this.methodLabels.putAll(superClass.getMethodLabels());
            // On hérite des compteurs
            this.setNumberOfFields(superClass.getNumberOfFields());
            this.setNumberOfMethods(superClass.getNumberOfMethods());
        }
    }
    
}
