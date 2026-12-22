package com.sejin.watermelon.game;

import static com.sejin.watermelon.game.GameConstants.LIMIT_LINE_Y;

import com.sejin.watermelon.physics.FruitBody;

/** 용기 안의 과일 하나. 단계(1~11)와 물리 몸체를 묶는다. */
public final class Fruit {

    public final int level;
    final FruitBody body;

    /** 게임 오버 판정에서 빠지는 남은 스텝 수. 막 떨어뜨린 과일만 0보다 크다. */
    int graceSteps;

    Fruit(int level, FruitBody body) {
        this.level = level;
        this.body = body;
    }

    /** 윗부분이 제한선 위에 있고, 판정에서 빠지는 시간도 끝났으면 true. */
    boolean isOverLimit() {
        return graceSteps == 0 && y() - radius() < LIMIT_LINE_Y;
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
