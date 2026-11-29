package com.navaf.tafsir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.navaf.tafsir.ui.AppViewModel
import com.navaf.tafsir.ui.HifzTheme
import com.navaf.tafsir.ui.HomeScreen
import com.navaf.tafsir.ui.SurahScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HifzTheme {
                val vm: AppViewModel = viewModel()
                val nav = rememberNavController()
                NavHost(navController = nav, startDestination = "home") {
                    composable("home") {
                        HomeScreen(vm = vm, openSurah = { s, tab -> nav.navigate("surah/$s/$tab") })
                    }
                    composable(
                        "surah/{n}/{tab}",
                        arguments = listOf(
                            navArgument("n") { type = NavType.IntType },
                            navArgument("tab") { type = NavType.IntType },
                        ),
                    ) { entry ->
                        SurahScreen(
                            vm = vm,
                            number = entry.arguments?.getInt("n") ?: 1,
                            startTab = entry.arguments?.getInt("tab") ?: 0,
                            onBack = { vm.player.stop(); nav.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
