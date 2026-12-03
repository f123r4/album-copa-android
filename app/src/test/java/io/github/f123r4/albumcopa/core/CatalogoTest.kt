package io.github.f123r4.albumcopa.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogoTest {

    @Test fun `album tem 999 figurinhas em 52 secoes`() {
        assertEquals(999, Catalogo.TOTAL)
        assertEquals(52, Catalogo.SECOES.size)
        assertEquals(48, Catalogo.SECOES.count { it.tam == 20 })
    }

    @Test fun `codigos sao unicos`() {
        assertEquals(Catalogo.SECOES.size, Catalogo.SECOES.map { it.code }.toSet().size)
    }

    @Test fun `metalizadas - escudo das selecoes e todas as especiais marcadas`() {
        assertTrue(Catalogo.ehFoil("BRA", 1))
        assertFalse(Catalogo.ehFoil("BRA", 2))
        assertTrue(Catalogo.ehFoil("FWC", 13))
        assertFalse(Catalogo.ehFoil("CC", 1))
    }

    @Test fun `resolve apelidos sem acento e sem maiusculas`() {
        assertEquals("NED", Catalogo.resolverSecao("Holanda"))
        assertEquals("CIV", Catalogo.resolverSecao("costa do marfim"))
        assertEquals("BRA", Catalogo.resolverSecao("BRA"))
        assertEquals("SUI", Catalogo.resolverSecao("Suíça"))
        assertNull(Catalogo.resolverSecao("narnia"))
    }

    @Test fun `busca por pedaco de nome ou sigla`() {
        assertTrue(Catalogo.combinaBusca("NED", "hol"))
        assertTrue(Catalogo.combinaBusca("GER", "alem"))
        assertTrue(Catalogo.combinaBusca("BRA", ""))
        assertFalse(Catalogo.combinaBusca("BRA", "argentina"))
    }

    @Test fun `sugere secao para erro de digitacao`() {
        assertEquals("ARG", Catalogo.sugerirSecao("argentna")?.code)
        assertNull(Catalogo.sugerirSecao("xy"))
    }

    @Test fun `bandeiras por codigo FIFA`() {
        assertEquals("🇧🇷", Catalogo.bandeira("BRA"))
        assertEquals("🇩🇪", Catalogo.bandeira("GER"))
        assertEquals("🏆", Catalogo.bandeira("FWC"))
    }
}
