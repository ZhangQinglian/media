// Copyright (C) 2016 The Android Open Source Project
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
import androidx.media3.buildlogic.Media3Modules
import java.io.File

buildscript {
  repositories {
    maven { url = uri("https://maven.aliyun.com/repository/central") }
    maven { url = uri("https://maven.aliyun.com/repository/google") }
    google()
    mavenCentral()
  }
  configurations.classpath {
    // Gradle 9.3.x 内嵌 Kotlin 2.2.21 把 org.jetbrains:annotations 严格钉在 13.0，
    // 而 AGP 9.1（经 build-logic 进入本 buildscript classpath）要求 23.0.0，二者不可共存。
    // 排除后者带来的 annotations 传递依赖，只保留 Gradle 内嵌的 13.0 即可正常编译。
    exclude(group = "org.jetbrains", module = "annotations")
  }
  dependencies {
    // Use the legacy 'buildscript' classpath mechanism instead of the modern 'plugins' block
    // because version 1.2.4 of the strict-version-matcher-plugin is currently only available
    // as a Maven artifact (com.google.android.gms:strict-version-matcher-plugin) and is not
    // yet published to the Gradle Plugin Portal in a compatible form (only 1.2.2 so far).
    // If version 1.2.4 (or newer) becomes available on the Plugin Portal in the future,
    // this can be safely migrated to a standard 'id(...) alias(...)' declaration.
    // Naming mismatch reference:
    // https://maven.google.com/web/index.html#com.google.android.gms:strict-version-matcher-plugin
    // https://maven.google.com/web/index.html#com.google.android.gms.strict-version-matcher-plugin
    classpath(libs.strict.version.matcher.plugin)
  }
}

plugins {
  id("media3.android-application") apply false
  id("media3.android-library") apply false
  alias(libs.plugins.kotlin.compose.compiler) apply false
  id("gradlebuild.media3-build-logic")
}

allprojects {
  repositories {
    maven { url = uri("https://maven.aliyun.com/repository/central") }
    maven { url = uri("https://maven.aliyun.com/repository/google") }
    google()
    mavenCentral()
    maven {
      url = uri("https://jitpack.io")
      content { includeGroup("com.github.philburk") }
    }
  }
  if (project.hasProperty("externalBuildDir")) {
    val externalBuildDirProp = project.property("externalBuildDir") as String
    val externalBuildDirFile =
      if (File(externalBuildDirProp).isAbsolute) {
        File(externalBuildDirProp)
      } else {
        File(rootDir, externalBuildDirProp)
      }
    layout.buildDirectory.set(File(externalBuildDirFile, project.name))
  }
  group = "androidx.media3"
}

tasks.register("printReleaseArtifactIds") {
  description = "Prints the releaseArtifactId of modules configured for publishing."
  doLast {
    subprojects {
      // Check if the project is intended to be published by looking for a task
      // added by the maven-publish plugin.
      if (!tasks.names.contains("generatePomFileForReleasePublication")) {
        return@subprojects
      }
      Media3Modules.EXTERNAL_MODULES[project.name]?.artifactId?.let { println(it) }
        ?: logger.warn("WARN: Project $path has publish task but no releaseArtifactId.")
    }
  }
}
