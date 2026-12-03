# Álbum Copa 2026 · Android

App Android nativo, em **Kotlin** e **Jetpack Compose**, para controlar as figurinhas do álbum da Copa 2026:
o que já colei, o que falta, as repetidas e as trocas com amigos. São 999 figurinhas, em 48 seleções e 4 seções
especiais.

É a versão nativa de um app web que fiz antes em React. A lógica foi reescrita em Kotlin puro e coberta por
testes, e a interface foi refeita em Compose seguindo o Material 3.

| Álbum | Seleção | Adicionar em lote | Troca |
|---|---|---|---|
| ![Álbum](docs/album.png) | ![Seleção](docs/selecao.png) | ![Confirmação](docs/confirmacao.png) | ![Troca](docs/troca.png) |

## O que o app faz

- **Álbum por grupo**, com busca por sigla, nome ou apelido ("holanda", "eua", "coreia") e filtros de faltantes
  e repetidas. Um toque marca a figurinha; outro toque abre o painel para somar repetidas ou remover.
  As metalizadas aparecem em dourado.
- **Adicionar em lote** digitando ou ditando pelo microfone do teclado. O app entende frases como:
  - `BRA 3 7 12`: números soltos
  - `holanda 3 a 8`: intervalos
  - `alemanha completo menos 5 9`: seleção inteira com exceções
  - `POR falta 1 20`: o inverso, tudo menos as citadas
  - `ARG 7x2`: tenho a 7 e mais 2 repetidas
  - `remover BRA 7`: tira uma

  Antes de gravar, uma tela mostra exatamente o que vai mudar e avisa sobre o que não entendeu,
  sugerindo correções ("argentna" → "quis dizer ARGENTINA?").
- **Troca**: gera a lista FALTAM/REPETIDAS no formato que circula nos grupos de WhatsApp e compartilha pela
  folha de compartilhamento do Android. Ao colar a lista de um amigo, o app cruza com a sua coleção e mostra
  o que você pode dar e o que pode receber, já com a proposta pronta para enviar.
- **Backup**: a própria lista é um backup completo. Colando-a em outro aparelho, a coleção é restaurada.
- Funciona **offline**; os dados ficam no aparelho (DataStore).

## Arquitetura

```
app/src/main/java/io/github/f123r4/albumcopa/
├── core/            Kotlin puro, sem dependência de Android (testado com JUnit)
│   ├── Catalogo.kt      seções, apelidos, busca, sugestão por distância de edição, bandeiras
│   ├── Parser.kt        texto livre → operações (ENSURE / SET / DEC) + avisos
│   ├── Colecao.kt       estado imutável, aplicação de operações, estatísticas
│   └── Troca.kt         lista FALTAM/REPETIDAS, cruzamento, proposta, backup
├── data/
│   └── ColecaoRepository.kt   persistência com Jetpack DataStore
├── ui/
│   ├── AlbumViewModel.kt      fonte única de verdade (StateFlow), grava a cada alteração
│   ├── telas/                 AlbumTela, AdicionarTela, TrocaTela
│   ├── componentes/           Cabecalho (progresso do álbum)
│   └── theme/                 Material 3 com a identidade visual do app
└── MainActivity.kt            Scaffold, navegação por abas, Snackbar
```

- **Fluxo de dados unidirecional:** a UI observa o `StateFlow` do ViewModel com `collectAsStateWithLifecycle`
  e chama ações; o ViewModel atualiza o estado e grava no DataStore.
- **Regras de negócio fora da UI:** o pacote `core` não importa nada de Android, o que permite testá-lo
  com JUnit puro, sem emulador.
- **Imutabilidade:** cada alteração produz uma nova `Colecao`, então a tela de confirmação simula as operações
  sem tocar no estado real.
- **Acessibilidade:** cada figurinha tem descrição e estado para o TalkBack ("BRA 1, metalizada: tenho");
  em tablet ou celular deitado, o conteúdo fica centralizado na largura de um celular.

## Stack

Kotlin 2.5 · Jetpack Compose (BOM 2026.12) · Material 3 · ViewModel + StateFlow · DataStore ·
Android Gradle Plugin 9.5 · Gradle 9.9 · minSdk 26 (Android 8.0) · targetSdk 37 · JUnit 4 · GitHub Actions

## Como rodar

Requisitos: JDK 17 e Android SDK com a plataforma 37.2 (o Android Studio instala sozinho).

```bash
./gradlew testDebugUnitTest   # 34 testes do core e da persistência
./gradlew assembleDebug       # APK em app/build/outputs/apk/debug/
./gradlew installDebug        # instala no aparelho ou emulador conectado
```

Ou abra a pasta no Android Studio e aperte Run.
