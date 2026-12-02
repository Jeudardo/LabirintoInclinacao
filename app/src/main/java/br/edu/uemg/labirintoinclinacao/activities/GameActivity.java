package br.edu.uemg.labirintoinclinacao.activities;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import br.edu.uemg.labirintoinclinacao.R;
import br.edu.uemg.labirintoinclinacao.dao.RecordeDAO;
import br.edu.uemg.labirintoinclinacao.model.JogadorConfigModel;
import br.edu.uemg.labirintoinclinacao.model.RecordeModel;
import br.edu.uemg.labirintoinclinacao.util.NotificacaoHelper;
import br.edu.uemg.labirintoinclinacao.view.LabirintoView;

/**
 * Tela principal da partida.
 * Integra SensorManager/SensorEventListener (padrão SmartWalk) com a LabirintoView (padrão SimplePaint),
 * grava recordes no SQLite via RecordeDAO (padrão AppCadProdutos) e dispara notificação (LembreteInteligente).
 */
public class GameActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor acelerometro;

    private LabirintoView labirintoView;
    private TextView txtJogadorFase;
    private TextView txtStatusSensor;
    private TextView txtCronometro;
    private ImageView imgAvatarGame;
    private Button btnPausar;
    private Button btnReiniciar;

    private JogadorConfigModel configJogador;
    private RecordeDAO recordeDAO;

    private boolean pausado = false;
    private int quedasAtuais = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        labirintoView = findViewById(R.id.labirintoView);
        txtJogadorFase = findViewById(R.id.txtJogadorFaseGame);
        txtStatusSensor = findViewById(R.id.txtStatusSensorGame);
        txtCronometro = findViewById(R.id.txtCronometroGame);
        imgAvatarGame = findViewById(R.id.imgAvatarGame);
        btnPausar = findViewById(R.id.btnPausarGame);
        btnReiniciar = findViewById(R.id.btnReiniciarGame);

        recordeDAO = new RecordeDAO(this);

        // Recupera objeto Serializable enviado pela MainActivity
        configJogador = (JogadorConfigModel)
                getIntent().getSerializableExtra(MainActivity.EXTRA_CONFIG_JOGADOR);
        if (configJogador == null) {
            configJogador = new JogadorConfigModel();
        }

        preencherHudInicial();
        inicializarSensor();
        configurarLabirinto();

        btnPausar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alternarPausa();
            }
        });

        btnReiniciar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                quedasAtuais = 0;
                pausado = false;
                btnPausar.setText(R.string.btn_pausar);
                atualizarStatusHud();
                labirintoView.reiniciarPartida();
            }
        });
    }

    private void preencherHudInicial() {
        txtJogadorFase.setText(configJogador.getNomeJogador() + " • " + configJogador.getFaseSelecionada());
        String foto = configJogador.getCaminhoFotoAvatar();
        if (foto != null && !foto.isEmpty()) {
            File arquivo = new File(foto);
            if (arquivo.exists()) {
                imgAvatarGame.setImageURI(Uri.fromFile(arquivo));
            }
        }
    }

    private void inicializarSensor() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        if (acelerometro == null) {
            // Caso o dispositivo/emulador não exponha acelerômetro, ativa fallback por toque
            labirintoView.setModoToqueFallback(true);
            Toast.makeText(
                    this,
                    "Acelerômetro indisponível neste dispositivo. Arraste na tela para testar.",
                    Toast.LENGTH_LONG
            ).show();
        }
        atualizarStatusHud();
    }

    private void configurarLabirinto() {
        labirintoView.carregarFase(configJogador.getFaseSelecionada());
        labirintoView.configurarAvatarBolinha(
                configJogador.getCaminhoFotoAvatar(),
                configJogador.isUsarFotoNaBolinha()
        );

        labirintoView.setOnLabirintoListener(new LabirintoView.OnLabirintoListener() {
            @Override
            public void onTempoAtualizado(long tempoDecorridoMs) {
                txtCronometro.setText(formatarTempo(tempoDecorridoMs));
            }

            @Override
            public void onCaiuNoBuraco(int totalQuedas) {
                quedasAtuais = totalQuedas;
                atualizarStatusHud();
                Toast.makeText(GameActivity.this,
                        "Ops! Caiu na armadilha!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onChegadaAlcancada(long tempoFinalMs) {
                registrarConclusao(tempoFinalMs);
            }
        });

        labirintoView.iniciarJogo();
    }

    private void alternarPausa() {
        pausado = !pausado;
        if (pausado) {
            labirintoView.pausarJogo();
            btnPausar.setText(R.string.btn_retomar);
        } else {
            labirintoView.retomarJogo();
            btnPausar.setText(R.string.btn_pausar);
        }
    }

    private void atualizarStatusHud() {
        String sensorTexto = (acelerometro != null) ? "Acelerômetro ativo" : "Modo toque (emulador)";
        txtStatusSensor.setText(sensorTexto + " • Quedas: " + quedasAtuais);
    }

    private void registrarConclusao(long tempoFinalMs) {
        String fase = configJogador.getFaseSelecionada();
        long melhorAnterior = recordeDAO.obterMelhorTempoPorFase(fase);
        boolean novoRecorde = (melhorAnterior == -1L) || (tempoFinalMs < melhorAnterior);

        String dataHora = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());

        RecordeModel registro = new RecordeModel(
                configJogador.getNomeJogador(),
                tempoFinalMs,
                fase,
                dataHora,
                configJogador.getCaminhoFotoAvatar()
        );
        recordeDAO.inserir(registro);

        String tempoFmt = registro.getTempoFormatado();
        if (novoRecorde) {
            NotificacaoHelper.notificarNovoRecorde(
                    this,
                    configJogador.getNomeJogador(),
                    tempoFmt,
                    fase
            );
        }

        String titulo = novoRecorde ? "Novo Recorde!" : "Fase Concluída!";
        String mensagem = "Jogador: " + configJogador.getNomeJogador()
                + "\nFase: " + fase
                + "\nTempo: " + tempoFmt
                + "\nQuedas em buracos: " + quedasAtuais;

        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(mensagem)
                .setCancelable(false)
                .setPositiveButton("Jogar Novamente", (dialog, which) -> {
                    quedasAtuais = 0;
                    pausado = false;
                    btnPausar.setText(R.string.btn_pausar);
                    atualizarStatusHud();
                    labirintoView.reiniciarPartida();
                })
                .setNeutralButton("Ver Ranking", (dialog, which) -> {
                    Intent intent = new Intent(GameActivity.this, RankingActivity.class);
                    intent.putExtra("fase_filtro", fase);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Menu", (dialog, which) -> finish())
                .show();
    }

    private String formatarTempo(long tempoMs) {
        long totalDecimos = tempoMs / 100;
        long decimos = totalDecimos % 10;
        long totalSegundos = totalDecimos / 10;
        long segundos = totalSegundos % 60;
        long minutos = totalSegundos / 60;
        return String.format(Locale.getDefault(), "%02d:%02d.%d", minutos, segundos, decimos);
    }

    // Gerenciamento consciente do ciclo de vida dos sensores (padrão SmartWalk)
    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_GAME);
        }
        if (!pausado) {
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
        // Não utilizado neste jogo
    }
}
