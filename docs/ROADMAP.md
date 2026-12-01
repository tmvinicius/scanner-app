# Roadmap de desenvolvimento — Scan App (v1)

Este documento divide a v1 em **módulos de desenvolvimento** (etapas), na ordem em que devem ser executados.
Ele complementa o `AGENTS.md` (regras e decisões fixas) e o plano do produto. "Módulo" aqui é uma **etapa de trabalho**,
não um módulo Gradle: o projeto continua com um único módulo `app`, como manda a arquitetura.

## Prioridades

| Prioridade | Significado |
| --- | --- |
| **P0** | Caminho crítico da v1: sem isso o app não cumpre o fluxo Escanear → PDF → Compartilhar |
| **P1** | Necessário para publicar na Google Play, mas não bloqueia o fluxo principal |
| **P2/P3** | Pós-v1 (backlog). Não implementar sem pedido explícito |

## Visão geral

| # | Módulo | Prioridade | Depende de | Estimativa | Status |
| --- | --- | --- | --- | --- | --- |
| M0 | Fundação: higiene do repositório, Hilt/KSP, tema e identidade | P0 | — | 1 dia | ✅ Concluído |
| M1 | Base de UI: navegação, telas e componentes | P0 | M0 | 2–3 dias | ✅ Concluído |
| M2 | Domínio e dados locais (Room, arquivos, DataStore, Hilt) | P0 | M0 | 4–5 dias | ✅ Concluído |
| M3 | Scanner (ML Kit) e fluxo "salvar escaneamento" | P0 | M2 | 3–4 dias | ✅ Concluído |
| M4 | Tela Documento: prévia, compartilhar, salvar, abrir, renomear, excluir | P0 | M1, M3 | 4–5 dias | ✅ Concluído |
| M5 | Configurações: tema, padrão de nome, privacidade, versão | P1 | M1, M2 | 2 dias | ✅ Concluído |
| M6 | Qualidade: acessibilidade, testes, lint, R8, desempenho | P1 | M4, M5 | 3 dias | 🔶 Falta o CI verde (correção no M7) e o QA manual |
| M7 | Release e Google Play | P1 | M6 | 3 semanas (teste fechado) | 🔶 Código e textos prontos; falta a parte na Play Console |
| — | Backlog pós-v1 (v1.1 → v2.0) | P2/P3 | v1 publicada | — | ⬜ |

As estimativas consideram uma pessoa em tempo integral e somam ~4 semanas de código (M0–M6), em linha com o plano.
M1 e M2 podem andar em paralelo; M7 não pode ser acelerado (exigências da Google Play), então **recrute os testadores
durante o M4**.

---

## M0 — Fundação do projeto · P0 · ✅

**Objetivo:** partir do projeto gerado pelo Android Studio (já em Gradle) e deixá-lo limpo, com a identidade do app
e a infraestrutura que todos os outros módulos usam, seguindo o `AGENTS.md`.

Já feito no commit `refact: refact project`:

- [x] Projeto Android com Gradle Kotlin DSL, catálogo de versões, Gradle Wrapper 9.6.0 e AGP 9.4.1
- [x] Módulo `app` com Compose + Material 3, `compileSdk 37`, `minSdk 24`

Entregue neste módulo:

- [x] Higiene do repositório: remover o `pom.xml`; tirar do Git `.gradle/`, `local.properties` e os arquivos da IDE (`.idea/`, inclusive o `misc.xml` que ainda apontava para o Maven); `.gitignore` para Android
- [x] Kotlin 2.4.21 (no lugar do 2.2.10 embutido no AGP), KSP 2.3.12 e Hilt 2.60.1 no catálogo
- [x] `targetSdk 36` (era 37 no modelo) e `versionName 0.1.0`
- [x] `ScannerApp` (`@HiltAndroidApp`) e `MainActivity` (`@AndroidEntryPoint`)
- [x] `ScannerTheme`: cores dinâmicas no Android 12+ e paleta azul-petróleo própria (claro/escuro); tema roxo do modelo removido
- [x] Tela inicial provisória: estado vazio + Extended FAB "Escanear" (ainda sem ação), com `contentDescription` e previews claro/escuro
- [x] Textos em pt-BR no `strings.xml`; nome provisório "Scan App"
- [x] Manifesto **sem nenhuma permissão**; `allowBackup=false` (regras de backup de exemplo removidas)
- [x] Testes de exemplo trocados por testes de UI da tela inicial; MockK e coroutines-test prontos para os unitários

Fica para depois:

- Splash screen (SplashScreen API) → M1
- Ícone próprio (hoje é o robô padrão do Android Studio) → M7

