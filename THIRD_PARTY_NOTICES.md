# Avisos de terceiros

O código do Age of Nostalgia (launcher, preparo dos dados, integração Android) está sob a
licença MIT (`LICENSE`). Os componentes abaixo mantêm as próprias licenças.

| Componente | Uso | Licença |
|---|---|---|
| [OpenAoK](https://github.com/Zaydme/openaok) (submódulo `engine/openaok`) | Motor do jogo e scripts de preparo | MIT — Copyright (c) 2026 Zaydme8 e colaboradores (`engine/openaok/LICENSE`) |
| Bibliotecas do OpenAoK (EnTT, nlohmann/json, minimp3, stb_image, decodificador Indeo 5) | Motor | Ver `engine/openaok/THIRD_PARTY_NOTICES.md` |
| genieutils | Leitura do EMPIRES2.DAT | LGPL-3.0 |
| SDL 2 e a camada Java do SDL | Janela, áudio, entrada | zlib |
| FreeType | Fontes | FreeType License. Portions of this software are copyright © The FreeType Project (www.freetype.org). All rights reserved. |
| libmspack | Extração do EMPIRES2.CAB no Android | LGPL-2.1 |
| CPython (python.org, builds oficiais para Android e Windows) | Scripts de preparo embutidos | PSF License |
| Liberation Sans | Fonte no lugar do Arial no Android | SIL Open Font License 1.1 |
| Kotlin, Jetpack Compose, Compose Multiplatform, AndroidX | Launcher | Apache 2.0 |

Todos são baixados na build (conferidos por SHA-256) ou vêm do submódulo; o código-fonte
completo do Age of Nostalgia está neste repositório, o que permite recompilar e substituir
as bibliotecas LGPL.

## Dados do jogo

Nenhuma parte de *Age of Empires II: The Age of Kings* está neste repositório ou nos
pacotes publicados. Os dados, gráficos, sons, músicas, vídeos e textos do jogo pertencem à
Microsoft e são lidos do CD do próprio jogador, no aparelho dele. Age of Empires é marca
registrada da Microsoft; este projeto não tem vínculo com a Microsoft.
