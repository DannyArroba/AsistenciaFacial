package dev.danny.asistencia.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavHostController
import dev.danny.asistencia.screens.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Student : Screen("studentScreen")
    object Professor : Screen("professorScreen")
    object Asignaturas : Screen("asignaturas")
    object Horario : Screen("horario")
    object Asistencia : Screen("asistencia")
    object SecurityKey : Screen("securityKeyScreen")
    object Register : Screen("register")
    object AgregarEstudiantes : Screen("agregarEstudiantes")
    object QRScreen : Screen("qrScreen") // ✅ Agregar la ruta de la pantalla del QR

}

@Composable
fun Navigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Login.route) {
        composable(Screen.Login.route) {
            LoginScreen(
                navController = navController,
                onLogin = { isProfessor ->
                    if (isProfessor) {
                        navController.navigate(Screen.Professor.route)
                    } else {
                        navController.navigate(Screen.Student.route)
                    }
                },
                onRegister = { navController.navigate(Screen.SecurityKey.route) }
            )
        }
        composable(Screen.SecurityKey.route) {
            SecurityKeyScreen(
                onAccessGranted = { navController.navigate(Screen.Register.route) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.popBackStack(Screen.Login.route, inclusive = false)
                }
            )
        }
        composable(Screen.Professor.route) { ProfessorScreen(navController) }
        composable(Screen.Student.route) { StudentScreen(navController) }
        composable(Screen.Asignaturas.route) { AsignaturasScreen(navController) }
        composable(Screen.Horario.route) { HorarioScreen(onBackClick = { navController.popBackStack() }) }
        composable(Screen.Asistencia.route) { AsistenciaScreen(navController) } // ✅ Solo una vez
        composable(Screen.AgregarEstudiantes.route) { AgregarEstudiantesScreen(navController) }
        composable(Screen.QRScreen.route) { QRScreen(navController) }
    }
}
