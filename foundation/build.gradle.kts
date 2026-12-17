import com.vanniktech.maven.publish.KotlinJvm

plugins {
    kotlin("jvm")
    alias(libs.plugins.vanniktech.mavenPublish)
    alias(libs.plugins.kotlin.serialization)
}

group = "io.github.knightwood.poi.excel-painter"
val artifactId = "foundation"
version = "1.0.0"

dependencies {
    implementation(libs.kotlin.coroutines.core)
    implementation(libs.kotlin.serialization)
    implementation(libs.bundles.logging.api)
    compileOnly("org.apache.poi:poi-ooxml:5.5.1")


    testImplementation("org.apache.poi:poi-ooxml:5.5.1")
    testImplementation(libs.bundles.logging.jvm)
}

tasks.named<Javadoc>("javadoc") {
    enabled = false
}

tasks.withType<JavaCompile>() {
    options.encoding = "UTF-8"
}

tasks.withType<Javadoc>() {
    options.encoding = "UTF-8"
}

mavenPublishing {
    publishToMavenCentral()
    coordinates(group.toString(), artifactId, version.toString())
    configure(KotlinJvm(sourcesJar = false))
    pom {
        name.set(artifactId)
        description.set("java plugins")
    }
}
