package cz.utb.meteodenik.ui.detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val pocasi: MeteoZaznam? = null,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val mestoId: Int = savedStateHandle.toRoute<Detail>().mestoId

    private val repository = Repozitare.meteo

    private val _stav = MutableStateFlow(DetailUiState())
    val stav = _stav.asStateFlow()

    fun nactiPocasi(
        mesto: Mesto,
        vynutitObnovu: Boolean = false
    ) {
        if (mesto.sirka == null || mesto.delka == null) return
        if (_stav.value.nacitaSe) return

        _stav.update {
            it.copy(nacitaSe = true, chyba = null)
        }

        viewModelScope.launch {
            try {
                when (val vysledek = repository.aktualniPocasi(
                    mesto, vynutitObnovu
                )) {
                    is VysledekSite.Uspech -> {
                        _stav.update {
                            it.copy(pocasi = vysledek.data)
                        }
                    }

                    is VysledekSite.Selhani -> {
                        _stav.update {
                            it.copy(chyba = vysledek.duvod)
                        }

                        Log.e(
                            "Meteo",
                            "Chyba detailu: ${vysledek.duvod}"
                        )
                    }
                }
            } finally {
                _stav.update {
                    it.copy(nacitaSe = false)
                }
            }
        }
    }

    fun obnovPocasi(mesto: Mesto) {
        nactiPocasi(mesto, vynutitObnovu = true)
    }
}