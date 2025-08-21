plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.5.4"
    id("io.spring.dependency-management") version "1.1.4"
}

group = "edu.ai.kamalesh"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.spring.io/snapshot")
    maven("https://repo.spring.io/milestone")
    maven("https://maven.pkg.jetbrains.space/kotlin/p/kotlin/kotlin-dev")
}

dependencies {
    implementation(platform("org.springframework.ai:spring-ai-bom:1.0.0"))

    // Spring Boot & Kotlin
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    // Coroutines compatible with Kotlin 1.9
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:1.7.3")

    // AI / Langchain
    implementation("org.springframework.ai:spring-ai-starter-model-openai")
    implementation("dev.langchain4j:langchain4j:1.3.0")
    implementation("dev.langchain4j:langchain4j-open-ai:1.3.0")

    // GraalVM Polyglot
    implementation("org.graalvm.polyglot:polyglot:24.2.2")
    implementation("org.graalvm.polyglot:js:24.2.2")

    // GPT4All
    implementation("com.hexadevlabs:gpt4all-java-binding:1.1.5") {
        because("gpt4all is free model, so it can be used instead of paid model like chatgpt")
        exclude(group = "ai.replit", module = "llama-model")
        exclude(group = "ai.replit", module = "llama")
    }

    implementation("org.json:json:20231013")

    // Test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

configurations.all {
    resolutionStrategy {
        force("com.hexadevlabs:gpt4all-java-binding:1.1.5")
        force("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
        force("org.jetbrains.kotlinx:kotlinx-coroutines-reactor:1.7.3")
    }
}

tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    jvmArgs = listOf(
        "-Dpolyglot.engine.WarnInterpreterOnly=false",
        "-DGGML_NO_METAL=1"
    )
}
