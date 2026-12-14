package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import cz.utb.meteodenik.navigace.Detail

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val mestoId: Int = savedStateHandle.toRoute<Detail>().mestoId
}