package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

/**
 * 랭킹 창의 "닫기" 버튼 위치 (논리 좌표). 그리기(GameRenderer)와 터치 판정(GameView)이 같은 위치를 쓴다.
 * 버튼 크기는 일시정지 창의 버튼과 같다.
 */
final class RankingPanel {

    static final float LEFT = (LOGICAL_WIDTH - MENU_BUTTON_WIDTH) / 2f;
    static final float RIGHT = LEFT + MENU_BUTTON_WIDTH;
    static final float TOP = RANKING_BUTTON_TOP;
    static final float BOTTOM = TOP + MENU_BUTTON_HEIGHT;

    private RankingPanel() {
    }

    static boolean isOnCloseButton(float x, float y) {
        return x >= LEFT && x <= RIGHT && y >= TOP && y <= BOTTOM;
    }
}
