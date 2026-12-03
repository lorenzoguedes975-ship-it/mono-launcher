# Mono Launcher — Especificação de Construção

Crie um projeto Android completo e funcional em **Kotlin + Jetpack Compose + Gradle (Kotlin DSL)**
chamado **Mono Launcher**, focado em minimalismo extremo, estética preto e branco (#000000 com
brancos e cinzas) e detalhes discretos em pixel art. Superfície limpa na tela inicial, mas com
profundidade e funcionalidades completas prontas para uso.

O projeto deve ser criado NESTA pasta (raiz = /home/lorenzooliveiraguedes/Documentos/hermes/mono-launcher).

## 0. Requisitos técnicos obrigatórios (para compilar sem erros)

- `namespace` / `applicationId`: `com.monolauncher.app`
- Gradle 8.9 (wrapper), AGP 8.7.3, Kotlin 2.0.21, plugin `org.jetbrains.kotlin.plugin.compose`,
  Compose BOM 2024.09.03, compileSdk 35, targetSdk 35, minSdk 26, JVM target 17.
- Dependências: core-ktx, activity-compose, lifecycle-runtime-compose, compose ui/material3/foundation,
  datastore-preferences. Nada exótico que exija download extra além do Maven Central/Google.
- NÃO baixe fontes externas. Use `FontFamily.Monospace`; desenhe ícones pixel art com `Canvas`
  (retângulos de 1x1 unidade em grade 16x16), nada de assets binários.
- Gere o Gradle wrapper completo (`gradle/wrapper/gradle-wrapper.properties`) apontando para
  Gradle 8.9 (`https://services.gradle.org/distributions/gradle-8.9-bin.zip`). Deixe claro no
  README que `./gradlew assembleDebug` gera `app/build/outputs/apk/debug/app-debug.apk`.
- Assinatura: apenas debug (nenhum keystore no repositório).
- Strings do app em português (pt-BR).

## 1. Identidade Visual e Detalhes em Pixel Art

