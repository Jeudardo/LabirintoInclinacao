package br.edu.uemg.labirintoinclinacao.activities;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.File;

import br.edu.uemg.labirintoinclinacao.R;
import br.edu.uemg.labirintoinclinacao.model.JogadorConfigModel;
import br.edu.uemg.labirintoinclinacao.util.NotificacaoHelper;

/**
 * Tela inicial (Menu Principal) do jogo Labirinto por Inclinação.
 * Gerencia seleção de fase, resumo do perfil e navegação multi-Activity via Intent + Serializable.
 */
public class MainActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "labirinto_prefs";
    public static final String EXTRA_CONFIG_JOGADOR = "config_jogador";

    private ImageView imgAvatarMain;
    private TextView txtNomeJogadorMain;
    private Spinner spnFaseMain;

    private JogadorConfigModel configAtual;

    private final ActivityResultLauncher<Intent> perfilLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            JogadorConfigModel atualizada = (JogadorConfigModel)
                                    result.getData().getSerializableExtra(EXTRA_CONFIG_JOGADOR);
                            if (atualizada != null) {
                                configAtual = atualizada;
                                atualizarResumoPerfil();
                            }
                        }
                    }
            );

    private final ActivityResultLauncher<String> notificacaoPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        // Canal já criado previamente; usuário decidiu sobre notificações
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imgAvatarMain = findViewById(R.id.imgAvatarMain);
        txtNomeJogadorMain = findViewById(R.id.txtNomeJogadorMain);
        spnFaseMain = findViewById(R.id.spnFaseMain);
        Button btnJogar = findViewById(R.id.btnJogarMain);
        Button btnRanking = findViewById(R.id.btnRankingMain);
        Button btnPerfil = findViewById(R.id.btnPerfilMain);

        configurarSpinnerFases();
        carregarConfigSalva();
        atualizarResumoPerfil();

        // Cria o canal de notificação e solicita permissão no Android 13+ (API 33+)
        NotificacaoHelper.criarCanalNotificacao(this);
        solicitarPermissaoNotificacaoSeNecessario();

        btnJogar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                configAtual.setFaseSelecionada(spnFaseMain.getSelectedItem().toString());
                Intent intent = new Intent(MainActivity.this, GameActivity.class);
                intent.putExtra(EXTRA_CONFIG_JOGADOR, configAtual);
                startActivity(intent);
            }
        });

        btnRanking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RankingActivity.class);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                configAtual.setFaseSelecionada(spnFaseMain.getSelectedItem().toString());
                Intent intent = new Intent(MainActivity.this, PerfilActivity.class);
                intent.putExtra(EXTRA_CONFIG_JOGADOR, configAtual);
                perfilLauncher.launch(intent);
            }
        });
    }

    private void configurarSpinnerFases() {
        String[] fases = new String[]{
                JogadorConfigModel.FASE_FACIL,
                JogadorConfigModel.FASE_MEDIO,
                JogadorConfigModel.FASE_DIFICIL
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                fases
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFaseMain.setAdapter(adapter);
    }

    private void carregarConfigSalva() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String nome = prefs.getString("nome_jogador", "Jogador UEMG");
        String foto = prefs.getString("caminho_foto", null);
        boolean usarFotoBolinha = prefs.getBoolean("usar_foto_bolinha", true);
        configAtual = new JogadorConfigModel(nome, JogadorConfigModel.FASE_FACIL, foto, usarFotoBolinha);
    }

    private void atualizarResumoPerfil() {
        txtNomeJogadorMain.setText(configAtual.getNomeJogador());
        String caminho = configAtual.getCaminhoFotoAvatar();
        if (caminho != null && !caminho.isEmpty()) {
            File arquivo = new File(caminho);
            if (arquivo.exists()) {
                imgAvatarMain.setImageURI(Uri.fromFile(arquivo));
                return;
            }
        }
        imgAvatarMain.setImageResource(R.drawable.ic_avatar_placeholder);
    }

    private void solicitarPermissaoNotificacaoSeNecessario() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificacaoPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}
