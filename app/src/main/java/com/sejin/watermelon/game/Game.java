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

    public Game(Random random) {
        this.random = random;
    }

    /** 고정 스텝 1번. */
    public void step() {
        physics.step();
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

    /** 테스트용: 터치한 위치에 1~5단계 중 무작위 과일을 만든다. 3단계에서 투하 조작으로 바꾼다. */
    public void spawnRandomFruitAt(float x, float y) {
        int level = 1 + random.nextInt(MAX_SPAWN_LEVEL);
        spawnFruit(level, x, y);
    }

    /** 2단계 테스트용: 물리 값을 바꾼다. fallTime은 들고 있는 높이에서 바닥까지 걸리는 시간(초). */
    public void setPhysicsTuning(float friction, float restitution, float angularDamping, float fallTime) {
        physics.setTuning(friction, restitution, angularDamping, gravityForFallTime(fallTime));
    }

    /** 2단계 테스트용: 과일을 모두 지운다. */
    public void clearFruits() {
        for (Fruit fruit : fruits) {
            physics.destroyFruit(fruit.body);
        }
        fruits.clear();
    }

    public List<Fruit> fruits() {
        return readOnlyFruits;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
