package com.labirintotilt.game.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Gera labirintos aleatórios para as fases.
 *
 * O labirinto é criado com o algoritmo de busca em profundidade (recursive backtracker)
 * em uma grade ímpar. Depois disso, o caminho principal até a estrela é preservado:
 * moedas e buracos são posicionados fora dele, e os buracos nunca bloqueiam o caminho
 * até uma moeda. Assim toda fase é sempre possível de terminar e de coletar as 3 moedas.
 */
public final class LabirintoGerador {

    public static final int TOTAL_NIVEIS = 30;
    public static final int MOEDAS_POR_FASE = 3;

    public static final int CAMINHO = 0;
    public static final int PAREDE = 1;
    public static final int INICIO = 2;
    public static final int CHEGADA = 3;
    public static final int BURACO = 4;
    public static final int MOEDA = 5;

    private static final int[] DIR_LINHA = {-2, 2, 0, 0};
    private static final int[] DIR_COLUNA = {0, 0, -2, 2};

    private static final int[] DIR4_LINHA = {-1, 1, 0, 0};
    private static final int[] DIR4_COLUNA = {0, 0, -1, 1};

    /** Resultado da geração de uma fase. */
    public static class Mapa {
        public final int nivel;
        public final int[][] grade;
        public final int linhas;
        public final int colunas;
        public final int inicioLinha;
        public final int inicioColuna;
        public final int chegadaLinha;
        public final int chegadaColuna;
        public final int totalMoedas;

        Mapa(int nivel, int[][] grade, int inicioLinha, int inicioColuna,
             int chegadaLinha, int chegadaColuna, int totalMoedas) {
            this.nivel = nivel;
            this.grade = grade;
            this.linhas = grade.length;
            this.colunas = grade[0].length;
            this.inicioLinha = inicioLinha;
            this.inicioColuna = inicioColuna;
            this.chegadaLinha = chegadaLinha;
            this.chegadaColuna = chegadaColuna;
            this.totalMoedas = totalMoedas;
        }
    }

    private LabirintoGerador() {
    }

    public static int tamanhoDaFase(int nivel) {
        if (nivel <= 3) {
            return 9;
        }
        if (nivel <= 7) {
            return 11;
        }
        if (nivel <= 12) {
            return 13;
        }
        if (nivel <= 18) {
            return 15;
        }
        if (nivel <= 24) {
            return 17;
        }
        return 19;
    }

    public static int buracosDaFase(int nivel) {
        return Math.min(10, 1 + (Math.max(1, nivel) - 1) / 3);
    }

    public static Mapa gerar(int nivel) {
        int nivelSeguro = Math.max(1, Math.min(TOTAL_NIVEIS, nivel));
        Random random = new Random();
        int tamanho = tamanhoDaFase(nivelSeguro);

        int[][] grade = new int[tamanho][tamanho];
        for (int r = 0; r < tamanho; r++) {
            for (int c = 0; c < tamanho; c++) {
                grade[r][c] = PAREDE;
            }
        }

        cavarLabirinto(grade, random);

        int inicioLinha = 1;
        int inicioColuna = 1;
        int chegadaLinha = tamanho - 2;
        int chegadaColuna = tamanho - 2;
        grade[inicioLinha][inicioColuna] = INICIO;
        grade[chegadaLinha][chegadaColuna] = CHEGADA;

        boolean[][] protegido = new boolean[tamanho][tamanho];
        marcarCaminho(grade, inicioLinha, inicioColuna,
                chegadaLinha, chegadaColuna, protegido);

        List<int[]> moedas = escolherMoedas(grade, protegido, inicioLinha, inicioColuna,
                chegadaLinha, chegadaColuna, random);

        // Protege também o trajeto até cada moeda, para que nenhum buraco
        // seja colocado em uma passagem obrigatória.
        for (int[] moeda : moedas) {
            marcarCaminho(grade, inicioLinha, inicioColuna, moeda[0], moeda[1], protegido);
        }

        posicionarBuracos(grade, protegido, inicioLinha, inicioColuna,
                buracosDaFase(nivelSeguro), random);

        return new Mapa(nivelSeguro, grade, inicioLinha, inicioColuna,
                chegadaLinha, chegadaColuna, moedas.size());
    }

    private static void cavarLabirinto(int[][] grade, Random random) {
        int linhas = grade.length;
        int colunas = grade[0].length;

        Deque<int[]> pilha = new ArrayDeque<>();
        grade[1][1] = CAMINHO;
        pilha.push(new int[]{1, 1});

        while (!pilha.isEmpty()) {
            int[] atual = pilha.peek();
            int linha = atual[0];
            int coluna = atual[1];

            List<Integer> direcoes = new ArrayList<>(4);
            for (int d = 0; d < 4; d++) {
                int nl = linha + DIR_LINHA[d];
                int nc = coluna + DIR_COLUNA[d];
                if (nl > 0 && nl < linhas - 1 && nc > 0 && nc < colunas - 1
                        && grade[nl][nc] == PAREDE) {
                    direcoes.add(d);
                }
            }

            if (direcoes.isEmpty()) {
                pilha.pop();
                continue;
            }

            int d = direcoes.get(random.nextInt(direcoes.size()));
            int nl = linha + DIR_LINHA[d];
            int nc = coluna + DIR_COLUNA[d];
            grade[(linha + nl) / 2][(coluna + nc) / 2] = CAMINHO;
            grade[nl][nc] = CAMINHO;
            pilha.push(new int[]{nl, nc});
        }
    }

