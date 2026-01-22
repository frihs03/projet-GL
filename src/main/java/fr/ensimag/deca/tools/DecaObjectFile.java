package fr.ensimag.deca.tools;

import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.context.Signature;
import fr.ensimag.ima.pseudocode.IMAProgram;
import fr.ensimag.ima.pseudocode.Label;

import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Representation of an intermediate object file (.decaobj).
 * <p>
 * This class stores the interface of the classes defined in a source file
 * and the corresponding relocatable IMA code.
 * </p>
 *
 * @author gl17
 * @date 14/01/2026
 */
public class DecaObjectFile {

    private final Map<String, ClassDefinition> exportedClasses = new HashMap<>();
    private IMAProgram methodInstructions = new IMAProgram();
    private IMAProgram mainInstructions = new IMAProgram();
    private IMAProgram vTableInstructions = new IMAProgram();
    private final List<String> requiredClasses = new ArrayList<>();
    private final Map<String, String> parentLinks = new HashMap<>();
    private boolean hasClasses = false;
    private File originFile;

    public Map<String, String> getParentLinks() {
        return parentLinks;
    }

    public File getOriginFile() {
        return originFile;
    }

    public void setVTableInstructions(IMAProgram instructions) {
        this.vTableInstructions = instructions;
    }

    public IMAProgram getVTableInstructions() {
        return vTableInstructions;
    }

    public IMAProgram getMethodInstructions() {
        return methodInstructions;
    }

    public IMAProgram getMainInstructions() {
        return mainInstructions;
    }

    public Map<String, ClassDefinition> getExportedClasses() {
        return exportedClasses;
    }

    public List<String> getRequiredClasses() {
        return requiredClasses;
    }

    /**
     * Registers a dependency on an external class.
     * @param className The name of the class required by this file.
     */
    public void addRequiredClass(String className) {
        if (!requiredClasses.contains(className)) {
            requiredClasses.add(className);
        }
    }

    /**
     * Stores the inheritance link.
     * @param className The child class.
     * @param superName The parent class name.
     */
    public void addParentLink(String className, String superName) {
        this.parentLinks.put(className, superName);
    }

    /**
     * Adds a class to the list of exported symbols.
     * @param name Name of the class.
     * @param def The class definition containing method labels and field counts.
     */
    public void addExportedClass(String name, ClassDefinition def) {
        this.exportedClasses.put(name, def);
        this.hasClasses = true;
    }

    public void setOriginFile(File originFile) {
        this.originFile = originFile;
    }

    /**
     * Sets the program containing all method bodies and class initializations.
     */
    public void setMethodInstructions(IMAProgram instructions) {
        this.methodInstructions = instructions;
    }

    /**
     * Sets the program containing the main block instructions.
     */
    public void setMainInstructions(IMAProgram instructions) {
        this.mainInstructions = instructions;
    }

    /**
     * Serializes the object file to a textual format.
     * <p>
     * Updated version: exports full method signatures (return type and parameters)
     * to allow contextual verification in dependent files.
     * </p>
     *
     * @param out The output stream.
     */
    public void dump(PrintStream out) {
        out.println("; Fichier objet deca");
        out.println();

        for (Map.Entry<String, ClassDefinition> entry : exportedClasses.entrySet()) {
            String className = entry.getKey();
            ClassDefinition def = entry.getValue();

            out.println(".export_class " + className);

            String superName = (def.getSuperClass() != null)
                    ? def.getSuperClass().getType().getName().toString()
                    : "Object";
            out.println("  .extends " + superName);
            out.println("  .num_fields " + def.getNumberOfFields());

            // Iterate over class members to find methods and their full definitions
            Map<SymbolTable.Symbol, ExpDefinition> membersMap = def.getMembers().getMap();

            int methodCount = 0;
            StringBuilder methodsOutput = new StringBuilder();

            for (Map.Entry<SymbolTable.Symbol,ExpDefinition> member : membersMap.entrySet()) {
                if (member.getValue().isMethod()) {
                    MethodDefinition mDef = (MethodDefinition) member.getValue();
                    methodCount++;

                    // Format: .method <name> <index> <label> <returnType> <argType1> <argType2> ...
                    methodsOutput.append("  .method ").append(member.getKey())
                            .append(" ").append(mDef.getIndex())
                            .append(" ").append(mDef.getLabel())
                            .append(" ").append(mDef.getType().getName());

                    Signature sig = mDef.getSignature();
                    for (int i = 0; i < sig.size(); i++) {
                        methodsOutput.append(" ").append(sig.paramNumber(i).getName());
                    }
                    methodsOutput.append("\n");
                }
            }

            out.println("  .num_methods " + methodCount);
            out.print(methodsOutput);
            out.println(".end_class");
            out.println();
        }

        if (vTableInstructions != null && !vTableInstructions.display().trim().isEmpty()) {
            out.println();
            out.println(".code_vtables");
            out.print(vTableInstructions.display());
        }

        if (hasClasses) {
            out.println();
            out.println(".code_methods");
            if (methodInstructions != null) {
                out.print(methodInstructions.display());
            }
        }

        if (hasMainBlock()) {
            out.println();
            out.println(".code_main");
            out.print(mainInstructions.display());

        }

    }

    public boolean hasMainBlock() {
        return mainInstructions != null && !mainInstructions.display().trim().isEmpty();
    }
}