package dev.deftu.streamhider.redact

/**
 * Gives each name the same number for the whole session, so viewers can still tell players apart.
 */
class Pseudonyms {
    private val numbers = HashMap<String, Int>()

    @Synchronized
    fun of(name: String, prefix: String): String {
        val number = numbers.getOrPut(name.lowercase()) { numbers.size + 1 }
        return "$prefix $number"
    }
}
