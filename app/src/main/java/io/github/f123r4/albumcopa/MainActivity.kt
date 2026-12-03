package io.github.f123r4.albumcopa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.f123r4.albumcopa.core.Colecoes
import io.github.f123r4.albumcopa.ui.AlbumViewModel
import io.github.f123r4.albumcopa.ui.componentes.Cabecalho
import io.github.f123r4.albumcopa.ui.telas.AdicionarTela
import io.github.f123r4.albumcopa.ui.telas.AlbumTela
import io.github.f123r4.albumcopa.ui.telas.TrocaTela
import io.github.f123r4.albumcopa.ui.theme.Cores
import io.github.f123r4.albumcopa.ui.theme.TemaAlbum
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: AlbumViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TemaAlbum { App(viewModel) }
        }
    }
}

private enum class Aba(val icone: String, val rotulo: String) {
    ALBUM("📖", "Álbum"),
    ADICIONAR("➕", "Adicionar"),
    TROCA("🤝", "Troca"),
}

@Composable
private fun App(viewModel: AlbumViewModel) {
    val colecao by viewModel.colecao.collectAsStateWithLifecycle()
    var aba by rememberSaveable { mutableStateOf(Aba.ALBUM) }
    val snackbar = remember { SnackbarHostState() }
    val escopo = rememberCoroutineScope()
    val avisar: (String) -> Unit = { msg ->
        escopo.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(msg)
        }
    }

    val atual = colecao
    Scaffold(
        topBar = { atual?.let { Cabecalho(Colecoes.estatisticas(it)) } },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                Aba.entries.forEach { a ->
                    NavigationBarItem(
                        selected = aba == a,
                        onClick = { aba = a },
                        icon = { Text(a.icone, fontSize = 20.sp) },
                        label = { Text(a.rotulo) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = Cores.Gramado,
                            indicatorColor = Cores.OuroClaro,
                        ),
                    )
                }
            }
        },
        containerColor = Cores.Papel,
    ) { padding ->
        if (atual == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        // em tablet ou celular deitado, a coluna fica com largura de celular, centralizada
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = 640.dp)) {
                when (aba) {
                    Aba.ALBUM -> AlbumTela(atual, viewModel::marcar, viewModel::definir, padding)
                    Aba.ADICIONAR -> AdicionarTela(atual, viewModel::aplicar, avisar, padding)
                    Aba.TROCA -> TrocaTela(atual, viewModel::restaurar, avisar, padding)
                }
            }
        }
    }
}
