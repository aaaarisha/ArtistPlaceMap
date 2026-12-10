plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.vasilkovamgkct.artistplacemap"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.vasilkovamgkct.artistplacemap"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures{
        viewBinding = true

    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildToolsVersion = "36.0.0"
    compileSdkMinor = 0
}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.androidx.recyclerview)
    implementation(libs.material)
    implementation(libs.activity)
    implementation (libs.androidx.fragment.ktx)
    implementation (libs.glide)
    annotationProcessor (libs.compiler)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.firestore)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation(libs.roundedimageview)
    implementation (libs.maps.mobile.v410full)
    implementation (libs.picasso)
    implementation (libs.appcompat)
    implementation (libs.viewpager2)
    implementation (libs.firebase.storage)



}