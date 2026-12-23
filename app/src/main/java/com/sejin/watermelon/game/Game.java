package com.sejin.watermelon.game;

import static com.sejin.watermelon.game.GameConstants.*;

import com.sejin.watermelon.physics.FruitBody;
import com.sejin.watermelon.physics.PhysicsWorld;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 게임 한 판의 상태와 규칙. android.* 없이 순수 Java로 작성해 JUnit으로 테스트한다.
 * 모든 메서드는 게임 스레드에서만 부른다.
 */
public final class Game {

    private final PhysicsWorld physics = new PhysicsWorld();
    private final List<Fruit> fruits = new ArrayList<>();
    private final List<Fruit> readOnlyFruits = Collections.unmodifiableList(fruits);
    private final Random random;

    /** 물리 몸체로 과일을 찾는다. 접촉 목록은 물리 몸체만 알려 주기 때문이다. */
    private final Map<FruitBody, Fruit> fruitByBody = new HashMap<>();
    /** 합체 처리용 임시 목록. 매 스텝 새로 만들지 않고 비워서 다시 쓴다. */
    private final List<Fruit[]> mergePairs = new ArrayList<>();
    private final Set<Fruit> merging = new HashSet<>();

    /** 아직 꺼내 가지 않은 사건들 (효과음용). pollEvents()로 꺼낸다. */
    private final List<GameEvent> events = new ArrayList<>();

    /** 들고 있는 과일의 단계. 투하 직후 쿨다운 동안은 0(들고 있지 않음). 물리 계산에는 넣지 않는다. */
    private int heldLevel;
    /** 들고 있는 과일의 가로 위치 (과일 중심). */
    private float holdX = (CONTAINER_LEFT + CONTAINER_RIGHT) / 2f;
    /** 미리 보여주는 다음 과일의 단계. */
    private int nextLevel;
    /** 다음 투하까지 남은 스텝 수. */
    private int cooldownSteps;

    private int score;
    /** 이 판을 시작할 때의 최고점수 (저장되어 있던 값). 신기록인지 판단하는 기준이다. */
    private final int previousBest;

    /** 제한선 위에 과일이 연속으로 있었던 스텝 수. */
    private int overLimitSteps;
    /** 마지막으로 경고음 사건을 남긴 카운트다운 숫자. 같은 숫자에서 두 번 울리지 않게 한다. */
    private int lastWarningSecond;
    /** 게임 오버가 되면 true. 이후로는 게임이 진행되지 않는다. */
    private boolean over;

    /** 최고점수 기록이 없는 새 게임. */
    public Game(Random random) {
        this(random, 0);
    }

    /** previousBest: 저장되어 있던 최고점수. */
    public Game(Random random, int previousBest) {
        this.random = random;
        this.previousBest = previousBest;
        heldLevel = randomSpawnLevel();
        nextLevel = randomSpawnLevel();
    }

    /** 고정 스텝 1번. 게임 오버 뒤에는 아무것도 하지 않아서 과일이 그 자리에 멈춰 있다. */
    public void step() {
        if (over) {
            return;
        }
        if (cooldownSteps > 0) {
            cooldownSteps--;
            if (cooldownSteps == 0) {
                takeNextFruit();
            }
        }
        physics.step();
        mergeTouchingFruits();
        checkLimitLine();
    }

    /**
     * 게임 오버까지 남은 시간(초). 판정 대상 과일이 제한선을 넘어 셈이 진행 중일 때만 0보다 크고, 아니면 0.
     * 화면의 카운트다운 숫자에 쓴다.
     */
    public float gameOverCountdown() {
        if (overLimitSteps == 0 || over) {
            return 0f;
        }
        return GAME_OVER_SECONDS - overLimitSteps * STEP_SECONDS;
    }

