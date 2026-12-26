package com.emery.music;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Servico em primeiro plano que toca a musica de verdade: MediaPlayer
 * com wake lock, notificacao com controles, sessao de midia para a
 * tela de bloqueio e os fones, e eventos de volta para o JS decidir
 * a fila (proxima, anterior, fim da faixa).
 */
public class PlayerService extends Service {

    public static final String ACAO_TOCAR = "com.emery.music.TOCAR";
    public static final String ACAO_PAUSAR = "com.emery.music.PAUSAR";
    public static final String ACAO_RETOMAR = "com.emery.music.RETOMAR";
    public static final String ACAO_ALTERNAR = "com.emery.music.ALTERNAR";
    public static final String ACAO_PARAR = "com.emery.music.PARAR";
    public static final String ACAO_BUSCAR = "com.emery.music.BUSCAR";
    public static final String ACAO_PROXIMA = "com.emery.music.PROXIMA";
    public static final String ACAO_ANTERIOR = "com.emery.music.ANTERIOR";

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_URI = "uri";
    public static final String EXTRA_TITULO = "titulo";
    public static final String EXTRA_ARTISTA = "artista";
    public static final String EXTRA_ALBUM = "album";
    public static final String EXTRA_DURACAO = "duracao";
    public static final String EXTRA_POSICAO = "posicao";

    private static final int NOTIFICACAO_ID = 4201;
    private static final String CANAL_ID = "reproducao";

    public interface Ouvinte {
        void aoEvento(JSONObject evento);
    }

    private static Ouvinte ouvinte;
    /* Capa da faixa que vai tocar, entregue pelo plugin fora do
       Intent para nao estourar o limite de extras. */
    public static Bitmap capaPendente;

    private static String atualId = "";
    private static String atualTitulo = "";
    private static String atualArtista = "";
    private static boolean tocando = false;
    private static double posicaoSegundos = 0;
    private static double duracaoSegundos = 0;

    private MediaPlayer player;
    private MediaSession sessao;
    private AudioManager audioManager;
    private AudioFocusRequest pedidoFoco;
    private boolean focoPerdidoPausou = false;
    private Bitmap capaAtual;
    private String albumAtual = "";
    private boolean preparado = false;
    private boolean emPrimeiroPlano = false;
    private boolean querTocar = false;
    private final Handler relogio = new Handler(Looper.getMainLooper());
    private BroadcastReceiver fonesReceiver;

    private final Runnable pulso = new Runnable() {
        @Override
        public void run() {
            atualizarPosicao();
            enviarEstado();
            if (tocando) relogio.postDelayed(this, 500);
        }
    };

    public static void definirOuvinte(Ouvinte novo) {
        ouvinte = novo;
    }

    public static JSONObject estadoJson() throws JSONException {
        JSONObject estado = new JSONObject();
        estado.put("tipo", "estado");
        estado.put("id", atualId);
        estado.put("tocando", tocando);
        estado.put("posicao", posicaoSegundos);
        estado.put("duracao", duracaoSegundos);
        return estado;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        criarCanal();
        criarSessao();
        registrarFones();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String acao = intent == null ? null : intent.getAction();
        if (acao == null) acao = ACAO_ALTERNAR;
        switch (acao) {
            case ACAO_TOCAR:
                tocarNova(intent);
                break;
            case ACAO_PAUSAR:
                pausar();
                break;
            case ACAO_RETOMAR:
                retomar();
                break;
            case ACAO_ALTERNAR:
                if (tocando) pausar(); else retomar();
                break;
            case ACAO_BUSCAR:
                buscar(intent.getDoubleExtra(EXTRA_POSICAO, 0));
                break;
            case ACAO_PROXIMA:
                enviarEventoSimples("proxima");
                break;
            case ACAO_ANTERIOR:
                enviarEventoSimples("anterior");
                break;
            case ACAO_PARAR:
                pararTudo();
                break;
            default:
                break;
        }
        /* Se o sistema matar e recriar o servico, ele volta sem
           musica: melhor nao recriar sozinho. */
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        relogio.removeCallbacks(pulso);
        if (fonesReceiver != null) {
            try { unregisterReceiver(fonesReceiver); } catch (Exception ignorado) {}
            fonesReceiver = null;
        }
        liberarPlayer();
        if (sessao != null) {
            sessao.setActive(false);
            sessao.release();
            sessao = null;
        }
        abandonarFoco();
        tocando = false;
        super.onDestroy();
    }

