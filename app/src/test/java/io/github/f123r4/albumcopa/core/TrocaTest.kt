package io.github.f123r4.albumcopa.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrocaTest {

    @Test fun `compacta sequencias`() {
        assertEquals("1-3 7 9 10", Troca.compactar(listOf(1, 2, 3, 7, 9, 10)))
        assertEquals("", Troca.compactar(emptyList()))
    }

    @Test fun `serializar e restaurar devolvem a mesma colecao`() {
        val c = Colecao(mapOf("BRA-1" to 1, "BRA-7" to 2, "ARG-9" to 4, "FWC-3" to 1))
        val texto = Troca.serializar(c)
        assertTrue(texto.contains("ARG: 9x3"))
        val r = Troca.restaurar(texto) as Troca.Leitura.Ok
        assertEquals(c, r.valor)
    }

    @Test fun `restaurar exige FALTAM`() {
        assertTrue(Troca.restaurar("REPETIDAS:\nBRA: 1") is Troca.Leitura.Erro)
    }

    @Test fun `cruzamento acha o que dou e o que recebo`() {
        val minha = Colecao(mapOf("BRA-3" to 2, "BRA-4" to 1))
        val amigo = """
            ⚽ Álbum do amigo
            FALTAM (2):
            BRA: 3 4
            REPETIDAS (1):
            ARG: 5x2
        """.trimIndent()
        val r = (Troca.cruzar(minha, amigo) as Troca.Leitura.Ok).valor
        assertEquals(listOf(Troca.Item("BRA", 3, 1)), r.dou)
        assertEquals(listOf(Troca.Item("ARG", 5, 2)), r.recebo)
    }

    @Test fun `lista ilegivel vira erro e linhas estranhas viram aviso`() {
        assertTrue(Troca.cruzar(Colecao(), "oi, tudo bem?") is Troca.Leitura.Erro)
        val lista = Troca.interpretarLista("FALTAM:\nXYZ: 1\nBRA: 99 2")
        assertEquals(setOf("BRA-2"), lista.faltam)
        assertEquals(2, lista.avisos.size)
    }

    @Test fun `proposta de troca em texto`() {
        val c = Troca.Cruzamento(listOf(Troca.Item("BRA", 3, 1), Troca.Item("BRA", 4, 1)), emptyList(), emptyList())
        val txt = Troca.gerarProposta(c)
        assertTrue(txt.contains("EU TE DOU (2):\nBRA: 3 4"))
        assertTrue(txt.contains("VOCÊ ME DÁ (0):\nnada desta vez"))
    }
}