    /**
     * 게임 오버 판정. 과일 윗부분이 제한선을 여유(LIMIT_LINE_MARGIN)보다 더 넘은 채로
     * GAME_OVER_SECONDS 동안 연속으로 있으면 끝난다.
     * 막 떨어뜨린 과일은 DROP_GRACE_SECONDS 동안 판정에서 뺀다. 떨어뜨리는 높이가 제한선보다 위이기 때문이다.
     */
    private void checkLimitLine() {
        boolean anyOverLimit = false;
        for (Fruit fruit : fruits) {
            if (fruit.graceSteps > 0) {
                fruit.graceSteps--;
            }
            if (fruit.isOverLimit()) {
                anyOverLimit = true;
            }
        }
        overLimitSteps = anyOverLimit ? overLimitSteps + 1 : 0;
        if (overLimitSteps >= Math.round(GAME_OVER_SECONDS / STEP_SECONDS)) {
            over = true;
            events.add(GameEvent.of(isNewBest() ? GameEvent.Type.GAME_OVER_NEW_BEST : GameEvent.Type.GAME_OVER));
            return;
        }
        // 화면의 카운트다운 숫자(3, 2, 1)가 바뀔 때마다 경고음 사건을 남긴다.
        // 셈이 멈췄다가 다시 시작하면 3부터 다시 울린다.
        int second = countdownSecond();
        if (second > 0 && second != lastWarningSecond) {
            events.add(GameEvent.of(GameEvent.Type.WARNING));
        }
        lastWarningSecond = second;
    }

    /** 화면에 보이는 카운트다운 숫자 (남은 초를 올림). 셈이 진행 중이 아니면 0. */
    public int countdownSecond() {
        return (int) Math.ceil(gameOverCountdown());
    }

    /**
     * 닿아 있는 같은 단계 과일을 합친다. 과일 하나는 한 스텝에 한 번만 합쳐진다.
     * 새로 생긴 과일이 또 같은 단계와 닿아 있으면 다음 스텝에 이어서 합쳐진다 (연쇄 합체).
     */
    private void mergeTouchingFruits() {
        // 접촉 목록을 도는 동안에는 과일을 지울 수 없으므로, 합칠 쌍을 먼저 모은다.
        mergePairs.clear();
        merging.clear();
        physics.forEachTouchingPair((bodyA, bodyB) -> {
            Fruit a = fruitByBody.get(bodyA);
            Fruit b = fruitByBody.get(bodyB);
            if (a.level == b.level && !merging.contains(a) && !merging.contains(b)) {
                merging.add(a);
                merging.add(b);
                mergePairs.add(new Fruit[]{a, b});
            }
        });
        for (Fruit[] pair : mergePairs) {
            merge(pair[0], pair[1]);
        }
    }

    /**
     * 같은 단계 과일 두 개를 합친다.
     * 수박 두 개는 둘 다 사라진다. 그 밖에는 둘 중 느린 과일의 위치에 다음 단계 과일 하나가 생기고,
     * 느린 과일의 속도를 이어받는다. 떨어진 과일이 쌓여 있던 과일에 흡수되는 느낌을 주기 위해서다.
     */
    private void merge(Fruit a, Fruit b) {
        int level = a.level;
        if (level == FRUIT_LEVEL_COUNT) {
            removeFruit(a);
            removeFruit(b);
            score += WATERMELON_PAIR_SCORE;
            events.add(GameEvent.of(GameEvent.Type.WATERMELON_PAIR));
            return;
        }
        // 몸체를 지우기 전에 느린 과일의 위치와 속도를 읽어 둔다.
        Fruit slow = a.body.speed() <= b.body.speed() ? a : b;
        float x = slow.x();
        float y = slow.y();
        float vx = slow.body.vx();
        float vy = slow.body.vy();
        float spin = slow.body.angularVelocity();
        removeFruit(a);
        removeFruit(b);

        // 새 과일은 처음부터 원래 크기로 만든다. 주변 과일과 겹친 부분은 엔진이 밀어서 푼다.
        // 단, 커진 만큼 벽·바닥과 겹칠 수 있으므로 반지름 전체가 용기 안에 들어오게 옮긴다 (안정성 대응안 2).
        Fruit merged = spawnFruit(level + 1, x, y);
        merged.body.setVelocity(vx, vy, spin);
        score += mergeScore(level);
        events.add(GameEvent.merge(level));
    }

