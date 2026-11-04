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
}
