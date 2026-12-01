# Ficha da Google Play — Scan App

Textos e respostas prontos para copiar na Play Console. O nome "Scan App" ainda é provisório: ao trocar, mude aqui,
em `app/src/main/res/values/strings.xml` (`app_name` e `privacy_policy_text`), em `docs/privacidade.html` e na
imagem de destaque (`docs/play-store/destaque-1024x500.png`).

## Detalhes do app

| Campo | Valor |
| --- | --- |
| Nome do app (até 30 caracteres) | Scan App |
| Idioma padrão | Português (Brasil) – pt-BR |
| App ou jogo | App |
| Gratuito ou pago | Gratuito |
| Categoria | Produtividade |
| E-mail de contato | (o e-mail da sua conta de desenvolvedor) |
| Site | https://github.com/tmvinicius/scanner-app |
| Política de privacidade | https://tmvinicius.github.io/scanner-app/privacidade.html |

### Descrição curta (até 80 caracteres)

```
Fotografe um documento e tenha o PDF pronto para compartilhar. Sem anúncios.
```

### Descrição completa (até 4.000 caracteres)

```
Transforme a foto de um documento em um PDF limpo em poucos segundos — e envie para quem precisar.

Toque em Escanear, aponte a câmera para o papel e pronto: as bordas são encontradas e recortadas automaticamente, a perspectiva é corrigida e o PDF fica salvo no app. Se quiser, ajuste os cantos antes de confirmar.

O QUE VOCÊ PODE FAZER
• Escanear contas, recibos, contratos, documentos pessoais e anotações
• Compartilhar o PDF pelo WhatsApp, Telegram, e-mail, Drive ou qualquer app instalado
• Salvar uma cópia em Downloads ou em outra pasta
• Abrir o PDF no seu leitor preferido
• Renomear e excluir documentos
• Ver a lista de documentos com miniatura, data e tamanho
• Escolher como os arquivos novos são nomeados
• Usar o tema claro, escuro ou o do sistema

PRIVACIDADE DE VERDADE
• Nenhum dado é coletado: sem conta, sem login, sem rastreamento
• Os documentos ficam só no seu aparelho
• O app não tem acesso à internet e não pede permissão de câmera nem de armazenamento — a câmera e o recorte são feitos pelo Google Play services, no próprio aparelho

GRATUITO E SEM ANÚNCIOS
Sem propagandas, sem compras dentro do app.

Precisa de conexão apenas uma vez, no primeiro uso, para o Google Play services baixar o módulo do scanner.
```

### Notas da versão 1.0.0 (até 500 caracteres)

```
Primeira versão: escaneie um documento, gere o PDF e compartilhe, salve, abra, renomeie ou exclua — tudo no aparelho, sem anúncios e sem coleta de dados.
```

## Recursos gráficos

| Recurso | Arquivo / instrução |
| --- | --- |
| Ícone 512 × 512 (PNG, sem transparência) | `docs/play-store/icone-512.png` |
| Imagem de destaque 1024 × 500 | `docs/play-store/destaque-1024x500.png` |
| Capturas de tela de celular (mínimo 2, até 8; 1080 × 1920 ou similar) | Tire no aparelho, com o app em release: 1) lista com alguns documentos; 2) tela Documento com a prévia; 3) menu de compartilhamento aberto; 4) Configurações. Use documentos fictícios (nada pessoal na imagem) |

## Conteúdo do app (seção "Política do app" da Play Console)

| Formulário | Resposta |
| --- | --- |
| Política de privacidade | https://tmvinicius.github.io/scanner-app/privacidade.html |
| Anúncios | Não, o app não contém anúncios |
| Acesso ao app | Todas as funcionalidades estão disponíveis sem restrições (sem login) |
| Classificação do conteúdo (questionário IARC) | Categoria "Utilitários, produtividade, comunicação ou outros"; responda **Não** a violência, sexo, linguagem, drogas, jogos de azar, interação entre usuários, compartilhamento de localização e compras digitais. Resultado esperado: Livre |
| Público-alvo | 13 anos ou mais (o app não é direcionado a crianças; marcar menores de 13 exige cumprir a política Famílias) |
| Apps de notícias | Não |
| Apps de saúde / financeiros / governo | Não |
| Declaração de ID de publicidade | O app **não** usa ID de publicidade |

### Segurança dos dados

| Pergunta | Resposta |
| --- | --- |
| O app coleta ou compartilha algum dos tipos de dados exigidos? | **Não** |
| Os dados são criptografados em trânsito? | Não se aplica (nenhum dado é enviado) |
| Os usuários podem pedir a exclusão dos dados? | Não se aplica (nada é coletado; os documentos ficam no aparelho e são apagados ao excluir o documento ou desinstalar o app) |

Por que "Não" está correto: o app não declara a permissão `INTERNET` (removida do manifesto final, conferido pelo
`ManifestPermissionsTest`), então não consegue enviar nada. A câmera e o recorte rodam no Google Play services, que
segue a política do Google, e a biblioteca de telemetria que o ML Kit inclui não tem acesso à rede pelo app.
Antes de enviar, confira a orientação atual do Google sobre o ML Kit no formulário de Segurança dos Dados
(documentação do ML Kit → "Data disclosure"), porque ela pode mudar.