**Critério de aceite:** `./gradlew assembleDebug test lint connectedAndroidTest` passa e o app abre no emulador
mostrando o estado vazio.

> O `.gitignore` novo ficou de fora dos commits do M0, e por isso `.gradle/`, `.idea/` e `local.properties` voltaram ao
> repositório; o M1 corrige isso (commit `chore`).

---

## M1 — Base de UI: navegação, telas e componentes · P0 · ✅

**Objetivo:** estrutura de telas pronta para receber os dados, sem lógica de negócio.

- [x] `navigation-compose` com rotas tipadas (`@Serializable`) em `ui/navigation/`: `HomeDestination`, `DocumentDestination(documentId)`, `SettingsDestination`
- [x] `ScannerNavHost` chamado pela `MainActivity`
- [x] Splash screen com a SplashScreen API (fundo azul-petróleo; ícone ainda é o provisório)
- [x] `HomeScreen` com `TopAppBar` (botão Configurações) e lista de documentos recebendo `HomeUiState`; estado vazio quando a lista está vazia
- [x] `HomeViewModel` com `StateFlow<HomeUiState>`, usando os documentos de exemplo (`ui/sample/SampleDocuments`) até o M2
- [x] `DocumentListItem` em `ui/components/` (miniatura provisória, nome, data e tamanho no formato do aparelho) e `BackTopAppBar` para as telas internas
- [x] `DocumentScreen` + `DocumentViewModel` (lê o `documentId` da rota) e `SettingsScreen`, como esqueletos navegáveis
- [x] `@Preview` claro/escuro em toda tela e componente novo
- [x] Testes unitários: `HomeViewModel` (mais recentes primeiro) e `DocumentViewModel` (id conhecido, desconhecido, ausente)
- [x] Testes de UI: tela inicial (vazia e com lista, cliques) e navegação ponta a ponta com a `MainActivity`

Ajustes de escopo em relação ao plano inicial:

- O menu rápido da lista (compartilhar, renomear, excluir) foi para o **M4**, junto com as ações que ele dispara, para não
  existir menu sem função.
- Eventos únicos por `Channel` entram quando houver o primeiro evento real (mensagem de erro do scanner no **M3**).

**Critério de aceite:** `./gradlew assembleDebug test lint connectedAndroidTest` passa; no app dá para navegar
Início → Documento → voltar e Início → Configurações → voltar.

> Os testes unitários do M1 (`app/src/test`) e este roadmap ficaram fora dos commits; voltaram no M2.

---

## M2 — Domínio e dados locais · P0 · ✅

**Objetivo:** guardar e listar documentos com arquivo e registro sempre consistentes.

Domínio (`domain/`, Kotlin puro, sem `android.*`/`androidx.*`):

- [x] Modelos: `Document` (id, nome, caminho, tamanho, criado em, páginas), `ScannedPdf`, `AppSettings` + `ThemeMode`
- [x] `DocumentError` (`NotFound`, `InvalidName`, `Storage`), entregue dentro de `Result`
- [x] `DocumentNaming`: nome padrão `<prefixo>_AAAA-MM-DD_HHMM`, saneamento (caracteres proibidos viram `_`, até 100 caracteres) e sufixo `_2`, `_3` em colisões
- [x] Interfaces em `domain/repository/`: `DocumentRepository`, `SettingsRepository`, `Clock`
- [x] Casos de uso: `ObserveDocuments`, `ObserveDocument`, `SaveScan`, `RenameDocument` (saneia e valida o nome), `DeleteDocument`

Dados (`data/`):

- [x] Room: `DocumentEntity` (caminho único), `DocumentDao` (mais recentes primeiro, como `Flow`), `AppDatabase` v1; schema exportado em `app/schemas/` pelo argumento `room.schemaLocation` do KSP
- [x] `LocalPdfFileStorage` em `filesDir/documentos/`: importar de um URI, renomear, apagar; nunca deixa cópia pela metade
- [x] `DocumentRepositoryImpl`: desfaz o primeiro passo quando o segundo falha (apaga a cópia se o insert falhar, desfaz o renomear do arquivo, devolve o registro se o arquivo não puder ser apagado); escritas serializadas por `Mutex`
- [x] `DataStoreSettingsRepository`: tema e prefixo do nome dos arquivos (o prefixo substitui o "padrão de nome" do plano)
- [x] Hilt (`di/`): `DatabaseModule`, `StorageModule` (pasta de documentos, `ContentResolver`, DataStore), `DataModule` (`@Binds`), `DispatchersModule` (`@IoDispatcher`)

