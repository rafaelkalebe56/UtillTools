# UtilsTools 1.1.9 — auditoria

## Escopo

Base: UtilsTools 1.1.8. Duas mudanças solicitadas foram tratadas: prevenir ataques inválidos da Freecam em Survival e substituir completamente o conjunto DarkGUIs antigo pelo pacote enviado `Dark_GUI_1_21_11.zip`.

## Freecam: prevenção de ataque inválido

- A câmera Freecam continua sendo uma entidade local separada; o jogador real permanece na posição original.
- Durante Freecam, `AttackEntityCallback` agora rejeita com `InteractionResult.FAIL` somente quando o alvo é o próprio jogador, a entidade-câmera, ou está fora de `Player.isWithinAttackRange(target.getBoundingBox(), 0.0D)`.
- Segundo a documentação Fabric, `FAIL` cancela o processamento e não envia o pacote de ataque ao servidor: https://maven.fabricmc.net/docs/fabric-api-0.143.11%2B26.1/net/fabricmc/fabric/api/event/player/AttackEntityCallback.html
- A verificação usa o método de alcance de ataque de `Player` mapeado para Minecraft 1.21.11: https://mappings.dev/1.21.11/net/minecraft/world/entity/player/Player.html
- Ataques dentro do alcance real do jogador continuam no fluxo vanilla; ataques fora do alcance não são enviados, evitando a rejeição no servidor integrado. Não foi adicionada configuração nem Mixin.

## Substituição Dark GUI

- Pacote de origem: `Dark_GUI_1_21_11.zip`.
- Pack metadata: `pack_format=75`, `min_format=75.0`, `max_format=96.0`.
- Arquivos em `assets/` importados: **606**.
- Tamanho descompactado total dos arquivos: **1,340,708 bytes**.
- Namespaces importados: adorn (7), ae2 (42), bedrockify (1), betteradvancements (3), betterend (2), biomemakeover (3), brewinandchewin (3), byg (3), capes (1), car (16), charm (5), cloth-config2 (1), curios (12), easy_villagers (5), easyanvils (1), easymagic (1), emi (2), enchantinginfuser (1), expandeddelight (1), expandedstorage (14), fabric (1), farmersdelight (7), farmersrespite (3), frame (3), galosphere (1), inmis (2), inmisaddon (1), inventorio (9), inventoryhud (24), inventoryprofilesnext (3), inventorysorter (1), ironchest (6), itemfilters (1), jei (19), jeresources (6), languagereload (1), libgui (12), lovely_snails (2), minecraft (263), modmenu (5), origins (3), owo (5), paradise_lost (2), piercingpaxels (5), polymorph (1), roughlyenoughitems (23), shulkerboxtooltip (2), shulkertooltip (1), sophisticatedbackpacks (6), sophisticatedcore (12), the_bumblezone (2), toms_storage (4), transmog (1), trashslot (2), travelersbackpack (1), trinkets (15), tryashtar.shulker_preview (3), twilightforest (4), usefulbackpacks (8), vinery (4), voicechat (8).
- Pack icon atualizado em `assets/utilstools/textures/darkguis/pack.png`.
- 28 abas do Criativo copiadas do novo pack para os IDs `utilstools:` usados pelo `CreativeInventoryScreenMixin`.
- Sprites de botão normal (`widget/button.png`) e hover (`widget/button_highlighted.png`) são pixel a pixel idênticos aos que já tinham sido aprovados: visual preservado.
- Painel Shulker Preview atualizado por crop 176×76 da textura `minecraft/textures/gui/container/shulker_box.png` do novo pacote.
- A mira customizada própria do UtilsTools foi preservada.
- A árvore antiga `assets/minecraft` foi substituída integralmente, não mesclada; o antigo diretório `assets/realms` foi removido porque não existe no pacote novo.
- Ícone e arquivos de idioma do UtilsTools foram mantidos.

## Auditoria estática

- Arquivos da origem Dark GUI encontrados byte a byte em `src/main/resources`: **606 de 606**.
- Sprites de abas próprios do namespace UtilsTools conferidos byte a byte contra a origem: **28 de 28**.
- Botão normal e hover comparados com os arquivos anteriormente aprovados: **idênticos pixel a pixel**.
- PNGs decodificados sem erro: **619**.
- JSONs parseados: **4**.
- Arquivos `.mcmeta` validados como JSON: **13**.
- `utilstools.mixins.json` preservado byte a byte: **SIM**.
- `UtilsConfig.java` preservado byte a byte: **SIM**.
- Novos mixins: **0**.
- Novas chaves de configuração: **0**.
- Arquivos do namespace `utilstools` não relacionados a Dark GUI mantidos: SIM.
- Referências antigas `assets/realms` removidas: SIM.
- A árvore Minecraft GUI antiga foi substituída pela árvore da nova origem, preservando apenas `sprites/hud/crosshair.png` customizada.

## Arquivos alterados fora dos assets

- `UtilsToolsClient.java`: bloqueio seletivo de ataque inválido enquanto Freecam está ativa.
- `gradle.properties`, `build.bat`, `fabric.mod.json`, `README.md`, `DARKGUIS-ASSETS.md`.
- `AUDIT-1.1.9.md` adicionado.

## Build

Não executado neste ambiente: Java local é 21 e Gradle não está instalado. O projeto requer JDK 25 e Gradle no Windows do usuário. Portanto, esta auditoria é estática e não equivale a uma compilação ou teste dentro do Minecraft.

## Testes de jogo recomendados

1. Em mundo local Survival, ativar Freecam, mirar em mob além do alcance real do jogador e clicar: o cliente deve cancelar o ataque sem desconectar do mundo.
2. Ativar Freecam e mirar em mob que esteja fisicamente ao alcance do jogador parado: o ataque pode seguir o fluxo vanilla.
3. Desativar Freecam e confirmar que o combate não mudou.
4. Abrir menus, inventário, Criativo, Shulker Preview, hotbar e livro de receitas com Dark GUI 1.21.11 ativo.
5. Verificar também os assets de mods compatíveis do pacote novo, se esses mods estiverem instalados.