    private static List<int[]> escolherMoedas(int[][] grade, boolean[][] protegido,
                                              int inicioLinha, int inicioColuna,
                                              int chegadaLinha, int chegadaColuna,
                                              Random random) {
        int linhas = grade.length;
        int colunas = grade[0].length;

        List<int[]> foraDaRota = new ArrayList<>();
        List<int[]> quaisquer = new ArrayList<>();

        for (int r = 1; r < linhas - 1; r++) {
            for (int c = 1; c < colunas - 1; c++) {
                if (grade[r][c] != CAMINHO) {
                    continue;
                }
                if ((r == inicioLinha && c == inicioColuna)
                        || (r == chegadaLinha && c == chegadaColuna)) {
                    continue;
                }
                quaisquer.add(new int[]{r, c});
                if (!protegido[r][c]) {
                    foraDaRota.add(new int[]{r, c});
                }
            }
        }

        Collections.shuffle(foraDaRota, random);
        Collections.shuffle(quaisquer, random);

        List<int[]> escolhidas = new ArrayList<>();
        for (int[] celula : foraDaRota) {
            if (escolhidas.size() >= MOEDAS_POR_FASE) {
                break;
            }
            grade[celula[0]][celula[1]] = MOEDA;
            escolhidas.add(celula);
        }

        // Caso o labirinto seja muito pequeno, completa com células fora do caminho
        // principal (mas nunca em cima do início ou da chegada).
        for (int[] celula : quaisquer) {
            if (escolhidas.size() >= MOEDAS_POR_FASE) {
                break;
            }
            if (grade[celula[0]][celula[1]] != CAMINHO) {
                continue;
            }
            grade[celula[0]][celula[1]] = MOEDA;
            escolhidas.add(celula);
        }

        return escolhidas;
    }

    private static void posicionarBuracos(int[][] grade, boolean[][] protegido,
                                          int inicioLinha, int inicioColuna,
                                          int quantidade, Random random) {
        int linhas = grade.length;
        int colunas = grade[0].length;

        List<int[]> candidatos = new ArrayList<>();
        for (int r = 1; r < linhas - 1; r++) {
            for (int c = 1; c < colunas - 1; c++) {
                if (grade[r][c] != CAMINHO || protegido[r][c]) {
                    continue;
                }
                // Deixa a área de partida livre para o jogador se orientar.
                if (Math.abs(r - inicioLinha) <= 1 && Math.abs(c - inicioColuna) <= 1) {
                    continue;
                }
                candidatos.add(new int[]{r, c});
            }
        }

        Collections.shuffle(candidatos, random);

        int colocados = 0;
        for (int[] celula : candidatos) {
            if (colocados >= quantidade) {
                break;
            }
            grade[celula[0]][celula[1]] = BURACO;
            colocados++;
        }
    }

    /**
     * Marca todas as células do caminho mais curto entre dois pontos.
     * Retorna false se não houver caminho.
     */
    private static boolean marcarCaminho(int[][] grade, int sr, int sc, int tr, int tc,
                                         boolean[][] marcado) {
        int linhas = grade.length;
        int colunas = grade[0].length;
        int[][] pai = new int[linhas][colunas];
        for (int r = 0; r < linhas; r++) {
            for (int c = 0; c < colunas; c++) {
                pai[r][c] = -1;
            }
        }

        ArrayDeque<int[]> fila = new ArrayDeque<>();
        fila.add(new int[]{sr, sc});
        pai[sr][sc] = sr * colunas + sc;

        boolean achou = false;
        while (!fila.isEmpty()) {
            int[] atual = fila.poll();
            int r = atual[0];
            int c = atual[1];
            if (r == tr && c == tc) {
                achou = true;
                break;
            }
            for (int d = 0; d < 4; d++) {
                int nr = r + DIR4_LINHA[d];
                int nc = c + DIR4_COLUNA[d];
                if (nr < 0 || nr >= linhas || nc < 0 || nc >= colunas) {
                    continue;
                }
                if (grade[nr][nc] == PAREDE || pai[nr][nc] != -1) {
                    continue;
                }
                pai[nr][nc] = r * colunas + c;
                fila.add(new int[]{nr, nc});
            }
        }

        if (!achou) {
            return false;
        }

        int r = tr;
        int c = tc;
        while (true) {
            marcado[r][c] = true;
            int codigoPai = pai[r][c];
            int pr = codigoPai / colunas;
            int pc = codigoPai % colunas;
            if (pr == r && pc == c) {
                break;
            }
            r = pr;
            c = pc;
        }
        return true;
    }
}
