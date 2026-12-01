# Publicação na Google Play — passo a passo

Complementa `docs/play-store/ficha-da-loja.md` (textos e respostas) e `docs/QA.md` (testes antes de cada envio).

## 1. Uma vez só

### 1.1 Chave de upload

A Google Play assina o app com a chave dela (Play App Signing); você assina cada envio com a **chave de upload**.

```bash
mkdir -p ../chaves
keytool -genkeypair -v -keystore ../chaves/scan-app-upload.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
cp keystore.properties.example keystore.properties   # preencha senhas e caminho
```

- `keystore.properties` e o `.jks` **não vão para o Git** (o `.gitignore` já ignora). Guarde os dois e as senhas num
  gerenciador de senhas ou num backup fora do computador.
- Perdeu a chave de upload? Dá para pedir a troca na Play Console (com Play App Signing ativado), mas leva dias.

### 1.2 Política de privacidade (GitHub Pages)

1. No GitHub: **Settings → Pages → Build and deployment → Source: Deploy from a branch**.
2. Branch `main`, pasta `/docs`, **Save**.
3. Em alguns minutos a página abre em https://tmvinicius.github.io/scanner-app/privacidade.html — confira antes de
   enviar o app, porque a tela Configurações já aponta para esse endereço.

### 1.3 Conta e app na Play Console

1. Crie a conta de desenvolvedor (taxa única de US$ 25) e conclua a verificação de identidade.
2. **Criar app**: nome, idioma pt-BR, app, gratuito; aceite as declarações.
3. Preencha **Ficha da loja principal** e **Conteúdo do app** com `docs/play-store/ficha-da-loja.md`.
4. Em **Configuração → Integridade do app**, mantenha a Play App Signing ativada (padrão para apps novos).

## 2. A cada versão

1. Suba `versionCode` (sempre +1) e, se for o caso, `versionName` em `app/build.gradle.kts`.
2. CI verde na `main` (aba Actions) e checklist de `docs/QA.md` feito com o build de release.
3. Gere o pacote assinado:
   ```bash
   ./gradlew bundleRelease
   # app/build/outputs/bundle/release/app-release.aab
   ```
4. Play Console → teste (interno, fechado ou produção) → **Criar nova versão** → envie o `.aab` → notas da versão.

## 3. Caminho até a produção (conta pessoal nova)

| Etapa | O que fazer | Duração |
| --- | --- | --- |
| Teste interno | Até 100 pessoas por e-mail, sem revisão do Google. Use para validar o AAB e o fluxo completo | Minutos |
| Teste fechado | **Pelo menos 12 testadores inscritos por 14 dias seguidos** (recrute 15 a 20: se alguém sair, a contagem recomeça). Peça que usem o app de verdade e deem retorno | 14 dias ou mais |
| Pedido de produção | Na Play Console, responda o questionário sobre o teste fechado e envie para revisão | Alguns dias |
| Produção | Lançamento gradual (ex.: 20% → 100%) e acompanhamento no Android Vitals | — |

## 4. Uma vez por ano

A Google Play eleva o `targetSdk` mínimo todo ano (normalmente até agosto). Suba `targetSdk` em
`app/build.gradle.kts`, revise as mudanças de comportamento da nova versão do Android, rode o CI e o QA e publique
uma atualização.
