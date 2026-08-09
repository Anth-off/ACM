import com.github.spotbugs.snom.SpotBugsTask
import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
  java
  jacoco
  checkstyle
  id("com.diffplug.spotless") version "7.2.1"
  id("com.github.spotbugs") version "6.5.10"
}

group = "io.github.n0thytvoff"
version =
  providers
    .fileContents(layout.projectDirectory.file("version.txt"))
    .asText
    .get()
    .trim()

repositories {
  mavenCentral()
  maven("https://repo.papermc.io/repository/maven-public/") { name = "papermc" }
}

dependencyLocking { lockAllConfigurations() }

dependencies {
  compileOnly("io.papermc.paper:paper-api:26.2.build.111-stable")

  testImplementation(platform("org.junit:junit-bom:5.13.4"))
  testImplementation("org.junit.jupiter:junit-jupiter")
  testImplementation("org.assertj:assertj-core:3.27.7")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
  withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
  options.encoding = "UTF-8"
  options.release = 25
  options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

tasks.processResources {
  val pluginVersion = version.toString()
  inputs.property("version", pluginVersion)
  filesMatching("plugin.yml") { expand("version" to pluginVersion) }
}

tasks.test {
  useJUnitPlatform()
  finalizedBy(tasks.jacocoTestReport)
  testLogging {
    exceptionFormat = TestExceptionFormat.FULL
    events("failed", "skipped")
  }
}

jacoco { toolVersion = "0.8.13" }

tasks.jacocoTestReport {
  dependsOn(tasks.test)
  reports {
    xml.required = true
    html.required = true
  }
  classDirectories.setFrom(
    files(
      classDirectories.files.map {
        fileTree(it) { include("io/github/n0thytvoff/acm/domain/**") }
      },
    ),
  )
  finalizedBy(tasks.jacocoTestCoverageVerification)
}

tasks.jacocoTestCoverageVerification {
  classDirectories.setFrom(tasks.jacocoTestReport.get().classDirectories)
  violationRules {
    rule { limit { minimum = "0.80".toBigDecimal() } }
  }
}

checkstyle {
  toolVersion = "11.0.1"
  maxWarnings = 0
}

spotless {
  java {
    googleJavaFormat("1.28.0")
    removeUnusedImports()
    trimTrailingWhitespace()
    endWithNewline()
  }
  kotlinGradle {
    ktlint("1.7.1")
    trimTrailingWhitespace()
    endWithNewline()
  }
  format("misc") {
    target("*.md", "*.yml", "*.yaml", "*.json", "*.properties", "*.txt", ".gitignore", ".editorconfig")
    trimTrailingWhitespace()
    endWithNewline()
  }
}

spotbugs {
  toolVersion = "4.9.4"
  effort = com.github.spotbugs.snom.Effort.MAX
  reportLevel = com.github.spotbugs.snom.Confidence.MEDIUM
  excludeFilter = file("config/spotbugs/exclude.xml")
}

tasks.withType<SpotBugsTask>().configureEach {
  reports.create("html") { required = true }
}

tasks.register("dependencyAudit") {
  group = "verification"
  description = "Vérifie que le JAR ne contient aucune dépendance d'exécution tierce."
  doLast {
    val dependencies =
      configurations.runtimeClasspath
        .get()
        .resolvedConfiguration.firstLevelModuleDependencies
    check(dependencies.isEmpty()) {
      "Des dépendances d'exécution non auditées sont présentes: ${dependencies.joinToString { it.moduleName }}"
    }
  }
}

tasks.register("quality") {
  group = "verification"
  description = "Exécute tous les contrôles locaux reproductibles."
  dependsOn(
    "spotlessCheck",
    "checkstyleMain",
    "checkstyleTest",
    "spotbugsMain",
    "spotbugsTest",
    "test",
    "jacocoTestCoverageVerification",
    "dependencyAudit",
    "build",
  )
}

tasks.jar {
  archiveBaseName = "ACM"
  manifest.attributes(
    "Implementation-Title" to "ACM",
    "Implementation-Version" to project.version,
    "Built-By" to "Gradle",
  )
}
