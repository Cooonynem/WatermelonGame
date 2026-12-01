package com.sejin.watermelon.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.sejin.watermelon.game.Game;
import com.sejin.watermelon.game.Viewport;

import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * 게임을 그리는 화면. 게임 루프 스레드의 시작과 정지를 관리한다.
 * 스레드는 Activity가 실행 중이고 Surface가 준비된 동안에만 돈다.
 * 두 조건이 바뀌는 순서는 상황마다 다르므로, 바뀔 때마다 updateThread()에서 다시 판단한다.
 */
public class GameView extends SurfaceView implements SurfaceHolder.Callback {

    private boolean activityResumed;
    private boolean surfaceReady;
    private GameThread thread;

    private final GameRenderer renderer = new GameRenderer();

    /** 2단계 테스트용 물리 값 조정 패널. 게임 스레드에서만 쓴다. */
    private final DebugTuningPanel tuningPanel = new DebugTuningPanel();

    /** 게임 상태. 게임 스레드에서만 읽고 쓴다 (스레드를 시작하기 전에 만들어 둔다). */
    private final Game game = new Game(new Random());

    /** UI 스레드가 넣고 게임 스레드가 꺼내는 터치 위치 (논리 좌표 x, y). */
    private final Queue<float[]> pendingTaps = new ConcurrentLinkedQueue<>();

    /** UI 스레드에서 바꾸고 게임 스레드에서 읽는다. */
    private volatile Viewport viewport;

    public GameView(Context context) {
        super(context);
        getHolder().addCallback(this);
    }

    /** Activity의 onResume에서 부른다. */
    public void resume() {
        activityResumed = true;
        updateThread();
    }

    /** Activity의 onPause에서 부른다. */
    public void pause() {
        activityResumed = false;
        updateThread();
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        surfaceReady = true;
        updateThread();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        viewport = new Viewport(width, height);
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        surfaceReady = false;
        // 이 메서드가 끝나면 Surface가 사라지므로, 그 전에 스레드가 끝나 있어야 한다.
        updateThread();
    }

    private void updateThread() {
        boolean shouldRun = activityResumed && surfaceReady;
        if (shouldRun && thread == null) {
            thread = new GameThread(getHolder(), this);
            thread.start();
        } else if (!shouldRun && thread != null) {
            thread.stopAndWait();
            thread = null;
        }
    }

    /**
     * 테스트용: 화면을 누른 위치에 과일을 만든다. 3단계에서 드래그·투하 조작으로 바꾼다.
     * 터치는 UI 스레드에서 들어오므로 큐에 넣어 두고, 게임 스레드의 step()에서 꺼내 처리한다.
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        Viewport current = viewport;
        if (current == null) {
            return true;
        }
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            pendingTaps.add(new float[]{
                    current.toLogicalX(event.getX()), current.toLogicalY(event.getY())});
        } else if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            performClick();
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    /** 고정 스텝 1번. 게임 스레드에서 불린다. */
    void step() {
        float[] tap;
        while ((tap = pendingTaps.poll()) != null) {
            if (tap[1] < DebugTuningPanel.BOTTOM) {
                tuningPanel.handleTap(tap[0], game);
            } else {
                game.spawnRandomFruitAt(tap[0], tap[1]);
            }
        }
        game.step();
    }

    /** 한 프레임을 그린다. 게임 스레드에서 불린다. */
    void render(Canvas canvas) {
        Viewport current = viewport;
        if (current == null) {
            // 스레드가 surfaceChanged보다 먼저 돌 수 있다. 크기를 알 때까지 검은 화면으로 둔다.
            canvas.drawColor(Color.BLACK);
            return;
        }
        renderer.draw(canvas, current, game, tuningPanel);
    }
}
