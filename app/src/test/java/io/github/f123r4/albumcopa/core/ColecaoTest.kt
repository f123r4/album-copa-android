package io.github.f123r4.albumcopa.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ColecaoTest {

    @Test fun `ensure nao cria repetida fantasma`() {
        val c = Colecao(mapOf("BRA-7" to 3))
        val r = Colecoes.aplicar(c, listOf(Op("BRA", 7, TipoOp.ENSURE)))
        assertEquals(3, r.colecao.qtd("BRA", 7))
        assertFalse(r.mudancas.single().mudou)
    }

    @Test fun `set define e dec remove ate zero`() {
        var c = Colecoes.aplicar(Colecao(), listOf(Op("ARG", 1, TipoOp.SET, 2))).colecao
        assertEquals(2, c.qtd("ARG", 1))
        c = Colecoes.aplicar(c, listOf(Op("ARG", 1, TipoOp.DEC), Op("ARG", 1, TipoOp.DEC))).colecao
        assertEquals(0, c.qtd("ARG", 1))
        assertTrue("zero não fica guardado", c.counts.isEmpty())
    }

    @Test fun `aplicar nao muda a colecao original`() {
        val original = Colecao()
        Colecoes.aplicar(original, listOf(Op("BRA", 1, TipoOp.ENSURE)))
        assertTrue(original.counts.isEmpty())
    }

    @Test fun `estatisticas gerais e por secao`() {
        val c = Colecao(mapOf("BRA-1" to 1, "BRA-2" to 3, "ARG-5" to 2))
        val st = Colecoes.estatisticas(c)
        assertEquals(3, st.coladas)
        assertEquals(3, st.repetidas)
        assertEquals(996, st.faltantes)

        val bra = Colecoes.estatisticasSecao(c, "BRA")
        assertEquals(2, bra.coladas)
        assertEquals(18, bra.faltam.size)
        assertFalse(bra.completa)
    }

    @Test fun `secao completa`() {
        val c = Colecao((1..20).associate { "POR-$it" to 1 })
        assertTrue(Colecoes.estatisticasSecao(c, "POR").completa)
    }
}
