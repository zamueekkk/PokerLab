package com.pokerlab

import kotlin.math.abs

/**
 * Matemática pura (sin Compose) detrás de varias gráficas, para poder probarla.
 *
 * Definiciones (v_i = valor firmado de la barra i, p.ej. resultado observado en bb):
 *   net      = Σ v_i                      resultado NETO de las barras mostradas (signo conservado)
 *   pos      = Σ max(v_i, 0)              contribución positiva (ganancias)
 *   neg      = Σ min(v_i, 0)              contribución negativa (pérdidas, ≤ 0)
 *   absTotal = Σ |v_i| = pos − neg        MAGNITUD absoluta; NO es un resultado financiero
 *   cumShare_k = Σ_{i≤k} |v_i| / absTotal  % acumulado de la magnitud absoluta (línea del Pareto)
 * El Pareto clásico es un acumulado de magnitudes; con signos mezclados la línea solo mide "cuánto del
 * movimiento total (ganando + perdiendo) explican las primeras barras", nunca el neto.
 */
class ParetoStats(val net: Double, val pos: Double, val neg: Double, val absTotal: Double, val cumShare: List<Double>)

fun paretoStats(v: List<Double>): ParetoStats {
    val f = v.filter { it.isFinite() }
    val abs = f.sumOf { abs(it) }
    var c = 0.0
    val cum = f.map { c += abs(it); if (abs > 0) c / abs else 0.0 }
    return ParetoStats(f.sum(), f.filter { it > 0 }.sum(), f.filter { it < 0 }.sum(), abs, cum)
}

/**
 * Histograma de un resultado continuo con intervalos de anchura DESIGUAL.
 *  - Intervalos interiores [e_k, e_{k+1}): DENSIDAD = (% de manos) / anchura → unidades "% de manos por bb";
 *    son comparables entre sí aunque tengan anchuras distintas.
 *  - Colas abiertas (< e_0 y ≥ e_último) y el átomo de ancho ~0 [atomLo, atomHi): son MASA (% de manos).
 *    No tienen una anchura finita comparable, por eso NO se mezclan con la densidad: se devuelven aparte.
 * Los valores no finitos se excluyen (n cuenta solo los finitos).
 */
class HistParts(
    val n: Int,
    val labels: List<String>, val density: List<Double>, val widths: List<Double>,
    val tailLoPct: Double, val tailHiPct: Double, val atomPct: Double?
)

fun partitionHistogram(values: List<Double>, edges: List<Double>, atomLo: Double? = null, atomHi: Double? = null, fmt: (Double) -> String = { fmtTick(it) }): HistParts {
    val xs = values.filter { it.isFinite() }
    val n = xs.size
    val pct = { c: Int -> if (n > 0) 100.0 * c / n else 0.0 }
    val labels = ArrayList<String>(); val dens = ArrayList<Double>(); val widths = ArrayList<Double>()
    for (k in 0 until edges.size - 1) {
        val a = edges[k]; val b = edges[k + 1]
        if (atomLo != null && atomHi != null && a == atomLo && b == atomHi) continue
        val c = xs.count { it >= a && it < b }
        labels.add(fmt(a) + "/" + fmt(b)); widths.add(b - a); dens.add(pct(c) / (b - a))
    }
    val atom = if (atomLo != null && atomHi != null) pct(xs.count { it >= atomLo && it < atomHi }) else null
    return HistParts(n, labels, dens, widths, pct(xs.count { it < edges.first() }), pct(xs.count { it >= edges.last() }), atom)
}
