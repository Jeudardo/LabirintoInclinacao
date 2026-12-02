package br.edu.uemg.labirintoinclinacao.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import br.edu.uemg.labirintoinclinacao.model.RecordeModel;

/**
 * Classe DAO para persistência local de recordes em SQLite.
 * Segue o padrão da disciplina (AppCadProdutos): SQLiteOpenHelper + ContentValues + Cursor.
 */
public class RecordeDAO extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "labirinto_recordes.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_RECORDES = "recordes";

    public RecordeDAO(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_RECORDES + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nome_jogador TEXT NOT NULL, " +
                        "tempo_ms INTEGER NOT NULL, " +
                        "fase TEXT NOT NULL, " +
                        "data_hora TEXT NOT NULL, " +
                        "caminho_foto TEXT)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDES);
        onCreate(db);
    }

    /**
     * CREATE: Insere um novo recorde usando ContentValues.
     */
    public long inserir(RecordeModel r) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nome_jogador", r.getNomeJogador());
        values.put("tempo_ms", r.getTempoMs());
        values.put("fase", r.getFase());
        values.put("data_hora", r.getDataHora());
        values.put("caminho_foto", r.getCaminhoFoto());
        return db.insert(TABLE_RECORDES, null, values);
    }

    /**
     * READ: Lista todos os recordes ordenados pelo menor tempo (mais rápidos primeiro).
     */
    public List<RecordeModel> listarTodos() {
        List<RecordeModel> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, nome_jogador, tempo_ms, fase, data_hora, caminho_foto " +
                        "FROM " + TABLE_RECORDES + " ORDER BY tempo_ms ASC",
                null
        );
        try {
            while (cursor.moveToNext()) {
                lista.add(lerCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return lista;
    }

    /**
     * READ filtrado: Lista recordes de uma fase específica ordenados pelo menor tempo.
     */
    public List<RecordeModel> listarPorFase(String fase) {
        List<RecordeModel> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, nome_jogador, tempo_ms, fase, data_hora, caminho_foto " +
                        "FROM " + TABLE_RECORDES + " WHERE fase = ? ORDER BY tempo_ms ASC",
                new String[]{fase}
        );
        try {
            while (cursor.moveToNext()) {
                lista.add(lerCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return lista;
    }

    /**
     * Consulta o melhor (menor) tempo registrado para a fase informada.
     * Retorna -1 caso ainda não exista nenhum recorde para a fase.
     */
    public long obterMelhorTempoPorFase(String fase) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT MIN(tempo_ms) FROM " + TABLE_RECORDES + " WHERE fase = ?",
                new String[]{fase}
        );
        try {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getLong(0);
            }
        } finally {
            cursor.close();
        }
        return -1L;
    }

    /**
     * UPDATE: Atualiza os dados de um recorde existente.
     */
    public int atualizar(RecordeModel r) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nome_jogador", r.getNomeJogador());
        values.put("tempo_ms", r.getTempoMs());
        values.put("fase", r.getFase());
        values.put("data_hora", r.getDataHora());
        values.put("caminho_foto", r.getCaminhoFoto());
        return db.update(TABLE_RECORDES, values, "id = ?",
                new String[]{String.valueOf(r.getId())});
    }

    /**
     * DELETE: Exclui um recorde específico pelo ID.
     */
    public int excluir(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_RECORDES, "id = ?", new String[]{String.valueOf(id)});
    }

    /**
     * DELETE ALL: Limpa toda a tabela de recordes.
     */
    public int limparTodos() {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_RECORDES, null, null);
    }

    private RecordeModel lerCursor(Cursor cursor) {
        RecordeModel r = new RecordeModel();
        r.setId(cursor.getInt(0));
        r.setNomeJogador(cursor.getString(1));
        r.setTempoMs(cursor.getLong(2));
        r.setFase(cursor.getString(3));
        r.setDataHora(cursor.getString(4));
        r.setCaminhoFoto(cursor.getString(5));
        return r;
    }
}
