import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText

plugins {
    `java-library`
    groovy
    alias(libs.plugins.maven.publish.base)
}

base {
    archivesName = "lavaplayer"
}

dependencies {
    api(projects.common)
    implementation(projects.nativesPublish)
    implementation(libs.rhino.engine)
    implementation(libs.slf4j)

    api(libs.httpclient)
    implementation(libs.commons.io)
    implementation(libs.commons.codec)

    api(libs.jackson.core)
    api(libs.jackson.databind)

    implementation(libs.jsoup)
    implementation(libs.base64)
    implementation(libs.json)

    implementation(libs.intellij.annotations)

    testImplementation(libs.groovy)
    testImplementation(libs.spock.core)
    testImplementation(libs.logback.classic)
    testImplementation(libs.byte.buddy)
    testImplementation(libs.byte.buddy.agent)
    testImplementation(libs.objenesis)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks {
    test {
        useJUnitPlatform()
        jvmArgs("--enable-native-access=ALL-UNNAMED")
    }

    val updateVersion = register("updateVersion") {
        val output = "${layout.buildDirectory.get()}/resources/main/com/sedmelluq/discord/lavaplayer/tools/version.txt"
        inputs.property("version", version)
        outputs.file(output)

        doLast {
            Path(output).let {
                it.parent.createDirectories()
                it.writeText(version.toString())
            }
        }
    }

    classes {
        dependsOn(updateVersion)
    }
}

mavenPublishing {
    configure(JavaLibrary(JavadocJar.Javadoc()))
}
