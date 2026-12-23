package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

/**
 * 게임 오버 창의 버튼 배치 (논리 좌표). 그리기(GameRenderer)와 터치 판정(GameView)이 같은 배치를 쓴다.
 * 버튼 크기는 일시정지 창의 버튼과 같고, 위에서부터 다시하기, 랭킹 등록, 랭킹 순서다.
 */
final class GameOverPanel {

    static final int NONE = -1;
    static final int RESTART = 0;
    static final int SUBMIT = 1;
    static final int RANKING = 2;
    static final int BUTTON_COUNT = 3;

    static final float LEFT = (LOGICAL_WIDTH - MENU_BUTTON_WIDTH) / 2f;
    static final float RIGHT = LEFT + MENU_BUTTON_WIDTH;

    private GameOverPanel() {
    }

    static float buttonTop(int button) {
        return GAME_OVER_BUTTON_TOP + button * (MENU_BUTTON_HEIGHT + MENU_BUTTON_GAP);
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
