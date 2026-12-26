# UtilsTools 1.1.6 — relatório de auditoria

## Escopo

Base: UtilsTools 1.1.5. Alterações solicitadas: Freecam em F4 e Direction HUD integrado ao Coordinates HUD, abaixo da linha Z. Shulker Preview e os módulos existentes foram preservados.

## Implementação

### Freecam

- `F4` alterna a câmera e exibe no chat somente no momento da mudança: `Freecam ativada` / `Freecam desativada`.
- WASD move a câmera relativamente ao yaw; Espaço sobe e Shift desce.
- Vetor normalizado para impedir ganho de velocidade diagonal ou diagonal+vertical.
- Velocidade fixa de `0.84` bloco/tick, aproximadamente 3x a velocidade de corrida vanilla em terreno plano.
- Uma instância auxiliar `ArmorStand` é usada apenas como entidade de referência da câmera e não é adicionada ao mundo. A entidade real do jogador não é substituída nem movida pelo módulo.
- `FreecamCameraMixin` aplica posição e rotação após `Camera.setup`, removendo o limite da colisão vanilla da câmera (NoClip visual). Também marca a câmera como detached para evitar desenhar a mão em primeira pessoa enquanto o corpo do jogador continua no mundo.
- `EntityTurnMixin` encaminha a rotação do mouse ao auxiliar quando o Minecraft tenta girar o jogador; o yaw/pitch lido pelo HUD vem do auxiliar para manter sincronização se a engine girar a entidade-câmera diretamente.
- `ClientInputAccessor` e `KeyboardInputMixin` limpam `keyPresses` e `moveVector` apenas enquanto a Freecam está ativa. O módulo ainda lê diretamente os bindings de `Options` para controlar a câmera.
- O jogador real permanece no mundo, recebe dano normalmente e continua sujeito a knockback. O modo encerra se o jogador morrer.
- A câmera não cria entidade persistente no servidor, não teleporta o jogador e não altera inventário ou vida.

### Direction HUD

- A linha de direção é desenhada imediatamente após X/Y/Z, na mesma cor, fonte, alinhamento e espaçamento do Coordinates HUD.
- Mostra somente `Norte`, `Sul`, `Leste` ou `Oeste` conforme o yaw da câmera.
- Durante Freecam, as coordenadas acompanham a posição da câmera e a direção acompanha seu yaw; tudo é apenas visual.
- Ao desligar Freecam, coordenadas e direção voltam a acompanhar o jogador/câmera normal.
- Compartilha a configuração e a tecla `K` do Coordinates HUD; nenhuma chave nova de configuração foi adicionada.

## Arquivos modificados

- `src/main/java/br/com/rafa/utilstools/UtilsToolsClient.java` — registra F4, atualiza Freecam no tick e restaura a câmera ao encerrar.
- `src/main/java/br/com/rafa/utilstools/modules/coordinates/CoordinatesHud.java` — usa posição/direção da câmera enquanto Freecam está ativa e desenha a linha cardinal abaixo de Z.
- `src/main/resources/utilstools.mixins.json` — mantém os 10 mixins anteriores, na mesma ordem, e acrescenta quatro mixins dedicados à Freecam.
- `src/main/resources/assets/utilstools/lang/pt_br.json` e `en_us.json` — adiciona nome do binding, mensagens de estado e direções cardeais.
- `src/main/resources/fabric.mod.json` — atualiza a descrição do mod.
- `gradle.properties` e `build.bat` — atualizam versão e nome esperado do JAR para 1.1.6.
- `README.md` — documenta os dois recursos e as limitações relevantes.

## Arquivos Java novos

- `modules/freecam/FreecamModule.java`
- `mixin/FreecamCameraMixin.java`
- `mixin/EntityTurnMixin.java`
- `mixin/ClientInputAccessor.java`
- `mixin/KeyboardInputMixin.java`

## Verificações estáticas

- 5 arquivos JSON analisados com sucesso.
- 91 imagens PNG comparadas com a base 1.1.5: nenhuma removida, alterada ou adicionada.
- `UtilsConfig.java` byte a byte igual à base.
- `utilstools.example.json` byte a byte igual à base.
- Os 10 mixins anteriores permanecem na mesma ordem; foram acrescentados quatro nomes no final.
- Nenhum log temporário de diagnóstico do Mob em Foco foi reintroduzido.
- Nenhum campo ou chave de configuração foi adicionado.
- Nenhum arquivo foi removido.
- ZIP-base passou no teste de integridade; o ZIP de saída também é validado após empacotamento.

## Compatibilidade de API conferida

As assinaturas relevantes foram conferidas contra os mapeamentos oficiais Mojang de Minecraft 1.21.11: `Camera.setup`, `Camera.setPosition`, `Camera.setRotation`, `Camera.position/xRot/yRot`, `Minecraft.setCameraEntity`, `Entity.turn`, construtor de `ArmorStand(Level, x, y, z)`, `LocalPlayer.displayClientMessage`, campos de `ClientInput` e constantes `Input.EMPTY` / `Vec2.ZERO`.

Referências de consulta:

- https://mappings.dev/1.21.11/net/minecraft/client/Camera.html
- https://mappings.dev/1.21.11/net/minecraft/client/Minecraft.html
- https://mappings.dev/1.21.11/net/minecraft/world/entity/Entity.html
- https://mappings.dev/1.21.11/net/minecraft/world/entity/decoration/ArmorStand.html
- https://mappings.dev/1.21.11/net/minecraft/client/player/ClientInput.html
- https://mappings.dev/1.21.11/net/minecraft/world/entity/player/Input.html
- https://mappings.dev/1.21.11/net/minecraft/world/phys/Vec2.html

## Build e teste em jogo

**Não executado neste ambiente.** O container disponível tem Java 21 e não tem Gradle instalado; o projeto exige JDK 25 e Gradle 9.2 ou superior. As verificações acima são estáticas e não substituem o build nem o teste dentro do Minecraft.

### Roteiro de teste no Windows

1. Compile com `build.bat`; JAR esperado: `build\libs\utilstools-1.1.6.jar`.
2. Em mundo local, pressione F4: conferir mensagem `Freecam ativada`.
3. Teste WASD em todas as direções, Espaço e Shift; conferir velocidade e diagonais.
4. Atravesse uma parede e confira que a câmera não colide.
5. Afaste a câmera e confira que o corpo do jogador continua visível na posição original.
6. Receba dano enquanto a câmera está afastada; a vida do jogador deve diminuir normalmente.
7. Confira X/Y/Z e a direção abaixo de Z acompanhando a câmera.
8. Pressione F4 novamente; conferir `Freecam desativada`, retorno da câmera e coordenadas reais do jogador.
9. Teste o Coordinates HUD com K e confirme que a linha de direção aparece/desaparece junto com as coordenadas.
10. Teste a morte do jogador para confirmar o encerramento automático da Freecam.

Observação: como o jogador real não sai da posição no servidor, a câmera pode chegar além da região de chunks carregada ao redor dele; chunks distantes podem não estar disponíveis para renderização. Isso é diferente de mover/teleportar o jogador e é esperado em uma Freecam puramente visual.
