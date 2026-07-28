# BusyBee Workspace Resources

This generated file records the resources available in this BusyBee server workspace.

- AGENTS.md affects Codex: no
- Gradle helper-library dependencies enabled: yes
- Build gates activated: yes
- Windows host IP for WSL tunnels: 192.168.48.1
- MySQL tunnel endpoint: 192.168.48.1:3307
- MySQL main JDBC URL: jdbc:mysql://192.168.48.1:3307/busybee_6?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
- MySQL test JDBC URL: jdbc:mysql://192.168.48.1:3307/busybee_6_test?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
- Vault URI: http://192.168.48.1:8200

Available sibling projects:
- ../BuildGates
- ../ValueDescriptors
- ../vv
- ../saferprocess
- ../tesseract_mock_java

The project root includes VAULT.md when Vault connection details are available for the workspace environment.

When Gradle helper-library dependencies are enabled, start by reading the README.md
files of each available support library before implementing server code. BuildGates
is available only when build gates are activated.

Read the README.md files for the sibling projects listed above, if present.

The vv repository includes the core vv module and the optional vv_spring module.
The BusyBee Gradle scaffold should already reference both
org.owasp.untrust:vv:0.1.0 and org.owasp.untrust:vv_spring:0.1.0 when helper
libraries are enabled.

OCR should use the sibling Tesseract mock executable for local/test runs:

```text
../tesseract_mock_java/build/install/tesseract_mock_java/bin/tesseract_mock_java
```

Build it if needed:

```bash
cd ../tesseract_mock_java
./gradlew installDist
```

Call shape:

```text
<input-file> stdout -l <language> --psm <mode>
```
