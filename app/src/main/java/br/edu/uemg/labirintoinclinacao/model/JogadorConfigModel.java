package br.edu.uemg.labirintoinclinacao.model;

import java.io.Serializable;

/**
 * Modelo serializável com as configurações do jogador e da partida.
 * Trafegado entre Activities via Intent.putExtra("config_jogador", config).
 */
public class JogadorConfigModel implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String FASE_FACIL = "Fácil";
    public static final String FASE_MEDIO = "Médio";
    public static final String FASE_DIFICIL = "Difícil";

    private String nomeJogador;
    private String faseSelecionada;
    private String caminhoFotoAvatar;
    private boolean usarFotoNaBolinha;

    public JogadorConfigModel() {
        this.nomeJogador = "Jogador UEMG";
        this.faseSelecionada = FASE_FACIL;
        this.caminhoFotoAvatar = null;
        this.usarFotoNaBolinha = true;
    }

    public JogadorConfigModel(String nomeJogador, String faseSelecionada,
                              String caminhoFotoAvatar, boolean usarFotoNaBolinha) {
        this.nomeJogador = nomeJogador;
        this.faseSelecionada = faseSelecionada;
        this.caminhoFotoAvatar = caminhoFotoAvatar;
        this.usarFotoNaBolinha = usarFotoNaBolinha;
    }

    public String getNomeJogador() {
        return nomeJogador;
    }

    public void setNomeJogador(String nomeJogador) {
        this.nomeJogador = nomeJogador;
    }

    public String getFaseSelecionada() {
        return faseSelecionada;
    }

    public void setFaseSelecionada(String faseSelecionada) {
        this.faseSelecionada = faseSelecionada;
    }

    public String getCaminhoFotoAvatar() {
        return caminhoFotoAvatar;
    }

    public void setCaminhoFotoAvatar(String caminhoFotoAvatar) {
        this.caminhoFotoAvatar = caminhoFotoAvatar;
    }

    public boolean isUsarFotoNaBolinha() {
        return usarFotoNaBolinha;
    }

    public void setUsarFotoNaBolinha(boolean usarFotoNaBolinha) {
        this.usarFotoNaBolinha = usarFotoNaBolinha;
    }
}
