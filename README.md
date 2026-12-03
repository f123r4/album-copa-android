# Álbum Copa 2026 · Android

Fiz esse app pra controlar meu álbum de figurinhas da Copa 2026: o que já colei, o que falta e as repetidas
pra trocar. Comecei com uma versão web em React e depois reescrevi como app Android nativo, em Kotlin com
Jetpack Compose.

| Álbum | Seleção | Adicionar em lote | Troca |
|---|---|---|---|
| ![Álbum](docs/album.png) | ![Seleção](docs/selecao.png) | ![Confirmação](docs/confirmacao.png) | ![Troca](docs/troca.png) |

## Como surgiu

| Quando | O quê |
|---|---|
| Julho de 2026 (5 a 15/07) | Primeira versão, um app web em React + Firebase que usei durante a Copa pra controlar meu álbum e trocar figurinhas com os amigos ([copa2026-app](https://github.com/f123r4/copa2026-app)) |
| Dezembro de 2026 | Reescrevi como app Android nativo em Kotlin e Jetpack Compose, que é este repositório |

A lógica do álbum (catálogo, leitura do texto digitado, troca e backup) veio da versão web e foi portada
pra Kotlin, agora com testes. A interface foi feita do zero em Compose.

## O que dá pra fazer

O álbum aparece separado por grupo, igual ao de papel. Dá pra buscar a seleção pela sigla ou pelo nome
(funciona "holanda", "eua", "coreia"...) e filtrar só as que faltam ou só as repetidas. Um toque marca a
figurinha e outro toque abre um painel pra somar repetidas ou tirar.

Marcar uma por uma cansa, então tem a aba **Adicionar**, onde você escreve do jeito que falaria:
`BRA 3 7 12`, `holanda 3 a 8`, `alemanha completo menos 5 9`, `ARG 7x2` (a 7 e mais duas repetidas) ou
`remover BRA 7`. Também dá pra ditar pelo microfone do teclado. Antes de salvar, o app mostra o que entendeu
e avisa se alguma coisa não fez sentido, inclusive sugerindo o nome certo quando tem erro de digitação.

Na aba **Troca**, o app monta a lista de faltantes e repetidas no formato que a galera manda no WhatsApp.
Quando um amigo te manda a lista dele, é só colar que o app mostra o que você pode dar e o que pode receber.
Essa mesma lista serve de backup: colando ela em outro celular, a coleção volta inteira.

Tudo fica salvo no próprio celular e funciona sem internet.

## Como o código está organizado

- `core/`: as regras do álbum em Kotlin puro, sem nada de Android. Catálogo das seleções, leitura do texto
  digitado, contagem da coleção e a parte de troca. É onde estão os testes.
- `data/`: salva a coleção no celular usando DataStore.
- `ui/`: o ViewModel, que guarda o estado da coleção num StateFlow, e as telas em Compose com Material 3.

Separei as regras da interface pra conseguir testar tudo com JUnit, sem precisar de emulador. A coleção é
imutável: cada mudança gera uma nova, e isso deixa fácil mostrar a prévia antes de confirmar.

**Tecnologias:** Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, DataStore, JUnit e GitHub Actions.
Roda do Android 8 em diante.

## Rodando o projeto

Precisa do JDK 17 e do Android SDK (o Android Studio já instala tudo). Dá pra abrir a pasta no Android Studio
e apertar Run, ou pelo terminal:

```bash
./gradlew testDebugUnitTest   # roda os testes
./gradlew installDebug        # instala no celular ou emulador conectado
```

Se quiser só testar no celular, o APK está na página de [releases](../../releases).
