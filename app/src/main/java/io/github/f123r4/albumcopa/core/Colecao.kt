package io.github.f123r4.albumcopa.core

/**
 * Estado da coleção. [counts] é esparso: chave "BRA-7" → quantidade; ausente = 0.
 * c = 0 não tenho · c = 1 colada · c ≥ 2 colada + (c − 1) repetidas.
 * Imutável: toda alteração devolve uma nova instância.
 */
data class Colecao(val counts: Map<String, Int> = emptyMap()) {

    fun qtd(code: String, n: Int): Int = counts[chave(code, n)] ?: 0

    fun comQuantidade(code: String, n: Int, valor: Int): Colecao {
        val novo = counts.toMutableMap()
        val k = chave(code, n)
        if (valor <= 0) novo.remove(k) else novo[k] = valor
        return Colecao(novo)
    }

    companion object {
        fun chave(code: String, n: Int) = "$code-$n"
    }
}

enum class TipoOp { ENSURE, SET, DEC }

/** Operação produzida pelo [Parser]: ENSURE garante ≥ 1, SET define o valor, DEC tira uma. */
data class Op(val code: String, val n: Int, val tipo: TipoOp, val valor: Int = 0)

data class Mudanca(val code: String, val n: Int, val antes: Int, val depois: Int) {
    val mudou get() = antes != depois
}

data class ResultadoAplicacao(val colecao: Colecao, val mudancas: List<Mudanca>)

data class Estatisticas(
    val coladas: Int,
    val repetidas: Int,
    val total: Int,
) {
    val faltantes get() = total - coladas
    val pct get() = Math.round(coladas * 100f / total)
}

data class EstatisticasSecao(
    val coladas: Int,
    val repetidas: Int,
    val tam: Int,
    val faltam: List<Int>,
) {
    val completa get() = coladas == tam
}

object Colecoes {

    /**
     * Aplica operações vindas do parser sem mutar a entrada. Itens sem mudança
     * entram no diff (transparência para a tela de confirmação).
     */
    fun aplicar(colecao: Colecao, ops: List<Op>): ResultadoAplicacao {
        val counts = colecao.counts.toMutableMap()
        val mudancas = ops.map { op ->
            val k = Colecao.chave(op.code, op.n)
            val antes = counts[k] ?: 0
            val depois = when (op.tipo) {
                TipoOp.ENSURE -> maxOf(antes, 1)
                TipoOp.SET -> maxOf(0, op.valor)
                TipoOp.DEC -> maxOf(0, antes - 1)
            }
            if (depois == 0) counts.remove(k) else counts[k] = depois
            Mudanca(op.code, op.n, antes, depois)
        }
        return ResultadoAplicacao(Colecao(counts), mudancas)
    }

    fun estatisticas(colecao: Colecao): Estatisticas {
        var coladas = 0
        var repetidas = 0
        for (s in Catalogo.SECOES) for (n in 1..s.tam) {
            val c = colecao.qtd(s.code, n)
            if (c >= 1) coladas++
            if (c >= 2) repetidas += c - 1
        }
        return Estatisticas(coladas, repetidas, Catalogo.TOTAL)
    }

    fun estatisticasSecao(colecao: Colecao, code: String): EstatisticasSecao {
        val s = requireNotNull(Catalogo.secao(code)) { "seção desconhecida: $code" }
        var coladas = 0
        var repetidas = 0
        val faltam = mutableListOf<Int>()
        for (n in 1..s.tam) {
            val c = colecao.qtd(code, n)
            if (c >= 1) coladas++ else faltam += n
            if (c >= 2) repetidas += c - 1
        }
        return EstatisticasSecao(coladas, repetidas, s.tam, faltam)
    }
}
