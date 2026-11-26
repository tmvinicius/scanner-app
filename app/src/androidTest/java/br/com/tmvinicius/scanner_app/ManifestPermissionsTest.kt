package br.com.tmvinicius.scanner_app

import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Garante que o manifesto final (com o que as bibliotecas trazem) não pede permissões que o
 * AGENTS.md proíbe. Falha se, por exemplo, uma dependência nova reintroduzir INTERNET.
 */
@RunWith(AndroidJUnit4::class)
class ManifestPermissionsTest {

    private val forbidden = setOf(
        "android.permission.INTERNET",
        "android.permission.CAMERA",
        "android.permission.READ_EXTERNAL_STORAGE",
        "android.permission.WRITE_EXTERNAL_STORAGE",
        "android.permission.MANAGE_EXTERNAL_STORAGE",
        "android.permission.READ_MEDIA_IMAGES",
    )

    @Test
    fun mergedManifest_requestsNoForbiddenPermission() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        @Suppress("DEPRECATION") // A variante com PackageInfoFlags exige API 33; o minSdk é 24.
        val requested = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions
            .orEmpty()
            .toSet()

        val found = requested intersect forbidden
        assertTrue("Permissões proibidas no manifesto: $found", found.isEmpty())
    }
}
