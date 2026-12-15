package cz.utb.meteodenik.ui.detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val mestoId: Int = savedStateHandle.toRoute<Detail>().mestoId

    private val repository = Repozitare.meteo

    private val _pocasi = MutableStateFlow<MeteoZaznam?>(null)
    val pocasi = _pocasi.asStateFlow()

    fun nactiPocasi(mesto: Mesto) {
        if (mesto.sirka == null || mesto.delka == null) return

        viewModelScope.launch {
            try {
                _pocasi.value = repository.aktualniPocasi(mesto)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Meteo", "Chyba načítání detailu", e)
            }
        }
    }
}