UI:

- [x] `HomeViewModel` e `DocumentViewModel` leem o repositório pelos casos de uso, com estado de carregamento para não piscar o estado vazio; `SampleDocuments` ficou só para previews e testes

Testes:

- [x] Unitários: `DocumentNaming`, `RenameDocument`, `DocumentRepositoryImpl` (sucesso e cada desfazer), `DataStoreSettingsRepository`, `HomeViewModel`, `DocumentViewModel` (com `FakeDocumentRepository` e `MainDispatcherRule`)
- [x] Instrumentados: `DocumentDao` (banco em memória), `LocalPdfFileStorage` (arquivos reais), navegação com Hilt (`HiltTestRunner` + `TestDatabaseModule` em memória)

Fica para depois: o app ainda não cria documentos sozinho (isso é o escaneamento do M3), então a tela inicial mostra o
estado vazio até lá. O tema escolhido só passa a valer quando a tela de Configurações existir (M5).

**Critério de aceite:** `./gradlew assembleDebug test lint connectedAndroidTest` passa; documentos inseridos pelo
teste de navegação aparecem na lista e abrem na tela Documento; renomear e excluir mantêm arquivo e banco juntos
(testes do repositório).

---

## M3 — Scanner ML Kit e fluxo de escaneamento · P0 · ✅

**Objetivo:** tocar em "Escanear", fotografar, recortar e ter o PDF salvo.

- [x] Interface `DocumentScanner` (`scanner/`) e implementação `DocumentScannerLauncher` com `GmsDocumentScanning` (ML Kit Document Scanner 16.0.0)
- [x] Opções da v1: `SCANNER_MODE_BASE`, `setPageLimit(MAX_PAGES)` com `MAX_PAGES = 1`, galeria desativada, saída só em PDF
- [x] `StartIntentSenderForResult` montado pela tela inicial; a `MainActivity` fornece o scanner às telas por `LocalDocumentScanner`
- [x] `ScanOutcome` (escaneado, cancelado, falhou) entregue ao `HomeViewModel`; cancelar volta à tela inicial **sem criar nada**
- [x] Ao confirmar: `SaveScan` copia o PDF e cria o registro; a tela Documento abre direto
- [x] Eventos únicos do `HomeViewModel` por `Channel`: abrir documento e mensagens em snackbar
- [x] Primeiro uso sem o módulo do scanner (`MlKitException.UNAVAILABLE`): "Conecte-se à internet uma vez para ativar o scanner"; outras falhas e falha ao salvar têm mensagem própria
- [x] Manifesto final verificado: o ML Kit traz `INTERNET` e `ACCESS_NETWORK_STATE` pela biblioteca de telemetria do Google (`datatransport`). `INTERNET` é removida com `tools:node="remove"`; `ACCESS_NETWORK_STATE` fica (permissão normal, exigida pelo agendador da biblioteca no Android 14+)
- [x] `ManifestPermissionsTest`: falha se o manifesto final pedir `INTERNET`, câmera ou armazenamento
- [x] Testes unitários do `HomeViewModel` para cada resultado (escaneado, cancelado, módulo indisponível, outra falha, falha ao salvar)
- [x] Testes instrumentados com `FakeDocumentScanner` (`TestScannerModule`): escaneado → PDF copiado e tela Documento aberta; cancelado → nada criado; módulo indisponível → mensagem

**Critério de aceite:** `./gradlew assembleDebug test lint connectedAndroidTest` passa; em aparelho real com Google
Play services, Escanear → foto → confirmar abre a tela Documento com o PDF salvo, **sem a permissão `INTERNET` no app**.

---

## M4 — Tela Documento e ações · P0 · ✅

**Objetivo:** fechar o fluxo principal: compartilhar com no máximo dois toques após abrir o app.

