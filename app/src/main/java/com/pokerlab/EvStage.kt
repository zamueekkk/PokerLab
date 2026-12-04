package com.pokerlab

import java.util.concurrent.ConcurrentHashMap

/** Resultado de EV calculado pero aún NO publicado en `Hand`. `key` = huella de los datos de entrada usados. */
class EvBox(val r: EqRes?, val key: Long)

/**
 * Almacén intermedio de un lote de EV. Las manos se identifican por su `id` (estable y único), NO por la identidad
 * del objeto ni por igualdad estructural (`Hand` no sobrescribe equals/hashCode).
 *  - `unique`: una mano por id (si hubiera duplicados, el cálculo se hace una vez y se aplica a todas las copias).
 *  - `publish()` es todo-o-nada: no publica nada si el lote no está completo, y solo escribe en las manos cuyos datos
 *    de entrada siguen siendo exactamente los usados al calcular (protección ante resultados obsoletos).
 *  - Debe llamarse a `publish()` desde un único hilo (el principal) para que los lectores vean un cambio atómico.
 */
class EvStage(val todo: List<Hand>) {
    val unique: List<Hand> = todo.distinctBy { it.id }
    private val box = ConcurrentHashMap<String, EvBox>()

    val size: Int get() = box.size

    fun put(h: Hand, r: EqRes?) {
        val d = h.evd ?: return
        box[h.id] = EvBox(r, Store.evKey(d))
    }

    fun isComplete(): Boolean = unique.all { box.containsKey(it.id) }

    /** Pares (mano, resultado) ya calculados, una vez por id (para checkpoints de ev.bin). */
    fun entries(): List<Pair<Hand, EqRes?>> = unique.mapNotNull { h -> box[h.id]?.let { h to it.r } }

    /** @return nº de manos actualizadas; 0 si el lote está incompleto. */
    fun publish(): Int {
        if (!isComplete()) return 0
        var k = 0
        for (h in todo) {
            val b = box[h.id] ?: continue
            val d = h.evd ?: continue
            if (Store.evKey(d) != b.key) continue
            h.eq = b.r        // eq antes que eqDone (ambos @Volatile)
            h.eqDone = true
            k++
        }
        return k
    }
}
