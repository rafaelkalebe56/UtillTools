# UtilsTools 1.1.7 — relatório de auditoria

## Base e escopo

Base comparada: `UtilsTools 1.1.6`. Alterações solicitadas: escurecer as abas de categorias do Criativo, aplicar DarkGUIs à hotbar e ao botão do livro de receitas na API moderna 1.21.11, inverter os estados normal/hover dos botões de menu, ocultar mão/XP/scoreboard durante Freecam e aumentar levemente a velocidade.

## Mudanças funcionais

### Interface DarkGUIs

- Trocados os conteúdos de `widget/button.png` e `widget/button_highlighted.png`: o estado normal corresponde exatamente à referência enviada como **imagem 1**; ao passar o mouse, o estado hover corresponde à **imagem 2**. Na implementação, `button.png` contém a arte da referência 1 e `button_highlighted.png` contém a arte da referência 2.
- Aplicada a mesma inversão ao par `locked_button` / `locked_button_highlighted`. Campos `.mcmeta` de nine-slice permanecem iguais.
- Escurecidos os 28 sprites modernos de abas do Criativo (7 posições × topo/base × selecionado/não selecionado), mantendo dimensões, canal alpha e geometria.
- Adicionados os sprites de hotbar modernos `hud/hotbar.png`, `hotbar_selection.png`, `hotbar_offhand_left.png` e `hotbar_offhand_right.png`, recortados do atlas original DarkGUIs `widgets.png`.
- Adicionados `recipe_book/button.png` e `button_highlighted.png` modernos a partir da textura DarkGUIs original `recipe_button.png`; o ícone verde foi preservado, e os fundos foram ajustados para os tons escuros pedidos.

### Freecam

- Velocidade aumentada de `0.84` para `1.0` bloco/tick (aproximadamente 19% mais rápida).
- O render de `ItemInHandRenderer.renderHandsWithItems` é cancelado somente enquanto a Freecam está ativa, escondendo mão e item em primeira pessoa.
- Substituição condicional de `VanillaHudElements.INFO_BAR` e `EXPERIENCE_LEVEL` para ocultar barra e nível de experiência enquanto a Freecam está ativa.
- O wrapper do `SCOREBOARD` também não desenha durante Freecam, respeitando a configuração fora dela.
- Vida, armadura, fome, hotbar, chat e demais HUDs não são ocultados por essas mudanças.

## Arquivos alterados

- `README.md`
- `build.bat`
- `gradle.properties`
- `src/main/java/br/com/rafa/utilstools/UtilsToolsClient.java`
- `src/main/java/br/com/rafa/utilstools/modules/freecam/FreecamModule.java`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_1.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_2.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_3.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_4.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_5.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_6.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_selected_7.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_1.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_2.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_3.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_4.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_5.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_6.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_bottom_unselected_7.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_selected_1.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_selected_2.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_selected_3.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_selected_4.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_selected_5.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_selected_6.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_selected_7.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_unselected_1.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_unselected_2.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_unselected_3.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_unselected_4.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_unselected_5.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_unselected_6.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/container/creative_inventory/tab_top_unselected_7.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/widget/button.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/widget/button_highlighted.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/widget/locked_button.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/widget/locked_button_highlighted.png`
- `src/main/resources/fabric.mod.json`
- `src/main/resources/utilstools.mixins.json`

## Arquivos adicionados

- `src/main/resources/assets/minecraft/textures/gui/sprites/hud/hotbar_offhand_left.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/hud/hotbar_offhand_right.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/hud/hotbar_selection.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/hud/hotbar.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/recipe_book/button_highlighted.png`
- `src/main/resources/assets/minecraft/textures/gui/sprites/recipe_book/button.png`
- `src/main/java/br/com/rafa/utilstools/mixin/ItemInHandRendererMixin.java`

## Arquivos removidos

Nenhum.

## Auditoria estática

- Arquivos JSON validados: **5**.
- Texturas PNG decodificadas sem erro: **97**.
- Arquivos alterados: **39**.
- Arquivos adicionados: **7**.
- Arquivos removidos: **0**.
- `UtilsConfig.java` e arquivo de configuração de exemplo byte a byte inalterados: **SIM**.
- Mixins anteriores mantidos no mesmo arquivo de configuração: **SIM**.
- Novo mixin `ItemInHandRendererMixin` registrado: **SIM**.
- As 91 texturas antigas do pacote DarkGUIs fora dos 28 sprites de abas permanecem preservadas; os 28 sprites foram intencionalmente escurecidos.
- Nenhuma configuração nova foi criada.

## Compatibilidade de APIs consultadas

- `ItemInHandRenderer.renderHandsWithItems(float, PoseStack, SubmitNodeCollector, LocalPlayer, int)` foi confirmado nas mappings de Minecraft 1.21.11.
- A API HUD do Fabric expõe `INFO_BAR`, `EXPERIENCE_LEVEL` e `SCOREBOARD`, permitindo suprimir apenas essas camadas durante a Freecam.

Referências: https://mappings.dev/1.21.11/net/minecraft/client/renderer/ItemInHandRenderer.html e https://maven.fabricmc.net/docs/fabric-api-0.127.0%2B1.21.6/net/fabricmc/fabric/api/client/rendering/v1/hud/VanillaHudElements.html

## Build e teste em jogo

**Não executado neste ambiente.** O container tem Java 21 e não possui Gradle; o projeto requer JDK 25 e Gradle. Os checks acima são estáticos e não substituem o build real nem o teste dentro do Minecraft.

### Roteiro de teste

1. Compilar no Windows com `build.bat`; JAR esperado: `build\libs\utilstools-1.1.7.jar`.
2. Abrir inventário Criativo e verificar que as categorias estão mais escuras.
3. Conferir a hotbar e o botão do livro de receitas em inventário/crafting.
4. Abrir o menu de pausa: todos os botões devem usar o estilo da **imagem 1** em repouso e o da **imagem 2** no hover.
5. Ativar Freecam com F4: a mão/item, a barra de XP/nível e o scoreboard devem desaparecer; vida, armadura, fome e hotbar continuam.
6. Conferir que a velocidade está ligeiramente maior e que a Freecam continua atravessando blocos, mantendo o jogador no lugar e vulnerável.
7. Desativar Freecam e conferir retorno integral do HUD.
