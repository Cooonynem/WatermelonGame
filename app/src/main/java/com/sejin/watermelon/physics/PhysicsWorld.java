package com.sejin.watermelon.physics;

import static com.sejin.watermelon.game.GameConstants.*;

import org.jbox2d.collision.shapes.CircleShape;
import org.jbox2d.collision.shapes.PolygonShape;
import org.jbox2d.common.Vec2;
import org.jbox2d.dynamics.Body;
import org.jbox2d.dynamics.BodyDef;
import org.jbox2d.dynamics.BodyType;
import org.jbox2d.dynamics.FixtureDef;
import org.jbox2d.dynamics.World;
import org.jbox2d.dynamics.contacts.Contact;

/**
 * JBox2D 물리 세계. JBox2D를 직접 다루는 코드는 이 패키지에만 둔다.
 * 바깥에서는 논리 좌표만 쓰고, 미터 단위 변환은 이 패키지 안에서 한다.
 * 논리 좌표처럼 y가 아래로 증가하는 좌표계를 그대로 쓰므로 중력은 +y 방향이다.
 */
public final class PhysicsWorld {

    private final World world;

    public PhysicsWorld() {
        world = new World(new Vec2(0f, toMeters(GRAVITY)));
        // sleep 기능은 엔진 기본값(켜짐)을 그대로 쓴다. 멈춘 과일은 계산에서 빠져 떨림이 줄어든다.
        createContainer();
    }

    /**
     * 용기의 벽과 바닥을 두께가 있는 고정 상자로 만든다. 안쪽 면이 용기 경계와 정확히 맞는다.
     * 옆 벽은 화면 맨 위까지 보이지 않게 연장해서, 과일이 용기 밖으로 튀어 나가지 않게 한다.
     */
    private void createContainer() {
        float t = PHYSICS_WALL_THICKNESS;
        float wallTop = 0f;
        float wallBottom = CONTAINER_BOTTOM + t;

        // 왼쪽 벽, 오른쪽 벽, 바닥 (바닥은 벽 바깥까지 넓혀 모서리에 틈이 없게 한다)
        createStaticBox(CONTAINER_LEFT - t, wallTop, CONTAINER_LEFT, wallBottom, WALL_FRICTION);
        createStaticBox(CONTAINER_RIGHT, wallTop, CONTAINER_RIGHT + t, wallBottom, WALL_FRICTION);
        createStaticBox(CONTAINER_LEFT - t, CONTAINER_BOTTOM, CONTAINER_RIGHT + t, wallBottom, FLOOR_FRICTION);
    }

    private void createStaticBox(float left, float top, float right, float bottom, float friction) {
        BodyDef def = new BodyDef();
        def.type = BodyType.STATIC;
        def.position.set(toMeters((left + right) / 2f), toMeters((top + bottom) / 2f));
        Body body = world.createBody(def);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(toMeters((right - left) / 2f), toMeters((bottom - top) / 2f));
        FixtureDef fixture = new FixtureDef();
        fixture.shape = shape;
        fixture.friction = friction;
        body.createFixture(fixture);
    }

    /** (x, y)에 반지름 radius인 원 모양 과일을 만든다. 이미지 모양과 관계없이 원으로 충돌한다. */
    public FruitBody createFruit(float x, float y, float radius) {
        BodyDef def = new BodyDef();
        def.type = BodyType.DYNAMIC;
        def.position.set(toMeters(x), toMeters(y));
        def.angularDamping = FRUIT_ANGULAR_DAMPING;
        Body body = world.createBody(def);

        CircleShape shape = new CircleShape();
        shape.m_radius = toMeters(radius);
        FixtureDef fixture = new FixtureDef();
        fixture.shape = shape;
        fixture.density = FRUIT_DENSITY;
        fixture.friction = FRUIT_FRICTION;
        fixture.restitution = FRUIT_RESTITUTION;
        body.createFixture(fixture);

        FruitBody fruit = new FruitBody(body, radius);
        body.setUserData(fruit); // 접촉 목록에서 과일 몸체를 다시 찾기 위해 붙여 둔다
        return fruit;
    }

    public void destroyFruit(FruitBody fruit) {
        world.destroyBody(fruit.engineBody());
    }

    /** 닿아 있는 과일 두 개를 알려 받는 콜백. 게임 로직이 JBox2D의 접촉 클래스를 몰라도 되게 한다. */
    public interface TouchingPairVisitor {
        void visit(FruitBody a, FruitBody b);
    }

    /**
     * 지금 서로 닿아 있는 과일 쌍을 모두 알려 준다. 벽·바닥과의 접촉은 빼고 알려 준다.
     * 이 안에서는 과일을 만들거나 지우면 안 된다. 바꿀 일은 모아 두었다가 끝난 뒤에 처리한다.
     */
    public void forEachTouchingPair(TouchingPairVisitor visitor) {
        for (Contact contact = world.getContactList(); contact != null; contact = contact.getNext()) {
            if (!contact.isTouching()) {
                continue; // 엔진은 아직 닿지 않은 가까운 쌍도 목록에 둔다
            }
            Object a = contact.getFixtureA().getBody().getUserData();
            Object b = contact.getFixtureB().getBody().getUserData();
            if (a instanceof FruitBody && b instanceof FruitBody) {
                visitor.visit((FruitBody) a, (FruitBody) b);
            }
        }
    }

    /** 고정 스텝 1번만큼 물리를 진행한다. */
    public void step() {
        world.step(STEP_SECONDS, VELOCITY_ITERATIONS, POSITION_ITERATIONS);
    }

    static float toMeters(float logical) {
        return logical / PIXELS_PER_METER;
    }

    static float toLogical(float meters) {
        return meters * PIXELS_PER_METER;
    }
}
