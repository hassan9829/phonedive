plugins { id("com.android.application") }
layout.buildDirectory.set(rootProject.layout.projectDirectory.dir("app/build"))
android {
 namespace = "com.hassanstudio.nada"
 compileSdk = 37
 defaultConfig { applicationId = "com.hassanstudio.nada"; minSdk = 31; targetSdk = 36; versionCode = 8; versionName = "0.8"; ndk { abiFilters += "arm64-v8a" } }
 packaging { resources { merges += setOf("META-INF/DEPENDENCIES","META-INF/LICENSE*","META-INF/NOTICE*","META-INF/INDEX.LIST"); pickFirsts += "META-INF/*.kotlin_module" } }
 buildTypes { release { signingConfig = signingConfigs.getByName("debug") } }
}
dependencies {
 implementation("com.google.adk:google-adk-kotlin-core:2.2.0")
 implementation("com.google.adk:google-adk-kotlin-litertlm-android:2.2.0")
 implementation("com.google.ai.edge.litertlm:litertlm-android:0.16.1")
 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
 implementation("androidx.room:room-runtime:2.7.2")
 annotationProcessor("androidx.room:room-compiler:2.7.2")
  implementation("com.squareup.okhttp3:okhttp:5.5.1"); testImplementation("junit:junit:4.13.2") }
