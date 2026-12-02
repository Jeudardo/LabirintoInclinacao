package br.edu.uemg.labirintoinclinacao.model;

import java.io.Serializable;
import java.util.Locale;

/**
 * Modelo de domínio para persistência de recordes no SQLite (padrão AppCadProdutos).
 */
public class RecordeModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String nomeJogador;
    private long tempoMs;
    private String fase;
    private String dataHora;
    private String caminhoFoto;

    public RecordeModel() {
    }

    public RecordeModel(String nomeJogador, long tempoMs, String fase,
                        String dataHora, String caminhoFoto) {
        this.nomeJogador = nomeJogador;
        this.tempoMs = tempoMs;
        this.fase = fase;
        this.dataHora = dataHora;
        this.caminhoFoto = caminhoFoto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNomeJogador() {
        return nomeJogador;
    }

    public void setNomeJogador(String nomeJogador) {
        this.nomeJogador = nomeJogador;
    }

    public long getTempoMs() {
        return tempoMs;
    }

    public void setTempoMs(long tempoMs) {
        this.tempoMs = tempoMs;
    }

    public String getFase() {
        return fase;
    }

    public void setFase(String fase) {
        this.fase = fase;
    }

    public String getDataHora() {
        return dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public String getCaminhoFoto() {
        return caminhoFoto;
    }

    public void setCaminhoFoto(String caminhoFoto) {
        this.caminhoFoto = caminhoFoto;
    }

    /**
     * Formata o tempo em milissegundos para MM:SS.d (ex.: 00:14.8).
     */
    public String getTempoFormatado() {
        long totalDecimos = tempoMs / 100;
        long decimos = totalDecimos % 10;
        long totalSegundos = totalDecimos / 10;
        long segundos = totalSegundos % 60;
        long minutos = totalSegundos / 60;
        return String.format(Locale.getDefault(), "%02d:%02d.%d", minutos, segundos, decimos);
    }

    @Override
    public String toString() {
        return nomeJogador + " - " + getTempoFormatado() + " (" + fase + ")";
    }
}
