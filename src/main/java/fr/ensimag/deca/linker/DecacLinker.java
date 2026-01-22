package fr.ensimag.deca.linker;

import fr.ensimag.deca.codegen.LabelErrors;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.tools.DecaObjectFile;
import fr.ensimag.deca.tools.DecaObjectLoader;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.IMAProgram;
import fr.ensimag.ima.pseudocode.InlinePortion;
import fr.ensimag.ima.pseudocode.Label;

import java.io.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Linker for the Deca compiler.
 * <p>
 * This class is responsible for:
 * 1. Parsing .decaobj files (intermediate object files).
 * 2. Merging class definitions and resolving circular dependencies.
 * 3. Computing the memory layout (stack offsets).
 * 4. Patching the relocatable code.
 * 5. Generating the final .ass executable.
 * </p>
 *
 * @author gl17
 * @date 14/01/2026
 */
public class DecacLinker {
    private static final Logger LOG = Logger.getLogger(DecacLinker.class.getName());
    /**
     * Regex to find symbolic offsets in the assembly code.
     * Pattern matches: offset(SYMBOL) OR offset(SYMBOL) + SHIFT
     * Group 1: Symbol Name
     * Group 2: Full Shift part (e.g. " + 5") - Optional
     * Group 3: Shift value (e.g. "5") - Optional
     */
    private static final Pattern OFFSET_PATTERN = Pattern.compile("offset\\(([^)]+)\\)(?:\\s*\\+\s*(\\d+))?");
    private final SymbolTable symbolTable = new SymbolTable();

    /**
     * Entry point for file-based linking (CLI mode).
     */
    public boolean link(List<File> objectFiles, String outputFileName) {
        try {
            List<DecaObjectFile> objects = new ArrayList<>();
            for (File f : objectFiles) {
                objects.add(DecaObjectLoader.load(f, this.symbolTable));
            }
            return linkObjects(objects, outputFileName);
        } catch (Exception e) {
            System.err.println("Linker Load Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Core linking logic working on memory objects.
     * <p>
     * This method is public to allow DecacMain to link objects compiled in-memory.
     * </p>
     */
    public boolean linkObjects(List<DecaObjectFile> objects, String outputFileName) {
        try {
            LOG.info("Linking " + objects.size() + " objects -> " + outputFileName);
            Map<String, ClassDefinition> globalClassMap = new HashMap<>();
            DecaObjectFile mainObject = null;

            for (DecaObjectFile obj : objects) {
                for (Map.Entry<String, ClassDefinition> entry : obj.getExportedClasses().entrySet()) {
                    if (globalClassMap.containsKey(entry.getKey())) {
                        throw new LinkerException("Duplicate class definition: " + entry.getKey());
                    }
                    globalClassMap.put(entry.getKey(), entry.getValue());
                }
                if (obj.hasMainBlock()) {
                    if (mainObject != null) {
                        throw new LinkerException("Multiple entry points (Main blocks) found.");
                    }
                    mainObject = obj;
                }
            }

            Map<String, Integer> addressMap = new HashMap<>();
            int currentGlobalOffset = 1;

            addressMap.put("VTABLE:Object", currentGlobalOffset);
            currentGlobalOffset += 2;

            for (Map.Entry<String, ClassDefinition> entry : globalClassMap.entrySet()) {
                String className = entry.getKey();
                ClassDefinition def = entry.getValue();

                addressMap.put("VTABLE:" + className, currentGlobalOffset);

                int maxIndex = 0;
                for (Integer idx : def.getMethodLabels().keySet()) {
                    if (idx > maxIndex) maxIndex = idx;
                }
                if (maxIndex < 1) maxIndex = 1;
                currentGlobalOffset += maxIndex + 1;
            }

            if (mainObject != null) {
                String mainCode = mainObject.getMainInstructions().display();
                Set<String> foundVars = extractVarSymbols(mainCode);
                for (String varSymbol : foundVars) {
                    if (!addressMap.containsKey(varSymbol)) {
                        addressMap.put(varSymbol, currentGlobalOffset);
                        currentGlobalOffset++;
                    }
                }
            }

            try (PrintWriter writer = new PrintWriter(outputFileName)) {
                writer.println("; Programme main généré par DecacLinker");
                writer.println("\tTSTO #" + currentGlobalOffset);
                writer.println("\tBOV stack_overflow");
                writer.println("\tADDSP #" + (currentGlobalOffset - 1));

                writer.println("; Construction des tables de méthodes");
                for (DecaObjectFile obj : objects) {
                    writer.print(patchCode(obj.getVTableInstructions().display(), addressMap));
                }

                if (mainObject != null) {
                    writer.println("; Programme main");
                    writer.print(patchCode(mainObject.getMainInstructions().display(), addressMap));
                    writer.println("\tHALT");
                } else {
                    writer.println("\tHALT");
                }

                writer.println();
                writer.println("; Méthodes");
                for (DecaObjectFile obj : objects) {
                    writer.print(patchCode(obj.getMethodInstructions().display(), addressMap));
                }

                writer.println();
                writer.println("; Labels d'erreur globaux");
                writeStandardErrors(writer);
            }

            return true;

        } catch (Exception e) {
            System.err.println("Linker Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    private enum ParseState {
        ROOT,
        IN_CLASS,
        CODE_METHODS,
        CODE_MAIN,
        CODE_VTABLES
    }

    /**
     * Replaces all symbolic offsets with concrete integer values.
     */
    private String patchCode(String code, Map<String, Integer> addressMap) throws LinkerException {
        Matcher matcher = OFFSET_PATTERN.matcher(code);
        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            String symbol = matcher.group(1);
            String shiftStr = matcher.group(2);
            int shift = (shiftStr != null) ? Integer.parseInt(shiftStr) : 0;

            Integer baseAddress = addressMap.get(symbol);
            if (baseAddress == null) {
                throw new LinkerException("Undefined symbol reference: " + symbol);
            }

            int finalValue = baseAddress + shift;
            matcher.appendReplacement(sb, String.valueOf(finalValue));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * Scans the code to find variable declarations (VAR:x) to assign them memory.
     * We use a Set to preserve uniqueness and order (LinkedHashSet).
     */
    private Set<String> extractVarSymbols(String code) {
        Set<String> vars = new LinkedHashSet<>();
        Matcher matcher = OFFSET_PATTERN.matcher(code);
        while (matcher.find()) {
            String symbol = matcher.group(1);
            if (symbol.startsWith("VAR:")) {
                vars.add(symbol);
            }
        }
        return vars;
    }

    private void writeErrorLabel(PrintWriter writer, Label labelError) {
        writer.println(labelError.toString() + ":");
        writer.println("\tWSTR \"" + labelError.getErrorMessage() + "\"");
        writer.println("\tWNL");
        writer.println("\tERROR");
    }

    private void writeStandardErrors(PrintWriter writer) {
        writeErrorLabel(writer, LabelErrors.STACK_OVERFLOW);
        writeErrorLabel(writer, LabelErrors.NULL_DEREFERENCE);
        writeErrorLabel(writer, LabelErrors.HEAP_OVERFLOW);
        writeErrorLabel(writer, LabelErrors.CAST_ERROR);
        writeErrorLabel(writer, LabelErrors.DIV_BY_ZERO);
        writeErrorLabel(writer, LabelErrors.IO_ERROR);
        writeErrorLabel(writer, LabelErrors.ARITH_OVERFLOW);
    }

    /**
     * Custom Exception for Linker errors.
     */
    public static class LinkerException extends Exception {
        public LinkerException(String message) {
            super(message);
        }
    }
}