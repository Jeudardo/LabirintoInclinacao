package com.labirintotilt.game.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.labirintotilt.game.model.CatalogoLoja;

/** Prévia desenhada dos itens da loja. */
public class PreviewCosmeticoView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private CatalogoLoja.Item item;

    public PreviewCosmeticoView(Context context) {
        super(context);
    }

    public PreviewCosmeticoView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public PreviewCosmeticoView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setItem(CatalogoLoja.Item item) {
        this.item = item;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (item == null) {
            return;
        }

        float w = getWidth();
        float h = getHeight();
        float raio = Math.min(w, h) * 0.16f;

        rect.set(2f, 2f, w - 2f, h - 2f);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFF8F0);
        canvas.drawRoundRect(rect, raio, raio, paint);

        if (item instanceof CatalogoLoja.Bola) {
            desenharBola(canvas, (CatalogoLoja.Bola) item, w, h, raio);
        } else if (item instanceof CatalogoLoja.Rastro) {
            desenharRastro(canvas, (CatalogoLoja.Rastro) item, w, h, raio);
        } else if (item instanceof CatalogoLoja.Tema) {
            desenharTema(canvas, (CatalogoLoja.Tema) item, w, h, raio);
        } else if (item instanceof CatalogoLoja.Utilizavel) {
            desenharUtilizavel(canvas, (CatalogoLoja.Utilizavel) item, w, h);
        }
    }

    private void desenharBola(Canvas canvas, CatalogoLoja.Bola bola,
                              float w, float h, float raio) {
        paint.setColor(0xFFECEFF1);
        rect.set(raio, raio, w - raio, h - raio);
        canvas.drawRoundRect(rect, raio, raio, paint);

        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1.2f);
        stroke.setColor(0x66CFD8DC);
        for (int i = 1; i < 4; i++) {
            float y = raio + (h - 2 * raio) * i / 4f;
            canvas.drawLine(raio, y, w - raio, y, stroke);
            float x = raio + (w - 2 * raio) * i / 4f;
            canvas.drawLine(x, raio, x, h - raio, stroke);
        }

        float cx = w / 2f;
        float cy = h / 2f;
        float r = Math.min(w, h) * 0.24f;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x22000000);
        canvas.drawCircle(cx + 3f, cy + 4f, r, paint);
        paint.setColor(bola.corPrimaria);
        canvas.drawCircle(cx, cy, r, paint);

        if (!CatalogoLoja.PADRAO_NENHUM.equals(bola.padrao)) {
            canvas.save();
            path.reset();
            path.addCircle(cx, cy, r, Path.Direction.CW);
            canvas.clipPath(path);
            paint.setColor(bola.corSecundaria);
            if (CatalogoLoja.PADRAO_LISTRAS.equals(bola.padrao)) {
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(r * 0.35f);
                stroke.setColor(bola.corSecundaria);
                for (float d = -2 * r; d < 2 * r; d += r * 0.75f) {
                    canvas.drawLine(cx + d, cy - r, cx + d - 2 * r, cy + r, stroke);
                }
            } else if (CatalogoLoja.PADRAO_XADREZ.equals(bola.padrao)) {
                float q = r * 2f / 4f;
                for (int linha = 0; linha < 4; linha++) {
                    for (int coluna = 0; coluna < 4; coluna++) {
                        if ((linha + coluna) % 2 == 0) {
                            rect.set(cx - r + coluna * q, cy - r + linha * q,
                                    cx - r + (coluna + 1) * q, cy - r + (linha + 1) * q);
                            canvas.drawRect(rect, paint);
                        }
                    }
                }
            } else {
                for (int linha = 0; linha < 3; linha++) {
                    for (int coluna = 0; coluna < 3; coluna++) {
                        float px = cx - r + (coluna + 0.5f) * (2 * r / 3f);
                        float py = cy - r + (linha + 0.5f) * (2 * r / 3f);
                        canvas.drawCircle(px, py, r * 0.16f, paint);
                    }
                }
            }
            canvas.restore();
        }

        paint.setColor(0xB3FFFFFF);
        canvas.drawCircle(cx - r * 0.30f, cy - r * 0.30f, r * 0.23f, paint);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(2.5f);
        stroke.setColor(escurecer(bola.corPrimaria, 0.55f));
        canvas.drawCircle(cx, cy, r, stroke);

        desenharMoedinha(canvas, w - raio * 1.2f, raio * 1.25f, r * 0.28f);
    }

    private void desenharRastro(Canvas canvas, CatalogoLoja.Rastro rastro,
                                float w, float h, float raio) {
        paint.setColor(0xFFF4F7FB);
        rect.set(raio, raio, w - raio, h - raio);
        canvas.drawRoundRect(rect, raio, raio, paint);

        float baseX = raio + 10f;
        float passoLargura = (w - 2 * raio - 20f) / 7f;

        for (int i = 0; i < 8; i++) {
            float x = baseX + i * passoLargura;
            float y = h * 0.58f + (float) Math.sin(i * 0.85f) * h * 0.12f;
            float alfa = 30f + i * 27f;
            int cor = corDoRastro(rastro, i);
            paint.setColor(cor);
            paint.setAlpha(Math.min(255, (int) alfa));
            float r = 2.5f + i * 0.9f;
            canvas.drawCircle(x, y, r, paint);
            if (CatalogoLoja.RASTRO_ESTELAR.equals(rastro.tipo) && i > 2) {
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(1.6f);
                stroke.setColor(cor);
                stroke.setAlpha(Math.min(255, (int) alfa + 40));
                canvas.drawLine(x - r * 1.5f, y, x + r * 1.5f, y, stroke);
                canvas.drawLine(x, y - r * 1.5f, x, y + r * 1.5f, stroke);
            }
        }
        paint.setAlpha(255);

        float fimX = w * 0.80f;
        float fimY = h * 0.58f + (float) Math.sin(7 * 0.85f) * h * 0.12f;
        paint.setColor(0x22000000);
        canvas.drawCircle(fimX + 2f, fimY + 3f, Math.min(w, h) * 0.14f, paint);
        paint.setColor(CatalogoLoja.BOLA_CLASSICA.corPrimaria);
        canvas.drawCircle(fimX, fimY, Math.min(w, h) * 0.14f, paint);
        paint.setColor(0xB3FFFFFF);
        canvas.drawCircle(fimX - Math.min(w, h) * 0.045f,
                fimY - Math.min(w, h) * 0.045f,
                Math.min(w, h) * 0.035f, paint);
    }

    private void desenharTema(Canvas canvas, CatalogoLoja.Tema tema,
                              float w, float h, float raio) {
        float margem = 8f;
        float lado = Math.min(w, h) - 2 * margem;
        float left = (w - lado) / 2f;
        float top = (h - lado) / 2f;
        float cell = lado / 5f;

        paint.setColor(tema.piso);
        rect.set(left, top, left + lado, top + lado);
        canvas.drawRoundRect(rect, raio * 0.6f, raio * 0.6f, paint);

        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1f);
        stroke.setColor(tema.grade);
        for (int i = 1; i < 5; i++) {
            float x = left + i * cell;
            float y = top + i * cell;
            canvas.drawLine(x, top, x, top + lado, stroke);
            canvas.drawLine(left, y, left + lado, y, stroke);
        }

        paint.setStyle(Paint.Style.FILL);
        desenharBloco(canvas, tema, left, top, cell, 0, 0);
        desenharBloco(canvas, tema, left, top, cell, 0, 1);
        desenharBloco(canvas, tema, left, top, cell, 1, 4);
        desenharBloco(canvas, tema, left, top, cell, 2, 2);
        desenharBloco(canvas, tema, left, top, cell, 3, 0);
        desenharBloco(canvas, tema, left, top, cell, 4, 3);

        float cx = left + 3.5f * cell;
        float cy = top + 3.5f * cell;
        desenharEstrela(canvas, cx, cy, cell * 0.38f, cell * 0.17f, tema.chegada, tema.chegadaBorda);

        float hx = left + 4.5f * cell;
        float hy = top + 1.5f * cell;
        paint.setColor(tema.buraco);
        canvas.drawCircle(hx, hy, cell * 0.30f, paint);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(2f);
        stroke.setColor(tema.buracoBorda);
        canvas.drawCircle(hx, hy, cell * 0.30f, stroke);

        desenharMoedinha(canvas, left + 1.5f * cell, top + 3.5f * cell, cell * 0.20f);
    }

    private void desenharBloco(Canvas canvas, CatalogoLoja.Tema tema,
                               float left, float top, float cell, int linha, int coluna) {
        rect.set(left + coluna * cell + 1f, top + linha * cell + 1f,
                left + (coluna + 1) * cell - 1f, top + (linha + 1) * cell - 1f);
        paint.setColor(tema.parede);
        canvas.drawRoundRect(rect, cell * 0.18f, cell * 0.18f, paint);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1.5f);
        stroke.setColor(tema.paredeBorda);
        canvas.drawRoundRect(rect, cell * 0.18f, cell * 0.18f, stroke);
    }

    private void desenharUtilizavel(Canvas canvas, CatalogoLoja.Utilizavel utilizavel,
                                    float w, float h) {
        float cx = w / 2f;
        float cy = h / 2f;
        float escala = Math.min(w, h) * 0.30f;

        if ("martelo".equals(utilizavel.id)) {
            canvas.save();
            canvas.rotate(-32f, cx, cy);
            paint.setColor(0xFF8D6E63);
            rect.set(cx - escala * 0.16f, cy - escala * 0.15f,
                    cx + escala * 0.16f, cy + escala * 1.15f);
            canvas.drawRoundRect(rect, escala * 0.12f, escala * 0.12f, paint);
            paint.setColor(0xFF455A64);
            rect.set(cx - escala * 0.70f, cy - escala * 0.55f,
                    cx + escala * 0.70f, cy + escala * 0.05f);
            canvas.drawRoundRect(rect, escala * 0.18f, escala * 0.18f, paint);
            canvas.restore();
        } else if ("pedra".equals(utilizavel.id)) {
            paint.setColor(0xFF9E9E9E);
            rect.set(cx - escala * 0.75f, cy - escala * 0.45f,
                    cx + escala * 0.75f, cy + escala * 0.55f);
            canvas.drawOval(rect, paint);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(2.5f);
            stroke.setColor(0xFF616161);
            canvas.drawOval(rect, stroke);
            paint.setColor(0x66FFFFFF);
            canvas.drawCircle(cx - escala * 0.25f, cy - escala * 0.15f, escala * 0.18f, paint);
        } else {
            paint.setColor(0xFF66BB6A);
            rect.set(cx - escala * 0.42f, cy - escala * 0.20f,
                    cx + escala * 0.42f, cy + escala * 0.85f);
            canvas.drawRoundRect(rect, escala * 0.16f, escala * 0.16f, paint);
            paint.setColor(0xFF37474F);
            rect.set(cx - escala * 0.20f, cy - escala * 0.62f,
                    cx + escala * 0.20f, cy - escala * 0.20f);
            canvas.drawRoundRect(rect, escala * 0.08f, escala * 0.08f, paint);
            paint.setColor(0xCCFFFFFF);
            rect.set(cx - escala * 0.28f, cy + escala * 0.15f,
                    cx + escala * 0.28f, cy + escala * 0.52f);
            canvas.drawRoundRect(rect, escala * 0.06f, escala * 0.06f, paint);
            paint.setColor(0xFF2E7D32);
            canvas.drawCircle(cx, cy + escala * 0.33f, escala * 0.10f, paint);
        }
    }

    private void desenharMoedinha(Canvas canvas, float cx, float cy, float raio) {
        paint.setColor(0xFFFFC107);
        canvas.drawCircle(cx, cy, raio, paint);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1.5f);
        stroke.setColor(0xFFE09B00);
        canvas.drawCircle(cx, cy, raio, stroke);
        paint.setColor(0xFFFFF3B0);
        canvas.drawCircle(cx - raio * 0.25f, cy - raio * 0.25f, raio * 0.25f, paint);
    }

    private void desenharEstrela(Canvas canvas, float cx, float cy,
                                 float externo, float interno, int cor, int corBorda) {
        path.reset();
        double passo = Math.PI / 5;
        double angulo = -Math.PI / 2;
        for (int i = 0; i < 10; i++) {
            float r = (i % 2 == 0) ? externo : interno;
            float x = (float) (cx + Math.cos(angulo) * r);
            float y = (float) (cy + Math.sin(angulo) * r);
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
            angulo += passo;
        }
        path.close();
        paint.setColor(cor);
        canvas.drawPath(path, paint);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1.6f);
        stroke.setColor(corBorda);
        canvas.drawPath(path, stroke);
    }

    private int corDoRastro(CatalogoLoja.Rastro rastro, int indice) {
        switch (rastro.tipo) {
            case CatalogoLoja.RASTRO_FOGO:
                return misturar(0xFFFFD54F, 0xFFE53935, indice / 7f);
            case CatalogoLoja.RASTRO_ARCOIRIS:
                return Color.HSVToColor(new float[]{(indice * 42f) % 360f, 0.75f, 1f});
            case CatalogoLoja.RASTRO_ESTELAR:
                return 0xFFFFD54F;
            case CatalogoLoja.RASTRO_BRILHO:
            default:
                return rastro.cor;
        }
    }

    private static int escurecer(int cor, float fator) {
        return Color.rgb(
                (int) (Color.red(cor) * fator),
                (int) (Color.green(cor) * fator),
                (int) (Color.blue(cor) * fator));
    }

    private static int misturar(int de, int para, float fracao) {
        float f = Math.max(0f, Math.min(1f, fracao));
        return Color.rgb(
                (int) (Color.red(de) + (Color.red(para) - Color.red(de)) * f),
                (int) (Color.green(de) + (Color.green(para) - Color.green(de)) * f),
                (int) (Color.blue(de) + (Color.blue(para) - Color.blue(de)) * f));
    }
}
