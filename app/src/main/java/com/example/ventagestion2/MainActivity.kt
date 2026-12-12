
package com.example.ventagestion2

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ventagestion2.ui.navigation.AppNavigation
import com.example.ventagestion2.ui.theme.VentaGestion2Theme

class MainActivity : ComponentActivity() {

    private val permisoRedLocal =
        "android.permission.ACCESS_LOCAL_NETWORK"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            VentaGestion2Theme {
                AppNavigation()
            }
        }

        solicitarPermisoRedLocal()
    }

    private fun solicitarPermisoRedLocal() {
        // Android 17 / API 37 o superior
        if (Build.VERSION.SDK_INT >= 37) {

            val concedido = checkSelfPermission(permisoRedLocal) ==
                    PackageManager.PERMISSION_GRANTED

            if (!concedido) {
                requestPermissions(
                    arrayOf(permisoRedLocal),
                    1001
                )
            }
        }
    }
}
