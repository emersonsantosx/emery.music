# emery. music, plano técnico

Nome: emery. music. Pacote: com.emery.music. Interface: prévia aprovada em index.html.

## O que o app fará

1. Biblioteca local: ler as músicas do aparelho pelo MediaStore do Android, com artista, álbum, título, ano, gênero, duração e capa vindos das tags dos arquivos, como o Emerson já organiza os MP3 dele. Permissão de mídia pedida na primeira abertura.
2. Reprodução de verdade: tocar os arquivos locais, com fila, aleatório, repetir, anterior e próxima, progresso e busca na faixa.
3. Segundo plano: serviço de reprodução com notificação, controles na tela de bloqueio e nos fones, sem parar ao minimizar ou apagar a tela.
4. Foto do artista: na primeira vez que um artista tocar com internet, baixar fotos dele e guardar em cache no aparelho. Depois disso, o fundo do reprodutor usa o cache e funciona sem internet. Sem foto, usa a capa do álbum desfocada.
5. Sobre do artista: biografia baixada uma vez e guardada em cache, mostrada na página do artista.
6. Letra sincronizada: buscar a letra uma vez por música, guardar em cache e animar no motor aprovado da prévia, sem internet nas próximas vezes.
7. Dados do usuário no aparelho: favoritos, playlists, recentes e configurações guardados localmente.

## Ordem de construção

1. Estrutura, ícone, assinatura fixa e primeiro APK instalável com a interface aprovada. Feito na 0.1.0.
2. Leitura da biblioteca pelo MediaStore e reprodução local. Feito na 0.2.0, pelo plugin nativo na raiz do repositório, referenciado no config.xml com spec git deste repositório.
3. Segundo plano com notificação. Feito na 0.2.0, com serviço em primeiro plano, sessão de mídia e wake lock.
4. Cache de foto do artista, biografia e letra. Feito na 0.2.0: Deezer, Wikipedia e LRCLIB, guardados no aparelho.
5. Ajustes finos no aparelho do Emerson. Pendente do teste dele com a 0.2.0.

## Assinatura

Chave fixa desde o primeiro build, alias music, vinda dos segredos ANDROID_KEYSTORE_BASE64 e ANDROID_KEYSTORE_PASSWORD do repositório, para um APK novo atualizar o instalado sem desinstalar. A impressão digital esperada fica em android/assinatura.sha256.
