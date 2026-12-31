plugins { id("com.android.application") }
layout.buildDirectory.set(rootProject.layout.projectDirectory.dir("app/build"))
android {
 namespace = "com.hassanstudio.nada"
 compileSdk = 37
 defaultConfig { applicationId = "com.hassanstudio.nada"; minSdk = 31; targetSdk = 36; versionCode = 5; versionName = "0.5" }
 buildTypes { release { signingConfig = signingConfigs.getByName("debug") } }
}
dependencies { testImplementation("junit:junit:4.13.2") }
