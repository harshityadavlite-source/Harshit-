package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.CollageStudioScreen
import com.example.ui.screens.EditorStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProjectsGalleryScreen
import com.example.ui.theme.HarshitEditorTheme
import com.example.viewmodel.EditorViewModel

object NavRoutes {
    const val HOME = "home"
    const val EDITOR = "editor"
    const val COLLAGE = "collage"
    const val GALLERY = "gallery"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HarshitEditorTheme {
                HarshitEditorApp()
            }
        }
    }
}

@Composable
fun HarshitEditorApp() {
    val navController = rememberNavController()
    val editorViewModel: EditorViewModel = viewModel()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoutes.HOME) {
                HomeScreen(
                    viewModel = editorViewModel,
                    onNavigateToEditor = { navController.navigate(NavRoutes.EDITOR) },
                    onNavigateToCollage = { navController.navigate(NavRoutes.COLLAGE) },
                    onNavigateToGallery = { navController.navigate(NavRoutes.GALLERY) }
                )
            }

            composable(NavRoutes.EDITOR) {
                EditorStudioScreen(
                    viewModel = editorViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.COLLAGE) {
                CollageStudioScreen(
                    viewModel = editorViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.GALLERY) {
                ProjectsGalleryScreen(
                    viewModel = editorViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEditor = { navController.navigate(NavRoutes.EDITOR) }
                )
            }
        }
    }
}
