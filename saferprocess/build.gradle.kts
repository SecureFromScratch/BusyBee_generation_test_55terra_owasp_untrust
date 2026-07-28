plugins {
    `java-library`
}

group = "org.owasp.untrust"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    api("org.owasp.untrust:valuedescriptors:0.1.0")
    api("io.github.owasp-untrust:untrust-boxedpath:0.3")
}
