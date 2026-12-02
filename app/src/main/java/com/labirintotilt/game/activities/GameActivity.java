package com.labirintotilt.game.activities;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.labirintotilt.game.R;
import com.labirintotilt.game.model.CatalogoLoja;
import com.labirintotilt.game.model.LabirintoGerador;
import com.labirintotilt.game.util.GamePrefs;
import com.labirintotilt.game.view.LabirintoView;

import java.util.Locale;

/** Tela da partida: HUD, sensores, itens e conclusão de fase. */
public class GameActivity extends AppCompatActivity implements SensorEventListener {

    public static final String EXTRA_NIVEL = "extra_nivel";

    private static final int REQUEST_NENHUM = 0;
    private static final int REQUEST_MARTELO = 1;
    private static final int REQUEST_PEDRA = 2;

    private SensorManager sensorManager;
    private Sensor acelerometro;

    private LabirintoView labirintoView;
    private TextView txtFaseGame;
    private TextView txtStatusGame;
    private TextView txtMoedasFaseGame;
    private TextView txtCronometroGame;
    private TextView txtDicaGame;

    private MaterialButton btnMartelo;
    private MaterialButton btnPedra;
    private MaterialButton btnCola;
    private MaterialButton btnPausar;
    private MaterialButton btnReiniciar;

    private int nivelAtual = 1;
    private int quedasAtuais = 0;
    private boolean pausadoManual = false;
    private int pedidoPendente = REQUEST_NENHUM;
    private boolean dialogoAberto = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        labirintoView = findViewById(R.id.labirintoView);
        txtFaseGame = findViewById(R.id.txtFaseGame);
        txtStatusGame = findViewById(R.id.txtStatusGame);
        txtMoedasFaseGame = findViewById(R.id.txtMoedasFaseGame);
        txtCronometroGame = findViewById(R.id.txtCronometroGame);
        txtDicaGame = findViewById(R.id.txtDicaGame);
        btnMartelo = findViewById(R.id.btnMarteloGame);
        btnPedra = findViewById(R.id.btnPedraGame);
        btnCola = findViewById(R.id.btnColaGame);
        btnPausar = findViewById(R.id.btnPausarGame);
        btnReiniciar = findViewById(R.id.btnReiniciarGame);
        View btnSair = findViewById(R.id.btnSairGame);

        nivelAtual = Math.max(1, Math.min(LabirintoGerador.TOTAL_NIVEIS,
                getIntent().getIntExtra(EXTRA_NIVEL, 1)));

        inicializarSensor();
        configurarLabirinto();

        btnSair.setOnClickListener(v -> finish());
        btnPausar.setOnClickListener(v -> alternarPausa());
        btnReiniciar.setOnClickListener(v -> {
            pausadoManual = false;
            btnPausar.setText(R.string.btn_pausar);
            dialogoAberto = false;
            cancelarItemSelecionado();
            labirintoView.reiniciarPartida();
            quedasAtuais = 0;
            atualizarContadoresItens();
            atualizarStatusHud();
        });

        btnMartelo.setOnClickListener(v -> selecionarItem(GamePrefs.ITEM_MARTELO));
        btnPedra.setOnClickListener(v -> selecionarItem(GamePrefs.ITEM_PEDRA));
        btnCola.setOnClickListener(v -> ativarCola());

