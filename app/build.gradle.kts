plugins {
    id("com.android.application")
}

android {
    namespace = "com.guilherme.sololeveling"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.guilherme.sololeveling"
        minSdk = 23
        targetSdk = 35
        versionCode = 10
        versionName = "ULTIMATE 6.0 • ASCENSION"
    }
}

dependencies {
    implementation("androidx.activity:activity:1.9.3")
    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")
    implementation("com.google.mlkit:pose-detection:18.0.0-beta5")
}
