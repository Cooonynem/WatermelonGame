package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.sejin.watermelon.game.Viewport;

/** 게임 화면을 그린다. 캔버스에 배율을 걸어 두므로 그리는 코드는 논리 좌표만 쓴다. */
final class GameRenderer {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    void draw(Canvas canvas, Viewport viewport) {
        canvas.drawColor(COLOR_OUTSIDE);

        canvas.save();
        canvas.translate(viewport.offsetX, viewport.offsetY);
        canvas.scale(viewport.scale, viewport.scale);

        fillRect(canvas, COLOR_BACKGROUND, 0f, 0f, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        drawContainer(canvas);
        drawLimitLine(canvas);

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

    private void drawLimitLine(Canvas canvas) {
        float halfThickness = LIMIT_LINE_THICKNESS / 2f;
        fillRect(canvas, COLOR_LIMIT_LINE,
                CONTAINER_LEFT, LIMIT_LINE_Y - halfThickness,
                CONTAINER_RIGHT, LIMIT_LINE_Y + halfThickness);
    }

    private void fillRect(Canvas canvas, int color,
                          float left, float top, float right, float bottom) {
        paint.setColor(color);
        canvas.drawRect(left, top, right, bottom, paint);
    }
}
