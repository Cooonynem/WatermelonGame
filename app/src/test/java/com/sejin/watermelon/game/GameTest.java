package com.sejin.watermelon.game;

import static com.sejin.watermelon.game.GameConstants.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
        for (int i = 0; i < 20; i++) {
            assertTrue(game.heldLevel() >= 1 && game.heldLevel() <= MAX_SPAWN_LEVEL);
            assertTrue(game.nextLevel() >= 1 && game.nextLevel() <= MAX_SPAWN_LEVEL);
            game.drop();
            stepUntilCooldownEnds();
        }
        for (Fruit fruit : game.fruits()) {
            assertTrue(fruit.level >= 1 && fruit.level <= MAX_SPAWN_LEVEL);
        }
    }

    @Test
    public void 들고_있는_과일은_벽을_넘어가지_않는다() {
        float r = fruitRadius(game.heldLevel());
        game.moveHeld(-500f);
        assertEquals(CONTAINER_LEFT + r, game.holdX(), 0.01f);
        game.moveHeld(5000f);
        assertEquals(CONTAINER_RIGHT - r, game.holdX(), 0.01f);
    }

    @Test
    public void 떨어뜨리면_들고_있던_과일이_그_자리에_생긴다() {
        int held = game.heldLevel();
        game.moveHeld(400f);
        game.drop();

        assertEquals(1, game.fruits().size());
        Fruit fruit = game.fruits().get(0);
        assertEquals(held, fruit.level);
        assertEquals(400f, fruit.x(), 0.01f);
        assertEquals(HOLD_Y, fruit.y(), 0.01f);
    }

    @Test
    public void 쿨다운_동안은_떨어뜨릴_수_없고_끝나면_다음_과일을_든다() {
        int next = game.nextLevel();
        game.drop();
        assertFalse(game.hasHeldFruit());

        int cooldownSteps = Math.round(DROP_COOLDOWN_SECONDS * 60);
        for (int s = 0; s < cooldownSteps - 1; s++) {
            game.step();
            game.drop(); // 무시되어야 한다
        }
        assertFalse(game.hasHeldFruit());
        assertEquals(1, game.fruits().size());

        game.step();
        assertTrue(game.hasHeldFruit());
        assertEquals(next, game.heldLevel());
    }

    @Test
    public void 과일_30개를_쌓아도_벽과_겹치지_않고_멈춘다() {
        Random random = new Random(7);
        for (int i = 0; i < 30; i++) {
            float x = CONTAINER_LEFT + random.nextFloat() * (CONTAINER_RIGHT - CONTAINER_LEFT);
            game.moveHeld(x);
            game.drop();
            for (int s = 0; s < 30; s++) { // 0.5초 간격으로 떨어뜨린다
                game.step();
                assertAllInsideContainer();
            }
        }
        assertEquals(30, game.fruits().size());
        for (int s = 0; s < 10 * 60; s++) {
            game.step();
            assertAllInsideContainer();
        }
        for (Fruit fruit : game.fruits()) {
            assertTrue("10초 뒤에도 움직이는 과일: 속도=" + fruit.body.speed(),
                    fruit.body.speed() < 1f);
        }
    }

    private void stepUntilCooldownEnds() {
        while (!game.hasHeldFruit()) {
            game.step();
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
