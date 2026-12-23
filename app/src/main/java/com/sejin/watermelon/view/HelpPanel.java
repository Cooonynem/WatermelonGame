package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

/**
 * 도움말 창의 내용과 "확인" 버튼 위치 (논리 좌표). 그리기(GameRenderer)와 터치 판정(GameView)이 같은 값을 쓴다.
 * 버튼 크기는 일시정지 창의 버튼과 같다.
 */
final class HelpPanel {

    /** 도움말 문단. 한 문단은 여러 줄이고, 줄은 화면 폭에 맞게 미리 나눠 둔다. */
    static final String[][] PARAGRAPHS = {
            {"화면을 누른 채 좌우로 움직이고,", "손을 떼면 과일이 떨어져요."},
            {"같은 과일 두 개가 닿으면", "다음 단계 과일로 합쳐져요.", "합쳐지는 순서는 화면 맨 아래에 있어요."},
            {"큰 과일을 만들수록 점수가 커져요.", "수박 두 개를 합치면 1000점!"},
            {"과일이 빨간 선을 넘은 채로", "3초가 지나면 게임 오버예요."},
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
