# Changelog

Todas as versões publicadas do Age of Nostalgia. Cada build vai para o GitHub Releases
(Android e Windows).

## [1.3.0] - 2026-12-13

- Launcher em três idiomas: português (Brasil), espanhol e inglês. A escolha fica em Ajustes › Aplicativo › Idioma do launcher; sem escolha, segue o idioma do sistema. O jogo continua no idioma do CD.

## [1.2.1] - 2026-12-13

- Android: os filtros FSR, Bicúbico, Pixel art suave e CRT deixavam o jogo azulado (vermelho e azul trocados no OpenGL ES). Corrigido.
- Painel de cheats: "Adicionar tropas" ganhou uma linha própria embaixo, ao lado do Fechar, para não parecer parte de "Comandar animais".

## [1.2.0] - 2026-12-13

- Novos filtros de imagem por shader: FSR (ampliação Lanczos + realce RCAS do AMD FSR 1.0), Bicúbico, Pixel art suave e CRT (linhas de varredura). No Windows o jogo passa a usar OpenGL quando um deles é escolhido.
- Painel de cheats: construção instantânea (a fundação já nasce pronta, sem aldeão), separada de "treinar, pesquisar e coletar na hora"; botão "Tropas de cada tipo" que dá 1, 5, 10 ou 20 de cada soldado que você já pode treinar.
- Início: "Jogar" (menu do jogo) e "Partida rápida" (direto no mapa) agora são botões bem diferentes; o título não quebra mais no celular.

## [1.1.0] - 2026-12-13

- Painel de cheats dentro do jogo (F11, Menu › Cheats ou o botão ⚜ no Android): muda o jogo na hora, sem digitar códigos. Chaves de recursos infinitos, modo deus, golpe fatal, construir e treinar na hora, sem limite de população, mapa revelado e comandar animais; ações de +10.000 recursos, avançar de idade, pesquisar tudo, curar tudo, Cobra, Sabotador, destruir os inimigos e vencer.
- A câmera segue o mouse nas bordas da tela também no modo janela (o mouse fica preso à janela durante a partida).
- Corrigidas as linhas em quadrado no terreno: o filtro de imagem agora só escolhe como a imagem pronta é ampliada (Nítido, Suave ou Automático).
- Android: corrigida a falha "O preparo dos dados falhou (código 0)" ao importar o CD.
- Windows: o motor é compilado pelo próprio projeto, com as mudanças do Age of Nostalgia; corrigido um travamento ao fechar o jogo.
- Nova identidade visual do launcher: ilustração do castelo, botões dourados, barra lateral com o cavaleiro e cartões ilustrados.

## [1.0.0] - 2026-12-13

Primeira versão.

- Launcher em Kotlin + Compose para Android e Windows, responsivo (celular em pé ou deitado, tablet e PC).
- Importa o CD original do Age of Kings (1999) direto da imagem (.iso, .bin, .b6i, .img, .mdf) ou da pasta/drive do CD.
- Prepara os dados sozinho, sem computador no caso do Android: Python embutido, extração do EMPIRES2.CAB e leitura do EMPIRES2.DAT no próprio aparelho.
- Motor OpenAoK: campanhas, mapas aleatórios, IA original, multiplayer em rede local, editor de cenários e gravações.
- Toque completo: tocar = clique, segurar = clique direito, arrastar = seleção, dois dedos = rolar, pinça = zoom; controle e mouse também funcionam.
- Botão ⚜ dentro do jogo no Android: cheats digitados pelo app, teclado e Esc.
- Tela de cheats com os 13 códigos do jogo; partida rápida configurável (mapa, tamanho, dificuldade, recursos, idade, população).
- Jogos salvos: continuar, carregar, excluir e save states (cópias que podem ser restauradas).
- Imagem: filtro de escala, resolução da interface, tela larga, V-Sync e FPS.
- Atualização automática pelo GitHub Releases, com SHA-256 e assinatura conferidos.
- Tela Sobre com o desenvolvedor e as licenças.
