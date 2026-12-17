package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MestaUiState(
    val mesta: List<Mesto> = UKAZKOVA_MESTA,
    val jeDuplikat: Boolean = false,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)

class MestaViewModel : ViewModel() {

    private val _stav = MutableStateFlow(MestaUiState())
    val stav: StateFlow<MestaUiState> = _stav.asStateFlow()

    private val repository = Repozitare.meteo

    private var dalsiId = (UKAZKOVA_MESTA.maxOfOrNull { it.id } ?: 0) + 1

    init {
        nactiPocasi()
    }

    fun nactiPocasi(vynutitObnovu: Boolean = false) {
        if (_stav.value.nacitaSe) return

        _stav.update {
            it.copy(nacitaSe = true, chyba = null)
        }

        viewModelScope.launch {
            try {
                for (mesto in _stav.value.mesta) {
                    if (mesto.sirka == null || mesto.delka == null) {
                        continue
                    }

                    when (val vysledek = repository.aktualniPocasi(
                        mesto, vynutitObnovu
                    )) {
                        is VysledekSite.Uspech -> {
                            val zaznam = vysledek.data

                            _stav.update { s ->
                                s.copy(
                                    mesta = s.mesta.map {
                                        if (it.id == mesto.id)
                                            it.copy(
                                                teplotaC = zaznam.teplotaC,
                                                pocasi = zaznam
                                            )
                                        else
                                            it
                                    }
                                )
                            }
                        }

                        is VysledekSite.Selhani -> {
                            _stav.update {
                                it.copy(chyba = vysledek.duvod)
                            }

                            Log.e(
                                "Meteo",
                                "Chyba načítání: ${vysledek.duvod}"
                            )
                        }
                    }
                }
            } finally {
                _stav.update {
                    it.copy(nacitaSe = false)
                }
            }
        }
    }

    fun obnovPocasi() {
        nactiPocasi(vynutitObnovu = true)
    }

    fun pridejMesto(nazev: String) {
        val text = nazev.trim()

        if (text.isBlank()) return

        _stav.update { s ->
            if (s.mesta.any { it.nazev.equals(text, ignoreCase = true) }) {
                s.copy(jeDuplikat = true)
            } else {
                s.copy(
                    mesta = s.mesta + Mesto(dalsiId++, text, null),
                    jeDuplikat = false
                )
            }
        }
    }

    fun smazMesto(id: Int) {
        _stav.update { s ->
            s.copy(mesta = s.mesta.filterNot { it.id == id })
        }
    }

    fun zrusChybu() {
        _stav.update { it.copy(jeDuplikat = false) }
    }

    override fun onCleared() {
        Log.d("Stav", "onCleared")
        super.onCleared()
    }
}