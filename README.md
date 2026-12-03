# Buffet Tropical + Monteiro Eventos — ERP ADM 4.0

Dois aplicativos web instaláveis (PWA) para **gestão administrativa, financeira e fiscal**.

## Links (após ativar GitHub Pages)

- Portal: https://vitorhugomonteirodeoliveiravit-commits.github.io/gestao-buffet-monteiro/
- Buffet Tropical: https://vitorhugomonteirodeoliveiravit-commits.github.io/gestao-buffet-monteiro/buffet/
- Monteiro Eventos: https://vitorhugomonteirodeoliveiravit-commits.github.io/gestao-buffet-monteiro/monteiro/

Os links só funcionarão após ativar o GitHub Pages.

## Publicar

1. Vá em **Settings > Pages** neste repositório.
2. Escolha **Build and deployment > Deploy from a branch**.
3. Branch **main** e pasta **/(root)**.
4. Pressione **Save**. Quando a implantação estiver concluída, confira o endereço HTTPS na mesma tela.

## Instalar

- **Android / Chrome:** abra o link do aplicativo e toque em **⋮ > Instalar aplicativo** (ou **Adicionar à tela inicial**).
- **Windows / Chrome ou Edge:** abra o link e use a opção de **Instalar aplicativo**.
- Abra e instale cada aplicativo separadamente, em seus respectivos links.

## Recursos

Gestão de receitas e despesas, notas fiscais de entrada e saída (registro, não emissão oficial), contas a pagar e a receber, limite de faturamento MEI, eventos, clientes, fornecedores, contratos, equipe, estoque, tarefas, relatórios CSV e backup JSON.

## Segurança importante

O código do GitHub Pages é público. Os dados ficam **armazenados localmente no navegador**, não enviados a este repositório. Não há servidor ou sincronização em nuvem, login por usuário, proteção por senha ou backup automático. Em computadores compartilhados, evite dados sensíveis. **Nunca envie backups, XML/PDF de notas reais, extratos, dados de clientes ou senhas ao repositório.**

Se as duas marcas compartilham CNPJ, configure o mesmo CNPJ e utilize os dois aplicativos na mesma origem e navegador para consolidar a informação localmente. Dados de dispositivos diferentes não são consolidados.

Os limites de MEI são configuráveis e devem ser conferidos com a legislação aplicável ao período e ao CNPJ.

Versão ADM 4.0 • 03/12/2026


## Aplicativos nativos para instalar sem GitHub Pages

O projeto também possui código para gerar **dois APKs Android** e **dois instaladores Windows (.exe)**. São aplicativos separados por marca e usam a interface administrativa v4 como conteúdo interno. O GitHub Pages não é necessário para executar os aplicativos depois da instalação.

### Como obter os instaladores

1. Abra [Actions > Gerar aplicativos Android e Windows](https://github.com/vitorhugomonteirodeoliveiravit-commits/gestao-buffet-monteiro/actions/workflows/build-installers.yml).
2. Escolha a execução mais recente **concluída com sucesso**.
3. Em **Artifacts**, baixe **Android-APKs** ou **Windows-Instaladores**.
4. Extraia o ZIP; nele haverá dois arquivos, um para cada empresa.
5. No Android, instale o APK correspondente (pode exigir permissão para instalar o arquivo de fonte externa); no Windows, execute o instalador correspondente.
6. Após abrir o aplicativo, entre em **Configurações** para cadastrar CNPJ e fazer backups.

> **Importante:** as primeiras versões Android são compilações de teste com assinatura debug; os EXEs não têm certificado de assinatura de código. Não são versões de produção auditadas. Faça backups periódicos. Os dados de cada dispositivo não são sincronizados, e o acesso aos registros ainda não possui login. Para uso fiscal real, confirme a legislação e os totais com um contador. Notas fiscais são registradas, não emitidas oficialmente.

### Para desenvolvedores

- `android/` — Android Java WebViewAssetLoader com dois product flavors (Buffet e Monteiro) e compartilhamento para exportar arquivos no Android;
- `desktop/` — Electron + electron-builder, gera instaladores NSIS separados para Windows x64;
- `.github/workflows/build-installers.yml` — builds sob demanda e a cada atualização relevante;
- `buffet/` e `monteiro/` — interfaces web usadas pelos aplicativos e pelo GitHub Pages.

## Atualização de cadastros e Drive (v4.1 — 03/12/2026)

- CPF e CNPJ recebem **máscara automática** ao digitar. O CNPJ admite o formato alfanumérico de 14 caracteres, cuja emissão começou em 2026; os dois caracteres verificadores finais precisam ser numéricos. A máscara não consulta a Receita Federal e não garante que o documento exista.
- Campos monetários de notas, financeiro, estoque, eventos, contratos e faturamento anterior usam **formatação R$ 1.234,56** e continuam gravando números para os cálculos. Não misture valores previstos de orçamentos com faturamento efetivo.
- As seções **Notas fiscais** e **Configurações** exibem atalhos para as pastas Google Drive de cada marca: Buffet Tropical usa exclusivamente suas pastas e Monteiro Eventos as suas.
- O botão **Exportar backup desta empresa** gera arquivo JSON apenas da marca selecionada e pode ser restaurado no aplicativo da mesma empresa, preservando os registros da outra marca quando compartilhados no navegador.
- No APK Android, ao exportar o backup ou um anexo, o seletor de documentos do Android pode oferecer **Google Drive** para salvar o arquivo na pasta desejada. Isso exige escolher manualmente a pasta e ter o Drive instalado/autorizado.
- **Ainda não há sincronização automática com Google Drive nem login Google dentro dos aplicativos.** Essa integração exige OAuth/credenciais Google e, para sincronização entre dispositivos com controle de concorrência, um backend apropriado. Os conectores do ChatGPT não são credenciais incorporadas aos apps.

**Proteção:** não inclua backups, notas reais, CPF, extratos ou senhas nos arquivos públicos deste repositório. Faça testes com dados fictícios antes de usar informações empresariais. Os aplicativos móveis ainda são versões de teste, sem assinatura de distribuição definitiva.
