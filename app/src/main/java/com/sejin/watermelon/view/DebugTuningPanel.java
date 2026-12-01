package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.sejin.watermelon.game.Game;

import java.util.Locale;

/**
 * 2단계 테스트용 임시 패널. 화면 맨 위의 버튼을 누를 때마다 물리 값이 다음 후보로 바뀐다.
 * 극단적인 값까지 바로 바꿔 보며 느낌을 비교하기 위한 것이고, 3단계에서 테스트용 생성 기능과 함께 지운다.
 * 모든 메서드는 게임 스레드에서만 부른다.
 */
final class DebugTuningPanel {

    /** 이 높이보다 위를 누르면 과일을 만들지 않고 패널 버튼으로 처리한다. */
    static final float BOTTOM = 170f;

    private static final float TOP = 20f;
    private static final float BUTTON_WIDTH = LOGICAL_WIDTH / 5f;
    private static final float GAP = 8f;

    private static final int RESTITUTION = 0;
    private static final int FRICTION_ROW = 1;
    private static final int DAMPING = 2;
    private static final int FALL_TIME = 3;
    private static final int CLEAR = 4;

    private static final String[] NAMES = {"튀는 정도", "마찰", "회전 감쇠", "낙하 시간", "모두 지우기"};

    /** 버튼별 후보 값. 양 끝은 일부러 극단적인 값이다. 기본값(상수 클래스 값)이 꼭 들어 있어야 한다. */
    private static final float[][] CHOICES = {
            {0f, 0.005f, 0.01f, 0.015f, 0.02f, 0.03f, 0.05f},
            {0f, 0.2f, 0.5f, 0.8f, 1.0f},
            {0f, 0.5f, 1f, 1.5f, 2f, 2.5f, 3f},
            {0.5f, 1f, 1.5f, 2f, 3f},
    };
    private static final float[] DEFAULTS = {
            FRUIT_RESTITUTION, FRICTION, FRUIT_ANGULAR_DAMPING, FALL_TIME_SECONDS};

    private static final int COLOR_BUTTON = 0xFF8D6E4A;
    private static final int COLOR_BUTTON_CHANGED = 0xFFE5533D;
    private static final int COLOR_TEXT = 0xFFFFFFFF;

    /** 버튼별로 지금 고른 후보의 번호. */
    private final int[] selected = new int[CHOICES.length];

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    DebugTuningPanel() {
        for (int i = 0; i < CHOICES.length; i++) {
            selected[i] = indexOf(CHOICES[i], DEFAULTS[i]);
        }
        paint.setTextAlign(Paint.Align.CENTER);
    }

    /** 패널 영역의 x 위치를 누르면, 그 버튼의 값을 다음 후보로 바꿔 게임에 적용한다. */
    void handleTap(float x, Game game) {
        int column = Math.max(0, Math.min(CLEAR, (int) (x / BUTTON_WIDTH)));
        if (column == CLEAR) {
            game.clearFruits();
            return;
        }
        selected[column] = (selected[column] + 1) % CHOICES[column].length;
        game.setPhysicsTuning(value(FRICTION_ROW), value(RESTITUTION), value(DAMPING), value(FALL_TIME));
    }

    /** 논리 좌표로 그린다 (캔버스에 배율이 걸려 있어야 한다). */
    void draw(Canvas canvas) {
        for (int column = 0; column <= CLEAR; column++) {
            float left = column * BUTTON_WIDTH + GAP / 2f;
            float right = left + BUTTON_WIDTH - GAP;
            boolean changed = column < CLEAR && value(column) != DEFAULTS[column];

            paint.setColor(changed ? COLOR_BUTTON_CHANGED : COLOR_BUTTON);
            canvas.drawRoundRect(left, TOP, right, BOTTOM - GAP, 16f, 16f, paint);

            float centerX = (left + right) / 2f;
            paint.setColor(COLOR_TEXT);
            paint.setTextSize(28f);
            canvas.drawText(NAMES[column], centerX, TOP + 50f, paint);
            if (column < CLEAR) {
                paint.setTextSize(44f);
                canvas.drawText(valueText(column), centerX, TOP + 110f, paint);
            }
        }
    }

    private float value(int column) {
        return CHOICES[column][selected[column]];
    }

    private String valueText(int column) {
        // 튀는 정도는 0.005 간격이라 소수 셋째 자리까지 보여준다.
        String pattern = column == RESTITUTION ? "%.3f" : "%.1f";
        String number = String.format(Locale.US, pattern, value(column));
        return column == FALL_TIME ? number + "초" : number;
    }

    private static int indexOf(float[] values, float target) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == target) {
                return i;
            }
        }
        throw new IllegalStateException("후보 값에 기본값 " + target + "이 없다");
    }
}
