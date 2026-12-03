package io.github.f123r4.albumcopa.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.f123r4.albumcopa.core.Colecao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "colecao")

/**
 * Guarda a coleção no aparelho com DataStore. O formato é compacto e estável:
 * "BRA-7=2,ARG-1=1" (só as figurinhas que existem).
 */
class ColecaoRepository(private val context: Context) {

    private val chave = stringPreferencesKey("counts_v1")

    val colecao: Flow<Colecao> = context.dataStore.data.map { prefs ->
        decodificar(prefs[chave].orEmpty())
    }

    suspend fun salvar(colecao: Colecao) {
        context.dataStore.edit { it[chave] = codificar(colecao) }
    }

    companion object {
        fun codificar(colecao: Colecao): String =
            colecao.counts.entries.joinToString(",") { (k, v) -> "$k=$v" }

        fun decodificar(texto: String): Colecao = Colecao(
            texto.split(',').mapNotNull { par ->
                val (k, v) = par.split('=').takeIf { it.size == 2 } ?: return@mapNotNull null
                v.toIntOrNull()?.takeIf { it > 0 }?.let { k to it }
            }.toMap()
        )
    }
}
