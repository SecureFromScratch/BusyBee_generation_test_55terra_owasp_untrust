# valuedescriptor_java

Value descriptor primitives for OWASP Untrust Java libraries.

This library provides wrappers and marker interfaces for values whose public representation is intentionally different from their internal value. It is designed to make accidental disclosure harder by routing `toString()` through explicit public-rendering behavior.

## Coordinates

Current Gradle metadata:

```kotlin
group = "org.owasp.untrust"
version = "0.1.0"
```

Expected dependency once published:

```kotlin
dependencies {
    implementation("org.owasp.untrust:valuedescriptors:0.1.0")
}
```

For local development before publishing:

```kotlin
// settings.gradle.kts
includeBuild("../BuildGates")
```

## Requirements

- JDK 21
- Gradle wrapper included in this repository
- `buildgates_java`, currently providing `org.owasp.untrust:buildmetadata:0.1.0`

Build:

```powershell
.\gradlew.bat build
```

On Unix-like shells:

```bash
./gradlew build
```

## Design Model

The core idea is that wrapped values should not accidentally leak sensitive or internal data through string conversion.

`WrappedValue<T>` stores a value and implements `toString()` by calling `toPublicString()`.

That means subclasses and public-rendering interfaces decide what is safe to show:

- `PubliclyExposed<T>` exposes the wrapped value as public text.
- `RedactedConfig<T>` always renders as `****`.
- `Hardcoded` represents developer-controlled literal text.
- `ViewableConfig<T>` represents configuration that is safe to display.

## Public API

### `WrappedValue<T>`

Base class for wrapped values.

Important behavior:

```java
@Override
public String toString() {
    return toPublicString();
}
```

Use `exposeUnchecked()` only when the caller is in a trusted boundary and intentionally needs the raw value.

### `PubliclyRepresentable`

Interface requiring:

```java
String toPublicString();
```

Types implementing this contract define their own safe public string representation.

### `PubliclyExposed<T>`

Use for values whose raw representation is safe to show in logs, diagnostics, API responses, or UI text.

Example:

```java
import org.owasp.untrust.valuedescriptors.ViewableConfig;

ViewableConfig<String> region = new ViewableConfig<>("eu-west-1");

String publicText = region.toString();        // "eu-west-1"
String raw = region.exposeUnchecked();        // "eu-west-1"
String value = region.value();                // "eu-west-1"
```

Only use this interface when the value is genuinely public.

### `RedactedConfig<T>`

Use for configuration values that should not be printed.

Example:

```java
import org.owasp.untrust.valuedescriptors.RedactedConfig;

RedactedConfig<String> apiKey = new RedactedConfig<>("secret-value");

String publicText = apiKey.toString();        // "****"
String raw = apiKey.exposeUnchecked();        // "secret-value"
```

### `Hardcoded`

Represents developer-controlled literal text.

Example:

```java
import org.owasp.untrust.valuedescriptors.Hardcoded;

import static org.owasp.untrust.valuedescriptors.Hardcoded.hardcoded;

Hardcoded fieldName = hardcoded("username");
Hardcoded message = fieldName.concat(hardcoded(" is required"));

String publicText = message.toString();
```

`Hardcoded` is annotated with `@StringConcatenationSafe` because its values are expected to be code-defined literals, not user-controlled input.

## Usage Guidance

Use public wrappers at boundaries where accidental string conversion is likely:

- logs
- exception messages
- validation messages
- diagnostic output
- HTTP responses
- generated code
- guardrail-aware build plugins

Prefer explicit names that reveal disclosure intent:

```java
ViewableConfig<String> publicRegion = new ViewableConfig<>("us-east-1");
RedactedConfig<String> databasePassword = new RedactedConfig<>(password);
```

## What Not To Do

- Do not call `exposeUnchecked()` just to make formatting convenient.
- Do not wrap secrets in `ViewableConfig`.
- Do not construct `Hardcoded` from request parameters, database content, uploaded files, headers, cookies, or other user-controlled values.
- Do not rely on `toString()` for serialization contracts; use explicit DTO fields.
- Do not add public rendering to a base class unless every subclass has the same disclosure policy.
- Do not suppress build guardrails with `Hardcoded` unless the value is actually developer-controlled.

Bad:

```java
Hardcoded unsafe = Hardcoded.of(request.getParameter("name"));
```

Better:

```java
// Validate request data with vv_java, then render it according to its own type.
```

## Repository Notes

This repository is intended to become:

```text
https://github.com/owasp-untrust/valuedescriptor_java
```

Dependency order:

1. `buildgates_java`
2. `valuedescriptor_java`
3. `vv_java`

Publish `buildgates_java` before publishing this repository.
