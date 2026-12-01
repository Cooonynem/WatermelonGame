package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Typeface;

import com.sejin.watermelon.game.Fruit;
import com.sejin.watermelon.game.Game;
import com.sejin.watermelon.game.Viewport;

/** 게임 화면을 그린다. 캔버스에 배율을 걸어 두므로 그리는 코드는 논리 좌표만 쓴다. */
final class GameRenderer {

    /** 방향 표시선의 굵기 (반지름 대비). */
    private static final float MARK_WIDTH_RATIO = 0.12f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint guidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    GameRenderer() {
        paint.setStrokeCap(Paint.Cap.ROUND);

        guidePaint.setStyle(Paint.Style.STROKE);
        guidePaint.setStrokeWidth(GUIDE_LINE_WIDTH);
        guidePaint.setColor(COLOR_GUIDE_LINE);
        guidePaint.setPathEffect(new DashPathEffect(
                new float[]{GUIDE_DASH_LENGTH, GUIDE_GAP_LENGTH}, 0f));

        textPaint.setColor(COLOR_HUD_TEXT);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
    }

    void draw(Canvas canvas, Viewport viewport, Game game) {
        canvas.drawColor(COLOR_OUTSIDE);

        canvas.save();
        canvas.translate(viewport.offsetX, viewport.offsetY);
        canvas.scale(viewport.scale, viewport.scale);

        fillRect(canvas, COLOR_BACKGROUND, 0f, 0f, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        drawContainer(canvas);
        // 가이드선을 과일보다 먼저 그려서, 쌓인 과일에 가려 그 위까지만 보이게 한다.
        if (game.hasHeldFruit()) {
            drawGuideLine(canvas, game);
        }
        for (Fruit fruit : game.fruits()) {
            drawFruit(canvas, fruit.level, fruit.x(), fruit.y(), fruit.radius(), fruit.angle());
        }
        if (game.hasHeldFruit()) {
            int level = game.heldLevel();
            drawFruit(canvas, level, game.holdX(), HOLD_Y, fruitRadius(level), 0f);
        }
        drawLimitLine(canvas);
        drawHud(canvas, game);

        canvas.restore();
    }

    private void drawContainer(Canvas canvas) {
        fillRect(canvas, COLOR_CONTAINER_INSIDE,
                CONTAINER_LEFT, CONTAINER_TOP, CONTAINER_RIGHT, CONTAINER_BOTTOM);

        float wallBottom = CONTAINER_BOTTOM + WALL_THICKNESS;
        // 왼쪽 벽, 오른쪽 벽, 바닥
        fillRect(canvas, COLOR_CONTAINER_WALL,
                CONTAINER_LEFT - WALL_THICKNESS, CONTAINER_TOP, CONTAINER_LEFT, wallBottom);
        fillRect(canvas, COLOR_CONTAINER_WALL,
                CONTAINER_RIGHT, CONTAINER_TOP, CONTAINER_RIGHT + WALL_THICKNESS, wallBottom);
        fillRect(canvas, COLOR_CONTAINER_WALL,
                CONTAINER_LEFT, CONTAINER_BOTTOM, CONTAINER_RIGHT, wallBottom);
    }

    /** 들고 있는 과일 아래로 바닥까지 세로 점선을 그린다. */
    private void drawGuideLine(Canvas canvas, Game game) {
        float x = game.holdX();
        float top = HOLD_Y + fruitRadius(game.heldLevel());
        canvas.drawLine(x, top, x, CONTAINER_BOTTOM, guidePaint);
    }

    /** 이미지가 없을 때: 단계별 색 원 + 중심에서 가장자리로 가는 방향 표시선 (회전 확인용). */
    private void drawFruit(Canvas canvas, int level, float x, float y, float r, float angle) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(FRUIT_COLORS[level - 1]);
        canvas.drawCircle(x, y, r, paint);

        // 논리 좌표는 y가 아래로 증가하므로 각도가 커지면 시계 방향으로 돈다. 물리 엔진과 같은 방향이다.
        float markLength = r * 0.8f;
        float endX = x + (float) Math.cos(angle) * markLength;
        float endY = y + (float) Math.sin(angle) * markLength;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * MARK_WIDTH_RATIO);
        paint.setColor(COLOR_FRUIT_MARK);
        canvas.drawLine(x, y, endX, endY, paint);
    }

    private void drawLimitLine(Canvas canvas) {
        float halfThickness = LIMIT_LINE_THICKNESS / 2f;
        fillRect(canvas, COLOR_LIMIT_LINE,
                CONTAINER_LEFT, LIMIT_LINE_Y - halfThickness,
                CONTAINER_RIGHT, LIMIT_LINE_Y + halfThickness);
    }

    /** 왼쪽 위에 최고점수와 현재 점수, 오른쪽 위에 다음 과일을 그린다. */
    private void drawHud(Canvas canvas, Game game) {
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTextSize(HUD_BEST_TEXT_SIZE);
        canvas.drawText("최고 " + game.bestScore(), HUD_LEFT, HUD_BEST_Y, textPaint);
        textPaint.setTextSize(HUD_SCORE_TEXT_SIZE);
        canvas.drawText(String.valueOf(game.score()), HUD_LEFT, HUD_SCORE_Y, textPaint);

        textPaint.setTextAlign(Paint.Align.RIGHT);
        textPaint.setTextSize(HUD_NEXT_LABEL_TEXT_SIZE);
        canvas.drawText("다음", HUD_NEXT_LABEL_X, NEXT_FRUIT_Y + HUD_NEXT_LABEL_TEXT_SIZE / 3f, textPaint);
        int next = game.nextLevel();
        drawFruit(canvas, next, NEXT_FRUIT_X, NEXT_FRUIT_Y, fruitRadius(next) * NEXT_FRUIT_SCALE, 0f);
    }

    private void fillRect(Canvas canvas, int color,
                          float left, float top, float right, float bottom) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRect(left, top, right, bottom, paint);
    }
}
