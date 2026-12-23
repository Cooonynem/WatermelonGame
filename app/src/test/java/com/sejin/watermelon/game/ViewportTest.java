package com.sejin.watermelon.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ViewportTest {

    private static final float DELTA = 0.01f;

    @Test
    public void 세로로_긴_화면은_위아래에_여백이_생긴다() {
        // S24 Ultra FHD+
        Viewport viewport = new Viewport(1080, 2340);
        assertEquals(1.2f, viewport.scale, DELTA);
        assertEquals(0f, viewport.offsetX, DELTA);
        assertEquals(150f, viewport.offsetY, DELTA); // (2340 - 1700 × 1.2) / 2
    }

    @Test
    public void 가로로_넓은_화면은_좌우에_여백이_생긴다() {
        // Tab S10 Ultra 세로
        Viewport viewport = new Viewport(1848, 2960);
        assertEquals(1.741f, viewport.scale, DELTA); // 2960 / 1700
        assertEquals(140.47f, viewport.offsetX, 0.05f); // (1848 - 900 × 1.741) / 2
        assertEquals(0f, viewport.offsetY, DELTA);
    }

    @Test
    public void 정확히_9대17이면_여백이_없다() {
        Viewport viewport = new Viewport(1080, 2040);
        assertEquals(1.2f, viewport.scale, DELTA);
        assertEquals(0f, viewport.offsetX, DELTA);
        assertEquals(0f, viewport.offsetY, DELTA);
    }

    @Test
    public void 화면_좌표를_논리_좌표로_되돌릴_수_있다() {
        Viewport viewport = new Viewport(1848, 2960);
        float logicalX = 123f;
        float logicalY = 456f;
        float screenX = logicalX * viewport.scale + viewport.offsetX;
        float screenY = logicalY * viewport.scale + viewport.offsetY;
        assertEquals(logicalX, viewport.toLogicalX(screenX), DELTA);
        assertEquals(logicalY, viewport.toLogicalY(screenY), DELTA);
    }

    @Test
    public void 용기와_제한선이_논리_영역_안에_있다() {
        float wall = GameConstants.WALL_THICKNESS;
        assertTrue(GameConstants.CONTAINER_LEFT - wall >= 0f);
        assertTrue(GameConstants.CONTAINER_RIGHT + wall <= GameConstants.LOGICAL_WIDTH);
        assertTrue(GameConstants.CONTAINER_BOTTOM + wall <= GameConstants.LOGICAL_HEIGHT);
        assertTrue(GameConstants.LIMIT_LINE_Y > GameConstants.CONTAINER_TOP);
        assertTrue(GameConstants.LIMIT_LINE_Y < GameConstants.CONTAINER_BOTTOM);
    }
}
