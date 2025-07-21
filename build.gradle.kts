import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
	kotlin("jvm") version "2.2.0"
	kotlin("plugin.spring") version "2.2.0"
	id("org.springframework.boot") version "3.5.3"
	id("io.spring.dependency-management") version "1.1.7"
	id("nu.studer.jooq") version "8.2"
}

group = "com.github.jkratz55"
version = "0.1.0"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(24)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-aop")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	implementation("org.springframework.boot:spring-boot-starter-jooq")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	runtimeOnly("io.micrometer:micrometer-registry-prometheus")
	runtimeOnly("org.postgresql:postgresql")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")

	implementation("org.jooq:jooq-meta")
	implementation("org.jooq:jooq-kotlin")
	jooqGenerator("org.postgresql:postgresql")

	implementation("io.micrometer:micrometer-tracing-bridge-otel")
	implementation("io.opentelemetry:opentelemetry-exporter-otlp")
	implementation("io.opentelemetry:opentelemetry-api")
	implementation("io.opentelemetry.semconv:opentelemetry-semconv:1.34.0")
	implementation("org.springframework:spring-aspects")
	implementation("io.micrometer:micrometer-observation")
	implementation("io.opentelemetry:opentelemetry-sdk")
	implementation("io.opentelemetry:opentelemetry-sdk-trace")
	implementation("io.opentelemetry:opentelemetry-sdk-metrics")
	implementation("io.opentelemetry:opentelemetry-context")
	implementation("io.opentelemetry:opentelemetry-sdk-extension-autoconfigure")

	implementation("net.javacrumbs.shedlock:shedlock-spring:6.9.2")
	implementation("net.javacrumbs.shedlock:shedlock-provider-jdbc-template:6.9.2")
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}

jooq {
	version.set("3.18.2")

	configurations {
		create("main") {
			generateSchemaSourceOnCompilation.set(true)

			jooqConfiguration.apply {
				jdbc.apply {
					driver = "org.postgresql.Driver"
					url = System.getenv("JDBC_URL") ?: "jdbc:postgresql://localhost:5432/navajo"
					user = System.getenv("JDBC_USER") ?: "navajo"
					password = System.getenv("JDBC_PASSWORD") ?: "limited"
					properties = listOf(
						org.jooq.meta.jaxb.Property().apply {
							key = "enableRelativePositioning"
							value = "true"
						},
						org.jooq.meta.jaxb.Property().apply {
							key = "AutoConfigureJson"
							value = "false"
						}
					)
				}

				generator.apply {
					name = "org.jooq.codegen.KotlinGenerator"
					database.apply {
						name = "org.jooq.meta.postgres.PostgresDatabase"
						inputSchema = "public"
						includes = ".*"
						excludes = "pg_.*|sys.*"
						isIncludeForeignKeys = false
					}

					generate.apply {
						isDeprecated = false
						isRecords = true
						isImmutablePojos = true
						isFluentSetters = true
						isJavaTimeTypes = true
						isPojosEqualsAndHashCode = true
					}

					target.apply {
						packageName = "com.github.jkratz55.navajo.generated"
						directory = "build/generated-src/jooq/main"
					}
				}
			}
		}
	}
}

sourceSets {
	main {
		kotlin {
			srcDir("build/generated-src/jooq/main")
		}
	}
}

springBoot {
	buildInfo()
}