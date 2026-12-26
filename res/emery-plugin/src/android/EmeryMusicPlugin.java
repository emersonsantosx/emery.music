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
import java.io.InputStream;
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
            case "cover":
                cordova.getThreadPool().execute(() -> capa(args, retorno));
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
