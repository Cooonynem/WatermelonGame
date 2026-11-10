package com.sejin.watermelon.physics;

import static com.sejin.watermelon.game.GameConstants.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.jbox2d.common.Vec2;
import org.junit.Test;

public class PhysicsWorldTest {

    /** 엔진은 물체 사이에 아주 얇은 여유 공간(약 1칸)을 둔다. */
    private static final float SKIN = 2f;
    private static final int STEPS_PER_SECOND = 60;

    private final PhysicsWorld world = new PhysicsWorld();

    @Test
    public void 떨어진_과일은_바닥_위에_멈춘다() {
        float r = fruitRadius(3);
        FruitBody fruit = world.createFruit(450f, HOLD_Y, r);

        stepSeconds(5);

        assertEquals(CONTAINER_BOTTOM - r, fruit.y(), SKIN);
        assertTrue("멈춰서 sleep 상태여야 한다", fruit.isSleeping());
    }

    @Test
    public void 들고_있는_높이에서_바닥까지_약_1초에_떨어진다() {
        float r = fruitRadius(1);
        FruitBody fruit = world.createFruit(450f, HOLD_Y, r);

        int steps = 0;
        while (fruit.y() + r < CONTAINER_BOTTOM - SKIN && steps < 10 * STEPS_PER_SECOND) {
            world.step();
            steps++;
        }
        float seconds = steps / (float) STEPS_PER_SECOND;
        // 과일 중심이 아니라 아랫면이 닿는 시간이므로 1초보다 조금 짧다.
        assertEquals(FALL_TIME_SECONDS, seconds, 0.1f);
    }

    @Test
    public void 빠르게_던져도_옆_벽을_뚫지_않는다() {
        float r = fruitRadius(1);
        FruitBody left = world.createFruit(450f, 800f, r);
        FruitBody right = world.createFruit(450f, 1000f, r);
        left.engineBody().setLinearVelocity(new Vec2(-80f, 0f));
        right.engineBody().setLinearVelocity(new Vec2(80f, 0f));

        for (int i = 0; i < 3 * STEPS_PER_SECOND; i++) {
            world.step();
            assertInsideWalls(left);
            assertInsideWalls(right);
        }
    }

    @Test
    public void 용기_위로_튀어도_보이지_않는_벽에_막힌다() {
        float r = fruitRadius(2);
        // 용기 윗면보다 높은 곳에서 벽 쪽으로 던진다.
        FruitBody fruit = world.createFruit(450f, 150f, r);
        fruit.engineBody().setLinearVelocity(new Vec2(-80f, 0f));

        for (int i = 0; i < 3 * STEPS_PER_SECOND; i++) {
            world.step();
            assertInsideWalls(fruit);
        }
    }

    private void assertInsideWalls(FruitBody fruit) {
        float r = fruit.radius();
        assertTrue("왼쪽 벽과 겹침: x=" + fruit.x(), fruit.x() - r >= CONTAINER_LEFT - SKIN);
        assertTrue("오른쪽 벽과 겹침: x=" + fruit.x(), fruit.x() + r <= CONTAINER_RIGHT + SKIN);
        assertTrue("바닥과 겹침: y=" + fruit.y(), fruit.y() + r <= CONTAINER_BOTTOM + SKIN);
    }

    private void stepSeconds(int seconds) {
        for (int i = 0; i < seconds * STEPS_PER_SECOND; i++) {
            world.step();
        }
    }
}
