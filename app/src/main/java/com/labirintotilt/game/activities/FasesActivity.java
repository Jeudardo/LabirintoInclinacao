package com.labirintotilt.game.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.labirintotilt.game.R;
import com.labirintotilt.game.model.LabirintoGerador;
import com.labirintotilt.game.util.GamePrefs;

/** Tela de seleção de fases. */
public class FasesActivity extends AppCompatActivity {

    private GridView gridFases;
    private TextView txtMoedasFases;
    private TextView txtProgressoFases;
    private FasesAdapter adapter;

    private final ActivityResultLauncher<Intent> jogoLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> atualizarTela()
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fases);

        gridFases = findViewById(R.id.gridFases);
        txtMoedasFases = findViewById(R.id.txtMoedasFases);
        txtProgressoFases = findViewById(R.id.txtProgressoFases);
        ImageButton btnVoltar = findViewById(R.id.btnVoltarFases);

        adapter = new FasesAdapter(this);
        gridFases.setAdapter(adapter);

        btnVoltar.setOnClickListener(v -> finish());

        gridFases.setOnItemClickListener((parent, view, position, id) -> {
            int nivel = position + 1;
            if (!GamePrefs.isNivelDesbloqueado(this, nivel)) {
                Toast.makeText(this,
                        "Complete a fase anterior para liberar esta!",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra(GameActivity.EXTRA_NIVEL, nivel);
            jogoLauncher.launch(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarTela();
    }

    private void atualizarTela() {
        txtMoedasFases.setText(String.valueOf(GamePrefs.getMoedas(this)));
        int concluidas = GamePrefs.getNivelConcluido(this);
        txtProgressoFases.setText(concluidas == 0
                ? "Nenhuma fase concluída ainda"
                : concluidas + " de " + LabirintoGerador.TOTAL_NIVEIS + " fases concluídas");
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}