    /* ---------------- Reproducao ---------------- */

    private void tocarNova(Intent intent) {
        atualId = valor(intent, EXTRA_ID);
        atualTitulo = valor(intent, EXTRA_TITULO);
        atualArtista = valor(intent, EXTRA_ARTISTA);
        albumAtual = valor(intent, EXTRA_ALBUM);
        duracaoSegundos = intent.getDoubleExtra(EXTRA_DURACAO, 0);
        posicaoSegundos = 0;
        capaAtual = capaPendente;
        capaPendente = null;
        String uri = valor(intent, EXTRA_URI);

        liberarPlayer();
        preparado = false;
        querTocar = true;
        player = new MediaPlayer();
        player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
        /* Segura a CPU acordada com a tela apagada, so enquanto toca. */
        player.setWakeMode(getApplicationContext(),
                PowerManager.PARTIAL_WAKE_LOCK);
        player.setOnPreparedListener(mp -> {
            preparado = true;
            if (mp.getDuration() > 0) duracaoSegundos = mp.getDuration() / 1000.0;
            if (querTocar) comecar();
            atualizarTudo();
        });
        player.setOnCompletionListener(mp -> {
            tocando = false;
            posicaoSegundos = duracaoSegundos;
            relogio.removeCallbacks(pulso);
            atualizarTudo();
            enviarEventoSimples("fim");
            /* Sem tela ouvindo, ninguem escolhe a proxima: encerra. */
            if (ouvinte == null) pararTudo();
        });
        player.setOnErrorListener((mp, what, extra) -> {
            tocando = false;
            relogio.removeCallbacks(pulso);
            JSONObject evento = new JSONObject();
            try {
                evento.put("tipo", "erro");
                evento.put("id", atualId);
                evento.put("mensagem", "Nao foi possivel tocar esta musica.");
            } catch (JSONException ignorado) {}
            enviar(evento);
            atualizarTudo();
            return true;
        });
        try {
            player.setDataSource(getApplicationContext(), Uri.parse(uri));
            player.prepareAsync();
        } catch (Exception erro) {
            JSONObject evento = new JSONObject();
            try {
                evento.put("tipo", "erro");
                evento.put("id", atualId);
                evento.put("mensagem", "Nao foi possivel tocar esta musica.");
            } catch (JSONException ignorado) {}
            enviar(evento);
        }
        /* Notificacao ja aparece enquanto carrega, com a faixa nova. */
        tocando = true;
        atualizarTudo();
        enviarEstado();
    }

    private void comecar() {
        if (player == null || !preparado) return;
        pedirFoco();
        try {
            player.start();
        } catch (IllegalStateException ignorado) {
            return;
        }
        tocando = true;
        focoPerdidoPausou = false;
        relogio.removeCallbacks(pulso);
        relogio.postDelayed(pulso, 500);
        atualizarTudo();
        enviarEstado();
    }

    private void pausar() {
        querTocar = false;
        if (player != null && preparado) {
            try { player.pause(); } catch (IllegalStateException ignorado) {}
        }
        atualizarPosicao();
        tocando = false;
        relogio.removeCallbacks(pulso);
        atualizarTudo();
        enviarEstado();
    }

    private void retomar() {
        querTocar = true;
        if (player == null) return;
        if (!preparado) {
            /* Ainda carregando: o onPrepared comeca sozinho. */
            tocando = true;
            atualizarTudo();
            enviarEstado();
            return;
        }
        /* Faixa que terminou e o usuario apertou play de novo. */
        if (duracaoSegundos > 0 && posicaoSegundos >= duracaoSegundos - 0.3) {
            buscar(0);
        }
        comecar();
    }

