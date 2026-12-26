# emery. music, versão Kotlin

Projeto Android nativo em Kotlin, Jetpack Compose e Media3, em paralelo ao app
atual em WebView, que continua existindo na main do repositório
emersonsantosx/emery.music.

## Caminho escolhido

Mesmo repositório, branch `kotlin`, projeto dentro da pasta `kotlin/`.

Motivo: reaproveita os segredos ANDROID_KEYSTORE_BASE64 e
ANDROID_KEYSTORE_PASSWORD já cadastrados, então o APK Kotlin sai com a mesma
assinatura fixa e o mesmo pacote com.emery.music, instalando por cima do app
atual sem desinstalar. A main e o workflow do WebView não são tocados.

## O que já tem nesta etapa

- Estrutura Gradle, Compose e Media3, permissões de mídia, notificação e
  serviço em primeiro plano.
- Biblioteca real pelo MediaStore, com título limpo, e seleção de pasta com
  permissão guardada.
- Abas Início, Músicas, Álbuns, Artistas e Gêneros, busca no topo ao lado das
  configurações, listas preguiçosas para biblioteca grande.
- Reprodução com Media3, fila, aleatório, repetir, mini player, notificação e
  tela de bloqueio pelo MediaSessionService.
- Reprodutor com foto oficial do artista sangrando a tela inteira, estilo
  Groove Music, trocando a cada 8 segundos, foto do TheAudioDB e do Deezer
  guardada em cache no aparelho.
- Página do artista com foto, álbuns, músicas e Sobre da Wikipedia expansível.
- Letra sincronizada do LRCLIB com clareamento palavra a palavra, guardada em
  cache, e arrastar para baixo fecha a letra e o reprodutor.

## Para gerar o primeiro APK

1. Subir esta pasta como `kotlin/` na branch `kotlin` do repositório
   emersonsantosx/emery.music.
2. Emerson cola o workflow em `.github/workflows/build-kotlin.yml`, usando o
   arquivo emery-music-kotlin-build.yml. O app do Muse não tem permissão para
   editar workflows.
3. O push na branch kotlin dispara o build. O artefato sai como
   emery-music-kotlin-v0.3.0, assinado com a chave fixa dos segredos que já
   estão no repositório.

Versão 0.3.0, versionCode 300, acima da 0.2.6 do WebView para instalar por
cima.
