package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.model.Mesto
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val jeDuplikat: Boolean = false,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val dao: MestoDao
) : ViewModel() {

    private val _stav = MutableStateFlow(MestaUiState())
    val stav: StateFlow<MestaUiState> = _stav.asStateFlow()

    private val repository = Repozitare.meteo
    private val pridavani = Mutex()
    private var databazeNactena = false

    init {
        viewModelScope.launch {
            dao.sledujMesta().collect { entity ->
                _stav.update { s ->
                    s.copy(
                        mesta = entity.map { m ->
                            Mesto(
                                id = m.id.toInt(),
                                nazev = m.nazev,
                                teplotaC = m.teplota,
                                sirka = m.sirka,
                                delka = m.delka,
                                pocasi = s.mesta.find {
                                    it.id == m.id.toInt()
                                }?.pocasi
                            )
                        }
                    )
                }

                if (!databazeNactena) {
                    databazeNactena = true
                    nactiPocasi()
                }
            }
        }
    }

    fun nactiPocasi(vynutitObnovu: Boolean = false) {
        if (!databazeNactena || _stav.value.nacitaSe) return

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

                            dao.aktualizujTeplotu(
                                mesto.id.toLong(),
                                zaznam.teplotaC
                            )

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

    fun pridejMesto(
        nazev: String,
        onPridano: () -> Unit = {}
    ) {
        val text = nazev.trim()

        if (text.isBlank()) return

        viewModelScope.launch {
            pridavani.withLock {
                val pridano = withContext(Dispatchers.IO) {
                    if (dao.vsechnaMesta().any {
                            it.nazev.equals(text, ignoreCase = true)
                        }) {
                        false
                    } else {
                        dao.vlozMesto(
                            MestoEntity(
                                nazev = text,
                                sirka = null,
                                delka = null
                            )
                        )
                        true
                    }
                }

                _stav.update {
                    it.copy(jeDuplikat = !pridano)
                }

                if (pridano) {
                    onPridano()
                }
            }
        }
    }

    fun smazMesto(id: Int) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                dao.smazMesto(id.toLong())
            }
        }
    }

    fun zrusChybu() {
        _stav.update {
            it.copy(jeDuplikat = false)
        }
    }

    override fun onCleared() {
        Log.d("Stav", "onCleared")
        super.onCleared()
    }
}