    private void buscar(double segundos) {
        if (player == null) return;
        double destino = Math.max(0, Math.min(segundos,
                duracaoSegundos > 0 ? duracaoSegundos : segundos));
        posicaoSegundos = destino;
        if (preparado) {
            try {
                player.seekTo((int) Math.round(destino * 1000));
            } catch (IllegalStateException ignorado) {}
        }
        atualizarTudo();
        enviarEstado();
    }

    private void pararTudo() {
        querTocar = false;
        tocando = false;
        relogio.removeCallbacks(pulso);
        liberarPlayer();
        abandonarFoco();
        if (sessao != null) sessao.setActive(false);
        /* Quem foi chamado como servico em primeiro plano precisa
           entrar em primeiro plano antes de parar, senao o Android
           derruba o app. Se ainda nao entrou, entra e sai. */
        if (!emPrimeiroPlano) atualizarTudo();
        stopForeground(true);
        emPrimeiroPlano = false;
        stopSelf();
        enviarEstado();
    }

    private void liberarPlayer() {
        if (player != null) {
            try { player.reset(); } catch (Exception ignorado) {}
            player.release();
            player = null;
        }
        preparado = false;
    }

    private void atualizarPosicao() {
        if (player != null && preparado) {
            try {
                posicaoSegundos = player.getCurrentPosition() / 1000.0;
                if (player.getDuration() > 0) {
                    duracaoSegundos = player.getDuration() / 1000.0;
                }
            } catch (IllegalStateException ignorado) {}
        }
    }

    private String valor(Intent intent, String chave) {
        String texto = intent.getStringExtra(chave);
        return texto == null ? "" : texto;
    }

    /* ---------------- Foco de audio e fones ---------------- */

    private final AudioManager.OnAudioFocusChangeListener ouvinteFoco = mudanca -> {
        if (mudanca == AudioManager.AUDIOFOCUS_LOSS
                || mudanca == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            if (tocando) {
                focoPerdidoPausou = true;
                pausar();
            }
        } else if (mudanca == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
            if (player != null) player.setVolume(0.2f, 0.2f);
        } else if (mudanca == AudioManager.AUDIOFOCUS_GAIN) {
            if (player != null) player.setVolume(1f, 1f);
            if (focoPerdidoPausou) {
                focoPerdidoPausou = false;
                retomar();
            }
        }
    };

    private void pedirFoco() {
        if (audioManager == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            pedidoFoco = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build())
                    .setOnAudioFocusChangeListener(ouvinteFoco)
                    .build();
            audioManager.requestAudioFocus(pedidoFoco);
        } else {
            audioManager.requestAudioFocus(ouvinteFoco,
                    AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        }
    }

    private void abandonarFoco() {
        if (audioManager == null) return;
        if (Build.VERSION.SDK_INT >= 26 && pedidoFoco != null) {
            audioManager.abandonAudioFocusRequest(pedidoFoco);
            pedidoFoco = null;
        } else {
            audioManager.abandonAudioFocus(ouvinteFoco);
        }
    }

