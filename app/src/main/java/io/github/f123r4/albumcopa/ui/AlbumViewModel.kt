package io.github.f123r4.albumcopa.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.f123r4.albumcopa.core.Colecao
import io.github.f123r4.albumcopa.core.Colecoes
import io.github.f123r4.albumcopa.core.Op
import io.github.f123r4.albumcopa.data.ColecaoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Fonte única de verdade da coleção. A UI lê [colecao] e chama as ações; cada
 * alteração atualiza o estado na hora e é gravada no DataStore em seguida.
 */
class AlbumViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ColecaoRepository(app)

    private val _colecao = MutableStateFlow<Colecao?>(null) // null = carregando
    val colecao: StateFlow<Colecao?> = _colecao.asStateFlow()

    init {
        viewModelScope.launch { _colecao.value = repo.colecao.first() }
    }

    private fun alterar(f: (Colecao) -> Colecao) {
        _colecao.update { atual -> atual?.let(f) }
        _colecao.value?.let { nova -> viewModelScope.launch { repo.salvar(nova) } }
    }

    /** Toque numa figurinha que falta: marca como colada. */
    fun marcar(code: String, n: Int) = alterar { it.comQuantidade(code, n, maxOf(1, it.qtd(code, n))) }

    fun definir(code: String, n: Int, valor: Int) = alterar { it.comQuantidade(code, n, valor) }

    fun aplicar(ops: List<Op>) = alterar { Colecoes.aplicar(it, ops).colecao }

    fun restaurar(nova: Colecao) = alterar { nova }
}
