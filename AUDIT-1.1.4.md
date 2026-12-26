# UtilsTools 1.1.4 — Auditoria da correção de compilação

## Motivo da atualização

O build do usuário em JDK 25 / Gradle 9.9.1 / Fabric Loom 1.19.4 parou em `compileJava` porque `ShulkerPreviewModule.java` importava `ChatFormatting` de um pacote inexistente nos Mojang official mappings usados pelo projeto:

```text
net.minecraft.network.chat.ChatFormatting
```

## Correção aplicada

Foi alterado somente o import para:

```java
net.minecraft.ChatFormatting
```

Essa é a localização usada no próprio projeto por `PotionTimerHud.java`, que já compila com as mesmas dependências e mappings.

## Escopo comparado com 1.1.3

- Alterado: `src/main/java/br/com/rafa/utilstools/modules/shulkerpreview/ShulkerPreviewModule.java` (somente o pacote do import `ChatFormatting`).
- Alterado: `gradle.properties` (versão `1.1.3` → `1.1.4`).
- Alterado: `build.bat`, `README.md` e `DARKGUIS-ASSETS.md` (rótulos/nome do JAR/documentação para `1.1.4`).
- Adicionado: este relatório.
- Não alterados: mixins, configs, lógica dos módulos, recursos gráficos, dependências, callbacks ou comportamento do Shulker Preview.

## Verificações realizadas

- Import inválido antigo ausente do código-fonte.
- Novo import coincide com o import já usado no `PotionTimerHud.java`.
- `mod_version` e nome esperado do JAR atualizados para `1.1.4`.
- Arquivos JSON validados sintaticamente.
- Arquivos PNG conferidos quanto à integridade.
- Comparação de diretórios confirma que não houve outra alteração em código/config/recursos além das listadas.

## Limitação

A correção resolve a falha específica apresentada no log. O build completo ainda precisa ser executado no Windows do usuário com JDK 25 e Gradle, pois esse ambiente de edição não dispõe do mesmo toolchain. Não declarar build aprovado até receber a saída de `gradle build`.
