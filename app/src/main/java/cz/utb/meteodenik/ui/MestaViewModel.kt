package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MestaUiState(
    val mesta: List<Mesto> = UKAZKOVA_MESTA,
    val jeDuplikat: Boolean = false
)

class MestaViewModel : ViewModel() {

    private val _stav = MutableStateFlow(MestaUiState())
    val stav: StateFlow<MestaUiState> = _stav.asStateFlow()

    fun pridejMesto(nazev: String) {
        val text = nazev.trim()

        if (text.isBlank()) return

        _stav.update { s ->
            if (s.mesta.any { it.nazev.equals(text, ignoreCase = true) }) {
                s.copy(jeDuplikat = true)
            } else {
                val id = (s.mesta.maxOfOrNull { it.id } ?: 0) + 1

                s.copy(
                    mesta = s.mesta + Mesto(id, text, null),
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