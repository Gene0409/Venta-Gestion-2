package com.example.ventagestion2

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import com.example.ventagestion2.ui.screens.LoginScreen

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun mostrarLogin(
        error: String? = null,
        onLogin: (String, String) -> Unit = { _, _ -> }
    ) {
        composeTestRule.setContent {
            MaterialTheme {
                LoginScreen(
                    onIniciarSesion = onLogin,
                    error = error,
                    cargando = false,
                    requierePrimerAdministrador = false,
                    creacionInicialCargando = false,
                    mensaje = null,
                    onCrearPrimerAdministrador = { _, _, _, _, _, _ -> }
                )
            }
        }
    }

    @Test
    fun muestraTituloYCamposDeInicioDeSesion() {
        mostrarLogin()

        composeTestRule.onNodeWithText("VENTA GESTIÓN").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nombre de usuario").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contraseña").assertIsDisplayed()
    }

    @Test
    fun habilitaElBotonYEnviaCredencialesIngresadas() {
        var usuarioRecibido = ""
        var passwordRecibida = ""

        mostrarLogin { usuario, password ->
            usuarioRecibido = usuario
            passwordRecibida = password
        }

        composeTestRule
            .onNodeWithText("Nombre de usuario")
            .performTextInput("  admin  ")

        composeTestRule
            .onNodeWithText("Contraseña")
            .performTextInput("Clave123")

        composeTestRule
            .onNode(hasText("Iniciar sesión") and hasClickAction())
            .assertIsEnabled()
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals("admin", usuarioRecibido)
            assertEquals("Clave123", passwordRecibida)
        }
    }

    @Test
    fun muestraMensajeCuandoExisteErrorDeAutenticacion() {
        mostrarLogin(error = "Credenciales incorrectas")

        composeTestRule
            .onNodeWithText("Credenciales incorrectas")
            .assertIsDisplayed()
    }
}
