package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

/**
 * 도움말 창의 내용과 "확인" 버튼 위치 (논리 좌표). 그리기(GameRenderer)와 터치 판정(GameView)이 같은 값을 쓴다.
 * 버튼 크기는 일시정지 창의 버튼과 같다.
 */
final class HelpPanel {

    /** 제목 아래에 크게 보여주는 한 줄. */
    static final String HEADLINE = "같은 과일끼리 합쳐 수박을 만들자!";

    /** 도움말 문단. 한 문단은 여러 줄이고, 줄은 화면 폭에 맞게 미리 나눠 둔다. */
    static final String[][] PARAGRAPHS = {
            {"좌우로 끌어서 위치를 정하고,", "손을 떼면 떨어져요."},
            {"같은 과일이 닿으면", "한 단계 큰 과일이 돼요."},
            {"수박 두 개를 합치면 사라지고", "큰 점수를 얻어요."},
            {"과일이 빨간 선 위로", "쌓이지 않게 주의하세요!"},
    };

    static final float LEFT = (LOGICAL_WIDTH - MENU_BUTTON_WIDTH) / 2f;
    static final float RIGHT = LEFT + MENU_BUTTON_WIDTH;
    static final float TOP = HELP_BUTTON_TOP;
    static final float BOTTOM = TOP + MENU_BUTTON_HEIGHT;

    private HelpPanel() {
    }

    static boolean isOnCloseButton(float x, float y) {
        return x >= LEFT && x <= RIGHT && y >= TOP && y <= BOTTOM;
    }
}
