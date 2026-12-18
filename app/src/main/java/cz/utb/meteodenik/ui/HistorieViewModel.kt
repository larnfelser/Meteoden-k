package cz.utb.meteodenik.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistorieUiState(
    val nacitaSe: Boolean = false,
    val hodnoty: List<Double> = emptyList(),
    val chyba: String? = null
)

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _stav = MutableStateFlow(HistorieUiState())
    val stav = _stav.asStateFlow()

    fun nactiHistorii() {
        if (_stav.value.nacitaSe) return

        _stav.value = HistorieUiState(nacitaSe = true)

        viewModelScope.launch {
            try {
                val hodnoty = zdroj.tydenniHistorie("Zlín")

                _stav.update {
                    it.copy(hodnoty = hodnoty)
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _stav.update {
                    it.copy(chyba = e.message)
                }

            } finally {
                _stav.update {
                    it.copy(nacitaSe = false)
                }
            }
        }
    }
}