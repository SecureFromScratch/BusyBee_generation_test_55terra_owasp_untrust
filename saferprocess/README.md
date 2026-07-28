# saferprocess

`saferprocess` is a small Java wrapper around `java.lang.ProcessBuilder`.

The goal is not to make process execution safe by magic. The goal is to make an important security distinction visible in code:

- the executable is a hardcoded value;
- or the executable is a path already constrained by `BoxedPath`;
- the later values are process arguments;
- callers do not construct one mixed command string;
- the low-level conversion to Java's platform API happens in one place.

## Why This Exists

`java.lang.ProcessBuilder` is already better than `Runtime.exec(String)` because it accepts separate command arguments. That prevents many shell-style command injection mistakes.

But the native API still puts the executable and all arguments in the same list:

```java
new java.lang.ProcessBuilder(
        "/usr/bin/convert",
        inputPath.toString(),
        outputPath.toString()
).start();
```

Reviewers must remember that the first string is special. It chooses the program that runs. If that value becomes user-influenced, separated arguments are not enough.

This library makes that distinction explicit:

```java
ProcessBuilder.start(
        Hardcoded.of("/usr/bin/convert"),
        List.of(inputPath.toString(), outputPath.toString())
);
```

It also accepts an executable selected through a `BoxedPath` filesystem boundary:

```java
ProcessBuilder.start(
        boxedConvertExecutable,
        List.of(inputPath.toString(), outputPath.toString())
);
```

## Usage

```java
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.owasp.untrust.valuedescriptors.Hardcoded;
import org.owasp.untrust.saferprocess.ProcessBuilder;

public final class ImageConverter {
    private static final Hardcoded CONVERT =
            Hardcoded.of("/usr/bin/convert");

    public Process convert(Path inputPath, Path outputPath) throws IOException {
        return ProcessBuilder.start(
                CONVERT,
                List.of(inputPath.toString(), outputPath.toString())
        );
    }
}
```

When the executable path is not hardcoded but is still selected inside a trusted filesystem sandbox, use the `BoxedPath` overload:

```java
import java.io.IOException;
import java.util.List;

import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.saferprocess.ProcessBuilder;

public final class ToolRunner {
    private final BoxedPath executable;

    public ToolRunner(BoxedPath executable) {
        this.executable = executable;
    }

    public Process run(String input, String output) throws IOException {
        return ProcessBuilder.start(
                executable,
                List.of(input, output)
        );
    }
}
```

If you need to further configure the platform builder, request it explicitly:

```java
java.lang.ProcessBuilder builder = ProcessBuilder.toJavaProcessBuilder(
        Hardcoded.of("/usr/bin/convert"),
        List.of(inputPath.toString(), outputPath.toString())
);

builder.redirectErrorStream(true);
Process process = builder.start();
```

## What `Hardcoded` Means

`Hardcoded` marks that the executable value is authored in code rather than supplied by a request or other user-controlled source.

Good sources for a process executable include:

- hardcoded executable paths reviewed with the application;

## What `BoxedPath` Means

`BoxedPath` marks that path construction has already passed through the OWASP Untrust boxed-path boundary.

Use this overload when the executable is selected from a trusted server-side directory, such as an application-owned tools folder. The caller still owns the allow-list decision: `BoxedPath` constrains path traversal and filesystem location; it does not mean every file inside the sandbox is a safe program to execute.

Good `BoxedPath` executable sources include:

- a path resolved under a server-controlled tools directory;
- a path selected from a small application allow-list and then boxed;
- a deployment-managed executable path that should remain inside a configured sandbox.

Bad sources include:

- request parameters;
- request body fields;
- uploaded files;
- database rows written by users;
- environment variables treated as attacker-controllable in your deployment model.

## What Not To Do

Do not pass user-controlled data as the executable:

```java
ProcessBuilder.start(
        Hardcoded.of(request.converterName()),
        List.of(inputPath.toString(), outputPath.toString())
);
```

This example should be rejected in review: wrapping user input in `Hardcoded` lies about the value source.

Do not treat `BoxedPath` as an executable allow-list:

```java
ProcessBuilder.start(
        toolsDirectory.resolve(request.toolName()),
        List.of(inputPath.toString(), outputPath.toString())
);
```

Even if the path stays inside the sandbox, the application still needs to decide which programs are approved.

Do not rebuild shell command strings:

```java
ProcessBuilder.start(
        Hardcoded.of("/bin/sh"),
        List.of("-c", "convert " + inputPath + " " + outputPath)
);
```

Do not treat path conversion as a storage-boundary check. If paths are user-influenced, validate or box them before they become process arguments.

Do not make the wrapper accept a single `List<String>` where the first item is secretly the executable. That recreates the problem this library is avoiding.

## Design Notes

This wrapper intentionally stays small:

- `Hardcoded` identifies the executable as an application-authored value.
- `BoxedPath` identifies an executable path already constrained by filesystem sandboxing.
- `ProcessBuilder.start(...)` starts a process with an explicit executable source and separate arguments.
- `ProcessBuilder.toJavaProcessBuilder(...)` exposes the native builder only after the command line has been assembled with the executable/argument boundary preserved.

If you later need server-side configuration or allow-list based executable selection, add a separate explicit type for that trust source instead of weakening this API back to `String`.
