package com.labirintotilt.game.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.labirintotilt.game.R;
import com.labirintotilt.game.util.GamePrefs;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Perfil local do jogador: apelido e foto opcional da bolinha. */
public class PerfilActivity extends AppCompatActivity {

    private ShapeableImageView imgAvatarPerfil;
    private EditText edtNomeJogador;
    private CheckBox chkUsarFotoBolinha;

    private String caminhoFotoAtual;
    private String caminhoFotoTemporaria;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            abrirCamera();
                        } else {
                            Toast.makeText(this,
                                    "Sem permissão de câmera. Você pode continuar sem foto.",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
            );

    private final ActivityResultLauncher<Intent> cameraCaptureLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK
                                && caminhoFotoTemporaria != null
                                && new File(caminhoFotoTemporaria).exists()) {
                            caminhoFotoAtual = caminhoFotoTemporaria;
                            imgAvatarPerfil.setImageURI(Uri.fromFile(new File(caminhoFotoAtual)));
                            Toast.makeText(this, "Foto atualizada!", Toast.LENGTH_SHORT).show();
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
        MaterialButton btnTirarFoto = findViewById(R.id.btnTirarFotoPerfil);
        MaterialButton btnSalvarPerfil = findViewById(R.id.btnSalvarPerfil);
        android.view.View btnVoltar = findViewById(R.id.btnVoltarPerfil);

        preencherCampos();

        btnVoltar.setOnClickListener(v -> finish());
        btnTirarFoto.setOnClickListener(v -> verificarPermissaoEAbrirCamera());
        btnSalvarPerfil.setOnClickListener(v -> salvarERetornar());
    }

    private void preencherCampos() {
        edtNomeJogador.setText(GamePrefs.getNome(this));
        edtNomeJogador.setSelection(edtNomeJogador.getText().length());
        chkUsarFotoBolinha.setChecked(GamePrefs.isUsarFotoNaBolinha(this));

        caminhoFotoAtual = GamePrefs.getCaminhoFoto(this);
        atualizarAvatar();
    }

    private void atualizarAvatar() {
        if (caminhoFotoAtual != null && !caminhoFotoAtual.isEmpty()) {
            File arquivo = new File(caminhoFotoAtual);
            if (arquivo.exists()) {
                try {
                    imgAvatarPerfil.setImageURI(Uri.fromFile(arquivo));
                    return;
                } catch (Exception ignored) {
                    // Volta ao avatar padrão se a imagem não puder ser aberta.
                }
            }
        }
        imgAvatarPerfil.setImageResource(R.drawable.ic_avatar_placeholder);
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
            Toast.makeText(this, "Não foi possível preparar a foto.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Uri fotoUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                arquivoFoto
        );
        intentCamera.putExtra(MediaStore.EXTRA_OUTPUT, fotoUri);
        intentCamera.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        try {
            cameraCaptureLauncher.launch(intentCamera);
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, "Nenhum app de câmera encontrado.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private File criarArquivoImagem() throws IOException {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        File diretorio = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (diretorio == null) {
            diretorio = new File(getFilesDir(), "Pictures");
        }
        if (!diretorio.exists() && !diretorio.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta de fotos.");
        }
        File imagem = File.createTempFile("AVATAR_" + timestamp + "_", ".jpg", diretorio);
        caminhoFotoTemporaria = imagem.getAbsolutePath();
        return imagem;
    }

    private void salvarERetornar() {
        String nomeDigitado = edtNomeJogador.getText().toString().trim();
        if (nomeDigitado.isEmpty()) {
            edtNomeJogador.setError("Digite um nome para continuar");
            return;
        }

        GamePrefs.setNome(this, nomeDigitado);
        GamePrefs.setCaminhoFoto(this, caminhoFotoAtual);
        GamePrefs.setUsarFotoNaBolinha(this, chkUsarFotoBolinha.isChecked());

        Toast.makeText(this, "Perfil salvo!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
