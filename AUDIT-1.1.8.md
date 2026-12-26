# UtilsTools 1.1.8 — relatório de auditoria

## Escopo

Base: `UtilsTools 1.1.7`. O usuário confirmou que os botões e a Freecam estão corretos; esta atualização atua somente nas abas verticais de categorias do inventário Criativo que ainda aparecem claras.

## Causa e correção

As texturas modernas de abas já existiam no namespace `minecraft`, mas a imagem enviada mostrou que as abas verticais continuavam renderizando com o fundo claro. Para não depender da prioridade de assets de outros pacotes no namespace `minecraft`, a 1.1.8 duplicou as 28 imagens DarkGUIs no namespace próprio `utilstools` e adicionou `CreativeInventoryScreenMixin`.

No `<clinit>` de `CreativeModeInventoryScreen`, o Mixin troca somente os elementos das quatro tabelas de IDs de sprite:

- `UNSELECTED_TOP_TABS`
- `SELECTED_TOP_TABS`
- `UNSELECTED_BOTTOM_TABS`
- `SELECTED_BOTTOM_TABS`

As tabelas são apontadas para `utilstools:container/creative_inventory/...`. A disposição, a área de clique, o hover, a seleção e a renderização dos ícones continuam no código vanilla. Não há substituição de eventos nem desenho de botões por cima.

## Arquivos alterados

- `README.md`
- `build.bat`
- `gradle.properties`
- `src/main/resources/fabric.mod.json`
- `src/main/resources/utilstools.mixins.json`

## Arquivos adicionados

- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_selected_6.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_selected_7.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_selected_1.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_2.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_3.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_unselected_6.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_selected_2.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_7.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_unselected_7.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_1.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_4.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_4.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_unselected_4.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_unselected_3.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_6.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_selected_4.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_7.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_1.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_unselected_5.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_unselected_1.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_unselected_2.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_5.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_3.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_5.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_selected_5.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_6.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_2.png`
- `src/main/resources/assets/utilstools/textures/gui/sprites/container/creative_inventory/tab_top_selected_3.png`
- `src/main/java/br/com/rafa/utilstools/mixin/CreativeInventoryScreenMixin.java`

## Arquivos removidos

Nenhum.

## Auditoria estática

- JSONs parseados: **5**.
- PNGs decodificados sem erro: **125**.
- Sprites 1.1.7 copiados para o namespace UtilsTools, byte a byte: **SIM**.
- Arquivos removidos: **0**.
- Configuração `UtilsConfig.java` e exemplo JSON preservados byte a byte: **SIM**.
- Todos os mixins da 1.1.7 preservados na mesma ordem; apenas `CreativeInventoryScreenMixin` acrescentado: **SIM**.
- Shulker Preview, Freecam, Direction HUD, Mob em Foco, Potion Timer, hotbar e botões não tiveram lógica alterada.
- Nenhuma chave de configuração foi adicionada.

## Fontes técnicas

- O mapeamento 1.21.11 de `CreativeModeInventoryScreen` confirma as quatro tabelas de sprites (topo/base e selecionado/não selecionado) usadas pelas abas: https://mappings.dev/1.21.11/net/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen.html
- O atlas `gui` da versão 1.21.11 carrega sprites do diretório `gui/sprites` com prefixo vazio, o que permite IDs no namespace `utilstools`: https://mcasset.cloud/1.21.11/assets/minecraft/atlases/gui.json

## Build e teste em jogo

**Não executado neste ambiente.** O container não possui Gradle e está com Java 21; o projeto exige JDK 25. As verificações acima são estáticas e não substituem o build e o teste no Minecraft.

### Roteiro de teste

1. Compilar com `build.bat` no Windows usando JDK 25.
2. Abrir o inventário Criativo e conferir os quatro fundos de abas verticais (Pesquisa, Ferramentas, Alimentos e Redstone ou as categorias exibidas no seu cliente).
3. Confirmar que os ícones e cliques das categorias continuam normais.
4. Confirmar que os botões do menu, hotbar, livro de receitas e Freecam permanecem como na 1.1.7.
