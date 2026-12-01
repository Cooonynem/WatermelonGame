package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.sejin.watermelon.game.Fruit;
import com.sejin.watermelon.game.Game;
import com.sejin.watermelon.game.Viewport;

/** 게임 화면을 그린다. 캔버스에 배율을 걸어 두므로 그리는 코드는 논리 좌표만 쓴다. */
final class GameRenderer {

    /** 방향 표시선의 굵기 (반지름 대비). */
    private static final float MARK_WIDTH_RATIO = 0.12f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    GameRenderer() {
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    void draw(Canvas canvas, Viewport viewport, Game game, DebugTuningPanel tuningPanel) {
        canvas.drawColor(COLOR_OUTSIDE);

        canvas.save();
        canvas.translate(viewport.offsetX, viewport.offsetY);
        canvas.scale(viewport.scale, viewport.scale);

        fillRect(canvas, COLOR_BACKGROUND, 0f, 0f, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        drawContainer(canvas);
        for (Fruit fruit : game.fruits()) {
            drawFruit(canvas, fruit);
        }
        drawLimitLine(canvas);
        tuningPanel.draw(canvas);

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

    /** 이미지가 없을 때: 단계별 색 원 + 중심에서 가장자리로 가는 방향 표시선 (회전 확인용). */
    private void drawFruit(Canvas canvas, Fruit fruit) {
        float x = fruit.x();
        float y = fruit.y();
        float r = fruit.radius();

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(FRUIT_COLORS[fruit.level - 1]);
        canvas.drawCircle(x, y, r, paint);

        // 논리 좌표는 y가 아래로 증가하므로 각도가 커지면 시계 방향으로 돈다. 물리 엔진과 같은 방향이다.
        float markLength = r * 0.8f;
        float endX = x + (float) Math.cos(fruit.angle()) * markLength;
        float endY = y + (float) Math.sin(fruit.angle()) * markLength;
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

    private void fillRect(Canvas canvas, int color,
                          float left, float top, float right, float bottom) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRect(left, top, right, bottom, paint);
    }
}
