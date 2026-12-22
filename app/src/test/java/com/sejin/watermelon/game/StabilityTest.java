package com.sejin.watermelon.game;

import static com.sejin.watermelon.game.GameConstants.*;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.util.Random;

/**
 * 물리 안정성 테스트. 용기에 과일을 많이 떨어뜨려 합체를 반복시키며 기기 없이 아래를 확인한다.
 * - 매 스텝 벽·바닥과 겹친 과일이 없다.
 * - 비정상적으로 빠른 과일(날아감)이 없다.
 * - 위치나 속도가 NaN이 되지 않는다.
 * - 입력이 없으면 일정 시간 안에 모든 과일이 멈춘다 (떨림 없음).
 * 물리 관련 코드나 상수를 바꾼 뒤에는 이 테스트를 다시 돌린다.
 */
public class StabilityTest {

    /** 엔진이 물체 사이에 두는 얇은 여유 공간. */
    private static final float SKIN = 2f;
    private static final int STEPS_PER_SECOND = 60;

    /**
     * 이보다 빠르면 날아간 것으로 본다 (논리 좌표/초).
     * 들고 있는 높이에서 바닥까지 떨어진 과일의 속도(약 1700)보다 넉넉히 크게 잡는다.
     */
    private static final float MAX_SPEED = 2500f;

    /** 투하를 멈춘 뒤 모든 과일이 멈춰야 하는 시간. */
    private static final int SETTLE_SECONDS = 15;
    /** 이보다 느리면 멈춘 것으로 본다. */
    private static final float STOPPED_SPEED = 1f;
    private static final float STOPPED_SPIN = 0.05f;

    /** 쌓인 과일이 제한선에서 이만큼 아래까지 올라오면 투하를 멈춘다. */
    private static final float STOP_DROPPING_MARGIN = 150f;

    /** 한 판에서 떨어뜨리는 과일 수의 상한. */
    private static final int MAX_DROPS = 150;

    @Test
    public void 여러_판을_무작위로_진행해도_안정적이다() {
        for (long seed = 1; seed <= 5; seed++) {
            playAndSettle(seed);
        }
    }

    /**
     * 무작위 위치에 쿨다운이 끝날 때마다 과일을 떨어뜨린다.
     * 과일이 제한선 근처까지 쌓이면 투하를 멈추고, 입력 없이 멈추기를 기다린다.
     * 게임 오버가 되면 물리가 멈춰서 "스스로 멈추는지"를 확인할 수 없으므로, 제한선에 닿기 전에 멈춘다.
     */
    private void playAndSettle(long seed) {
        Random random = new Random(seed);
        Game game = new Game(new Random(seed));
        int drops = 0;
        int step = 0;

        while (drops < MAX_DROPS && !game.isOver()) {
            if (game.hasHeldFruit()) {
                if (highestTop(game) < LIMIT_LINE_Y + STOP_DROPPING_MARGIN) {
                    break;
                }
                game.moveHeld(CONTAINER_LEFT + random.nextFloat() * (CONTAINER_RIGHT - CONTAINER_LEFT));
                game.drop();
                drops++;
            }
            game.step();
            step++;
            assertStable(game, "seed=" + seed + ", step=" + step);
        }

        for (int s = 0; s < SETTLE_SECONDS * STEPS_PER_SECOND; s++) {
            game.step();
            assertStable(game, "seed=" + seed + ", 대기 step=" + s);
        }
        assertFalse("seed=" + seed + ": 게임 오버가 되어 물리가 멈추면 이 테스트는 의미가 없다", game.isOver());
        for (Fruit fruit : game.fruits()) {
            float speed = fruit.body.speed();
            float spin = Math.abs(fruit.body.angularVelocity());
            if (speed >= STOPPED_SPEED || spin >= STOPPED_SPIN) {
                fail("seed=" + seed + ": " + SETTLE_SECONDS + "초 뒤에도 움직이는 과일 (단계 "
                        + fruit.level + ", 속도 " + speed + ", 회전 " + spin + ")");
            }
        }
    }

    private void assertStable(Game game, String where) {
        for (Fruit fruit : game.fruits()) {
            float x = fruit.x();
            float y = fruit.y();
            float r = fruit.radius();
            float speed = fruit.body.speed();
            String info = where + ", 단계 " + fruit.level + " (" + x + ", " + y + ")";

            assertFalse("NaN: " + info, Float.isNaN(x) || Float.isNaN(y)
                    || Float.isNaN(speed) || Float.isNaN(fruit.body.angularVelocity()));
            assertTrue("왼쪽 벽과 겹침: " + info, x - r >= CONTAINER_LEFT - SKIN);
            assertTrue("오른쪽 벽과 겹침: " + info, x + r <= CONTAINER_RIGHT + SKIN);
            assertTrue("바닥과 겹침: " + info, y + r <= CONTAINER_BOTTOM + SKIN);
            assertTrue("날아감: 속도 " + speed + ", " + info, speed < MAX_SPEED);
            assertTrue("화면 위로 튀어 나감: " + info, y > 0f);
        }
    }

    /**
     * 쌓여 있는 과일 중 가장 높은 윗부분의 y (작을수록 높다). 과일이 없으면 바닥.
     * 아직 떨어지는 중인 과일은 뺀다.
     */
    private static float highestTop(Game game) {
        float top = CONTAINER_BOTTOM;
        for (Fruit fruit : game.fruits()) {
            if (fruit.body.speed() > 100f) {
                continue;
            }
            top = Math.min(top, fruit.y() - fruit.radius());
        }
        return top;
    }
}
