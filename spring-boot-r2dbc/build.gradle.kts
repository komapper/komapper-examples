plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.ksp)
    alias(libs.plugins.graalvm.buildtools.native)
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.spring.dependency.management)
}

dependencies {
    platform(libs.komapper.platform).let {
        implementation(it)
        ksp(it)
    }
    implementation(libs.spring.boot.starter.webflux)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.komapper.spring.boot.starter.r2dbc)
    implementation(libs.komapper.dialect.h2.r2dbc)
    ksp(libs.komapper.processor)
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.restclient)
    testImplementation(libs.spring.boot.resttestclient)
}

springBoot {
    mainClass.set("org.komapper.example.ApplicationKt")
}

dependencyManagement {
    dependencies {
        dependency("org.jetbrains.kotlinx:kotlinx-coroutines-core:${libs.versions.coroutines.get()}")
        dependency("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:${libs.versions.coroutines.get()}")
        dependency("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:${libs.versions.coroutines.get()}")
    }
}

// Both Spring Boot projects extract the GraalVM reachability metadata into the same directory
// under the Gradle user home without locking, so running these tasks in parallel can fail.
tasks.named("collectReachabilityMetadata") {
    mustRunAfter(":spring-boot-jdbc:collectReachabilityMetadata")
}