- [x] Miniaturas na lista e prévia na tela Documento: o Coil 3 carrega a primeira página desenhada pelo `PdfRenderer` (`ui/image/PdfPageFetcher`, fora da thread principal, com cache em memória); enquanto carrega aparece o ícone de documento
- [x] `FileProvider` (authority `${applicationId}.fileprovider`, apenas `documentos/` em `res/xml/file_paths.xml`)
- [x] Compartilhar: `ACTION_SEND`, `application/pdf`, `FLAG_GRANT_READ_URI_PERMISSION` + `ClipData`, sempre por `Intent.createChooser` (botão principal da tela Documento)
- [x] Salvar no aparelho: `CreateDocument("application/pdf")` com o nome do documento sugerido + cópia por `ContentResolver.openOutputStream`; o original continua no app
- [x] Abrir em outro app: `ACTION_VIEW` com URI do `FileProvider`; aviso quando nenhum app abre PDF
- [x] Menu rápido no item da lista da Home (compartilhar, renomear, excluir)
- [x] Renomear (diálogo que só salva nome válido) e excluir (sempre com diálogo de confirmação), na tela Documento e no menu rápido; ao excluir na tela Documento, volta para a Home
- [x] Tamanho do arquivo na tela Documento, acima do botão Compartilhar
- [x] Casos de uso `ShareDocument` (URI para compartilhar ou abrir) e `ExportDocument`; `DocumentRepository.contentUri`/`export`
- [x] Testes unitários: `DocumentViewModel` (compartilhar, abrir, exportar, cancelar o seletor, renomear com nome inválido, excluir, falhas), `HomeViewModel` (menu rápido) e repositório (`contentUri`, `export`)
- [x] Testes instrumentados: tela Documento (ações, confirmação de exclusão, nome vazio não salva), menu rápido da Home, FileProvider de verdade (URI, nome do arquivo e conteúdo visíveis para quem recebe; arquivo fora de `documentos/` recusado), exportação de arquivo

**Critério de aceite:** `./gradlew assembleDebug test lint connectedAndroidTest` passa; um PDF escaneado chega ao
WhatsApp/Gmail pelo menu do sistema com o nome certo e pode ser salvo em Downloads.

---

## M5 — Configurações · P1 · ✅

- [x] Tema: seguir o sistema / claro / escuro (DataStore → `MainViewModel` → `ScannerTheme(darkTheme = …)`); a splash screen fica na tela até a preferência ser lida, para o app não abrir no tema errado; ícones das barras do sistema acompanham o tema do app
- [x] Nome dos arquivos: o usuário escolhe o começo do nome, com prévia do nome que o próximo PDF vai receber (`Contrato_2026-12-03_1015.pdf`); vazio volta para "Documento"
- [x] Política de privacidade: resumo dentro do app (funciona sem internet) e botão "Ver política completa" no navegador quando `privacy_policy_url` (strings.xml) for preenchida no M7; o app continua sem permissão `INTERNET`
- [x] Versão do app (`BuildConfig.VERSION_NAME`)
- [x] Casos de uso `ObserveSettings`, `SetThemeMode`, `SetFileNamePrefix` (falhas de gravação viram mensagem, nunca são engolidas)
- [x] Testes unitários: `SettingsViewModel` (carregamento, tema, prefixo saneado e vazio, falha ao salvar) e `MainViewModel` (tema e espera pela preferência)
- [x] Testes de UI da tela Configurações (tema marcado, prévia do nome, versão, diálogo de prefixo, política com e sem link)

**Critério de aceite:** `./gradlew assembleDebug test lint connectedAndroidTest` passa; trocar o tema muda o app na
hora e continua valendo ao reabrir; o próximo PDF escaneado usa o novo começo de nome.

---

## M6 — Qualidade · P1 · 🔶

- [x] **CI** (`.github/workflows/android.yml`): a cada push na `main` e em pull requests roda testes unitários, lint, `assembleDebug` e `assembleRelease` (R8) e, num emulador, os testes instrumentados; relatórios ficam como artefatos da execução
- [x] CI falha se aparecer de novo uma pasta `scanner_app/scanner_app` (aconteceu nos testes unitários no M3 e nos instrumentados no M5)
- [x] **Acessibilidade automática**: `AccessibilityChecksTest` passa o Accessibility Test Framework do Google nas telas Início (vazia e com lista), Documento e Configurações, nos temas claro e escuro (alvo de toque, contraste, rótulos)
- [x] Ajustes de acessibilidade: itens da lista anunciam "abrir o documento"; a prévia da tela Documento tem descrição; títulos de seção das Configurações são cabeçalhos (navegação do TalkBack); ações da tela Documento em largura total, sem cortar o texto com fonte grande
- [x] Revisado: nenhum texto fixo no código Compose (tudo em `strings.xml`); todo ícone clicável com `contentDescription`
- [x] Tamanho dos PDFs: o ML Kit não oferece ajuste de qualidade; o tamanho aparece na lista e na tela Documento e entra no checklist manual
- [x] Checklist de QA manual em `docs/QA.md`: Android 7 (API 24), 12+ e 16 (API 36), build de release com R8, TalkBack, fonte grande, primeiro uso sem internet, privacidade
- [x] Corrigido: cópia duplicada dos testes instrumentados em `androidTest/.../scanner_app/scanner_app` (o `ScannerNavigationTest` da pasta certa ainda usava um texto removido no M5)

