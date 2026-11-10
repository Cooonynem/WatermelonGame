package com.sejin.watermelon.game;

import static com.sejin.watermelon.game.GameConstants.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Random;

public class GameTest {

    private static final float SKIN = 2f;

    private final Game game = new Game(new Random(42));

    @Test
    public void 벽_밖을_눌러도_과일은_용기_안에_생긴다() {
        Fruit left = game.spawnFruit(5, -100f, 600f);
        Fruit right = game.spawnFruit(5, 2000f, 600f);
        Fruit low = game.spawnFruit(5, 450f, 1590f);

        assertEquals(CONTAINER_LEFT + left.radius(), left.x(), 0.01f);
        assertEquals(CONTAINER_RIGHT - right.radius(), right.x(), 0.01f);
        assertEquals(CONTAINER_BOTTOM - low.radius(), low.y(), 0.01f);
    }

    @Test
    public void 무작위_과일은_1에서_5단계다() {
        for (int i = 0; i < 100; i++) {
            game.spawnRandomFruitAt(450f, HOLD_Y);
        }
        for (Fruit fruit : game.fruits()) {
            assertTrue(fruit.level >= 1 && fruit.level <= MAX_SPAWN_LEVEL);
        }
    }

    @Test
    public void 과일_30개를_쌓아도_벽과_겹치지_않고_멈춘다() {
        Random random = new Random(7);
        for (int i = 0; i < 30; i++) {
            float x = CONTAINER_LEFT + random.nextFloat() * (CONTAINER_RIGHT - CONTAINER_LEFT);
            game.spawnRandomFruitAt(x, HOLD_Y);
            for (int s = 0; s < 30; s++) { // 0.5초 간격으로 떨어뜨린다
                game.step();
                assertAllInsideContainer();
            }
        }
        for (int s = 0; s < 10 * 60; s++) {
            game.step();
            assertAllInsideContainer();
        }
        for (Fruit fruit : game.fruits()) {
            assertTrue("10초 뒤에도 움직이는 과일: 속도=" + fruit.body.speed(),
                    fruit.body.speed() < 1f);
        }
    }

    private void assertAllInsideContainer() {
        for (Fruit fruit : game.fruits()) {
            float r = fruit.radius();
            assertTrue(fruit.x() - r >= CONTAINER_LEFT - SKIN);
            assertTrue(fruit.x() + r <= CONTAINER_RIGHT + SKIN);
            assertTrue(fruit.y() + r <= CONTAINER_BOTTOM + SKIN);
        }
    }
}
