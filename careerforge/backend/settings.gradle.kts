pluginManagement {
    repositories {
        // Google's Maven Central mirror first: Maven Central rate-limits shared CI egress IPs.
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}
rootProject.name = "careerforge-api"