- [x] Primeira execução do CI (commit `5de35bb`) falhou: o AGP 9 obriga os testes instrumentados a usar as mesmas versões do app, e coroutines, `concurrent-futures` e `listenablefuture` estavam abaixo do que as bibliotecas de teste pedem. Corrigido no M7 (versões alinhadas no `app/build.gradle.kts`), junto com o `FakeDocumentScanner` que estava com a classe declarada duas vezes

**Critério de aceite (pendente):** o CI passa verde na `main` (os dois jobs) e o checklist de `docs/QA.md` foi feito
em pelo menos um aparelho real, com o build de release. Quando passar, marque o M6 como ✅.

> Depois do primeiro CI verde, vale ligar `warningsAsErrors` no lint (com os avisos de versão de dependência
> desligados) para que nenhum aviso novo entre sem ser visto.

---

## M7 — Release e Google Play · P1 · 🔶

Código e materiais (prontos):

- [x] Correção do CI: versões de coroutines (BOM 1.11.0) e `concurrent-futures` (1.2.0) alinhadas com as bibliotecas de teste; `listenablefuture` vazio do Guava excluído só do androidTest; `FakeDocumentScanner` com uma classe só
- [x] Assinatura de release lendo `keystore.properties` (fora do Git; modelo em `keystore.properties.example`); sem o arquivo, o release sai sem assinatura (CI)
- [x] Versão 1.0.0 (`versionCode` 1)
- [x] Ícone original: folha com canto dobrado numa moldura de recorte, azul-petróleo, com versão monocromática para os ícones temáticos do Android 13+ e PNGs/WebP para Android 7; o robô do Android Studio saiu
- [x] Política de privacidade em `docs/privacidade.html` (GitHub Pages) e o link dela nas Configurações (`privacy_policy_url`)
- [x] Ficha da loja em `docs/play-store/ficha-da-loja.md`: descrições, notas da versão, categoria, respostas de Segurança dos Dados, classificação indicativa, público-alvo e anúncios
- [x] Ícone 512 × 512 e imagem de destaque 1024 × 500 em `docs/play-store/`
- [x] Passo a passo de publicação em `docs/RELEASE.md` (chave de upload, GitHub Pages, Play Console, testes interno/fechado, produção, revisão anual do `targetSdk`)

Com você (não dá para fazer pelo código):

- [ ] Nome definitivo do app (hoje "Scan App"; os lugares para trocar estão listados na ficha da loja)
- [ ] Ativar o GitHub Pages (`main`, pasta `/docs`) e conferir a página da política
- [ ] Criar a chave de upload e o `keystore.properties`
- [ ] Conta de desenvolvedor (US$ 25) e verificação de identidade
- [ ] Capturas de tela (mínimo 2) tiradas no aparelho com o build de release
- [ ] Teste interno → teste fechado com 15–20 testadores por 14 dias seguidos → pedido de produção

**Critério de aceite:** o app está publicado na Google Play em produção.

---

## Backlog pós-v1 · P2/P3

| Versão | Item | Observação |
| --- | --- | --- |
| v1.1 | Várias páginas por PDF | Basta aumentar `MAX_PAGES` e ajustar a prévia |
| v1.2 | Filtros de imagem | Modo completo do ML Kit (`SCANNER_MODE_FULL`) |
| v1.3 | Importar da galeria | `setGalleryImportAllowed(true)` |
| v2.0 | OCR offline, PDF pesquisável, juntar/dividir, senha | ML Kit Text Recognition |

---

## Decisões pendentes (precisam do dono do projeto)

| Decisão | Situação atual | Por que importa |
| --- | --- | --- |
| `applicationId` definitivo | `br.com.tmvinicius.scanner_app` (escolhido ao gerar o projeto) | **Não pode mudar** depois da primeira publicação na Play |
| `targetSdk` | 36, como pede o `AGENTS.md` (o modelo do Android Studio gerou 37) | 37 também é aceito pela Play, mas exige testar as mudanças de comportamento do Android 17 |
| Nome do app | "Scan App" (provisório) | Precisa ser original para a ficha da loja |
| Backup automático | `allowBackup=false` (nada sai do aparelho) | Com `true`, os PDFs iriam para o backup do Google do usuário e sobreviveriam à troca de aparelho |
| Hospedagem da política de privacidade | Não definida | Obrigatória para publicar |
| Ícone definitivo | Robô padrão do Android Studio | Ficha da loja e identidade visual; não pode lembrar outras marcas |
