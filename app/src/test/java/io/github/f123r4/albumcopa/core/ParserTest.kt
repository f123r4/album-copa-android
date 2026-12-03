package io.github.f123r4.albumcopa.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParserTest {

    private fun ops(texto: String) = Parser.parse(texto).ops
    private fun avisos(texto: String) = Parser.parse(texto).avisos

    @Test fun `numeros soltos garantem a figurinha`() {
        assertEquals(
            listOf(Op("BRA", 3, TipoOp.ENSURE), Op("BRA", 7, TipoOp.ENSURE)),
            ops("BRA 3 7"),
        )
    }

    @Test fun `intervalos com a e com hifen`() {
        assertEquals((3..8).toList(), ops("brasil 3 a 8").map { it.n })
        assertEquals((3..5).toList(), ops("BRA 3-5").map { it.n })
    }

    @Test fun `NxQ define tenho mais Q repetidas`() {
        assertEquals(listOf(Op("ARG", 7, TipoOp.SET, 3)), ops("ARG 7x2"))
        assertEquals(listOf(Op("ARG", 7, TipoOp.SET, 3)), ops("ARG 7 x 2"))
    }

    @Test fun `numero repetido na linha vira repetida`() {
        assertEquals(listOf(Op("BRA", 7, TipoOp.SET, 2)), ops("BRA 7 7"))
    }

    @Test fun `completo menos excecoes`() {
        val r = ops("alemanha completo menos 5 e 9")
        assertEquals(18, r.size)
        assertTrue(r.none { it.n == 5 || it.n == 9 })
    }

    @Test fun `completo sem excecoes marca a secao inteira`() {
        assertEquals(20, ops("POR completo").size)
    }

    @Test fun `falta marca todas menos as citadas`() {
        val r = ops("POR falta 1 20")
        assertEquals(18, r.size)
        assertTrue(r.none { it.n == 1 || it.n == 20 })
    }

    @Test fun `remover gera decremento so na propria linha`() {
        assertEquals(
            listOf(Op("BRA", 7, TipoOp.DEC), Op("ARG", 3, TipoOp.ENSURE)),
            ops("remover BRA 7\nARG 3"),
        )
    }

    @Test fun `varias secoes na mesma linha e numeros por extenso`() {
        assertEquals(
            listOf(Op("BRA", 3, TipoOp.ENSURE), Op("ARG", 2, TipoOp.ENSURE)),
            ops("brasil tres argentina dois"),
        )
    }

    @Test fun `nome composto de tres palavras`() {
        assertEquals(listOf(Op("CIV", 4, TipoOp.ENSURE)), ops("costa do marfim 4"))
    }

    @Test fun `numero fora da secao vira aviso`() {
        assertTrue(ops("BRA 21").isEmpty())
        assertTrue(avisos("BRA 21").single().contains("1 a 20"))
    }

    @Test fun `numeros sem selecao viram aviso`() {
        assertTrue(ops("3 7").isEmpty())
        assertTrue(avisos("3 7").single().startsWith("números sem seleção"))
    }

    @Test fun `palavra desconhecida sugere secao e nao herda a anterior`() {
        val r = Parser.parse("BRA 1 argentna 5")
        assertEquals(listOf(Op("BRA", 1, TipoOp.ENSURE)), r.ops)
        assertTrue(r.avisos.single().contains("ARG"))
    }

    @Test fun `secao nao atravessa a quebra de linha`() {
        val r = Parser.parse("BRA 1\n2")
        assertEquals(listOf(Op("BRA", 1, TipoOp.ENSURE)), r.ops)
        assertEquals(1, r.avisos.size)
    }
}
