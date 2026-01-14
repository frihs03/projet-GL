package fr.ensimag.deca.codegen;

import fr.ensimag.deca.CompilerOptions;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.DecacFatalError;
import fr.ensimag.deca.tree.LocationException;

import java.io.File;
import java.io.IOException;

public class ManualTestCodeGen {
    public static void main(String[] args) throws IOException, DecacFatalError, LocationException {
        if (args.length == 0) {
            System.err.println("Usage: java ManualTestCodeGen <fichier.deca>");
            return;
        }

        CompilerOptions options = new CompilerOptions();

        DecacCompiler compiler = new DecacCompiler(options, new File(args[0]));

        boolean error = compiler.doCompile(args[0], "/dev/null", System.out, System.err);

        if (!error) {
            System.out.println(compiler.displayIMAProgram());
        }
    }
}