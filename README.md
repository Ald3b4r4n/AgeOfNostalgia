<p align="center"><img src="docs/icone.png" width="160" alt="Ícone do Age of Nostalgia"></p>

<h1 align="center">Age of Nostalgia</h1>

<p align="center"><i>A native Android and Windows port of <b>Age of Empires II: The Age of Kings</b> (1999, PC), built on the open-source OpenAoK engine reimplementation and played with the data from your own original CD.</i></p>

<p align="center">
  <b>Age of Empires II: The Age of Kings (1999) no celular e no PC</b>, a partir do <b>seu</b> CD original.<br>
  Launcher em Kotlin + Compose para Android e Windows.
</p>

<p align="center">
  <a href="https://github.com/Ald3b4r4n/AgeOfNostalgia/releases/latest"><b>⬇ Baixar a última versão</b></a>
</p>

## Como jogar

1. Instale o **APK** (Android 10+, arm64) ou o **instalador do Windows** da [última release](https://github.com/Ald3b4r4n/AgeOfNostalgia/releases/latest).
2. Abra o app e toque em **Escolher imagem do CD**: `.iso`, `.bin`, `.b6i`, `.img` ou `.mdf` do CD original de 1999
   (no Windows também serve a pasta do CD ou o drive com o disco).
3. O launcher extrai e prepara tudo sozinho em poucos minutos, sem computador e sem instalar mais nada.
4. **Jogar**.

Só funciona com *The Age of Kings* original (versão 1.0, 1999), não com *The Conquerors* nem com as edições HD/Definitive.
Nenhum arquivo do jogo está neste repositório nem nos pacotes: os dados vêm do CD de cada jogador e ficam no aparelho dele.

## Recursos

- **Launcher bonito e responsivo**: barra inferior no celular em pé, trilho lateral em telas largas, tema escuro e claro.
- **Preparo automático** no próprio aparelho: leitor ISO 9660 em Kotlin (qualquer formato de imagem, inclusive BlindWrite),
  Python embutido rodando os scripts do motor, EMPIRES2.CAB extraído com libmspack e EMPIRES2.DAT lido com genieutils.
- **Controles de toque**: tocar = clique, segurar = clique direito (vibra), arrastar = caixa de seleção, dois dedos = rolar,
  pinça = zoom, voltar = Esc. Mouse, teclado e controles (inclusive de handhelds) também funcionam.
- **Cheats**: os 13 códigos do jogo; no Android o botão ⚜ dentro da partida digita o cheat por você.
- **Saves e save states**: continuar a última partida, carregar, excluir, guardar cópias do momento e restaurar depois.
- **Partida rápida** configurável: mapa, tamanho, dificuldade, recursos, idade, revelação, população e jogadores.
- **Imagem**: filtro de escala, resolução da interface, tela larga, V-Sync, FPS.
- **Atualização automática** pelo GitHub Releases, com SHA-256 e assinatura do APK conferidos.

## Estrutura

```
core/            Leitor de imagens de CD, cheats, saves, opções, cliente de releases (Kotlin/JVM)
ui/              Interface Compose compartilhada pelo Android e pelo Windows
android/         App Android: launcher, preparo no aparelho (Kotlin + C++/NDK) e o jogo (SDL)
desktop/         App Windows (Compose Multiplatform)
engine/openaok/  Motor do jogo (submódulo, OpenAoK)
art/             Ícone e o script que gera todas as variações
scripts/         Build, limpeza e publicação
```

## Compilar

Requisitos: JDK 17+, Android SDK com NDK 28.2 e CMake 3.31.6 (`ANDROID_HOME` ou `local.properties` com `sdk.dir`).
Para o motor do Windows: NDK r30 ou mais novo (o clang-cl dele compila o motor) e o Visual Studio Build Tools
com as ferramentas C++ x64 (cabeçalhos e bibliotecas do MSVC).

O motor é o OpenAoK do submódulo `engine/openaok`, que fica intocado: a build copia o código para `build/engine`
e aplica `engine/patches/*.patch` (painel de cheats, câmera nas bordas no modo janela, ampliação da imagem e
uma correção ao fechar o jogo).
Sem Android Studio e sem emulador: tudo é feito pelo Gradle. As dependências nativas, o Python e o motor do Windows
são baixados na build e conferidos por SHA-256.

```powershell
git clone --recursive https://github.com/Ald3b4r4n/AgeOfNostalgia.git
# Android e Windows; deixa só os pacotes em dist\ e apaga todos os resíduos de build
.\scripts\build.ps1
# Partes isoladas
.\gradlew.bat :android:assembleRelease
.\gradlew.bat :desktop:run
```

O APK de release é assinado com a chave indicada em `keystore.properties` (fora do Git). Para publicar:
ajuste `nostalgia.version` em `gradle.properties` e o `CHANGELOG.md`, rode `.\scripts\build.ps1` e depois `.\scripts\release.ps1`.

## Licença

[MIT](LICENSE). Componentes de terceiros, como o motor [OpenAoK](https://github.com/Zaydme/openaok) (MIT), mantêm as
próprias licenças: veja [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

Age of Empires é marca registrada da Microsoft. Este projeto não tem vínculo com a Microsoft.

## Autor

**Antônio Rafael**: desenvolvedor Android e Desktop.
[antoniorafael.com.br](https://antoniorafael.com.br) · [GitHub](https://github.com/Ald3b4r4n)