- Fundo absoluto preto (#000000) em todas as telas (economia em OLED, zero poluição).
- Paleta estritamente: preto #000000, branco #FFFFFF, cinzas #E4E4E7, #A1A1AA, #71717A, #27272A.
  Nenhuma cor vibrante, nenhum ícone colorido de app na tela inicial.
- Tipografia limpa e hierárquica, monoespaçada/pixelada apenas em pontos cirúrgicos:
  - Relógio grande no topo esquerdo (HH:mm) com dígitos de largura tabular (não tremer).
  - Data curta discreta logo abaixo, formato pt-BR curto (ex.: `SEX, 4 DEZ`).
  - Pequeno glifo pixel art 16x16 monocromático no topo (status/bateria/modo foco).
  - Marcador pixelado `▸` ao lado do item selecionado/em foco na lista.
  - Cursor/prefixo de terminal (`>` ou `█`) na barra de busca.

## 2. Tela Inicial Minimalista

- Margens generosas, muito espaço livre em preto.
- Relógio + data no topo esquerdo; glifo pixel discreto no canto superior direito.
- Lista vertical alinhada à esquerda com até 6 apps favoritos em texto puro (sem ícones
  coloridos, sem cards com borda, sem badges). Nome curto, `▸` no item em foco/selecionado.
- Um atalho discreto de busca (texto tipo `>` ou `buscar`) no rodapé, sem botão chamativo.
- Deve parecer simples no primeiro olhar.

## 3. Funcionalidades completas (gestos, busca, menu discreto)

### 3.1 Gaveta de apps + busca universal instantânea
- Deslizar para cima na home (ou tocar no atalho de busca) abre a lista de TODOS os apps via
  `PackageManager` (launchable activities), com foco automático no campo de busca e teclado aberto.
- Filtro em tempo real (nome exibido + nome real do pacote normalizado/accent-insensitive).
- Enter/"Ir" no teclado abre o primeiro resultado imediatamente.
- Comandos na busca:
  - `=` ou `?` no início: resolve expressão matemática simples na hora (parser próprio +
    `BigDecimal`, sem libs) e mostra o resultado como primeiro item; Enter copia o resultado.
  - `/` ou `>` seguido de: `config` (abre configurações), `foco` (alterna modo foco),
    `ocultos` (lista apps ocultos), `reset` (restaura padrões com confirmação).
  - `/` sozinho mostra a lista de comandos disponíveis.

### 3.2 Gestos na home
- Para cima: abre a gaveta/busca.
- Para baixo: ação rápida configurável — expandir painel de notificações via
  `StatusBarManager` por reflexão segura (try/catch, falha silenciosa) OU abrir o modo foco
  (configurável nas settings; padrão = notificações).
- Para esquerda / direita: atalhos rápidos (padrão: Câmera / Telefone; configurável para
  "nenhum" ou escolher app).
- Toque duplo no espaço vazio: bloqueia a tela (via AccessibilityService próprio opcional,
  declarado no manifest, desligado por padrão; fallback = alternar modo foco quando o serviço
  não estiver ativo).

### 3.3 Menu de contexto (toque longo em qualquer app, na home ou na gaveta)
- Fixar / desafixar dos favoritos (limite 6, com aviso ao exceder).
- Renomear o app localmente (nome personalizado persistido).
- Ocultar / reexibir app (ocultos não aparecem na lista normal; abrem via busca exata ou `/ocultos`).
- Abrir Informações do app (`Settings.ACTION_APPLICATION_DETAILS_SETTINGS`).
- Desinstalar (`Intent.ACTION_DELETE`).
- Menu em bottom sheet preto com itens em texto, sem cores.

### 3.4 Modo Foco + Configurações
- Tela de configurações preta e branca, funcional, com:
  - Alternar modo foco (oculta apps de distração marcados individualmente).
  - Mostrar/ocultar data.
  - Mostrar/ocultar glifos pixel art (ícones desenhados).
  - Gerenciar favoritos (lista, remover, reordenar por toque longo? — remover basta).
  - Gerenciar ocultos.
  - Gerenciar nomes personalizados.
  - Ação rápida do gesto para baixo (notificações / foco / nada).
  - Atalhos esquerda/direita (câmera, telefone, app escolhido, nenhum).
  - Restaurar padrões.
- Persistência com `DataStore Preferences` (favoritos como lista ordenada de pacotes,
  ocultos, nomes customizados como JSON ou string delimitada segura, flags booleanas).
- Botão de voltar fecha teclado/sheets, depois volta à home (não sai do launcher).

## 4. AndroidManifest

- `MainActivity` com intent-filter `android.intent.category.HOME` + `DEFAULT`,
  `launchMode="singleTask"`, `exported="true"`, tema preto sem action bar.
- Permissões: `QUERY_ALL_PACKAGES` (necessária em Android 11+ para listar apps),
  `EXPAND_STATUS_BAR` (gesto para baixo), `BIND_ACCESSIBILITY_SERVICE` no serviço de lock
  (declarado, `android:exported="false"`, exigindo `android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"`).
- AccessibilityService próprio mínimo (`LockAccessibilityService`) com `accessibility-service`
  XML declarando `canPerformGestures`/descrição em pt-BR, usado só para `GLOBAL_ACTION_LOCK_SCREEN`
  quando o usuário ativar.
- Suporte a bordas/edge-to-edge: usar `enableEdgeToEdge()` e aplicar insets.

## 5. GitHub Actions + README

- `.github/workflows/build.yml`: roda em push e pull_request, JDK 17 (temurin), setup do
  Gradle (gradle/actions/setup-gradle), `./gradlew assembleDebug`, upload do APK como artifact
  e, em tags `v*`, publica APK em GitHub Release.
- `README.md` em português: conceito visual (preto/branco + pixel art), funcionalidades,
  como compilar localmente (`./gradlew assembleDebug`), como baixar o APK (Releases ou
  Actions → Artifacts), como definir como tela inicial no Android (Configurações → Apps →
  App padrão → Tela inicial), e limitações conhecidas (bloqueio por acessibilidade precisa
  ser ativado manualmente; reflexão do StatusBarManager pode falhar em algumas ROMs).

## 6. Critérios de qualidade

- Código compilável de primeira: sem imports quebrados, sem APIs experimentais não anotadas,
  sem dependências ausentes.
- Arquitetura simples: um pacote `data` (SettingsRepository com DataStore), `model`, `ui`
  (HomeScreen, DrawerScreen/SearchScreen, SettingsScreen, componentes pixel), `util`
  (MathEval, AppRepository/PackageManager wrapper).
- Estado único por tela com `StateFlow`/`collectAsStateWithLifecycle`; sem ViewModel obrigatório
  se um `remember` + repositório funcionar, mas mantenha organizado.
- Nada de logs com dados sensíveis.
- Verifique que TODO arquivo referenciado existe (imports, recursos, themes, xml).
