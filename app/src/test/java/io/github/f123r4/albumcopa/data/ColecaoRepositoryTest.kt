package io.github.f123r4.albumcopa.data

import io.github.f123r4.albumcopa.core.Colecao
import org.junit.Assert.assertEquals
import org.junit.Test

class ColecaoRepositoryTest {

    @Test fun `codifica e decodifica sem perda`() {
        val c = Colecao(mapOf("BRA-7" to 2, "ARG-1" to 1))
        assertEquals(c, ColecaoRepository.decodificar(ColecaoRepository.codificar(c)))
    }

    @Test fun `texto vazio ou corrompido vira colecao vazia`() {
        assertEquals(Colecao(), ColecaoRepository.decodificar(""))
        assertEquals(Colecao(mapOf("BRA-1" to 1)), ColecaoRepository.decodificar("lixo,BRA-1=1,ARG-2=x,ARG-3=0"))
    }
}
