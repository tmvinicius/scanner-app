# Checklist de QA manual — Scan App

O que os testes automáticos e o CI (`.github/workflows/android.yml`) **não** cobrem. Rode antes de cada versão enviada
para a Google Play (teste interno, teste fechado e produção) e marque a data no fim.

## Aparelhos

| Versão do Android | Por quê | Aparelho / emulador usado |
| --- | --- | --- |
| 7.0 (API 24) | `minSdk`: menor versão suportada, sem ícone adaptativo nem cores dinâmicas | |
| 12 ou superior (API 31+) | Cores dinâmicas (Material You) e splash screen do sistema | |
| 16 (API 36) | `targetSdk`: comportamento exigido pela Google Play | |

O scanner precisa de **aparelho real ou emulador com Play Store** (o ML Kit roda no Google Play services).

## Build de release (R8)

- [ ] `./gradlew assembleRelease` (ou o AAB do teste interno) instalado no aparelho, não só o debug
- [ ] Fluxo completo no release: escanear → documento abre → compartilhar → salvar → renomear → excluir
- [ ] Abrir as Configurações e trocar o tema no release

## Fluxo principal

- [ ] Primeira abertura: estado vazio com o botão Escanear
- [ ] Escanear → fotografar → confirmar: a tela Documento abre com a prévia
- [ ] Escanear → voltar na câmera: volta para a tela inicial sem criar nada
- [ ] Primeiro uso **sem internet** (aparelho que nunca usou o scanner): aparece "Conecte-se à internet uma vez para ativar o scanner", sem travar
- [ ] Compartilhar no WhatsApp e no Gmail: o arquivo chega com o nome do documento e abre
- [ ] Tamanho de um PDF de uma página: anote aqui (_____ kB) e confira que o WhatsApp envia sem reclamar
- [ ] Salvar no aparelho em Downloads e abrir pelo app Arquivos
- [ ] Abrir em outro app: abre no leitor de PDF; sem leitor instalado, aparece o aviso
- [ ] Renomear pela tela Documento e pelo menu ⋮ da lista; nome com `/` ou `:` vira `_`
- [ ] Excluir sempre pede confirmação; depois da exclusão o documento some da lista

## Acessibilidade

O `AccessibilityChecksTest` já verifica alvo de toque, contraste e rótulos. Falta conferir com uma pessoa usando:

- [ ] **TalkBack** ligado: dá para escanear, abrir um documento, compartilhar e excluir só com o leitor de tela; cada botão é anunciado com nome (ex.: "Mais opções para Contrato", "Renomear")
- [ ] **Fonte no máximo** (Configurações do Android → Tamanho da fonte) e **tamanho de exibição grande**: nenhum texto cortado nas telas Início, Documento e Configurações
- [ ] Tema escuro do app com o sistema claro (e o contrário): textos e ícones das barras do sistema legíveis

## Privacidade (decisões fixas do AGENTS.md)

- [ ] O app não aparece com acesso à internet em Configurações do Android → Apps → Scan App → Permissões (o `ManifestPermissionsTest` também confere)
- [ ] Nenhuma permissão de câmera ou de armazenamento é pedida em nenhum momento

## Registro

| Data | Versão (`versionName`) | Quem testou | Aparelhos | Resultado |
| --- | --- | --- | --- | --- |
| | | | | |
