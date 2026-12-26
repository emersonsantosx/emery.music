package com.emery.music;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Base64;
import android.util.Size;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

/**
 * Ponte entre o index.html e o Android: permissao de audio, leitura
 * da biblioteca pelo MediaStore e comandos para o PlayerService,
 * que e quem toca de verdade em segundo plano.
 */
public class EmeryMusicPlugin extends CordovaPlugin {

    private static final int PEDIDO_AUDIO = 4101;
    private static final int PEDIDO_NOTIFICACAO = 4102;

    private CallbackContext retornoPermissao;
    private CallbackContext retornoNotificacao;
    private CallbackContext retornoEventos;

    @Override
    public boolean execute(String acao, JSONArray args, CallbackContext retorno) {
        switch (acao) {
            case "requestPermission":
                pedirPermissaoAudio(retorno);
                return true;
            case "requestNotification":
                pedirPermissaoNotificacao(retorno);
                return true;
            case "openSettings":
                abrirConfiguracoes(retorno);
                return true;
            case "listSongs":
                cordova.getThreadPool().execute(() -> listarMusicas(retorno));
                return true;
            case "pickFolder":
                selecionarPasta(retorno);
                return true;
            case "cover":
                cordova.getThreadPool().execute(() -> capa(args, retorno));
                return true;
            case "artistPhoto":
                cordova.getThreadPool().execute(() -> fotoArtista(args, retorno));
                return true;
            case "artistPhotos":
                cordova.getThreadPool().execute(() -> fotosVerticaisArtista(args, retorno));
                return true;
            case "play":
                tocar(args, retorno);
                return true;
            case "pause":
                enviarAoServico(PlayerService.ACAO_PAUSAR);
                retorno.success(estadoAtual());
                return true;
            case "resume":
                enviarAoServico(PlayerService.ACAO_RETOMAR);
                retorno.success(estadoAtual());
                return true;
            case "stop":
                enviarAoServico(PlayerService.ACAO_PARAR);
                retorno.success(estadoAtual());
                return true;
            case "seek":
                Intent busca = new Intent(cordova.getActivity(), PlayerService.class);
                busca.setAction(PlayerService.ACAO_BUSCAR);
                busca.putExtra(PlayerService.EXTRA_POSICAO, args.optDouble(0, 0));
                iniciarServico(busca);
                retorno.success(estadoAtual());
                return true;
            case "getState":
                retorno.success(estadoAtual());
                return true;
            case "setEventCallback":
                retornoEventos = retorno;
                PlayerService.definirOuvinte(evento -> {
                    CallbackContext destino = retornoEventos;
                    if (destino == null) return;
                    PluginResult resultado = new PluginResult(PluginResult.Status.OK, evento);
                    resultado.setKeepCallback(true);
                    destino.sendPluginResult(resultado);
                });
                PluginResult pronto = new PluginResult(PluginResult.Status.NO_RESULT);
                pronto.setKeepCallback(true);
                retorno.sendPluginResult(pronto);
                return true;
            default:
                return false;
        }
    }


    private CallbackContext retornoPasta;
    private static final int PEDIDO_PASTA = 4103;

