package dev.deftu.streamhider.redact

/**
 * Looked up with any [CharSequence], so a reused buffer is checked without becoming a String.
 * Entries live in two generations. When the newer one fills up, the older one is dropped and
 * reused, so text that keeps being drawn survives while one-off text, like a ticking FPS
 * counter, ages out.
 */
class TextCache<V : Any>(private val generationSize: Int = 1024) {
    private var current: Generation? = null
    private var previous: Generation? = null

    @Synchronized
    fun get(key: CharSequence): V? {
        val current = current ?: return null
        val hash = hashOf(key)
        val slot = current.find(key, hash)
        if (slot >= 0) return current.valueAt(slot)

        val previous = previous ?: return null
        val old = previous.find(key, hash)
        if (old < 0) return null
        val value: V = previous.valueAt(old)
        insert(previous.keyAt(old), hash, value)
        return value
    }

    @Synchronized
    fun put(key: String, value: V) {
        insert(key, key.hashCode(), value)
    }

    private fun insert(key: String, hash: Int, value: V) {
        var target = current ?: Generation(generationSize).also { current = it }
        if (target.isFull) {
            val recycled = previous?.apply { clear() } ?: Generation(generationSize)
            previous = target
            target = recycled
            current = recycled
        }
        target.put(key, hash, value)
    }

    private class Generation(private val limit: Int) {
        private val mask = (Integer.highestOneBit(limit * 2 - 1) shl 1) - 1
        private val keys = arrayOfNulls<String>(mask + 1)
        private val hashes = IntArray(mask + 1)
        private val values = arrayOfNulls<Any>(mask + 1)
        private var count = 0

        val isFull: Boolean
            get() = count >= limit

        fun find(key: CharSequence, hash: Int): Int {
            var slot = spread(hash) and mask
            while (true) {
                val stored = keys[slot] ?: return -1
                if (hashes[slot] == hash && stored.contentEquals(key)) return slot
                slot = (slot + 1) and mask
            }
        }

        fun keyAt(slot: Int): String = checkNotNull(keys[slot])

        // The cache only ever stores values of its own type.
        @Suppress("UNCHECKED_CAST")
        fun <V> valueAt(slot: Int): V = values[slot] as V

        fun put(key: String, hash: Int, value: Any) {
            var slot = spread(hash) and mask
            while (true) {
                val stored = keys[slot]
                if (stored == null) {
                    keys[slot] = key
                    hashes[slot] = hash
                    values[slot] = value
                    count++
                    return
                }
                if (hashes[slot] == hash && stored == key) {
                    values[slot] = value
                    return
                }
                slot = (slot + 1) and mask
            }
        }

        fun clear() {
            keys.fill(null)
            values.fill(null)
            count = 0
        }

        private fun spread(hash: Int): Int = hash xor (hash ushr 16)
    }

    private companion object {
        /** Matches [String.hashCode], so a String key and an equal buffer land in the same slot. */
        fun hashOf(text: CharSequence): Int {
            if (text is String) return text.hashCode()
            var hash = 0
            for (index in 0 until text.length) hash = 31 * hash + text[index].code
            return hash
        }
    }
}
