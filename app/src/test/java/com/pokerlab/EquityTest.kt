package com.pokerlab

import org.junit.Assert.*
import org.junit.Test

class EquityTest {
    private val bd = listOf("2c", "7d", "9h", "3s", "4d").map { CI(it) }.toIntArray()

    @Test fun empate_reparteElBoteAPartesIguales() {
        val r = evMulti(
            listOf("Hero", "Vil"),
            mapOf("Hero" to listOf("As", "Kd"), "Vil" to listOf("Ah", "Kc")),
            mapOf("Hero" to 400.0, "Vil" to 400.0), bd, 1000, 1
        )!!
        assertEquals(400.0, r.share, 1e-9); assertEquals(0.5, r.eq, 1e-9); assertTrue(r.exact)
    }

    @Test fun botesSecundarios_heroSoloGanaLaCapaPrincipal() {
        val r = evMulti(
            listOf("Hero", "B", "C"),
            mapOf("Hero" to listOf("As", "Ah"), "B" to listOf("Ks", "Kd"), "C" to listOf("Qs", "Qd")),
            mapOf("Hero" to 300.0, "B" to 600.0, "C" to 1000.0), bd, 1000, 1
        )!!
        // Capa 1 (hasta 300): 900 entre los tres, la gana Hero (AA). Capa 2 (300→600) solo B y C; capa 3 (600→1000) solo C: Hero no es elegible.
        assertEquals(900.0, r.share, 1e-9)
    }

    @Test fun evh_esDeterminista_yMarcaEqDone() {
        val h1 = Fx.one(Fx.A_SHOVE_PARTIAL_CALL); val h2 = Fx.one(Fx.A_SHOVE_PARTIAL_CALL)
        val r1 = evh(h1)!!; val r2 = evh(h2)!!
        assertTrue(h1.eqDone); assertEquals(r1.e, r2.e, 0.0); assertEquals(r1.ev, r2.ev, 0.0)
        assertTrue("AA vs KK preflop ≈ 82%", r1.e in 0.78..0.86)
        // EV en bb: (share - comprometido) / bb con comprometido = 400 tras la devolución
        assertEquals((800.0 * r1.e - 400.0) / 100.0, r1.ev, 1e-6)
    }
}
