package org.owasp.untrust.saferprocess;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.valuedescriptors.Hardcoded;

public final class ProcessBuilder {
    private ProcessBuilder() {
    }

    public static Process start(Hardcoded executable, List<String> arguments) throws IOException {
        return toJavaProcessBuilder(executable, arguments).start();
    }

    public static Process start(BoxedPath executable, List<String> arguments) throws IOException {
        return toJavaProcessBuilder(executable, arguments).start();
    }

    public static java.lang.ProcessBuilder toJavaProcessBuilder(Hardcoded executable, List<String> arguments) {
        Objects.requireNonNull(executable);
        return toJavaProcessBuilder(executable.exposeUnchecked(), arguments);
    }

    public static java.lang.ProcessBuilder toJavaProcessBuilder(BoxedPath executable, List<String> arguments) {
        Objects.requireNonNull(executable);
        return toJavaProcessBuilder(executable.toString(), arguments);
    }

    private static java.lang.ProcessBuilder toJavaProcessBuilder(String executable, List<String> arguments) {
        Objects.requireNonNull(arguments);

        List<String> commandLine = new ArrayList<>();
        commandLine.add(executable);
        commandLine.addAll(arguments.stream()
                .map(Objects::requireNonNull)
                .toList());

        return new java.lang.ProcessBuilder(commandLine);
    }
}
