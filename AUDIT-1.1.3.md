# UtilsTools 1.1.3 — Auditoria de alterações

## Escopo

Somente o novo módulo Shulker Preview, o registro de seu Mixin, metadados, traduções e documentação. A base é o código-fonte 1.1.2 fornecido na conversa.

## Arquivos adicionados

- `modules/shulkerpreview/ShulkerPreviewModule.java`: registra o tooltip, remove somente as linhas de resumo vanilla do conteúdo da Shulker e adiciona a contagem localizada de pilhas ocupadas.
- `modules/shulkerpreview/ShulkerPreviewTooltipData.java`: carrega a referência imutável ao componente `ItemContainerContents`.
- `modules/shulkerpreview/ShulkerPreviewClientTooltip.java`: desenha a grade 9×3, usa o painel DarkGUIs já existente e desenha ícones e decorações vanilla.
- `mixin/ItemStackTooltipMixin.java`: injeta no início de `ItemStack.getTooltipImage` e só retorna o componente customizado quando o stack é uma Shulker Box.

## Arquivos modificados

- `UtilsToolsClient.java`: inicializa o módulo uma vez no início do cliente.
- `utilstools.mixins.json`: adiciona somente `ItemStackTooltipMixin`; os nove mixins anteriores permanecem listados sem alterações.
- `pt_br.json` e `en_us.json`: três chaves de texto para singular, plural e caixa vazia.
- `gradle.properties`: versão `1.1.2` → `1.1.3`.
- `fabric.mod.json`, `README.md` e `DARKGUIS-ASSETS.md`: descrição e documentação atualizadas.
- `build.bat`: título e nome esperado do JAR ajustados para `1.1.3`.

## Preservação / segurança

- Nenhum item, componente de dados ou conteúdo de Shulker é alterado. O preview é somente leitura.
- Nenhuma operação de inventário, rede, clique, abertura ou extração de itens foi adicionada.
- Nenhuma chave ou seção de configuração foi criada.
- Nenhum log de diagnóstico foi adicionado.
- Nenhuma textura ou sprite existente foi alterado. Foi adicionado um recorte 176×76 px derivado do painel DarkGUIs de Shulker que já estava incluído na 1.1.2, armazenado no namespace `utilstools` para não depender de overrides vanilla externos. O arquivo original e todos os demais PNGs existentes permanecem byte a byte iguais.
- Nenhum código de Freecam/Direction HUD foi adicionado.
- Os módulos existentes não foram editados fora do ponto de inicialização do novo módulo.

## Verificações estáticas realizadas

- JSON de `fabric.mod.json`, `utilstools.mixins.json`, `pt_br.json` e `en_us.json` validado.
- Verificado que há 10 mixins na lista e que os 9 nomes anteriores foram preservados.
- Verificado que o painel original mede 256×256 px e que o novo recorte independente mede 176×76 px, com grade 9×3.
- Verificado que as dependências e versões Minecraft/Fabric não foram alteradas.
- Verificado que a versão mudou de `1.1.2` para `1.1.3`, conforme a regra de versionamento.

## Limitação de validação

A compilação Gradle/JDK e o teste visual dentro do Minecraft não foram executados neste ambiente. Portanto, a auditoria estática não é apresentada como build aprovado. A primeira validação em jogo deve confirmar o alinhamento dos slots e a renderização do tooltip em inventário normal e criativo.
