package com.sejin.watermelon.physics;

import static com.sejin.watermelon.physics.PhysicsWorld.toLogical;

import org.jbox2d.common.Vec2;
import org.jbox2d.dynamics.Body;

/**
 * 과일 하나의 물리 몸체. 게임 로직은 JBox2D의 Body 대신 이 클래스만 본다.
 * 모든 값은 논리 좌표 단위다 (위치: 칸, 속도: 칸/초, 각도: 라디안).
 */
public final class FruitBody {

    private final Body body;
    private final float radius;

    FruitBody(Body body, float radius) {
        this.body = body;
        this.radius = radius;
    }

    Body engineBody() {
        return body;
    }

    public float radius() {
        return radius;
    }

    public float x() {
        return toLogical(body.getPosition().x);
    }

    public float y() {
        return toLogical(body.getPosition().y);
    }

    /** 회전 각도. 화면 좌표(y 아래)에서 양수는 시계 방향이다. */
    public float angle() {
        return body.getAngle();
    }

    public float vx() {
        return toLogical(body.getLinearVelocity().x);
    }

    public float vy() {
        return toLogical(body.getLinearVelocity().y);
    }

    public float speed() {
        Vec2 v = body.getLinearVelocity();
        return toLogical(v.length());
    }

    public float angularVelocity() {
        return body.getAngularVelocity();
    }

    /** 속도를 바꾼다. 합체로 생긴 과일이 원래 과일의 속도를 이어받을 때 쓴다. */
    public void setVelocity(float vx, float vy, float angularVelocity) {
        body.setLinearVelocity(new Vec2(PhysicsWorld.toMeters(vx), PhysicsWorld.toMeters(vy)));
        body.setAngularVelocity(angularVelocity);
    }

    /** 엔진이 멈췄다고 판단해 계산에서 뺀 상태인지. */
    public boolean isSleeping() {
        return !body.isAwake();
    }
}
