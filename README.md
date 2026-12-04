# Mono Launcher

Um launcher Android minimalista: preto absoluto, tipografia monoespaçada, detalhes em pixel art e
nada de ícones coloridos ou menus na sua cara. Feito em **Kotlin + Jetpack Compose**.

## Conceito

- Fundo **#000000** em todas as telas — economia de bateria em telas OLED e zero poluição visual.
- Paleta restrita a preto, branco e quatro cinzas (`#E4E4E7`, `#A1A1AA`, `#71717A`, `#27272A`).
- Relógio grande com dígitos de largura fixa (não tremem ao mudar de minuto).
- Glifo de bateria desenhado em pixel art, feito com `Canvas` (sem imagens).
- Marcador `▸` no item em foco e cursor `>` na busca, no estilo terminal.

## O que já funciona

| Área | Recurso |
| --- | --- |
| Tela inicial | Relógio, data curta em pt-BR, bateria pixel art, até 6 favoritos em texto puro |
| Gaveta de apps | Deslize para cima ou toque em `> buscar`; lista completa via `PackageManager` |
| Busca | Filtro instantâneo, Enter abre o primeiro resultado |
| Calculadora | Comece com `=` ou `?` — ex.: `= 12*8+1` (Enter copia o resultado) |
| Comandos | `/config`, `/foco`, `/ocultos`, `/reset` |
| Gestos | Cima: gaveta · Baixo: notificações ou foco · Esquerda/direita: atalhos · Duplo toque: bloqueio ou foco |
| Menu de app | Toque longo: favoritar, renomear, ocultar, marcar como distração, informações, desinstalar |
| Modo foco | Esconde os apps que você marcar como distração |
| Configurações | Tudo acima é ajustável e salvo localmente com DataStore |

## Como compilar

Requisitos: **JDK 17** e **Android SDK** (API 35). No Android Studio basta abrir a pasta e rodar.

Pelo terminal:

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
./gradlew assembleDebug      # APK de teste (~9,9 MB)
./gradlew assembleRelease    # APK leve, comprimido (~1,2 MB)
```

O APK sai em:

```
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/app-release.apk
```

## Como baixar o APK pronto

1. Abra a aba **Releases** do repositório.
2. Baixe `app-release.apk` (versão leve, ~1,2 MB) — ou `app-debug.apk` (~9,9 MB) se quiser a de teste.
3. Autorize a instalação de fontes desconhecidas quando o Android pedir.

> O APK é assinado com a chave de debug (uso pessoal). Ele instala normalmente, mas não é aceito na Play Store.

## Como definir como tela inicial

1. Instale o APK no celular (permita "instalar de fontes desconhecidas" para o app de arquivos).
2. Toque em **Abrir** ou procure "Mono Launcher" na gaveta.
3. O Android pergunta qual app usar como tela inicial — escolha **Mono Launcher** → **Sempre**.
4. Se não perguntar: **Configurações → Apps → App padrão → Tela inicial → Mono Launcher**.

## Limitações conhecidas

- **Bloqueio por duplo toque** usa um serviço de acessibilidade opcional. Ative em
  **Configurações do app → Bloqueio de tela**; sem ele, o duplo toque alterna o modo foco.
- **Gesto para baixo** abre as notificações via `StatusBarManager` por reflexão. Em algumas ROMs
  (MIUI, One UI muito modificada) isso é bloqueado — o app avisa e não quebra.
- Apps ocultos continuam acessíveis pela busca exata do nome ou por `/ocultos`.
- Não é possível "congelar" apps sem root; ocultar é só visual.

## Estrutura

```
app/src/main/java/com/monolauncher/app/
├── MainActivity.kt          # entrada, edge-to-edge
├── MonoRoot.kt              # navegação entre home, busca e configurações
├── LauncherViewModel.kt     # estado + busca + comandos
├── data/                    # PackageManager e DataStore
├── model/                   # AppEntry
├── service/                 # AccessibilityService opcional (bloqueio)
├── ui/                      # Home, Drawer, Settings, tema e componentes pixel
└── util/                    # matemática, gestos, StatusBarManager
```

## Licença

Uso pessoal e livre. Feito para quem gosta de silêncio visual.
