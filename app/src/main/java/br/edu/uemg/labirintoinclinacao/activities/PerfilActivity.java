package br.edu.uemg.labirintoinclinacao.activities;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import br.edu.uemg.labirintoinclinacao.R;
import br.edu.uemg.labirintoinclinacao.model.JogadorConfigModel;

/**
 * Tela de perfil e personalização do avatar com câmera nativa.
 * Segue o padrão AppUseCamera: permissão Manifest.permission.CAMERA em tempo de execução,
 * FileProvider + MediaStore.ACTION_IMAGE_CAPTURE + ActivityResultLauncher.
 */
public class PerfilActivity extends AppCompatActivity {

    private ImageView imgAvatarPerfil;
    private EditText edtNomeJogador;
    private CheckBox chkUsarFotoBolinha;

    private JogadorConfigModel configJogador;
    private String caminhoFotoTemporaria;
    private Uri fotoUri;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            abrirCamera();
                        } else {
                            Toast.makeText(
                                    this,
                                    "Permissão de câmera negada. Não foi possível capturar a foto.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

    private final ActivityResultLauncher<Intent> cameraCaptureLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && caminhoFotoTemporaria != null) {
                            configJogador.setCaminhoFotoAvatar(caminhoFotoTemporaria);
                            imgAvatarPerfil.setImageURI(Uri.fromFile(new File(caminhoFotoTemporaria)));
                            Toast.makeText(this, "Foto capturada com sucesso!", Toast.LENGTH_SHORT).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        imgAvatarPerfil = findViewById(R.id.imgAvatarPerfil);
        edtNomeJogador = findViewById(R.id.edtNomeJogadorPerfil);
        chkUsarFotoBolinha = findViewById(R.id.chkUsarFotoBolinha);
        Button btnTirarFoto = findViewById(R.id.btnTirarFotoPerfil);
        Button btnSalvarPerfil = findViewById(R.id.btnSalvarPerfil);

        configJogador = (JogadorConfigModel)
                getIntent().getSerializableExtra(MainActivity.EXTRA_CONFIG_JOGADOR);
        if (configJogador == null) {
            configJogador = new JogadorConfigModel();
        }

        preencherCampos();

        btnTirarFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verificarPermissaoEAbrirCamera();
            }
        });

        btnSalvarPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarERetornar();
            }
        });
    }

    private void preencherCampos() {
        edtNomeJogador.setText(configJogador.getNomeJogador());
        chkUsarFotoBolinha.setChecked(configJogador.isUsarFotoNaBolinha());

        String foto = configJogador.getCaminhoFotoAvatar();
        if (foto != null && !foto.isEmpty()) {
            File arquivo = new File(foto);
            if (arquivo.exists()) {
                imgAvatarPerfil.setImageURI(Uri.fromFile(arquivo));
            }
        }
    }

    private void verificarPermissaoEAbrirCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            abrirCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void abrirCamera() {
        Intent intentCamera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File arquivoFoto;
        try {
            arquivoFoto = criarArquivoImagem();
        } catch (IOException e) {
            Toast.makeText(this, "Erro ao criar arquivo de imagem.", Toast.LENGTH_SHORT).show();
            return;
        }

        fotoUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                arquivoFoto
        );
        intentCamera.putExtra(MediaStore.EXTRA_OUTPUT, fotoUri);
        intentCamera.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        cameraCaptureLauncher.launch(intentCamera);
    }

    private File criarArquivoImagem() throws IOException {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        String nomeArquivo = "AVATAR_" + timestamp + "_";
        File diretorio = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File imagem = File.createTempFile(nomeArquivo, ".jpg", diretorio);
        caminhoFotoTemporaria = imagem.getAbsolutePath();
        return imagem;
    }

    private void salvarERetornar() {
        String nomeDigitado = edtNomeJogador.getText().toString().trim();
        if (nomeDigitado.isEmpty()) {
            edtNomeJogador.setError("Informe o nome do jogador");
            return;
        }

        configJogador.setNomeJogador(nomeDigitado);
        configJogador.setUsarFotoNaBolinha(chkUsarFotoBolinha.isChecked());

        SharedPreferences.Editor editor = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString("nome_jogador", configJogador.getNomeJogador());
        editor.putString("caminho_foto", configJogador.getCaminhoFotoAvatar());
        editor.putBoolean("usar_foto_bolinha", configJogador.isUsarFotoNaBolinha());
        editor.apply();

        Intent resultado = new Intent();
        resultado.putExtra(MainActivity.EXTRA_CONFIG_JOGADOR, configJogador);
        setResult(RESULT_OK, resultado);
        finish();
    }
}
