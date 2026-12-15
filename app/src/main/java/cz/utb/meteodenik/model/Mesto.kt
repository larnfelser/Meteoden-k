package cz.utb.meteodenik.model

data class Mesto(
    val id: Int,
    val nazev: String,
    val teplotaC: Double? = null,
    val sirka: Double? = null,
    val delka: Double? = null,
    val pocasi: MeteoZaznam? = null
)

val UKAZKOVA_MESTA = listOf(
    Mesto(1, "Zlín", null, 49.2265, 17.6689),
    Mesto(2, "Brno", null, 49.1951, 16.6068),
    Mesto(3, "Ostrava", null, 49.8209, 18.2625)
)