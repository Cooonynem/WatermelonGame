package com.sejin.watermelon.game;

import static com.sejin.watermelon.game.GameConstants.*;

import com.sejin.watermelon.physics.PhysicsWorld;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 게임 한 판의 상태와 규칙. android.* 없이 순수 Java로 작성해 JUnit으로 테스트한다.
 * 모든 메서드는 게임 스레드에서만 부른다.
 */
public final class Game {

    private final PhysicsWorld physics = new PhysicsWorld();
    private final List<Fruit> fruits = new ArrayList<>();
    private final List<Fruit> readOnlyFruits = Collections.unmodifiableList(fruits);
    private final Random random;

    /** 들고 있는 과일의 단계. 투하 직후 쿨다운 동안은 0(들고 있지 않음). 물리 계산에는 넣지 않는다. */
    private int heldLevel;
    /** 들고 있는 과일의 가로 위치 (과일 중심). */
    private float holdX = (CONTAINER_LEFT + CONTAINER_RIGHT) / 2f;
    /** 미리 보여주는 다음 과일의 단계. */
    private int nextLevel;
    /** 다음 투하까지 남은 스텝 수. */
    private int cooldownSteps;

    private int score;
    private int bestScore;

    public Game(Random random) {
        this.random = random;
        heldLevel = randomSpawnLevel();
        nextLevel = randomSpawnLevel();
    }

    /** 고정 스텝 1번. */
    public void step() {
        if (cooldownSteps > 0) {
            cooldownSteps--;
            if (cooldownSteps == 0) {
                takeNextFruit();
            }
        }
        physics.step();
    }

    /** 들고 있는 과일을 가로 위치 x로 옮긴다. 과일이 벽을 뚫지 않게 범위를 제한한다. */
    public void moveHeld(float x) {
        holdX = x;
        clampHoldX();
    }

    /** 들고 있는 과일을 떨어뜨린다. 쿨다운 중이면 무시한다. */
    public void drop() {
        if (heldLevel == 0) {
            return;
        }
        spawnFruit(heldLevel, holdX, HOLD_Y);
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
        Fruit fruit = new Fruit(level, physics.createFruit(clampedX, clampedY, r));
        fruits.add(fruit);
        return fruit;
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

    public int bestScore() {
        return bestScore;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
