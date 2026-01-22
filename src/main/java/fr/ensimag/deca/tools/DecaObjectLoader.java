package fr.ensimag.deca.tools;

import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tree.Location;
import fr.ensimag.ima.pseudocode.InlinePortion;
import fr.ensimag.ima.pseudocode.Label;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class DecaObjectLoader {

    private enum ParseState { ROOT, IN_CLASS, CODE_METHODS, CODE_MAIN, CODE_VTABLES }

    public static DecaObjectFile load(File file, SymbolTable symbolTable) throws IOException, Exception {
        DecaObjectFile decaObj = new DecaObjectFile();
        decaObj.setOriginFile(file);
        ParseState state = ParseState.ROOT;

        String currentClassName = null;
        ClassDefinition currentClassDef = null;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith(";")) {
                    if (state == ParseState.CODE_METHODS || state == ParseState.CODE_MAIN) {
                        appendCodeLine(decaObj, state, line);
                    }
                    continue;
                }

                if (trimmed.startsWith(".")) {
                    String[] parts = trimmed.split("\\s+");
                    String directive = parts[0];
                    switch (directive) {
                        case ".code_vtables":
                            state = ParseState.CODE_VTABLES;
                            break;
                        case ".export_class":
                            state = ParseState.IN_CLASS;
                            currentClassName = parts[1];
                            SymbolTable.Symbol sym = symbolTable.create(currentClassName);
                            currentClassDef = new ClassType(sym, Location.BUILTIN, null).getDefinition();
                            break;
                        case ".extends":
                            ensureInClass(state, lineNum);
                            String superName = parts[1];
                            decaObj.addParentLink(currentClassName, superName);
                            break;
                        case ".num_fields":
                            ensureInClass(state, lineNum);
                            currentClassDef.setNumberOfFields(Integer.parseInt(parts[1]));
                            break;
                        case ".num_methods":
                            ensureInClass(state, lineNum);
                            currentClassDef.setNumberOfMethods(Integer.parseInt(parts[1]));
                            break;
                        case ".method":
                            ensureInClass(state, lineNum);
                            String methodName = parts[1];
                            int index = Integer.parseInt(parts[2]);
                            Label label = new Label(parts[3]);
                            currentClassDef.setMethodLabel(index, label);
                            String returnTypeName = parts[4];
                            Signature sig = new Signature();

                            for (int i = 5; i < parts.length; i++) {
                                sig.add(new IntType(symbolTable.create(parts[i])));
                            }

                            MethodDefinition mDef = new MethodDefinition(
                                    new IntType(symbolTable.create(returnTypeName)),
                                    Location.BUILTIN,
                                    sig,
                                    index
                            );
                            mDef.setLabel(label);

                            try {
                                currentClassDef.getMembers().declare(symbolTable.create(methodName), mDef);
                            } catch (fr.ensimag.deca.context.EnvironmentExp.DoubleDefException e) {
                                // Ignore duplicates in object files
                            }
                            break;
                        case ".end_class":
                            decaObj.addExportedClass(currentClassName, currentClassDef);
                            state = ParseState.ROOT;
                            break;
                        case ".code_methods":
                            state = ParseState.CODE_METHODS;
                            break;
                        case ".code_main":
                            state = ParseState.CODE_MAIN;
                            break;

                        default:
                            if (state == ParseState.CODE_METHODS || state == ParseState.CODE_MAIN) {
                                appendCodeLine(decaObj, state, line);
                            } else {
                                throw new Exception("Unknown directive: " + directive + " at line " + lineNum);
                            }
                    }
                } else {
                    if (state == ParseState.CODE_METHODS || state == ParseState.CODE_MAIN || state == ParseState.CODE_VTABLES) {
                        appendCodeLine(decaObj, state, line);
                    } else {
                        throw new DecacInternalError("Texte inattendu hors section code ligne " + lineNum + " : " + line);
                    }
                }
            }
        }
        return decaObj;
    }

    private static void appendCodeLine(DecaObjectFile obj, ParseState state, String line) {
        InlinePortion rawLine = new InlinePortion(line);
        if (state == ParseState.CODE_METHODS) {
            obj.getMethodInstructions().add(rawLine);
        }
        else if (state == ParseState.CODE_MAIN) {
            obj.getMainInstructions().add(rawLine);
        }
        else if (state == ParseState.CODE_VTABLES) { // Ajout
            obj.getVTableInstructions().add(rawLine);
        }
    }

    /**
     * Checks that the parser is currently within a class definition block.
     */
    private static void ensureInClass(ParseState state, int line) throws Exception {
        if (state != ParseState.IN_CLASS) {
            throw new Exception("Directive allowed only inside .export_class block at line " + line);
        }
    }

}