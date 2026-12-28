// PLUGIN: serialization
package app

import kotlinx.serialization.*
import kotlinx.serialization.json.Json

object Wire {
    const val CARD = "card"
    const val CASH = "cash"
    const val FORM = "form"
    const val BANK = "bank"
    const val EURO = "eur"
}

@Serializable sealed class Payment
@Serializable @SerialName(Wire.CARD)
data class Card(val form: Form, val currency: Currency) : Payment()
@Serializable @SerialName(Wire.CASH) object Cash : Payment()
@Serializable @SerialName(Wire.FORM)
enum class Form { @SerialName(Wire.BANK) BANK, OTHER }
enum class Currency { @SerialName(Wire.EURO) EURO, OTHER }

fun main() {
    val card = Card(Form.BANK, Currency.EURO)
    val text = """{"type":"card","form":"bank","currency":"eur"}"""
    val actual = Json.encodeToString(Payment.serializer(), card)
    check(actual == text) { actual }
    check(Json.decodeFromString(Payment.serializer(), text) == card)
    check(Json.encodeToString(Payment.serializer(), Cash) == """{"type":"cash"}""")
    check(Form.serializer().descriptor.serialName == "form")
}
