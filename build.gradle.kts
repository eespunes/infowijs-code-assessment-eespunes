plugins {
	kotlin("jvm") version "2.4.21"
	kotlin("plugin.spring") version "2.4.21"
	id("org.springframework.boot") version "4.2.0"
	id("io.spring.dependency-management") version "1.1.7"
	kotlin("plugin.jpa") version "2.4.21"
	id("org.openapi.generator") version "7.14.0"
}

group = "com.infowijs"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-h2console")
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1")
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	implementation("tools.jackson.module:jackson-module-kotlin")
	runtimeOnly("com.h2database:h2")
	testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testImplementation("io.mockk:mockk:1.14.2")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict", "-Xemit-jvm-type-annotations")
	}
}

allOpen {
	annotation("jakarta.persistence.Entity")
	annotation("jakarta.persistence.MappedSuperclass")
	annotation("jakarta.persistence.Embeddable")
}

tasks.withType<Test> {
	useJUnitPlatform()
}

// Generates Kotlin API interfaces and models from the OpenAPI contract.
// Output goes to build/generated/openapi and is rebuilt on every compile.
val openApiSpec = file("src/main/resources/static/openapi.yaml").toURI().toString() // URI: the project path contains a space
val openApiOutput = layout.buildDirectory.dir("generated/openapi")

openApiGenerate {
	generatorName = "kotlin-spring"
	inputSpec = openApiSpec
	outputDir = openApiOutput.get().asFile.path
	apiPackage = "com.infowijs.conferences.openapi.api"
	modelPackage = "com.infowijs.conferences.openapi.model"
	typeMappings = mapOf("string+time" to "LocalTime")
	importMappings = mapOf("LocalTime" to "java.time.LocalTime")
	configOptions = mapOf(
		"interfaceOnly" to "true",
		"requestMappingMode" to "api_interface",
		"skipDefaultInterface" to "true",
		"useSpringBoot3" to "true",
		"useTags" to "true",
		"enumPropertyNaming" to "UPPERCASE",
		"exceptionHandler" to "false", // we use our own RestExceptionHandler
	)
}

sourceSets {
	main {
		kotlin.srcDir(openApiOutput.map { it.dir("src/main/kotlin") })
	}
}

tasks.named("compileKotlin") {
	dependsOn(tasks.openApiGenerate)
}
