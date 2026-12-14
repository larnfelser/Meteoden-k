package cz.utb.meteodenik.navigace

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.meteodenik.ui.MestaObrazovka
import cz.utb.meteodenik.ui.MestaViewModel
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import cz.utb.meteodenik.ui.detail.DetailViewModel

@Composable
fun MeteoDenikNavHost(
    mestaViewModel: MestaViewModel = viewModel()
) {
    val navController = rememberNavController()
    val stav by mestaViewModel.stav.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Seznam
    ) {
        composable<Seznam> {
            MestaObrazovka(
                viewModel = mestaViewModel,
                onOtevrit = { mesto ->
                    navController.navigate(Detail(mesto.id)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Detail> {
            val detailViewModel: DetailViewModel = viewModel()

            val mesto = stav.mesta.find {
                it.id == detailViewModel.mestoId
            }

            DetailObrazovka(
                mesto = mesto,
                onZpet = {
                    navController.popBackStack()
                }
            )
        }
    }
}