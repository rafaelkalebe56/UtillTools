# UtilsTools 1.2.1

Um conjunto de ferramentas e melhorias para Minecraft Java 1.21.11, desenvolvido por mim utilizando Fabric.

## Sobre

O UtilsTools começou de uma maneira bem simples: eu estava com vários projetos para fazer e, em determinado momento, resolvi começar mais um projeto para ocupar meu tempo.

A ideia era criar algumas ferramentas que eu mesmo gostaria de utilizar no Minecraft, reunindo funcionalidades em um único mod.

Ele foi desenvolvido principalmente para meu próprio uso. Por isso, algumas decisões de interface, funcionamento e organização podem não agradar a todos. Não comecei pensando em criar algo que necessariamente atendesse às preferências de todo mundo.

O projeto também acabou sendo uma oportunidade de aprender, experimentar ideias e desenvolver coisas que eu tinha vontade de ver funcionando no jogo.

## Funcionalidades

### HUD e informações

- **Coordinates HUD:** exibe as coordenadas X, Y e Z do jogador.
- **Direction HUD:** mostra a direção atual da câmera (Norte, Sul, Leste ou Oeste), integrado ao Coordinates HUD.
- **Potion Timer:** ferramenta para acompanhar os efeitos de poções.
- **Mob Focus:** recurso de foco em criaturas.

### Câmera

- **Freecam:** permite movimentar uma câmera independente do jogador.
  - Atalho: F4.
  - WASD para movimentar.
  - Espaço para subir.
  - Shift para descer.
  - A câmera pode atravessar blocos.
  - O jogador real permanece na posição original e continua sujeito aos acontecimentos do mundo.

### Inventário

- **Shulker Preview:** permite visualizar o conteúdo de uma Shulker Box em uma grade 9×3, sem precisar abrir a caixa.
- **Dark GUI:** conjunto de recursos visuais escuros para menus, inventários, abas do Criativo, hotbar e outros elementos da interface.

### Dynamic Lights

Iluminação dinâmica para diferentes fontes de luz, incluindo:

- Tochas e lanternas seguradas.
- Itens luminosos no chão.
- Determinadas criaturas e entidades.
- Itens luminosos nas mãos de outras entidades.

A intensidade varia conforme a fonte de luz e sua distância.

O sistema funciona inteiramente no cliente: não coloca blocos de luz temporários, não modifica os blocos do mundo e não envia atualizações de blocos ao servidor.

A movimentação das fontes também possui suavização para evitar mudanças bruscas na iluminação.

### Outras ferramentas

O projeto também possui utilidades relacionadas a HUD, zoom, brilho, chat, hotbar e scoreboard.

## Desempenho e otimização

Não considero o projeto totalmente otimizado. Ainda existem pontos que podem ser melhorados, tanto no desempenho quanto na organização interna.

Mesmo assim, nos meus testes em meu próprio computador, que não possui um hardware particularmente potente, o mod apresentou um funcionamento satisfatório.

Isso não significa que o desempenho será igual em todos os computadores ou combinações de mods. Compatibilidade e consumo de recursos ainda precisam de testes em diferentes ambientes.

## Como foi desenvolvido

Boa parte do desenvolvimento foi feita por mim.

Também utilizei ferramentas de inteligência artificial, principalmente ChatGPT e Claude, como auxílio durante a programação, resolução de problemas, pesquisas técnicas e desenvolvimento de algumas partes.

Algumas texturas e elementos visuais também foram criados com auxílio do ChatGPT. Não tenho tanta habilidade com desenho e criação de texturas, então utilizei essa ajuda para conseguir chegar aos resultados visuais que queria.

O projeto não foi simplesmente gerado por inteligência artificial. A maior parte do trabalho, das decisões e da implementação foi feita por mim, com essas ferramentas servindo como apoio.

## Dependências e compilação

Para desenvolver e compilar o projeto, são necessários:

- Minecraft Java 1.21.11 como versão-alvo.
- Java Development Kit (JDK) 25.
- Gradle 9.2 ou superior.
- Fabric e as dependências declaradas na configuração do projeto.

No Windows, execute:

```bat
build.bat
```

Ou, com o ambiente configurado:

```bash
gradle build
```

O arquivo JAR esperado será gerado em:

```text
build/libs/utilstools-1.2.1.jar
```

## Planos futuros

Não tenho previsão de quando conseguirei voltar a trabalhar no projeto ou lançar novas atualizações.

Quando tiver disponibilidade, algumas das ideias que gostaria de implementar são:

- **Waypoints:** marcar, salvar e localizar pontos importantes no mundo.
- **Minimapa:** uma visualização dos arredores para facilitar a orientação.
- Novas ferramentas e funcionalidades.
- Melhorias de desempenho, estabilidade e interface.

Essas funcionalidades são apenas planos e ideias. Não estão disponíveis na versão atual.

## Considerações finais

O UtilsTools é um projeto pessoal, feito principalmente porque eu queria criar algo para mim e também aprender durante o processo.

Se você gostar, ótimo! Se não gostar de alguma funcionalidade ou escolha de interface, também está tudo bem.

Sei que existem coisas que podem melhorar e que o projeto ainda tem espaço para evoluir.

Obrigado por conferir!

---

**Desenvolvido por [rafaelkalebe56](https://github.com/rafaelkalebe56)**

[Repositório no GitHub](https://github.com/rafaelkalebe56/UtillTools)