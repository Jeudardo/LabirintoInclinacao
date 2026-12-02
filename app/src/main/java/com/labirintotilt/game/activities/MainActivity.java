package com.labirintotilt.game.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.imageview.ShapeableImageView;
import com.labirintotilt.game.R;
import com.labirintotilt.game.util.GamePrefs;

import java.io.File;

/** Menu principal do jogo. */
public class MainActivity extends AppCompatActivity {

    private ShapeableImageView imgAvatarMain;
    private TextView txtNomeJogadorMain;
    private TextView txtMoedasMain;

    private final ActivityResultLauncher<Intent> perfilLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> atualizarTela()
            );

    private final ActivityResultLauncher<Intent> lojaLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> atualizarTela()
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imgAvatarMain = findViewById(R.id.imgAvatarMain);
        txtNomeJogadorMain = findViewById(R.id.txtNomeJogadorMain);
        txtMoedasMain = findViewById(R.id.txtMoedasMain);
        View pillMoedas = findViewById(R.id.pillMoedasMain);
        MaterialButton btnJogar = findViewById(R.id.btnJogarMain);
        MaterialButton btnPerfil = findViewById(R.id.btnPerfilMain);
        MaterialButton btnLoja = findViewById(R.id.btnLojaMain);

        btnJogar.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FasesActivity.class)));

        btnPerfil.setOnClickListener(v ->
                perfilLauncher.launch(new Intent(MainActivity.this, PerfilActivity.class)));

        View.OnClickListener abrirLoja = v ->
                lojaLauncher.launch(new Intent(MainActivity.this, ShopActivity.class));
        btnLoja.setOnClickListener(abrirLoja);
        pillMoedas.setOnClickListener(abrirLoja);

        atualizarTela();
        perguntarNomeSeNecessario();
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarTela();
    }

    private void atualizarTela() {
        txtNomeJogadorMain.setText(GamePrefs.getNome(this));
        txtMoedasMain.setText(String.valueOf(GamePrefs.getMoedas(this)));
        atualizarAvatar();
    }

    private void atualizarAvatar() {
        String caminho = GamePrefs.getCaminhoFoto(this);
        if (caminho != null && !caminho.isEmpty()) {
            File arquivo = new File(caminho);
            if (arquivo.exists()) {
                try {
                    imgAvatarMain.setImageURI(Uri.fromFile(arquivo));
                    return;
                } catch (Exception ignored) {
                    // Se a foto não puder ser aberta, usa o avatar padrão.
                }
            }
        }
        imgAvatarMain.setImageResource(R.drawable.ic_avatar_placeholder);
    }

    private void perguntarNomeSeNecessario() {
        if (GamePrefs.temNomeDefinido(this)) {
            return;
        }

        int padding = (int) (getResources().getDisplayMetrics().density * 24f);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padding, padding / 3, padding, 0);

        EditText editNome = new EditText(this);
        editNome.setHint("Digite seu nome");
        editNome.setSingleLine(true);
        editNome.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        container.addView(editNome, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        new MaterialAlertDialogBuilder(this)
                .setTitle("Como podemos te chamar?")
                .setMessage("Esse nome aparece só para você.")
                .setView(container)
                .setCancelable(false)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String nome = editNome.getText().toString().trim();
                    GamePrefs.setNome(this, nome.isEmpty() ? "Jogador" : nome);
                    atualizarTela();
                })
                .setNegativeButton("Agora não", (dialog, which) -> {
                    GamePrefs.setNome(this, "Jogador");
                    atualizarTela();
                })
                .show();
    }
}