    @Override
    public void onActivityResult(int codigo, int resultado, Intent dados) {
        super.onActivityResult(codigo, resultado, dados);
        if (codigo != PEDIDO_PASTA || retornoPasta == null) return;
        CallbackContext retorno = retornoPasta;
        retornoPasta = null;
        if (resultado != android.app.Activity.RESULT_OK || dados == null || dados.getData() == null) {
            retorno.success(0);
            return;
        }
        Uri pasta = dados.getData();
        try {
            cordova.getActivity().getContentResolver().takePersistableUriPermission(
                    pasta, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) {}
        cordova.getActivity().getSharedPreferences("emery-music", Context.MODE_PRIVATE)
                .edit().putString("pasta", pasta.toString()).apply();
        retorno.success(1);
    }

    private void selecionarPasta(CallbackContext retorno) {
        retornoPasta = retorno;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        cordova.startActivityForResult(this, intent, PEDIDO_PASTA);
    }

    private JSONArray listarDaPasta(Context contexto, Uri pasta) throws Exception {
        JSONArray musicas = new JSONArray();
        java.util.ArrayDeque<Uri> fila = new java.util.ArrayDeque<>();
        fila.add(android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(
                pasta, android.provider.DocumentsContract.getTreeDocumentId(pasta)));
        int contador = 0;
        while (!fila.isEmpty() && contador < 5000) {
            Uri filhos = fila.poll();
            try (Cursor c = contexto.getContentResolver().query(filhos,
                    new String[]{android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                            android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                            android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE,
                            android.provider.DocumentsContract.Document.COLUMN_LAST_MODIFIED},
                    null, null, null)) {
                if (c == null) continue;
                while (c.moveToNext()) {
                    String docId = c.getString(0);
                    String nome = c.getString(1);
                    String mime = c.getString(2);
                    Uri doc = android.provider.DocumentsContract.buildDocumentUriUsingTree(pasta, docId);
                    if (android.provider.DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                        fila.add(android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(pasta, docId));
                        continue;
                    }
                    if (mime == null || !mime.startsWith("audio/")) continue;
                    android.media.MediaMetadataRetriever r = new android.media.MediaMetadataRetriever();
                    try {
                        r.setDataSource(contexto, doc);
                        String titulo = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_TITLE);
                        String artista = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_ARTIST);
                        String album = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_ALBUM);
                        String ano = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_YEAR);
                        String genero = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_GENRE);
                        String faixa = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER);
                        String dur = r.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION);
                        long durMs = dur == null ? 0 : Long.parseLong(dur);
                        if (durMs <= 0) continue;
                        JSONObject m = new JSONObject();
                        m.put("id", Math.abs(docId.hashCode()));
                        m.put("titulo", limpar(titulo != null ? titulo : nome));
                        m.put("artista", limpar(artista));
                        m.put("album", limpar(album));
                        m.put("albumId", Math.abs(((artista==null?"":artista)+(album==null?"":album)).hashCode()));
                        m.put("ano", ano == null ? 0 : Integer.parseInt(ano.substring(0, Math.min(4, ano.length()))));
                        m.put("genero", limpar(genero));
                        m.put("duracao", durMs / 1000.0);
                        m.put("faixa", faixa == null ? 0 : Integer.parseInt(faixa.split("/")[0]));
                        m.put("adicionadaEm", c.getLong(3) / 1000);
                        m.put("uri", doc.toString());
                        musicas.put(m);
                        contador++;
                    } catch (Exception ignored) {
                    } finally {
                        try { r.release(); } catch (Exception ignored) {}
                    }
                }
            }
        }
        return musicas;
    }

    /* ---------------- Permissoes ---------------- */

    private String permissaoAudio() {
        return Build.VERSION.SDK_INT >= 33
                ? Manifest.permission.READ_MEDIA_AUDIO
                : Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private void pedirPermissaoAudio(CallbackContext retorno) {
        if (cordova.hasPermission(permissaoAudio())) {
            retorno.success(1);
            return;
        }
        retornoPermissao = retorno;
        cordova.requestPermission(this, PEDIDO_AUDIO, permissaoAudio());
    }

    private void pedirPermissaoNotificacao(CallbackContext retorno) {
        if (Build.VERSION.SDK_INT < 33
                || cordova.hasPermission(Manifest.permission.POST_NOTIFICATIONS)) {
            retorno.success(1);
            return;
        }
        retornoNotificacao = retorno;
        cordova.requestPermission(this, PEDIDO_NOTIFICACAO,
                Manifest.permission.POST_NOTIFICATIONS);
    }

    @Override
    public void onRequestPermissionResult(int codigo, String[] permissoes,
                                          int[] resultados) {
        boolean concedida = resultados.length > 0
                && resultados[0] == PackageManager.PERMISSION_GRANTED;
        if (codigo == PEDIDO_AUDIO && retornoPermissao != null) {
            retornoPermissao.success(concedida ? 1 : 0);
            retornoPermissao = null;
        } else if (codigo == PEDIDO_NOTIFICACAO && retornoNotificacao != null) {
            retornoNotificacao.success(concedida ? 1 : 0);
            retornoNotificacao = null;
        }
    }

    private void abrirConfiguracoes(CallbackContext retorno) {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + cordova.getActivity().getPackageName()));
            cordova.getActivity().startActivity(intent);
            retorno.success(1);
        } catch (Exception erro) {
            retorno.error("Nao foi possivel abrir as configuracoes.");
        }
    }

    /* ---------------- Biblioteca ---------------- */

    private void listarMusicas(CallbackContext retorno) {
        Context contexto = cordova.getActivity().getApplicationContext();
        String pastaSalva = contexto.getSharedPreferences("emery-music", Context.MODE_PRIVATE)
                .getString("pasta", "");
        if (!pastaSalva.isEmpty()) {
            try {
                JSONArray daPasta = listarDaPasta(contexto, Uri.parse(pastaSalva));
                if (daPasta.length() > 0) { retorno.success(daPasta); return; }
            } catch (Exception ignored) {}
        }
        JSONArray musicas = new JSONArray();

        boolean temGenero = Build.VERSION.SDK_INT >= 30;
        String[] colunas = temGenero
                ? new String[]{
                        MediaStore.Audio.Media._ID,
                        MediaStore.Audio.Media.TITLE,
                        MediaStore.Audio.Media.ARTIST,
                        MediaStore.Audio.Media.ALBUM,
                        MediaStore.Audio.Media.ALBUM_ID,
                        MediaStore.Audio.Media.YEAR,
                        MediaStore.Audio.Media.GENRE,
                        MediaStore.Audio.Media.DURATION,
                        MediaStore.Audio.Media.TRACK,
                        MediaStore.Audio.Media.DATE_ADDED}
                : new String[]{
                        MediaStore.Audio.Media._ID,
                        MediaStore.Audio.Media.TITLE,
                        MediaStore.Audio.Media.ARTIST,
                        MediaStore.Audio.Media.ALBUM,
                        MediaStore.Audio.Media.ALBUM_ID,
                        MediaStore.Audio.Media.YEAR,
                        MediaStore.Audio.Media.DURATION,
                        MediaStore.Audio.Media.TRACK,
                        MediaStore.Audio.Media.DATE_ADDED};

        Uri colecao = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String selecao = MediaStore.Audio.Media.IS_MUSIC + " != 0";
        String ordem = MediaStore.Audio.Media.TITLE + " COLLATE NOCASE ASC";

        try (Cursor cursor = contexto.getContentResolver()
                .query(colecao, colunas, selecao, null, ordem)) {
            if (cursor == null) {
                retorno.success(musicas);
                return;
            }
            int iId = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
            int iTitulo = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
            int iArtista = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
            int iAlbum = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM);
            int iAlbumId = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID);
            int iAno = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR);
            int iGenero = temGenero
                    ? cursor.getColumnIndex(MediaStore.Audio.Media.GENRE) : -1;
            int iDuracao = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
            int iFaixa = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK);
            int iAdicionada = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(iId);
                long albumId = cursor.getLong(iAlbumId);
                long duracaoMs = cursor.getLong(iDuracao);
                if (duracaoMs <= 0) continue;

                JSONObject musica = new JSONObject();
                musica.put("id", id);
                musica.put("titulo", limpar(cursor.getString(iTitulo)));
                musica.put("artista", limpar(cursor.getString(iArtista)));
                musica.put("album", limpar(cursor.getString(iAlbum)));
                musica.put("albumId", albumId);
                musica.put("ano", cursor.getInt(iAno));
                musica.put("genero", iGenero >= 0
                        ? limpar(cursor.getString(iGenero)) : "");
                musica.put("duracao", duracaoMs / 1000.0);
                /* TRACK as vezes vem como 1001 (disco 1, faixa 1). */
                int faixa = cursor.getInt(iFaixa);
                musica.put("faixa", faixa >= 1000 ? faixa % 1000 : faixa);
                musica.put("adicionadaEm", cursor.getLong(iAdicionada));
                musica.put("uri", ContentUris.withAppendedId(colecao, id).toString());
                musicas.put(musica);
            }
            retorno.success(musicas);
        } catch (Exception erro) {
            retorno.error("Nao foi possivel ler as musicas do aparelho.");
        }
    }

    private void capa(JSONArray args, CallbackContext retorno) {
        try {
            long albumId = args.optLong(0, 0);
            long musicaId = args.optLong(1, 0);
            String capa = capaDoAlbum(
                    cordova.getActivity().getApplicationContext(), albumId, musicaId);
            retorno.success(capa == null ? "" : capa);
        } catch (Exception erro) {
            retorno.success("");
        }
    }

    private String limpar(String valor) {
        if (valor == null) return "";
        String texto = valor.trim();
        return "<unknown>".equalsIgnoreCase(texto) ? "" : texto;
    }

    /**
     * Capa do album reduzida em data URI, pronta para o WebView.
     * content:// nao carrega dentro do WebView, entao a imagem vai
     * embutida: no maximo 384px, JPEG, uma vez por album.
     */
    private String capaDoAlbum(Context contexto, long albumId, long musicaId) {
        Bitmap bitmap = null;
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                Uri albumUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI, albumId);
                bitmap = contexto.getContentResolver()
                        .loadThumbnail(albumUri, new Size(384, 384), null);
            } catch (Exception ignorado) {
                bitmap = null;
            }
            if (bitmap == null) {
                try {
                    Uri musicaUri = ContentUris.withAppendedId(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, musicaId);
                    bitmap = contexto.getContentResolver()
                            .loadThumbnail(musicaUri, new Size(384, 384), null);
                } catch (Exception ignorado) {
                    bitmap = null;
                }
            }
        }
        if (bitmap == null) {
            Uri capaUri = ContentUris.withAppendedId(
                    Uri.parse("content://media/external/audio/albumart"), albumId);
            try (InputStream entrada = contexto.getContentResolver()
                    .openInputStream(capaUri)) {
                if (entrada != null) bitmap = BitmapFactory.decodeStream(entrada);
            } catch (Exception ignorado) {
                bitmap = null;
            }
        }
        if (bitmap == null) return "";

        int maior = Math.max(bitmap.getWidth(), bitmap.getHeight());
        if (maior > 384) {
            float escala = 384f / maior;
            bitmap = Bitmap.createScaledBitmap(bitmap,
                    Math.max(1, Math.round(bitmap.getWidth() * escala)),
                    Math.max(1, Math.round(bitmap.getHeight() * escala)), true);
        }
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 82, saida);
        return "data:image/jpeg;base64,"
                + Base64.encodeToString(saida.toByteArray(), Base64.NO_WRAP);
    }


    /* ---------------- Fotos do artista ----------------
       A busca roda aqui, no nativo, porque o Deezer nao manda
       cabecalho CORS e o fetch do WebView era bloqueado: a foto
       nunca chegava. Baixa uma vez, recorta, guarda em arquivo no
       aparelho e devolve data URI. Nas proximas aberturas le do
       arquivo, sem internet. */

    private File pastaFotos(Context contexto) {
        File pasta = new File(contexto.getFilesDir(), "artistas");
        if (!pasta.exists()) pasta.mkdirs();
        return pasta;
    }

    private String chaveArtista(String nome) {
        try {
            byte[] resumo = MessageDigest.getInstance("SHA-256")
                    .digest(nome.trim().toLowerCase(Locale.ROOT)
                            .getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < 12; i++) hex.append(String.format("%02x", resumo[i]));
            return hex.toString();
        } catch (Exception erro) {
            return String.valueOf(Math.abs(nome.hashCode()));
        }
    }

    private byte[] baixarBytes(String endereco) throws Exception {
        HttpURLConnection conexao = (HttpURLConnection) new URL(endereco).openConnection();
        conexao.setConnectTimeout(8000);
        conexao.setReadTimeout(12000);
        conexao.setRequestProperty("User-Agent",
                "emery-music/0.2.6 (emery.devsupport@gmail.com)");
        conexao.setInstanceFollowRedirects(true);
        try {
            int codigo = conexao.getResponseCode();
            if (codigo < 200 || codigo >= 300) throw new Exception("http " + codigo);
            try (InputStream entrada = conexao.getInputStream();
                 ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
                byte[] bloco = new byte[16384];
                int lidos;
                while ((lidos = entrada.read(bloco)) > 0) {
                    saida.write(bloco, 0, lidos);
                    if (saida.size() > 12 * 1024 * 1024) throw new Exception("grande");
                }
                return saida.toByteArray();
            }
        } finally {
            conexao.disconnect();
        }
    }

    private String baixarTexto(String endereco) throws Exception {
        return new String(baixarBytes(endereco), StandardCharsets.UTF_8);
    }

    private String normalizarNome(String texto) {
        String semAcento = Normalizer.normalize(texto == null ? "" : texto,
                Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }

    private Bitmap recortar(Bitmap origem, int larguraAlvo, int alturaAlvo) {
        float proporcaoAlvo = (float) larguraAlvo / alturaAlvo;
        int largura = origem.getWidth();
        int altura = origem.getHeight();
        int corteLargura = largura;
        int corteAltura = Math.round(largura / proporcaoAlvo);
        if (corteAltura > altura) {
            corteAltura = altura;
            corteLargura = Math.round(altura * proporcaoAlvo);
        }
        int x = Math.max(0, (largura - corteLargura) / 2);
        /* Rosto costuma morar no terco de cima: no corte vertical,
           comeca um pouco acima do meio. */
        int y = alturaAlvo > larguraAlvo
                ? Math.max(0, Math.min(altura - corteAltura,
                        Math.round((altura - corteAltura) * 0.28f)))
                : Math.max(0, (altura - corteAltura) / 2);
        Bitmap cortado = Bitmap.createBitmap(origem, x, y, corteLargura, corteAltura);
        /* Nunca ampliar alem da fonte: ampliar foto pequena era o
           que deixava o topo do artista borrado. */
        if (corteLargura <= larguraAlvo && corteAltura <= alturaAlvo) return cortado;
        float escala = Math.min((float) larguraAlvo / corteLargura,
                (float) alturaAlvo / corteAltura);
        return Bitmap.createScaledBitmap(cortado,
                Math.max(1, Math.round(corteLargura * escala)),
                Math.max(1, Math.round(corteAltura * escala)), true);
    }

    /* Foto oficial inteira: reduz so o tamanho, nunca recorta.
       Recorte vertical de foto horizontal era o que deixava so a
       orelha e o cabelo da Taylor Swift na tela. Quem enquadra e
       a interface, com a propria foto desfocada atras. */
    private Bitmap reduzirInteira(Bitmap origem, int maiorLado) {
        int largura = origem.getWidth();
        int altura = origem.getHeight();
        int maior = Math.max(largura, altura);
        if (maior <= maiorLado) return origem;
        float escala = (float) maiorLado / maior;
        return Bitmap.createScaledBitmap(origem,
                Math.max(1, Math.round(largura * escala)),
                Math.max(1, Math.round(altura * escala)), true);
    }

    private String guardarEDevolver(File arquivo, Bitmap bitmap, int qualidade) throws Exception {
        try (FileOutputStream saida = new FileOutputStream(arquivo)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, qualidade, saida);
        }
        podarCacheFotos(arquivo.getParentFile());
        return lerComoDataUri(arquivo);
    }

    private String lerComoDataUri(File arquivo) throws Exception {
        try (InputStream entrada = new FileInputStream(arquivo);
             ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            byte[] bloco = new byte[16384];
            int lidos;
            while ((lidos = entrada.read(bloco)) > 0) saida.write(bloco, 0, lidos);
            return "data:image/jpeg;base64,"
                    + Base64.encodeToString(saida.toByteArray(), Base64.NO_WRAP);
        }
    }

    /* Teto de cache: fotos antigas saem primeiro. */
    private void podarCacheFotos(File pasta) {
        try {
            File[] arquivos = pasta.listFiles();
            if (arquivos == null) return;
            long total = 0;
            for (File arquivo : arquivos) total += arquivo.length();
            long teto = 150L * 1024 * 1024;
            if (total <= teto) return;
            Arrays.sort(arquivos, Comparator.comparingLong(File::lastModified));
            for (File arquivo : arquivos) {
                if (total <= teto) break;
                long tamanho = arquivo.length();
                if (arquivo.delete()) total -= tamanho;
            }
        } catch (Exception ignorado) {}
    }

    /* Cache antigo de baixa resolucao sai sozinho na atualizacao:
       arquivos das versoes anteriores sao apagados na primeira
       busca de foto, sem o Emerson precisar limpar nada. */
    private static boolean cacheAntigoLimpo = false;
    private void limparCacheAntigo(File pasta) {
        if (cacheAntigoLimpo) return;
        cacheAntigoLimpo = true;
        try {
            File[] arquivos = pasta.listFiles();
            if (arquivos == null) return;
            for (File arquivo : arquivos) {
                String nome = arquivo.getName();
                if (nome.contains("-v1") || nome.contains("-v2")
                        || nome.contains("-v3") || nome.contains("-v4")
                        || nome.endsWith("-audiodb.json")) {
                    arquivo.delete();
                }
            }
        } catch (Exception ignorado) {}
    }

    /* Foto guardada pequena demais nao serve: apaga e busca de novo
       em alta, em vez de mostrar borrada pra sempre. */
    private boolean fotoGuardadaBoa(File arquivo, int minimo) {
        try {
            BitmapFactory.Options opcoes = new BitmapFactory.Options();
            opcoes.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(arquivo.getAbsolutePath(), opcoes);
            return Math.min(opcoes.outWidth, opcoes.outHeight) >= minimo;
        } catch (Exception erro) {
            return false;
        }
    }

    /* Tela cheia estilo Groove: foto larga demais obriga zoom
       absurdo numa tela em pe e sobra orelha. Pontua pela
       proximidade da proporcao de tela em pe e pela resolucao;
       proporcao acima de 1,5 e descartada. */
    private double pontuacaoTelaCheia(Bitmap bitmap) {
        if (bitmap == null) return -1;
        int largura = bitmap.getWidth();
        int altura = bitmap.getHeight();
        if (largura < 600 || altura < 600) return -1;
        double proporcao = (double) largura / altura;
        if (proporcao > 1.5) return -1;
        double distancia = Math.abs(Math.log(proporcao / 0.75));
        return 100 - distancia * 55
                + Math.min(20, Math.min(largura, altura) / 80.0);
    }

    private boolean marcadorRecente(File marcador) {
        return marcador.exists()
                && System.currentTimeMillis() - marcador.lastModified() < 7L * 24 * 3600 * 1000;
    }

    private void marcarSemFoto(File marcador) {
        try (FileOutputStream saida = new FileOutputStream(marcador)) {
            saida.write(1);
        } catch (Exception ignorado) {}
    }

    /* TheAudioDB: fanart e thumb de artista em alta, com a chave
       publica de teste documentada por eles. Last.fm nao serve
       mais para foto (placeholder desde 2020) e fanart.tv exige
       chave propria; Deezer entra junto com picture_xl 1000x1000.
       As URLs ficam guardadas em arquivo para a foto quadrada e
       as do reprodutor nao chamarem a API duas vezes. */
    private static long ultimaChamadaAudioDb = 0;

    private JSONObject buscarAudioDb(String nome, File pasta, String chave) {
        File cache = new File(pasta, chave + "-audiodb-v5.json");
        try {
            if (cache.exists() && cache.length() > 0) {
                byte[] bytes = new byte[(int) cache.length()];
                try (FileInputStream entrada = new FileInputStream(cache)) {
                    int lidos = entrada.read(bytes);
                    if (lidos > 0) return new JSONObject(new String(bytes, 0, lidos, StandardCharsets.UTF_8));
                }
            }
        } catch (Exception ignorado) {}
        try {
            synchronized (EmeryMusicPlugin.class) {
                long espera = 2100 - (System.currentTimeMillis() - ultimaChamadaAudioDb);
                if (espera > 0) Thread.sleep(espera);
                ultimaChamadaAudioDb = System.currentTimeMillis();
            }
            String endereco = "https://www.theaudiodb.com/api/v1/json/123/search.php?s="
                    + URLEncoder.encode(nome, "UTF-8");
            JSONObject dados = new JSONObject(baixarTexto(endereco));
            JSONArray artistas = dados.optJSONArray("artists");
            if (artistas == null || artistas.length() == 0) return null;
            String alvo = normalizarNome(nome);
            JSONObject achado = null;
            for (int i = 0; i < artistas.length(); i++) {
                JSONObject item = artistas.optJSONObject(i);
                if (item != null && normalizarNome(item.optString("strArtist")).equals(alvo)) {
                    achado = item;
                    break;
                }
            }
            if (achado == null) return null;
            JSONObject urls = new JSONObject();
            String[] campos = {"strArtistThumb", "strArtistWideThumb",
                    "strArtistFanart", "strArtistFanart2", "strArtistFanart3",
                    "strArtistFanart4", "strArtistClearart", "strArtistBanner"};
            for (String campo : campos) {
                String url = achado.optString(campo, "");
                if (url != null && url.startsWith("http")) urls.put(campo, url);
            }
            try (FileOutputStream saida = new FileOutputStream(cache)) {
                saida.write(urls.toString().getBytes(StandardCharsets.UTF_8));
            } catch (Exception ignorado) {}
            return urls;
        } catch (Exception erro) {
            return null;
        }
    }


    /* Deezer: busca o artista pelo nome e devolve picture_xl
       (1000x1000), preferindo nome exato normalizado. */
    private String buscarFotoDeezer(String nome) throws Exception {
        String endereco = "https://api.deezer.com/search/artist?limit=10&q="
                + URLEncoder.encode(nome, "UTF-8");
        JSONObject dados = new JSONObject(baixarTexto(endereco));
        JSONArray artistas = dados.optJSONArray("data");
        if (artistas == null || artistas.length() == 0) return null;
        String alvo = normalizarNome(nome);
        String primeira = null;
        for (int i = 0; i < artistas.length(); i++) {
            JSONObject item = artistas.optJSONObject(i);
            if (item == null) continue;
            String url = item.optString("picture_xl", "");
            if (url.isEmpty()) url = item.optString("picture_big", "");
            if (url.isEmpty()) continue;
            if (primeira == null) primeira = url;
            if (normalizarNome(item.optString("name")).equals(alvo)) return url;
        }
        return primeira;
    }

    private Bitmap baixarBitmap(String url) {
        try {
            byte[] bytes = baixarBytes(url);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception erro) {
            return null;
        }
    }

    /* Foto quadrada em alta: compara Deezer picture_xl (1000x1000)
       com o thumb do TheAudioDB e fica com a maior, recortada ate
       1000x1000 sem ampliar. Sem as duas, Commons em alta. */
    private void fotoArtista(JSONArray args, CallbackContext retorno) {
        String nome = args.optString(0, "").trim();
        if (nome.isEmpty()) { retorno.success(""); return; }
        Context contexto = cordova.getActivity().getApplicationContext();
        File pasta = pastaFotos(contexto);
        String chave = chaveArtista(nome);
        limparCacheAntigo(pasta);
        File arquivo = new File(pasta, chave + "-groove-v5.jpg");
        File marcador = new File(pasta, chave + "-groove-v5.sem");
        try {
            if (arquivo.exists() && arquivo.length() > 0) {
                if (fotoGuardadaBoa(arquivo, 500)) {
                    retorno.success(lerComoDataUri(arquivo));
                    return;
                }
                arquivo.delete();
            }
            if (marcadorRecente(marcador)) { retorno.success(""); return; }
            Bitmap melhor = null;
            String deezer = null;
            try { deezer = buscarFotoDeezer(nome); } catch (Exception ignorado) {}
            if (deezer != null) melhor = baixarBitmap(deezer);
            JSONObject audioDb = buscarAudioDb(nome, pasta, chave);
            if (audioDb != null) {
                String[] campos = {"strArtistThumb", "strArtistFanart", "strArtistFanart2", "strArtistWideThumb"};
                for (String campo : campos) {
                    String url = audioDb.optString(campo, "");
                    if (url.isEmpty()) continue;
                    Bitmap candidata = baixarBitmap(url);
                    if (candidata == null) continue;
                    if (pontuacaoTelaCheia(candidata)
                            > pontuacaoTelaCheia(melhor)) melhor = candidata;
                }
            }
            if (pontuacaoTelaCheia(melhor) < 0) {
                List<String> doCommons = buscarFotosCommons(nome, true, 1);
                if (!doCommons.isEmpty()) {
                    Bitmap doCommonsBitmap = baixarBitmap(doCommons.get(0));
                    if (pontuacaoTelaCheia(doCommonsBitmap)
                            > pontuacaoTelaCheia(melhor)) melhor = doCommonsBitmap;
                }
            }
            if (pontuacaoTelaCheia(melhor) < 0) melhor = null;
            if (melhor == null) {
                marcarSemFoto(marcador);
                retorno.success("");
                return;
            }
            retorno.success(guardarEDevolver(arquivo, reduzirInteira(melhor, 1600), 88));
        } catch (Exception erro) {
            retorno.error("foto indisponivel");
        }
    }

    /* Fotos verticais do Wikimedia Commons: busca pelo nome entre
       aspas, so imagem em pe, grande, com o nome do artista no
       titulo do arquivo e sem cara de capa, logo ou cartaz. */
    private List<String> buscarFotosCommons(String nome, boolean soVerticais, int limite)
            throws Exception {
        String consulta = "\"" + nome + "\" filetype:bitmap";
        String endereco = "https://commons.wikimedia.org/w/api.php?action=query"
                + "&format=json&generator=search&gsrnamespace=6&gsrlimit=30"
                + "&prop=imageinfo&iiprop=url%7Csize%7Cmime&iiurlwidth=1600"
                + "&gsrsearch=" + URLEncoder.encode(consulta, "UTF-8");
        JSONObject dados = new JSONObject(baixarTexto(endereco));
        JSONObject paginas = dados.optJSONObject("query") == null
                ? null : dados.optJSONObject("query").optJSONObject("pages");
        List<String> urls = new ArrayList<>();
        if (paginas == null) return urls;
        String nomeNormal = normalizarNome(nome);
        String[] palavrasNome = nomeNormal.split(" ");
        List<JSONObject> ordenadas = new ArrayList<>();
        java.util.Iterator<String> chaves = paginas.keys();
        while (chaves.hasNext()) {
            JSONObject pagina = paginas.optJSONObject(chaves.next());
            if (pagina != null) ordenadas.add(pagina);
        }
        ordenadas.sort(Comparator.comparingInt(p -> p.optInt("index", 999)));
        String[] proibidas = {"logo", "album cover", "cover art", "poster",
                "screenshot", "signature", "autograph", "ticket", "setlist"};
        for (JSONObject pagina : ordenadas) {
            if (urls.size() >= limite) break;
            String titulo = normalizarNome(pagina.optString("title", ""));
            boolean temNome = titulo.contains(nomeNormal);
            if (!temNome && palavrasNome.length > 1) {
                int presentes = 0;
                for (String palavra : palavrasNome) {
                    if (palavra.length() > 2 && titulo.contains(palavra)) presentes++;
                }
                temNome = presentes >= palavrasNome.length - 1;
            }
            if (!temNome) continue;
            boolean proibida = false;
            for (String palavra : proibidas) if (titulo.contains(palavra)) proibida = true;
            if (proibida) continue;
            JSONArray infos = pagina.optJSONArray("imageinfo");
            if (infos == null || infos.length() == 0) continue;
            JSONObject info = infos.optJSONObject(0);
            if (info == null) continue;
            String mime = info.optString("mime", "");
            if (!mime.equals("image/jpeg") && !mime.equals("image/png")) continue;
            int largura = info.optInt("width", 0);
            int altura = info.optInt("height", 0);
            if (largura < 900 || altura < 900) continue;
            if (soVerticais && (altura < largura * 1.12 || altura < 1200)) continue;
            String url = info.optString("thumburl", "");
            if (url.isEmpty()) url = info.optString("url", "");
            if (!url.isEmpty()) urls.add(url);
        }
        return urls;
    }

    /* Fotos do reprodutor: oficiais promocionais em alta, fanart
       do TheAudioDB primeiro, depois o picture_xl do Deezer, e o
       Commons so como reserva quando nao ha oficial. Nao precisa
       ser vertical e nada e recortado: a foto vai inteira e a
       interface preenche com o desfoque dela mesma atras.
       fanart.tv ficou de fora porque exige chave propria. */
    private void fotosVerticaisArtista(JSONArray args, CallbackContext retorno) {
        String nome = args.optString(0, "").trim();
        JSONArray resultado = new JSONArray();
        if (nome.isEmpty()) { retorno.success(resultado); return; }
        Context contexto = cordova.getActivity().getApplicationContext();
        File pasta = pastaFotos(contexto);
        String chave = chaveArtista(nome);
        limparCacheAntigo(pasta);
        File marcador = new File(pasta, chave + "-groove-v5.sem");
        try {
            List<File> guardadas = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                File arquivo = new File(pasta, chave + "-groove-v5-" + i + ".jpg");
                if (arquivo.exists() && arquivo.length() > 0) {
                    if (fotoGuardadaBoa(arquivo, 500)) guardadas.add(arquivo);
                    else arquivo.delete();
                }
            }
            if (!guardadas.isEmpty()) {
                for (File arquivo : guardadas) resultado.put(lerComoDataUri(arquivo));
                retorno.success(resultado);
                return;
            }
            if (marcadorRecente(marcador)) { retorno.success(resultado); return; }
            List<Bitmap> candidatas = new ArrayList<>();
            JSONObject audioDb = buscarAudioDb(nome, pasta, chave);
            if (audioDb != null) {
                String[] campos = {"strArtistThumb", "strArtistFanart",
                        "strArtistFanart2", "strArtistFanart3",
                        "strArtistFanart4", "strArtistWideThumb",
                        "strArtistClearart"};
                for (String campo : campos) {
                    String url = audioDb.optString(campo, "");
                    if (url.isEmpty()) continue;
                    Bitmap bitmap = baixarBitmap(url);
                    if (pontuacaoTelaCheia(bitmap) >= 0) candidatas.add(bitmap);
                }
            }
            try {
                String fotoUrl = buscarFotoDeezer(nome);
                if (fotoUrl != null) {
                    Bitmap bitmap = baixarBitmap(fotoUrl);
                    if (pontuacaoTelaCheia(bitmap) >= 0) candidatas.add(bitmap);
                }
            } catch (Exception ignorado) {}
            if (candidatas.size() < 2) {
                for (String url : buscarFotosCommons(nome, true, 5)) {
                    Bitmap bitmap = baixarBitmap(url);
                    if (pontuacaoTelaCheia(bitmap) >= 0) candidatas.add(bitmap);
                }
            }
            candidatas.sort((a, b) -> Double.compare(
                    pontuacaoTelaCheia(b), pontuacaoTelaCheia(a)));
            int indice = 0;
            for (Bitmap bitmap : candidatas) {
                if (indice >= 5) break;
                File arquivo = new File(pasta, chave + "-groove-v5-" + indice + ".jpg");
                resultado.put(guardarEDevolver(arquivo, reduzirInteira(bitmap, 1600), 88));
                indice++;
            }
            if (resultado.length() == 0) marcarSemFoto(marcador);
            retorno.success(resultado);
        } catch (Exception erro) {
            retorno.error("fotos indisponiveis");
        }
    }

    /* ---------------- Reproducao ---------------- */

    private void tocar(JSONArray args, CallbackContext retorno) {
        JSONObject faixa = args.optJSONObject(0);
        if (faixa == null || faixa.optString("uri").isEmpty()) {
            retorno.error("Musica sem arquivo para tocar.");
            return;
        }
        /* A capa vai por campo estatico, nao pelo Intent: data URI
           grande demais para o limite de extras do Android. */
        PlayerService.capaPendente = decodificarCapa(faixa.optString("capa"));
        Intent intent = new Intent(cordova.getActivity(), PlayerService.class);
        intent.setAction(PlayerService.ACAO_TOCAR);
        intent.putExtra(PlayerService.EXTRA_ID, faixa.optString("id"));
        intent.putExtra(PlayerService.EXTRA_URI, faixa.optString("uri"));
        intent.putExtra(PlayerService.EXTRA_TITULO, faixa.optString("titulo"));
        intent.putExtra(PlayerService.EXTRA_ARTISTA, faixa.optString("artista"));
        intent.putExtra(PlayerService.EXTRA_ALBUM, faixa.optString("album"));
        intent.putExtra(PlayerService.EXTRA_DURACAO, faixa.optDouble("duracao", 0));
        iniciarServico(intent);
        retorno.success(estadoAtual());
    }

    private Bitmap decodificarCapa(String dataUri) {
        if (dataUri == null || !dataUri.startsWith("data:image")) return null;
        int virgula = dataUri.indexOf(',');
        if (virgula < 0) return null;
        try {
            byte[] bytes = Base64.decode(dataUri.substring(virgula + 1), Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception erro) {
            return null;
        }
    }

    private void enviarAoServico(String acao) {
        Intent intent = new Intent(cordova.getActivity(), PlayerService.class);
        intent.setAction(acao);
        iniciarServico(intent);
    }

    private void iniciarServico(Intent intent) {
        Context contexto = cordova.getActivity();
        /* Servico em primeiro plano desde o primeiro comando, para o
           Android nao matar a reproducao com a tela apagada. */
        if (Build.VERSION.SDK_INT >= 26) {
            contexto.startForegroundService(intent);
        } else {
            contexto.startService(intent);
        }
    }

    private JSONObject estadoAtual() {
        try {
            return PlayerService.estadoJson();
        } catch (JSONException erro) {
            return new JSONObject();
        }
    }

    @Override
    public void onDestroy() {
        /* Fechar o app nao para a musica: quem manda e a notificacao.
           So o canal de eventos morre junto com a tela. */
        retornoEventos = null;
        super.onDestroy();
    }
}
