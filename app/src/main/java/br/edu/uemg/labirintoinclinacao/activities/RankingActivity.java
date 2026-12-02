package br.edu.uemg.labirintoinclinacao.activities;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import br.edu.uemg.labirintoinclinacao.R;
import br.edu.uemg.labirintoinclinacao.dao.RecordeDAO;
import br.edu.uemg.labirintoinclinacao.model.JogadorConfigModel;
import br.edu.uemg.labirintoinclinacao.model.RecordeModel;

/**
 * Tela de Ranking com ListView, ArrayAdapter customizado, filtro por fase
 * e menu de contexto (onCreateContextMenu) para exclusão de recordes do SQLite.
 */
public class RankingActivity extends AppCompatActivity {

    private static final int MENU_EXCLUIR_ITEM = 1;

    private Spinner spnFiltroFase;
    private ListView lvRecordes;
    private TextView txtRankingVazio;
    private Button btnLimparRanking;

    private RecordeDAO recordeDAO;
    private RecordeAdapter adapter;
    private final List<RecordeModel> listaRecordes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking);

        spnFiltroFase = findViewById(R.id.spnFiltroFaseRanking);
        lvRecordes = findViewById(R.id.lvRecordes);
        txtRankingVazio = findViewById(R.id.txtRankingVazio);
        btnLimparRanking = findViewById(R.id.btnLimparRanking);

        recordeDAO = new RecordeDAO(this);
        adapter = new RecordeAdapter(this, listaRecordes);
        lvRecordes.setAdapter(adapter);

        // Habilita menu de contexto ao pressionar e segurar um recorde na ListView
        registerForContextMenu(lvRecordes);

        configurarSpinnerFiltro();

        String faseInicial = getIntent().getStringExtra("fase_filtro");
        if (faseInicial != null) {
            selecionarFaseNoSpinner(faseInicial);
        }

        btnLimparRanking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmarLimpezaGeral();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarRecordes();
    }

    private void configurarSpinnerFiltro() {
        String[] opcoes = new String[]{
                "Todas as Fases",
                JogadorConfigModel.FASE_FACIL,
                JogadorConfigModel.FASE_MEDIO,
                JogadorConfigModel.FASE_DIFICIL
        };
        ArrayAdapter<String> spnAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                opcoes
        );
        spnAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFiltroFase.setAdapter(spnAdapter);

        spnFiltroFase.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                carregarRecordes();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void selecionarFaseNoSpinner(String fase) {
        for (int i = 0; i < spnFiltroFase.getCount(); i++) {
            if (fase.equals(spnFiltroFase.getItemAtPosition(i).toString())) {
                spnFiltroFase.setSelection(i);
                break;
            }
        }
    }

    private void carregarRecordes() {
        listaRecordes.clear();
        String filtro = spnFiltroFase.getSelectedItem() != null
                ? spnFiltroFase.getSelectedItem().toString()
                : "Todas as Fases";

        if ("Todas as Fases".equals(filtro)) {
            listaRecordes.addAll(recordeDAO.listarTodos());
        } else {
            listaRecordes.addAll(recordeDAO.listarPorFase(filtro));
        }

        adapter.notifyDataSetChanged();

        boolean vazio = listaRecordes.isEmpty();
        lvRecordes.setVisibility(vazio ? View.GONE : View.VISIBLE);
        txtRankingVazio.setVisibility(vazio ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.lvRecordes) {
            menu.setHeaderTitle("Opções do Recorde");
            menu.add(0, MENU_EXCLUIR_ITEM, 0, "Excluir este recorde");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == MENU_EXCLUIR_ITEM) {
            AdapterView.AdapterContextMenuInfo info =
                    (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
            if (info != null && info.position >= 0 && info.position < listaRecordes.size()) {
                RecordeModel selecionado = listaRecordes.get(info.position);
                recordeDAO.excluir(selecionado.getId());
                carregarRecordes();
                Toast.makeText(this, "Recorde excluído.", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void confirmarLimpezaGeral() {
        new AlertDialog.Builder(this)
                .setTitle("Limpar Ranking")
                .setMessage("Deseja apagar todos os recordes salvos no banco local?")
                .setPositiveButton("Apagar Tudo", (dialog, which) -> {
                    recordeDAO.limparTodos();
                    carregarRecordes();
                    Toast.makeText(this, "Ranking resetado.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
