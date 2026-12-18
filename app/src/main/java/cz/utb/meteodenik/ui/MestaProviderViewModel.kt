package cz.utb.meteodenik.ui

import android.content.ContentUris
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.provider.MestaKontrakt
import cz.utb.meteodenik.data.provider.MestaProviderKlient
import cz.utb.meteodenik.data.provider.MestoZProvideru
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MestaProviderUiState(
    val mesta: List<MestoZProvideru> = emptyList(),
    val chyba: String? = null
)

@HiltViewModel
class MestaProviderViewModel @Inject constructor(
    private val klient: MestaProviderKlient
) : ViewModel() {

    private val _stav = MutableStateFlow(MestaProviderUiState())
    val stav = _stav.asStateFlow()

    fun vsechnaMesta() {
        nacti(MestaKontrakt.URI_MESTA)
    }

    fun mestoDva() {
        nacti(
            ContentUris.withAppendedId(
                MestaKontrakt.URI_MESTA, 2
            )
        )
    }

    fun neznamaCesta() {
        nacti(
            Uri.parse(
                "content://${MestaKontrakt.AUTHORITY}/pocasi"
            )
        )
    }

    private fun nacti(uri: Uri) {
        viewModelScope.launch {
            try {
                _stav.value = MestaProviderUiState(
                    mesta = klient.nacti(uri)
                )

                klient.overMimeTypy()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _stav.value = MestaProviderUiState(
                    chyba = e.message ?: e.toString()
                )
            }
        }
    }
}