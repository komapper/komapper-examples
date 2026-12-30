pluginManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "komapper-examples"
include("codegen")
include("console-jdbc")
include("console-r2dbc")
include("spring-boot-jdbc")
include("spring-boot-r2dbc")
include("comparison-with-exposed")
include("repository-pattern-jdbc")
include("jpetstore")
include("kweet")
// Quarkus 4 requires Java 21 or later. The other projects can be built with Java 17.
if (JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_21)) {
    include("quarkus-jdbc")
}