    private void registrarFones() {
        fonesReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context contexto, Intent intent) {
                /* Tirou o fone: pausa, como todo player faz. */
                if (tocando) pausar();
            }
        };
        IntentFilter filtro = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(fonesReceiver, filtro, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(fonesReceiver, filtro);
        }
    }

    /* ---------------- Notificacao e sessao ---------------- */

    private void criarCanal() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager gerente =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (gerente == null) return;
        NotificationChannel canal = new NotificationChannel(
                CANAL_ID, "Reproducao", NotificationManager.IMPORTANCE_LOW);
        canal.setDescription("Musica tocando no emery. music");
        canal.setShowBadge(false);
        gerente.createNotificationChannel(canal);
    }

    private void criarSessao() {
        sessao = new MediaSession(this, "emery-music");
        sessao.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() { retomar(); }
            @Override public void onPause() { pausar(); }
            @Override public void onSkipToNext() { enviarEventoSimples("proxima"); }
            @Override public void onSkipToPrevious() { enviarEventoSimples("anterior"); }
            @Override public void onSeekTo(long posicaoMs) { buscar(posicaoMs / 1000.0); }
            @Override public void onStop() { pararTudo(); }
        });
        sessao.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS
                | MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);
    }

    private void atualizarTudo() {
        atualizarSessao();
        Notification notificacao = montarNotificacao();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICACAO_ID, notificacao,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIFICACAO_ID, notificacao);
        }
        emPrimeiroPlano = true;
    }

    private void atualizarSessao() {
        if (sessao == null) return;
        MediaMetadata.Builder meta = new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, atualTitulo)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, atualArtista)
                .putString(MediaMetadata.METADATA_KEY_ALBUM, albumAtual)
                .putLong(MediaMetadata.METADATA_KEY_DURATION,
                        Math.round(duracaoSegundos * 1000));
        if (capaAtual != null) {
            meta.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, capaAtual);
        }
        sessao.setMetadata(meta.build());
        long acoes = PlaybackState.ACTION_PLAY
                | PlaybackState.ACTION_PAUSE
                | PlaybackState.ACTION_PLAY_PAUSE
                | PlaybackState.ACTION_SKIP_TO_NEXT
                | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                | PlaybackState.ACTION_SEEK_TO
                | PlaybackState.ACTION_STOP;
        sessao.setPlaybackState(new PlaybackState.Builder()
                .setActions(acoes)
                .setState(tocando ? PlaybackState.STATE_PLAYING
                                : PlaybackState.STATE_PAUSED,
                        Math.round(posicaoSegundos * 1000),
                        tocando ? 1f : 0f)
                .build());
        sessao.setActive(true);
    }

    private Notification montarNotificacao() {
        Intent abrirApp = getPackageManager()
                .getLaunchIntentForPackage(getPackageName());
        PendingIntent toque = abrirApp == null ? null : PendingIntent.getActivity(
                this, 0, abrirApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder construtor = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CANAL_ID)
                : new Notification.Builder(this);
        construtor
                .setContentTitle(atualTitulo.isEmpty() ? "emery. music" : atualTitulo)
                .setContentText(atualArtista)
                .setSubText(albumAtual.isEmpty() ? null : albumAtual)
                .setSmallIcon(android.R.drawable.stat_sys_headset)
                .setContentIntent(toque)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setOnlyAlertOnce(true)
                .setOngoing(tocando)
                .addAction(acaoNotificacao(android.R.drawable.ic_media_previous,
                        "Anterior", ACAO_ANTERIOR, 1))
                .addAction(acaoNotificacao(
                        tocando ? android.R.drawable.ic_media_pause
                                : android.R.drawable.ic_media_play,
                        tocando ? "Pausar" : "Tocar", ACAO_ALTERNAR, 2))
                .addAction(acaoNotificacao(android.R.drawable.ic_media_next,
                        "Proxima", ACAO_PROXIMA, 3));
        if (capaAtual != null) construtor.setLargeIcon(capaAtual);
        if (sessao != null) {
            construtor.setStyle(new Notification.MediaStyle()
                    .setMediaSession(sessao.getSessionToken())
                    .setShowActionsInCompactView(0, 1, 2));
        }
        return construtor.build();
    }

    private Notification.Action acaoNotificacao(int icone, String rotulo,
                                                String acao, int codigo) {
        Intent intent = new Intent(this, PlayerService.class);
        intent.setAction(acao);
        PendingIntent pendente = PendingIntent.getService(this, codigo, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Action.Builder(
                android.graphics.drawable.Icon.createWithResource(this, icone),
                rotulo, pendente).build();
    }

    /* ---------------- Eventos para o JS ---------------- */

    private void enviarEstado() {
        try {
            enviar(estadoJson());
        } catch (JSONException ignorado) {}
    }

    private void enviarEventoSimples(String tipo) {
        JSONObject evento = new JSONObject();
        try {
            evento.put("tipo", tipo);
            evento.put("id", atualId);
        } catch (JSONException ignorado) {}
        enviar(evento);
    }

    private void enviar(JSONObject evento) {
        Ouvinte destino = ouvinte;
        if (destino != null) destino.aoEvento(evento);
    }
}
