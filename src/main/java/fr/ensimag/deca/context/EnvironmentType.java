package fr.ensimag.deca.context;

import fr.ensimag.deca.DecacCompiler;
import java.util.HashMap;
import java.util.Map;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.Location;
import fr.ensimag.ima.pseudocode.Label;

// A FAIRE: étendre cette classe pour traiter la partie "avec objet" de Déca
/**
 * Environment containing types. Initially contains predefined identifiers, more
 * classes can be added with declareClass().
 *
 * @author gl17
 * @date 01/01/2026
 */
public class EnvironmentType {
    public EnvironmentType(DecacCompiler compiler) {
        
        envTypes = new HashMap<Symbol, TypeDefinition>();
        
        Symbol intSymb = compiler.createSymbol("int");
        INT = new IntType(intSymb);
        envTypes.put(intSymb, new TypeDefinition(INT, Location.BUILTIN));

        Symbol floatSymb = compiler.createSymbol("float");
        FLOAT = new FloatType(floatSymb);
        envTypes.put(floatSymb, new TypeDefinition(FLOAT, Location.BUILTIN));

        Symbol voidSymb = compiler.createSymbol("void");
        VOID = new VoidType(voidSymb);
        envTypes.put(voidSymb, new TypeDefinition(VOID, Location.BUILTIN));

        Symbol booleanSymb = compiler.createSymbol("boolean");
        BOOLEAN = new BooleanType(booleanSymb);
        envTypes.put(booleanSymb, new TypeDefinition(BOOLEAN, Location.BUILTIN));

        Symbol stringSymb = compiler.createSymbol("string");
        STRING = new StringType(stringSymb);
        envTypes.put(stringSymb, new TypeDefinition(STRING, Location.BUILTIN));

        Symbol nullSymb = compiler.getSymbolTable().create("null");
        NULL = new NullType(nullSymb);
        envTypes.put(nullSymb, new TypeDefinition(this.NULL, Location.BUILTIN));

        Symbol objectSymb = compiler.createSymbol("Object");
        OBJECT = new ClassType(objectSymb, Location.BUILTIN, null);
        ClassDefinition objectDef = this.OBJECT.getDefinition();

        Signature equalsSig = new Signature();
        equalsSig.add(this.OBJECT);

        EQUALS_DEF = new MethodDefinition(
                this.BOOLEAN,
                Location.BUILTIN,
                equalsSig,
                1);

        EQUALS_DEF.setLabel(new Label("code.Object.equals"));
        objectDef.setMethodLabel(1, EQUALS_DEF.getLabel());

        try {
            objectDef.getMembers().declare(compiler.createSymbol("equals"), EQUALS_DEF);
        } catch (EnvironmentExp.DoubleDefException e) {
            // Ne peut pas arriver
        }

        objectDef.setNumberOfMethods(1);
        envTypes.put(objectSymb, objectDef);
        
    }

    private final Map<Symbol, TypeDefinition> envTypes;

    public TypeDefinition defOfType(Symbol s) {
        return envTypes.get(s);
    }

    public Map<Symbol, TypeDefinition> getMap() {
        return envTypes;
    }

    public final VoidType    VOID;
    public final IntType     INT;
    public final FloatType   FLOAT;
    public final StringType  STRING;
    public final BooleanType BOOLEAN;
    public final NullType    NULL;
    public final ClassType   OBJECT;
    public final MethodDefinition EQUALS_DEF;

    public void declareClass(Symbol name, ClassDefinition def)throws ContextualError{
        if (envTypes.containsKey(name)){
            throw new ContextualError("Type "+ name+ "déja défini ",def.getLocation());
        }
        envTypes.put(name,def);
    }

    /**
     * Implémente la relation de sous-typage définie dans le polycopié (p. 75).
     *
     * @param t1 Le type potentiellement "fils"
     * @param t2 Le type potentiellement "parent"
     * @return true si t1 est un sous-type de t2
     */
    public boolean subtype(Type t1, Type t2) {
        if (t1.sameType(t2)) {
            return true;
        }

        if (t1.isNull()) {
            return t2.isClassOrNull();
        }

        if (t1.isClass() && t2.isClass()) {
            ClassType ct1 = (ClassType) t1;
            ClassType ct2 = (ClassType) t2;

            return ct1.isSubClassOf(ct2);
        }

        return false;
    }
}
