package com.example.basicscodelab

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

sealed class Screen(val route: String) {
    object Home : Screen("home_screen")
    object Notepad : Screen("screen_Notepad")
    object Calculator: Screen(route = "screen_calculator")
}

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Home Screen", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(32.dp))
        Button(onClick = {
            // Navigate to the Detail Screen
            navController.navigate(Screen.Notepad.route)
        }) {
            Text("Go to Notepad Screen")
        }
        Button(onClick = {
            // Navigate to the Detail Screen
            navController.navigate(Screen.Calculator.route)
        }) {
            Text("Go to Calculator Screen")
        }
    }
}

//@Composable
//fun ScreenTextEditor(navController: NavController) {
//    Column(
//        modifier = Modifier.fillMaxSize().padding(16.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        Text("Screen Calculator", style = MaterialTheme.typography.headlineLarge)
//        Spacer(Modifier.height(32.dp))
//        Button(onClick = {
//            // Navigate back to the Home Screen
//            navController.popBackStack()
//            // OR simply navController.navigateUp()
//        }) {
//            Text("Go Back to Home")
//        }
//    }
//}
@Composable
fun ScreenNotepad(navController: NavController) {
    Column(modifier = Modifier.fillMaxSize()) {
        NotepadScreen.SetupLayout(navController = navController)
    }
}
@Composable
fun ScreenCalculator(navController: NavController) {
    Column(modifier = Modifier.fillMaxSize()) {
        CalculatorScreen.SetupLayout(navController = navController)
    }
}