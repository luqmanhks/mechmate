plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.ict602.mechmate"
    compileSdk = 37

    defaultConfig {
        minSdk = 24
        targetSdk = 35
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)

    // Firebase
    implementation(platform(libs.firebaseBom))
    //noinspection LoginCredentials
    implementation(libs.firebase.auth)
    implementation(libs.firebaseFirestore)
    implementation(libs.firebaseMessaging)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}