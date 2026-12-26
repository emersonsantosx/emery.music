# emery. music

Player de música local da emery. Pacote com.emery.music, versão 0.2.0.

A interface aprovada mora em index.html e agora toca de verdade: a biblioteca vem do MediaStore do aparelho pelo plugin nativo próprio, que fica na raiz deste repositório (plugin.xml, package.json, www/emerymusic.js e src/android). O config.xml declara esse plugin com spec git deste mesmo repositório, então o build, que copia só index.html, config.xml, icon.png.b64 e res para um projeto Cordova novo, baixa o plugin da main no cordova platform add.

Foto do artista (Deezer), biografia do Sobre (Wikipedia) e letra sincronizada (LRCLIB) baixam uma vez e ficam em cache no aparelho. Favoritos, playlists, recentes e configurações ficam guardados localmente. Plano em PLANO.md.
