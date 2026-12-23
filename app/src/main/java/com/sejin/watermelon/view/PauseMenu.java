package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

/**
 * 일시정지 창의 버튼 배치 (논리 좌표). 그리기(GameRenderer)와 터치 판정(GameView)이 같은 배치를 쓴다.
 * 버튼은 화면 가운데에 위에서부터 계속하기, 재시작, 랭킹, 효과음, 게임 종료 순서로 놓는다.
 */
final class PauseMenu {

    static final int NONE = -1;
    static final int RESUME = 0;
    static final int RESTART = 1;
    static final int RANKING = 2;
    static final int SOUND = 3;
    static final int EXIT = 4;
    static final int BUTTON_COUNT = 5;

    static final float LEFT = (LOGICAL_WIDTH - MENU_BUTTON_WIDTH) / 2f;
    static final float RIGHT = LEFT + MENU_BUTTON_WIDTH;

    /** 버튼 묶음 전체의 높이. 화면 세로 가운데에 놓는다. */
    private static final float TOTAL_HEIGHT =
            BUTTON_COUNT * MENU_BUTTON_HEIGHT + (BUTTON_COUNT - 1) * MENU_BUTTON_GAP;
    private static final float FIRST_TOP = (LOGICAL_HEIGHT - TOTAL_HEIGHT) / 2f;

    /** 창 제목("일시정지")의 글자 기준선 위치. */
    static final float TITLE_Y = FIRST_TOP - 70f;

    private PauseMenu() {
    }

    static float buttonTop(int button) {
        return FIRST_TOP + button * (MENU_BUTTON_HEIGHT + MENU_BUTTON_GAP);
    }

    /** (x, y)에 있는 버튼. 버튼 밖이면 NONE. */
    static int buttonAt(float x, float y) {
        if (x < LEFT || x > RIGHT) {
            return NONE;
        }
        for (int i = 0; i < BUTTON_COUNT; i++) {
            float top = buttonTop(i);
            if (y >= top && y <= top + MENU_BUTTON_HEIGHT) {
                return i;
            }
        }
        return NONE;
    }
}
