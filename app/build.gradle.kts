import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "br.com.tmvinicius.scanner_app"
    // As bibliotecas Compose/Lifecycle atuais exigem compilar contra a API 37.
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "br.com.tmvinicius.scanner_app"
        minSdk = 24
        // Exigência da Google Play (veja AGENTS.md, seção 4).
        targetSdk = 36
        // Suba versionCode a cada envio para a Google Play (nunca repete); versionName é o que o usuário vê.
        versionCode = 1
        versionName = "1.0.0"

        // Runner que troca o Application pelo HiltTestApplication (app/src/androidTest).
        testInstrumentationRunner = "br.com.tmvinicius.scanner_app.HiltTestRunner"
    }

    // Chave de upload da Google Play, lida de keystore.properties (fora do Git, veja docs/RELEASE.md).
    // Sem o arquivo (CI, outra máquina), o build de release sai sem assinatura e não pode ser enviado.
    val releaseKeystore = rootProject.file("keystore.properties").takeIf { it.isFile }?.let { file ->
        Properties().apply { file.inputStream().use(::load) }
    }
    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = rootProject.file(releaseKeystore.getProperty("storeFile"))
                storePassword = releaseKeystore.getProperty("storePassword")
                keyAlias = releaseKeystore.getProperty("keyAlias")
                keyPassword = releaseKeystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfigs.findByName("release")?.let { signingConfig = it }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        // BuildConfig.VERSION_NAME aparece na tela Configurações.
        buildConfig = true
    }
}

// Schema do Room exportado para app/schemas (versionado no Git, base das migrações).
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// O lint lê o código gerado pelo KSP (inclusive o do androidTest), mas o AGP não declara essa
// dependência. Sem isto, o lint pode rodar enquanto o KSP regenera os arquivos e falhar com
// "Unexpected failure during lint analysis" (FileNotFoundException em build/generated/ksp).
tasks.configureEach {
    val lintVariant = when {
        name.startsWith("lintVitalAnalyze") -> name.removePrefix("lintVitalAnalyze")
        name.startsWith("lintAnalyze") -> name.removePrefix("lintAnalyze")
        else -> return@configureEach
    }.removeSuffix("UnitTest").removeSuffix("AndroidTest")
    dependsOn(tasks.matching { it.name.startsWith("ksp$lintVariant") && it.name.endsWith("Kotlin") })
}

// O Guava do Accessibility Test Framework (testes de acessibilidade) traz um "listenablefuture" vazio (9999.0)
// que conflita com a versão 1.0 que o app usa. Nos testes instrumentados a classe ListenableFuture vem do próprio
// Guava, então o módulo separado sai só dessas configurações; o app não muda.
configurations.configureEach {
    if (name.contains("AndroidTest")) {
        exclude(group = "com.google.guava", module = "listenablefuture")
    }
}

dependencies {
    // O AGP 9 obriga os testes instrumentados a usar exatamente as versões do app ("consistent resolution").
    // As bibliotecas de teste (coroutines-test, androidx.test, Espresso) pedem versões maiores do que as que o
    // app resolveria sozinho, então o app sobe para elas aqui; sem isso o androidTest não resolve.
    implementation(platform(libs.kotlinx.coroutines.bom))
    constraints {
        implementation(libs.androidx.concurrent.futures) {
            because("Espresso 3.7 precisa da 1.2.0; o app resolveria a 1.1.0")
        }
    }

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.navigation.compose)
    // Rotas tipadas da navegação (@Serializable)
    implementation(libs.kotlinx.serialization.core)

    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    // Câmera, recorte e PDF rodam no Google Play services (veja o AndroidManifest sobre a permissão INTERNET).
    implementation(libs.mlkit.document.scanner)

    // Miniaturas: o Coil carrega a primeira página do PDF desenhada pelo PdfRenderer (sem rede).
    implementation(libs.coil)
    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    // Checagens automáticas de acessibilidade (alvo de toque, contraste, rótulos) nos testes de UI.
    androidTestImplementation(libs.androidx.compose.ui.test.junit4.accessibility)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}