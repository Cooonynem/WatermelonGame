package com.sejin.watermelon.game;

/**
 * 게임에서 일어난 일. 효과음을 내기 위해 Game이 기록하고 GameView가 꺼내 간다.
 * 게임 로직이 소리(android.*)를 몰라도 되게 하기 위해서다.
 */
public enum GameEvent {
    /** 과일을 떨어뜨림. */
    DROP,
    /** 같은 과일 두 개가 합쳐져 다음 단계가 됨. */
    MERGE,
    /** 수박 두 개가 합쳐져 사라짐. */
    WATERMELON_PAIR,
    /** 게임 오버. */
    GAME_OVER,
}
