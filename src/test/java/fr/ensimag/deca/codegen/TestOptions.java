package fr.ensimag.deca.codegen;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestOptions {
    int registers = 16;
    int stackSize = 10000;
    boolean noCheck = false;

    static TestOptions fromFileName(String filename) {
        TestOptions opts = new TestOptions();
        Matcher rMatcher = Pattern.compile("_r(\\d+)").matcher(filename);
        if (rMatcher.find()) {
            try { opts.registers = Integer.parseInt(rMatcher.group(1)); } catch (NumberFormatException e) {}
        }
        Matcher pMatcher = Pattern.compile("_p(\\d+)").matcher(filename);
        if (pMatcher.find()) {
            try { opts.stackSize = Integer.parseInt(pMatcher.group(1)); } catch (NumberFormatException e) {}
        }
        if (filename.contains("_nocheck")) {
            opts.noCheck = true;
        }
        return opts;
    }
}
