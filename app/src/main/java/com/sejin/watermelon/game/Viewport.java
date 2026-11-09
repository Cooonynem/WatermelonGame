package com.sejin.watermelon.game;

/**
 * 논리 좌표와 화면 픽셀을 변환한다.
 * 9:16 영역이 잘리지 않는 가장 큰 배율로 확대해 화면 가운데에 놓는다. 가로세로 배율이 같아서 비율이 유지되고,
 * 화면 비율이 다른 기기에서는 남는 쪽에 여백이 생긴다.
 * 값이 바뀌지 않는 객체이므로 UI 스레드에서 만들어 게임 스레드에 그대로 넘겨도 안전하다.
 */
public final class Viewport {

    public final float scale;
    public final float offsetX;
    public final float offsetY;

    public Viewport(int screenWidth, int screenHeight) {
        scale = Math.min(screenWidth / GameConstants.LOGICAL_WIDTH,
                screenHeight / GameConstants.LOGICAL_HEIGHT);
        offsetX = (screenWidth - GameConstants.LOGICAL_WIDTH * scale) / 2f;
        offsetY = (screenHeight - GameConstants.LOGICAL_HEIGHT * scale) / 2f;
    }

    /** 터치 위치(화면 픽셀)를 논리 x 좌표로 바꾼다. */
    public float toLogicalX(float screenX) {
        return (screenX - offsetX) / scale;
    }

    /** 터치 위치(화면 픽셀)를 논리 y 좌표로 바꾼다. */
    public float toLogicalY(float screenY) {
        return (screenY - offsetY) / scale;
    }
}
