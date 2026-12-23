package com.sejin.watermelon.game;

/**
 * 게임에서 일어난 일. 효과음을 내기 위해 Game이 기록하고 GameView가 꺼내 간다.
 * 게임 로직이 소리(android.*)를 몰라도 되게 하기 위해서다.
 */
public final class GameEvent {

    public enum Type {
        /** 과일을 떨어뜨림. */
        DROP,
        /** 같은 단계 과일 두 개가 합쳐져 다음 단계가 됨. level이 합쳐진 두 과일의 단계다. */
        MERGE,
        /** 수박 두 개가 합쳐져 사라짐. */
        WATERMELON_PAIR,
        /** 게임 오버 카운트다운의 숫자(3, 2, 1)가 새로 나타남. 숫자마다 한 번씩 남는다. */
        WARNING,
        /** 게임 오버 (신기록 아님). */
        GAME_OVER,
        /** 게임 오버, 그리고 신기록. */
        GAME_OVER_NEW_BEST,
    }

    public final Type type;
    /** MERGE일 때 합쳐진 두 과일의 단계(1~10). 그 밖에는 0. */
    public final int level;

    private GameEvent(Type type, int level) {
        this.type = type;
        this.level = level;
    }

    static GameEvent of(Type type) {
        return new GameEvent(type, 0);
    }

    static GameEvent merge(int level) {
        return new GameEvent(Type.MERGE, level);
    }

    /** 테스트에서 사건을 읽기 쉽게 보여준다. 예: MERGE(3), DROP */
    @Override
    public String toString() {
        return type == Type.MERGE ? "MERGE(" + level + ")" : type.toString();
    }
}
