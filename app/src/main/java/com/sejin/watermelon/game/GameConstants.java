package com.sejin.watermelon.game;

/** 조정 가능한 수치를 모아 둔 곳. 코드가 생긴 뒤에는 이 클래스가 기준이다. */
public final class GameConstants {

    private GameConstants() {
    }

    // ===== 시간 =====

    /** 물리·게임 로직 1스텝의 길이 (초당 60스텝). */
    public static final long STEP_NANOS = 1_000_000_000L / 60;

    /** 한 프레임에서 따라잡는 시간의 상한. 렉이 걸려도 스텝이 한꺼번에 몰리지 않게 한다. */
    public static final long MAX_FRAME_NANOS = 250_000_000L;

    // ===== 논리 좌표 (9:16, 원점은 왼쪽 위, y는 아래로 증가) =====

    public static final float LOGICAL_WIDTH = 900f;
    public static final float LOGICAL_HEIGHT = 1600f;

    // ===== 용기 (안쪽 면 기준) =====

    public static final float CONTAINER_LEFT = 60f;
    public static final float CONTAINER_RIGHT = 840f;
    public static final float CONTAINER_TOP = 320f;
    public static final float CONTAINER_BOTTOM = 1500f;
    public static final float WALL_THICKNESS = 20f;

    /** 게임 오버 제한선의 높이. */
    public static final float LIMIT_LINE_Y = 380f;
    public static final float LIMIT_LINE_THICKNESS = 4f;

    // ===== 색 (0xAARRGGBB) =====

    /** 9:16 영역 바깥의 남는 여백. */
    public static final int COLOR_OUTSIDE = 0xFF3B2A1E;
    public static final int COLOR_BACKGROUND = 0xFFFFF3D6;
    public static final int COLOR_CONTAINER_INSIDE = 0xFFFFE7B3;
    public static final int COLOR_CONTAINER_WALL = 0xFF8D6E4A;
    public static final int COLOR_LIMIT_LINE = 0xFFE5533D;
}
