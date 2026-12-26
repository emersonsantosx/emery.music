/* Ponte JS do plugin nativo do emery. music.
   Quem usa e o index.html: biblioteca do MediaStore, reproducao no
   servico em primeiro plano e eventos de volta (fim da faixa, botoes
   da notificacao, posicao). */
var exec = require("cordova/exec");

var SERVICO = "EmeryMusic";

function chamar(acao, argumentos) {
  return new Promise(function (resolve, reject) {
    exec(resolve, reject, SERVICO, acao, argumentos || []);
  });
}

module.exports = {
  /* Pede a permissao de audio (READ_MEDIA_AUDIO no Android 13+,
     READ_EXTERNAL_STORAGE antes) e resolve true ou false. */
  pedirPermissao: function () { return chamar("requestPermission"); },
  /* Permissao da notificacao de reproducao, pedida na primeira
     vez que uma musica toca. Resolve true ou false. */
  pedirPermissaoNotificacao: function () { return chamar("requestNotification"); },
  /* Abre a tela de permissoes do app nas configuracoes. */
  abrirConfiguracoes: function () { return chamar("openSettings"); },
  /* Lista as musicas do aparelho com metadados e capa do album. */
  listarMusicas: function () { return chamar("listSongs"); },
  selecionarPasta: function () { return chamar("pickFolder"); },
  capa: function (albumId, musicaId) { return chamar("cover", [albumId, musicaId]); },
  fotoArtista: function (nome) { return chamar("artistPhoto", [nome]); },
  fotosArtista: function (nome) { return chamar("artistPhotos", [nome]); },
  /* Toca a faixa: { id, uri, titulo, artista, album, capa, duracao }. */
  tocar: function (faixa) { return chamar("play", [faixa]); },
  pausar: function () { return chamar("pause"); },
  retomar: function () { return chamar("resume"); },
  parar: function () { return chamar("stop"); },
  buscar: function (segundos) { return chamar("seek", [segundos]); },
  estado: function () { return chamar("getState"); },
  /* Eventos do nativo: { tipo: "estado" | "fim" | "proxima" |
     "anterior" | "erro", tocando, posicao, duracao, id, mensagem }. */
  aoEvento: function (ouvinte) {
    exec(ouvinte, function () {}, SERVICO, "setEventCallback", []);
  }
};
