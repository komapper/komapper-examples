import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    java
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.spotless)
}

val springBootProjects = subprojects.filter {
    it.name.startsWith("spring-boot") || it.name == "jpetstore"
}

// Retain a reference to rootProject.libs to make the version catalog accessible within allprojects and subprojects.
// See https://github.com/gradle/gradle/issues/16708
val catalog = libs
val coroutinesVersion = libs.versions.coroutines.get()

allprojects {
    apply(plugin = "base")
    apply(plugin = catalog.plugins.spotless.get().pluginId)

    spotless {
        kotlin {
            ktlint(catalog.ktlint.get().version)
            targetExclude("build/**")
            if (project.name == "codegen") {
                targetExclude("src/**")
            }
        }
        kotlinGradle {
            ktlint(catalog.ktlint.get().version)
        }
    }

    repositories {
        mavenLocal()
        mavenCentral()
    }

    configurations.configureEach {
        resolutionStrategy.force(
            "org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion",
            "org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:$coroutinesVersion",
            "org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:$coroutinesVersion",
        )
    }

    afterEvaluate {
        configurations.configureEach {
            resolutionStrategy.force(
                "org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion",
                "org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:$coroutinesVersion",
                "org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:$coroutinesVersion",
            )
        }
    }

    tasks {
        build {
            dependsOn(spotlessApply)
        }
    }
}

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    val javaVersion = if (project.name == "quarkus-jdbc") 21 else 17

    dependencies {
        implementation(platform(catalog.kotlinx.coroutines.bom))
        testImplementation(kotlin("test"))
        if (project !in springBootProjects) {
            testImplementation(kotlin("test"))
            testImplementation(platform(catalog.junit.bom))
            testImplementation(catalog.junit.api)
            testRuntimeOnly(catalog.junit.launcher)
            testRuntimeOnly(catalog.junit.engine)
        }
    }

    tasks {
        withType<Test>().configureEach {
            useJUnitPlatform()
        }

        withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
            compilerOptions {
                jvmTarget.set(JvmTarget.fromTarget(javaVersion.toString()))
            }
        }

        withType<JavaCompile>().configureEach {
            options.release.set(javaVersion)
        }
    }
}

// TODO Remove this workaround in the future
// https://github.com/quarkusio/quarkus/issues/29698#issuecomment-1671861607
project.afterEvaluate {
    getTasksByName("quarkusGenerateCode", true).forEach { task ->
        task.setDependsOn(task.dependsOn.filterIsInstance<Provider<Task>>().filter { it.get().name != "processResources" })
    }
    getTasksByName("quarkusGenerateCodeDev", true).forEach { task ->
        task.setDependsOn(task.dependsOn.filterIsInstance<Provider<Task>>().filter { it.get().name != "processResources" })
    }
}
