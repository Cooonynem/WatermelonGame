package com.sejin.watermelon.game;

import com.sejin.watermelon.physics.FruitBody;

/** 용기 안의 과일 하나. 단계(1~11)와 물리 몸체를 묶는다. */
public final class Fruit {

    public final int level;
    final FruitBody body;

    Fruit(int level, FruitBody body) {
        this.level = level;
        this.body = body;
    }

    public float x() {
        return body.x();
    }

    public float y() {
        return body.y();
    }

    public float angle() {
        return body.angle();
    }

    public float radius() {
        return body.radius();
    }
}
