package com.sejin.watermelon.view;

import android.graphics.Canvas;
import android.os.Build;
import android.view.SurfaceHolder;

import com.sejin.watermelon.game.FixedTimestep;
import com.sejin.watermelon.game.GameConstants;

/**
 * 게임 루프 스레드. 매 프레임 밀린 시간만큼 고정 스텝을 돌리고 한 번 그린다.
 * 앱이 멈출 때마다 이 스레드를 끝내고 다시 시작할 때 새로 만든다.
 * 새 스레드는 시간을 새로 재므로, 백그라운드에 있던 시간만큼 게임이 앞으로 가지 않는다.
 */
final class GameThread extends Thread {

    /** Surface를 아직 쓸 수 없을 때 다시 시도하기 전에 기다리는 시간. */
    private static final long SURFACE_RETRY_MILLIS = 16;

    private final SurfaceHolder holder;
    private final GameView view;
    private final FixedTimestep timestep =
            new FixedTimestep(GameConstants.STEP_NANOS, GameConstants.MAX_FRAME_NANOS);

    private volatile boolean running = true;

    GameThread(SurfaceHolder holder, GameView view) {
        super("GameThread");
        this.holder = holder;
        this.view = view;
    }

    @Override
    public void run() {
        long lastNanos = System.nanoTime();
        while (running) {
            long now = System.nanoTime();
            int steps = timestep.advance(now - lastNanos);
            lastNanos = now;

            // 입력은 스텝 수와 관계없이 매 프레임 처리한다. 스텝이 0번인 프레임에도 일시정지가 바로 보이게 하기 위해서다.
            view.processInput();
            for (int i = 0; i < steps; i++) {
                view.step();
            }
            drawFrame();
        }
    }

    /** 한 프레임을 그린다. 화면 갱신 주기에 맞춰 대기하므로 루프가 CPU를 혼자 차지하지 않는다. */
    private void drawFrame() {
        Canvas canvas = lockCanvas();
        if (canvas == null) {
            sleepBriefly();
            return;
        }
        try {
            view.render(canvas);
        } finally {
            holder.unlockCanvasAndPost(canvas);
        }
    }

    private Canvas lockCanvas() {
        // GPU 캔버스는 API 26부터 쓸 수 있다. 회전하는 과일 이미지를 그릴 때 훨씬 빠르다.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return holder.lockHardwareCanvas();
        }
        return holder.lockCanvas();
    }

    private void sleepBriefly() {
        try {
            Thread.sleep(SURFACE_RETRY_MILLIS);
        } catch (InterruptedException e) {
            running = false;
        }
    }

    /** 루프를 끝내고 스레드가 완전히 끝날 때까지 기다린다. */
    void stopAndWait() {
        running = false;
        boolean interrupted = false;
        while (isAlive()) {
            try {
                join();
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
