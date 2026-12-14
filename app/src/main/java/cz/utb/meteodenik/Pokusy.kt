package cz.utb.meteodenik

data class Mesto(val nazev: String, val teplota: Double)

fun Double.naStupneCelsia(): String = "%.1f °C".format(this)

fun main() {
    val mesta = listOf(
        Mesto("Zlín", 21.47),
        Mesto("Brno", 23.02),
        Mesto("Otrokovice", 20.98)
    )

    mesta
        .sortedByDescending { it.teplota }
        .forEach { println("${it.nazev}: ${it.teplota.naStupneCelsia()}") }

    val zlin = mesta.first()
    println(zlin)
    println(zlin.copy(teplota = 25.0))
    println(zlin == Mesto("Zlín", 21.47))
}