        atualizarContadoresItens();
        atualizarStatusHud();
    }

    private void inicializarSensor() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        if (acelerometro == null) {
            labirintoView.setModoToqueFallback(true);
            Toast.makeText(this,
                    "Sem acelerômetro aqui: arraste o dedo na tela para mover a bolinha.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void configurarLabirinto() {
        String caminhoFoto = GamePrefs.getCaminhoFoto(this);
        boolean usarFoto = GamePrefs.isUsarFotoNaBolinha(this);

        labirintoView.aplicarVisual(
                CatalogoLoja.getBola(GamePrefs.getBolaEquipada(this)),
                CatalogoLoja.getRastro(GamePrefs.getRastroEquipado(this)),
                CatalogoLoja.getTema(GamePrefs.getTemaEquipado(this))
        );
        labirintoView.configurarAvatarBolinha(caminhoFoto, usarFoto);
        labirintoView.setOnLabirintoListener(new LabirintoView.OnLabirintoListener() {
            @Override
            public void onTempoAtualizado(long tempoDecorridoMs) {
                txtCronometroGame.setText(formatarTempo(tempoDecorridoMs));
            }

            @Override
            public void onCaiuNoBuraco(int totalQuedas) {
                quedasAtuais = totalQuedas;
                atualizarStatusHud();
                Toast.makeText(GameActivity.this,
                        "Cuidado com os buracos!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onMoedaColetada(int moedasColetadas, int totalMoedas) {
                txtMoedasFaseGame.setText(moedasColetadas + "/" + totalMoedas);
                if (moedasColetadas > 0) {
                    GamePrefs.adicionarMoedas(GameActivity.this, 1);
                    atualizarStatusHud();
                }
            }

            @Override
            public void onFaseConcluida(long tempoFinalMs, int moedasColetadas, int totalMoedas) {
                concluirFase(moedasColetadas, totalMoedas);
            }

            @Override
            public void onItemAplicado(String idItem) {
                if (GamePrefs.ITEM_MARTELO.equals(idItem)
                        || GamePrefs.ITEM_PEDRA.equals(idItem)) {
                    GamePrefs.consumir(GameActivity.this, idItem);
                }
                pedidoPendente = REQUEST_NENHUM;
                atualizarContadoresItens();
                atualizarDica();
            }

            @Override
            public void onAcaoInvalida(String mensagem) {
                Toast.makeText(GameActivity.this, mensagem, Toast.LENGTH_SHORT).show();
            }
        });

        labirintoView.carregarNivel(nivelAtual);
        txtFaseGame.setText(getString(R.string.fase_numero, nivelAtual));
        txtMoedasFaseGame.setText("0/" + LabirintoGerador.MOEDAS_POR_FASE);
        txtCronometroGame.setText("00:00.0");
        atualizarDica();
        labirintoView.iniciarJogo();
    }

    private void selecionarItem(String idItem) {
        if (dialogoAberto || !labirintoView.isJogoAtivo()) {
            return;
        }

        if (pedidoPendente != REQUEST_NENHUM) {
            pedidoPendente = REQUEST_NENHUM;
            labirintoView.cancelarModoUso();
            atualizarContadoresItens();
            atualizarDica();
            return;
        }

        if (GamePrefs.getConsumivel(this, idItem) <= 0) {
            Toast.makeText(this,
                    "Você não tem esse item. Compre mais na loja!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (GamePrefs.ITEM_MARTELO.equals(idItem)) {
            pedidoPendente = REQUEST_MARTELO;
            labirintoView.setModoUso(LabirintoView.MODO_USO_MARTELO);
            txtDicaGame.setText("🔨 Toque em uma parede interna para quebrá-la.");
        } else {
            pedidoPendente = REQUEST_PEDRA;
            labirintoView.setModoUso(LabirintoView.MODO_USO_PEDRA);
            txtDicaGame.setText("🪨 Toque em um buraco para tampá-lo.");
        }
        atualizarContadoresItens();
    }

    private void ativarCola() {
        if (dialogoAberto || !labirintoView.isJogoAtivo()) {
            return;
        }
        if (labirintoView.isModoColaAtivo()) {
            Toast.makeText(this, "A cola já está ativa nesta fase.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (GamePrefs.getConsumivel(this, GamePrefs.ITEM_COLA) <= 0) {
            Toast.makeText(this,
                    "Você não tem cola. Compre mais na loja!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (pedidoPendente != REQUEST_NENHUM) {
            pedidoPendente = REQUEST_NENHUM;
            labirintoView.cancelarModoUso();
        }
        GamePrefs.consumir(this, GamePrefs.ITEM_COLA);
        labirintoView.ativarCola();
        txtDicaGame.setText("🧴 Cola ativada: a bolinha está mais firme nesta fase!");
        atualizarContadoresItens();
    }

    private void cancelarItemSelecionado() {
        pedidoPendente = REQUEST_NENHUM;
        labirintoView.cancelarModoUso();
        atualizarDica();
    }

    private void atualizarContadoresItens() {
        btnMartelo.setText("🔨 " + GamePrefs.getConsumivel(this, GamePrefs.ITEM_MARTELO));
        btnPedra.setText("🪨 " + GamePrefs.getConsumivel(this, GamePrefs.ITEM_PEDRA));
        btnCola.setText("🧴 " + GamePrefs.getConsumivel(this, GamePrefs.ITEM_COLA));
        btnCola.setEnabled(!labirintoView.isModoColaAtivo());
    }

    private void atualizarDica() {
        if (acelerometro == null) {
            txtDicaGame.setText("Arraste o dedo na tela para mover a bolinha.");
        } else {
            txtDicaGame.setText("Incline o celular para mover a bolinha.");
        }
    }

    private void atualizarStatusHud() {
        txtStatusGame.setText("Quedas: " + quedasAtuais
                + "  •  Moedas: " + GamePrefs.getMoedas(this));
    }

    private void alternarPausa() {
        if (dialogoAberto) {
            return;
        }
        pausadoManual = !pausadoManual;
        if (pausadoManual) {
            labirintoView.pausarJogo();
            btnPausar.setText(R.string.btn_retomar);
        } else {
            labirintoView.retomarJogo();
            btnPausar.setText(R.string.btn_pausar);
        }
    }

    private void concluirFase(int moedasColetadas, int totalMoedas) {
        if (dialogoAberto) {
            return;
        }
        dialogoAberto = true;
        pausadoManual = false;

        GamePrefs.concluirNivel(this, nivelAtual);
        int total = GamePrefs.getMoedas(this);
        boolean ultima = nivelAtual >= LabirintoGerador.TOTAL_NIVEIS;

        String mensagem = "Você coletou " + moedasColetadas + " de " + totalMoedas
                + " moedas nesta fase.\n\n"
                + "Moedas no seu bolso: " + total
                + (ultima
                ? "\n\nVocê chegou ao fim do Labirinto Tilt!"
                : "\n\nA fase " + (nivelAtual + 1) + " foi desbloqueada!");

        MaterialAlertDialogBuilder dialogo = new MaterialAlertDialogBuilder(this)
                .setTitle(ultima ? "🏆 Jogo concluído!" : "⭐ Fase concluída!")
                .setMessage(mensagem)
                .setCancelable(false);

        if (!ultima) {
            dialogo.setPositiveButton("Próxima fase", (d, w) -> {
                nivelAtual++;
                dialogoAberto = false;
                carregarProximaFase();
            });
        } else {
            dialogo.setPositiveButton("Jogar de novo", (d, w) -> {
                dialogoAberto = false;
                pausadoManual = false;
                btnPausar.setText(R.string.btn_pausar);
                pedidoPendente = REQUEST_NENHUM;
                labirintoView.cancelarModoUso();
                labirintoView.reiniciarPartida();
                quedasAtuais = 0;
                atualizarContadoresItens();
                atualizarStatusHud();
                atualizarDica();
                labirintoView.iniciarJogo();
            });
        }

        dialogo.setNegativeButton("Menu", (d, w) -> finish());
        dialogo.show();
    }

    private void carregarProximaFase() {
        pausadoManual = false;
        btnPausar.setText(R.string.btn_pausar);
        pedidoPendente = REQUEST_NENHUM;
        labirintoView.cancelarModoUso();
        labirintoView.carregarNivel(nivelAtual);
        txtFaseGame.setText(getString(R.string.fase_numero, nivelAtual));
        txtMoedasFaseGame.setText("0/" + LabirintoGerador.MOEDAS_POR_FASE);
        txtCronometroGame.setText("00:00.0");
        quedasAtuais = 0;
        atualizarContadoresItens();
        atualizarStatusHud();
        atualizarDica();
        labirintoView.iniciarJogo();
    }

    private String formatarTempo(long tempoMs) {
        long totalDecimos = tempoMs / 100;
        long decimos = totalDecimos % 10;
        long totalSegundos = totalDecimos / 10;
        long segundos = totalSegundos % 60;
        long minutos = totalSegundos / 60;
        return String.format(Locale.getDefault(), "%02d:%02d.%d", minutos, segundos, decimos);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_GAME);
        }
        if (!pausadoManual && !dialogoAberto) {
            labirintoView.retomarJogo();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        labirintoView.pausarJogo();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            labirintoView.atualizarSensor(event.values[0], event.values[1]);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Não utilizado.
    }
}
