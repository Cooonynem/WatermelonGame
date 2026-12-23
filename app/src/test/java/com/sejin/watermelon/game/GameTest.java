package com.sejin.watermelon.game;

import static com.sejin.watermelon.game.GameConstants.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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
            // 한 곳에만 떨어뜨리면 쌓여서 게임 오버가 되므로 용기 여러 곳에 나눠 떨어뜨린다.
            game.moveHeld(CONTAINER_LEFT + 80f + (i % 5) * 155f);
            game.drop();
            // 떨어뜨린 순간의 과일을 확인한다. 나중에는 합체로 6단계 이상이 생길 수 있다.
            Fruit dropped = game.fruits().get(game.fruits().size() - 1);
            assertTrue(dropped.level >= 1 && dropped.level <= MAX_SPAWN_LEVEL);
            stepUntilCooldownEnds();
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
    public void 같은_단계_두_개가_닿으면_느린_과일_위치에_다음_단계가_생긴다() {
        float r = fruitRadius(2);
        float restX = 400f;
        game.spawnFruit(2, restX, CONTAINER_BOTTOM - r);          // 바닥에 멈춰 있는 과일 (느림)
        game.spawnFruit(2, restX + r, CONTAINER_BOTTOM - 4 * r);  // 비스듬히 떨어지는 과일 (빠름)

        stepUntilFruitCount(1, 120);

        Fruit merged = game.fruits().get(0);
        assertEquals(3, merged.level);
        assertEquals("느린 과일의 위치에 생겨야 한다", restX, merged.x(), 5f);
        assertEquals(mergeScore(2), game.score());
    }

    @Test
    public void 다른_단계는_합쳐지지_않는다() {
        float r1 = fruitRadius(1);
        float r2 = fruitRadius(2);
        game.spawnFruit(1, 400f, CONTAINER_BOTTOM - r1);
        game.spawnFruit(2, 400f + r1 + r2 - 1f, CONTAINER_BOTTOM - r2);

        for (int s = 0; s < 120; s++) {
            game.step();
        }
        assertEquals(2, game.fruits().size());
        assertEquals(0, game.score());
    }

    @Test
    public void 수박_두_개가_닿으면_둘_다_사라지고_1000점() {
        float r = fruitRadius(FRUIT_LEVEL_COUNT);
        float y = CONTAINER_BOTTOM - r;
        game.spawnFruit(FRUIT_LEVEL_COUNT, CONTAINER_LEFT + r, y);
        game.spawnFruit(FRUIT_LEVEL_COUNT, CONTAINER_LEFT + 3 * r - 1f, y);

        stepUntilFruitCount(0, 60);

        assertEquals(WATERMELON_PAIR_SCORE, game.score());
    }

    @Test
    public void 세_개가_닿아도_과일_하나는_한_번에_한_번만_합쳐진다() {
        float r = fruitRadius(1);
        float y = CONTAINER_BOTTOM - r;
        game.spawnFruit(1, 300f, y);
        game.spawnFruit(1, 300f + 2 * r - 1f, y);
        game.spawnFruit(1, 300f + 4 * r - 2f, y);

        game.step();

        assertEquals(2, game.fruits().size());
        assertEquals(mergeScore(1), game.score());
    }

    @Test
    public void 벽_모서리에서_합쳐져도_벽과_겹치지_않는다() {
        float r = fruitRadius(5);
        game.spawnFruit(5, CONTAINER_LEFT + r, CONTAINER_BOTTOM - r);
        game.spawnFruit(5, CONTAINER_LEFT + r, CONTAINER_BOTTOM - 4 * r);

        for (int s = 0; s < 3 * 60; s++) {
            game.step();
            assertAllInsideContainer();
        }
        assertEquals(1, game.fruits().size());
        assertEquals(6, game.fruits().get(0).level);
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
        for (int s = 0; s < 10 * 60; s++) {
            game.step();
            assertAllInsideContainer();
        }
        for (Fruit fruit : game.fruits()) {
            assertTrue("10초 뒤에도 움직이는 과일: 속도=" + fruit.body.speed(),
                    fruit.body.speed() < 1f);
        }
    }

    @Test
    public void 막_떨어뜨린_과일은_1초_동안_게임_오버_판정에서_빠진다() {
        game.drop();
        Fruit dropped = game.fruits().get(0);
        // 떨어뜨리는 높이는 제한선보다 위지만 판정에서 빠진다.
        assertTrue(dropped.y() - dropped.radius() < LIMIT_LINE_Y);
        assertFalse(dropped.isOverLimit());

        // 떨어뜨리지 않고 그냥 생긴 과일은 바로 판정한다.
        Fruit spawned = game.spawnFruit(1, 200f, HOLD_Y);
        assertTrue(spawned.isOverLimit());

        int graceSteps = Math.round(DROP_GRACE_SECONDS * 60);
        for (int s = 0; s < graceSteps - 1; s++) {
            game.step();
        }
        assertTrue(dropped.graceSteps > 0);
        game.step();
        assertEquals(0, dropped.graceSteps);
    }

    @Test
    public void 제한선을_여유만큼_넘는_것은_판정하지_않는다() {
        float r = fruitRadius(1);
        float limitTop = LIMIT_LINE_Y - LIMIT_LINE_MARGIN;
        // 위치를 정확히 보기 위해 스텝 없이 만든 직후에 확인한다.
        Fruit within = game.spawnFruit(1, 200f, limitTop + 10f + r);  // 윗부분이 여유 안쪽
        Fruit beyond = game.spawnFruit(1, 600f, limitTop - 10f + r);  // 윗부분이 여유 바깥
        assertTrue("제한선은 넘었다", within.y() - r < LIMIT_LINE_Y);
        assertFalse(within.isOverLimit());
        assertTrue(beyond.isOverLimit());
    }

    @Test
    public void 여유까지_쌓인_과일_위에_떨어뜨려_겹쳐_생겨도_튀지_않는다() {
        // 여유만큼 쌓인 과일 위에 5단계를 들고 바로 위에서 떨어뜨리면 처음부터 겹친다.
        float overlap = (HOLD_Y + fruitRadius(MAX_SPAWN_LEVEL)) - (LIMIT_LINE_Y - LIMIT_LINE_MARGIN);
        assertTrue("이 테스트는 겹치는 경우를 확인한다", overlap > 0f);

        // 같은 겹침을 바닥에 멈춰 있는 과일로 재현한다 (공중에서는 아래 과일이 떨어지며 풀리므로 더 쉬운 경우다).
        float lowerR = fruitRadius(6);
        Fruit lower = game.spawnFruit(6, 450f, CONTAINER_BOTTOM - lowerR);
        for (int s = 0; s < 60; s++) {
            game.step();
        }
        float upperR = fruitRadius(MAX_SPAWN_LEVEL);
        Fruit upper = game.spawnFruit(MAX_SPAWN_LEVEL, 450f, lower.y() - lowerR - upperR + overlap);

        for (int s = 0; s < 60; s++) {
            game.step();
            for (Fruit fruit : game.fruits()) {
                assertTrue("위로 튐: vy=" + fruit.body.vy(), fruit.body.vy() > -300f);
                assertTrue("옆으로 튐: vx=" + fruit.body.vx(), Math.abs(fruit.body.vx()) < 300f);
            }
        }
        assertEquals(2, game.fruits().size());
        assertTrue(upper.y() < lower.y());
    }

    @Test
    public void 과일이_제한선을_넘은_채로_정해진_시간_동안_있으면_게임_오버() {
        Random random = new Random(3);
        int gameOverSteps = Math.round(GAME_OVER_SECONDS * 60);
        int overLimitInARow = 0;
        for (int s = 0; s < 300 * 60 && !game.isOver(); s++) {
            if (game.hasHeldFruit()) {
                game.moveHeld(CONTAINER_LEFT + random.nextFloat() * (CONTAINER_RIGHT - CONTAINER_LEFT));
                game.drop();
            }
            game.step();
            boolean anyOverLimit = false;
            for (Fruit fruit : game.fruits()) {
                anyOverLimit |= fruit.isOverLimit();
            }
            overLimitInARow = anyOverLimit ? overLimitInARow + 1 : 0;
            // 정해진 시간(GAME_OVER_SECONDS)이 되기 전에는 끝나지 않고, 되면 바로 끝난다.
            assertEquals("step " + s, overLimitInARow >= gameOverSteps, game.isOver());
            // 셈이 진행 중이면 남은 시간을 알려 주고, 아니면 0이다.
            float expected = (overLimitInARow == 0 || game.isOver()) ? 0f : GAME_OVER_SECONDS - overLimitInARow / 60f;
            assertEquals("step " + s, expected, game.gameOverCountdown(), 0.001f);
        }
        assertTrue("계속 쌓으면 게임 오버가 되어야 한다", game.isOver());
    }

    @Test
    public void 게임_오버_뒤에는_과일이_멈추고_떨어뜨릴_수_없다() {
        Random random = new Random(3);
        while (!game.isOver()) {
            if (game.hasHeldFruit()) {
                game.moveHeld(CONTAINER_LEFT + random.nextFloat() * (CONTAINER_RIGHT - CONTAINER_LEFT));
                game.drop();
            }
            game.step();
        }
        int count = game.fruits().size();
        int score = game.score();
        float x = game.fruits().get(0).x();
        float y = game.fruits().get(0).y();

        for (int s = 0; s < 120; s++) {
            game.drop();
            game.step();
        }
        assertEquals(count, game.fruits().size());
        assertEquals(score, game.score());
        assertEquals(x, game.fruits().get(0).x(), 0f);
        assertEquals(y, game.fruits().get(0).y(), 0f);
    }

    @Test
    public void 최고점수를_넘으면_최고점수가_바로_바뀌고_신기록이다() {
        Game withBest = new Game(new Random(42), 0);
        assertFalse("0점은 신기록이 아니다", withBest.isNewBest());
        mergeTwoCherries(withBest);
        assertEquals(mergeScore(1), withBest.bestScore());
        assertTrue(withBest.isNewBest());
    }

    @Test
    public void 최고점수를_못_넘으면_저장된_최고점수를_보여준다() {
        Game withBest = new Game(new Random(42), 100);
        mergeTwoCherries(withBest);
        assertEquals(100, withBest.bestScore());
        assertFalse(withBest.isNewBest());
    }

    @Test
    public void 투하와_합체는_효과음용_사건을_남기고_꺼내면_비워진다() {
        game.drop();
        assertEquals(Arrays.asList("DROP"), pollEvents(game));
        assertEquals("한 번 꺼낸 사건은 다시 나오지 않는다", Arrays.asList(), pollEvents(game));

        Game merging = new Game(new Random(42));
        mergeTwoCherries(merging);
        assertEquals("합쳐진 과일의 단계를 함께 알려 준다", Arrays.asList("MERGE(1)"), pollEvents(merging));
    }

    @Test
    public void 수박_두_개도_사건을_남긴다() {
        float r = fruitRadius(FRUIT_LEVEL_COUNT);
        float y = CONTAINER_BOTTOM - r;
        game.spawnFruit(FRUIT_LEVEL_COUNT, CONTAINER_LEFT + r, y);
        game.spawnFruit(FRUIT_LEVEL_COUNT, CONTAINER_LEFT + 3 * r - 1f, y);
        game.step();
        assertEquals(Arrays.asList("WATERMELON_PAIR"), pollEvents(game));
    }

    @Test
    public void 게임_오버는_신기록인지에_따라_다른_사건을_한_번만_남긴다() {
        List<String> newBest = playUntilOver(new Game(new Random(42), 0));
        assertEquals("GAME_OVER_NEW_BEST", newBest.get(newBest.size() - 1));
        assertEquals(1, Collections.frequency(newBest, "GAME_OVER_NEW_BEST"));
        assertFalse(newBest.contains("GAME_OVER"));

        List<String> notBest = playUntilOver(new Game(new Random(42), 1_000_000));
        assertEquals("GAME_OVER", notBest.get(notBest.size() - 1));
        assertEquals(1, Collections.frequency(notBest, "GAME_OVER"));
        assertFalse(notBest.contains("GAME_OVER_NEW_BEST"));
    }

    @Test
    public void 카운트다운_숫자가_바뀔_때마다_경고음_사건을_한_번씩_남긴다() {
        Random random = new Random(3);
        int previousSecond = 0;
        int warnings = 0;
        while (!game.isOver()) {
            if (game.hasHeldFruit()) {
                game.moveHeld(CONTAINER_LEFT + random.nextFloat() * (CONTAINER_RIGHT - CONTAINER_LEFT));
                game.drop();
            }
            game.step();
            List<String> events = pollEvents(game);
            int second = game.countdownSecond();
            boolean expected = second > 0 && second != previousSecond;
            assertEquals(expected ? 1 : 0, Collections.frequency(events, "WARNING"));
            if (expected) {
                warnings++;
            }
            previousSecond = second;
        }
        // 마지막 카운트다운은 3, 2, 1을 모두 지나야 게임 오버가 된다.
        assertTrue(warnings >= 3);
    }

    /** 무작위로 떨어뜨려 게임 오버까지 진행하고, 그동안의 사건을 모두 돌려준다. */
    private static List<String> playUntilOver(Game target) {
        Random random = new Random(3);
        List<String> all = new ArrayList<>();
        while (!target.isOver()) {
            if (target.hasHeldFruit()) {
                target.moveHeld(CONTAINER_LEFT + random.nextFloat() * (CONTAINER_RIGHT - CONTAINER_LEFT));
                target.drop();
            }
            target.step();
            all.addAll(pollEvents(target));
        }
        return all;
    }

    /** 쌓인 사건을 꺼내 "DROP", "MERGE(3)" 같은 글자로 돌려준다. */
    private static List<String> pollEvents(Game target) {
        List<String> events = new ArrayList<>();
        target.pollEvents(event -> events.add(event.toString()));
        return events;
    }

    private static void mergeTwoCherries(Game target) {
        float r = fruitRadius(1);
        float y = CONTAINER_BOTTOM - r;
        target.spawnFruit(1, 300f, y);
        target.spawnFruit(1, 300f + 2 * r - 1f, y);
        target.step();
        assertEquals(mergeScore(1), target.score());
    }

    private void stepUntilFruitCount(int count, int maxSteps) {
        for (int s = 0; s < maxSteps && game.fruits().size() != count; s++) {
            game.step();
        }
        assertEquals(count, game.fruits().size());
    }

    private void stepUntilCooldownEnds() {
        while (!game.hasHeldFruit()) {
            // 게임 오버가 되면 다음 과일이 오지 않으므로 무한히 기다리지 않게 바로 실패한다.
            assertFalse("게임 오버가 되어 다음 과일이 오지 않는다", game.isOver());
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
