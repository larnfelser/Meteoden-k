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
import cz.utb.meteodenik.ui.MestaProviderObrazovka
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun MeteoDenikNavHost(
    mestaViewModel: MestaViewModel = hiltViewModel()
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
                },
                onProvider = {
                    navController.navigate(ProviderTest) {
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

            val detailStav by detailViewModel.stav.collectAsStateWithLifecycle()

            LaunchedEffect(mesto?.id) {
                mesto?.let {
                    detailViewModel.nactiPocasi(it)
                }
            }

            DetailObrazovka(
                mesto = mesto?.let {
                    it.copy(
                        teplotaC = detailStav.pocasi?.teplotaC ?: it.teplotaC,
                        pocasi = detailStav.pocasi ?: it.pocasi
                    )
                },
                nacitaSe = detailStav.nacitaSe,
                chyba = detailStav.chyba,
                onObnovit = {
                    mesto?.let {
                        detailViewModel.obnovPocasi(it)
                    }
                },
                onZpet = {
                    navController.popBackStack()
                }
            )
        }

        composable<ProviderTest> {
            MestaProviderObrazovka(
                onZpet = {
                    navController.popBackStack()
                }
            )
        }
    }
}