    /** 들고 있는 과일을 가로 위치 x로 옮긴다. 과일이 벽을 뚫지 않게 범위를 제한한다. */
    public void moveHeld(float x) {
        holdX = x;
        clampHoldX();
    }

    /** 들고 있는 과일을 떨어뜨린다. 쿨다운 중이거나 게임 오버면 무시한다. */
    public void drop() {
        if (heldLevel == 0 || over) {
            return;
        }
        Fruit dropped = spawnFruit(heldLevel, holdX, HOLD_Y);
        dropped.graceSteps = Math.round(DROP_GRACE_SECONDS / STEP_SECONDS);
        events.add(GameEvent.of(GameEvent.Type.DROP));
        heldLevel = 0;
        cooldownSteps = Math.round(DROP_COOLDOWN_SECONDS / STEP_SECONDS);
    }

    /** 쿨다운이 끝나면 다음 과일을 손에 들고, 새 다음 과일을 뽑는다. */
    private void takeNextFruit() {
        heldLevel = nextLevel;
        nextLevel = randomSpawnLevel();
        clampHoldX(); // 더 큰 과일로 바뀌면 벽에 걸칠 수 있으므로 다시 제한한다
    }

    private void clampHoldX() {
        if (heldLevel == 0) {
            return;
        }
        float r = fruitRadius(heldLevel);
        holdX = clamp(holdX, CONTAINER_LEFT + r, CONTAINER_RIGHT - r);
    }

    private int randomSpawnLevel() {
        return 1 + random.nextInt(MAX_SPAWN_LEVEL);
    }

    /** 단계 level인 과일을 (x, y)에 만든다. 용기 벽과 바닥에 겹치지 않게 위치를 조정한다. */
    public Fruit spawnFruit(int level, float x, float y) {
        float r = fruitRadius(level);
        float clampedX = clamp(x, CONTAINER_LEFT + r, CONTAINER_RIGHT - r);
        float clampedY = Math.min(y, CONTAINER_BOTTOM - r);
        return addFruit(level, clampedX, clampedY);
    }

    /** 단계 level인 과일을 (x, y)에 그대로 만든다. */
    private Fruit addFruit(int level, float x, float y) {
        Fruit fruit = new Fruit(level, physics.createFruit(x, y, fruitRadius(level)));
        fruits.add(fruit);
        fruitByBody.put(fruit.body, fruit);
        return fruit;
    }

    private void removeFruit(Fruit fruit) {
        physics.destroyFruit(fruit.body);
        fruits.remove(fruit);
        fruitByBody.remove(fruit.body);
    }

    public List<Fruit> fruits() {
        return readOnlyFruits;
    }

    /** 들고 있는 과일이 있으면 true. 투하 직후 쿨다운 동안은 false. */
    public boolean hasHeldFruit() {
        return heldLevel != 0;
    }

    public int heldLevel() {
        return heldLevel;
    }

    public float holdX() {
        return holdX;
    }

    public int nextLevel() {
        return nextLevel;
    }

    public int score() {
        return score;
    }

    /** 최고점수. 이번 판 점수가 저장된 최고점수를 넘으면 이번 판 점수다. 게임 중에도 바로 바뀐다. */
    public int bestScore() {
        return Math.max(previousBest, score);
    }

    /** 이번 판 점수가 저장되어 있던 최고점수를 넘었으면 true. 게임 오버 창의 "New Best!"에 쓴다. */
    public boolean isNewBest() {
        return score > previousBest;
    }

    /** 쌓인 사건을 순서대로 꺼내 넘겨 주고 비운다. 게임 스레드에서 매 프레임 부른다. */
    public void pollEvents(Consumer<GameEvent> consumer) {
        for (GameEvent event : events) {
            consumer.accept(event);
        }
        events.clear();
    }

    public boolean isOver() {
        return over;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
