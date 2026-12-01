package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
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
 * 게임을 그리는 화면. 게임 루프 스레드의 시작과 정지를 관리하고, 입력과 일시정지를 처리한다.
 * 스레드는 Activity가 실행 중이고 Surface가 준비된 동안에만 돈다.
 * 두 조건이 바뀌는 순서는 상황마다 다르므로, 바뀔 때마다 updateThread()에서 다시 판단한다.
 */
public class GameView extends SurfaceView implements SurfaceHolder.Callback {

    private static final String PREFS_NAME = "settings";
    private static final String KEY_SOUND_ON = "sound_on";

    private boolean activityResumed;
    private boolean surfaceReady;
    private GameThread thread;

    private final GameRenderer renderer = new GameRenderer();
    private final Random random = new Random();
    private final SharedPreferences prefs;

    // ===== 아래 필드는 게임 스레드에서만 읽고 쓴다 (스레드를 시작하기 전에 만들어 둔다) =====

    /** 게임 한 판의 상태. 재시작하면 새로 만든다. */
    private Game game = new Game(random);
    /** 일시정지 중이면 true. 이때는 게임을 진행하지 않고 일시정지 창을 띄운다. */
    private boolean paused;
    private boolean soundOn;
    /** 지금 누르고 있는 손가락이 일시정지 버튼에서 시작했으면 true. 이 터치로는 과일을 움직이지 않는다. */
    private boolean touchStartedOnPauseButton;
    /** 지금 누르고 있는 손가락이 일시정지 창에서 시작했으면 true. 창이 뜨기 전에 누른 손을 떼도 메뉴가 눌리지 않게 한다. */
    private boolean touchStartedInMenu;

    /** UI 스레드에서 들어온 입력 하나. */
    private static final class Input {
        static final int DOWN = 0;
        static final int MOVE = 1;
        static final int UP = 2;
        /** 뒤로 가기 버튼. */
        static final int BACK = 3;
        /** 앱이 백그라운드로 감. */
        static final int APP_PAUSED = 4;

        final int type;
        final float x;
        final float y;

        Input(int type, float x, float y) {
            this.type = type;
            this.x = x;
            this.y = y;
        }
    }

    /** UI 스레드가 넣고 게임 스레드가 꺼내는 입력. 게임 상태는 게임 스레드만 만지므로 잠금이 필요 없다. */
    private final Queue<Input> pendingInputs = new ConcurrentLinkedQueue<>();

    /** UI 스레드에서 바꾸고 게임 스레드에서 읽는다. */
    private volatile Viewport viewport;

    public GameView(Context context) {
        super(context);
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        soundOn = prefs.getBoolean(KEY_SOUND_ON, true);
        getHolder().addCallback(this);
    }

    /** Activity의 onResume에서 부른다. */
    public void resume() {
        activityResumed = true;
        updateThread();
    }

    /** Activity의 onPause에서 부른다. 돌아왔을 때 일시정지 창이 떠 있도록 일시정지를 걸어 둔다. */
    public void pause() {
        pendingInputs.add(new Input(Input.APP_PAUSED, 0f, 0f));
        activityResumed = false;
        updateThread();
    }

    /** Activity에서 뒤로 가기 버튼이 눌리면 부른다. 일시정지 창을 열거나 닫는다. */
    public void onBackPressed() {
        pendingInputs.add(new Input(Input.BACK, 0f, 0f));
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

    /** 터치는 UI 스레드에서 들어오므로 논리 좌표로 바꿔 큐에 넣고, 게임 스레드의 processInput()에서 처리한다. */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        Viewport current = viewport;
        if (current == null) {
            return true;
        }
        float x = current.toLogicalX(event.getX());
        float y = current.toLogicalY(event.getY());
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pendingInputs.add(new Input(Input.DOWN, x, y));
                break;
            case MotionEvent.ACTION_MOVE:
                pendingInputs.add(new Input(Input.MOVE, x, y));
                break;
            case MotionEvent.ACTION_UP:
                pendingInputs.add(new Input(Input.UP, x, y));
                performClick();
                break;
            default:
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    /** 쌓인 입력을 처리한다. 게임 스레드가 매 프레임 스텝보다 먼저 부른다. */
    void processInput() {
        Input input;
        while ((input = pendingInputs.poll()) != null) {
            switch (input.type) {
                case Input.APP_PAUSED:
                    paused = true;
                    break;
                case Input.BACK:
                    paused = !paused;
                    break;
                default:
                    if (paused) {
                        handleMenuTouch(input);
                    } else {
                        handleGameTouch(input);
                    }
                    break;
            }
        }
    }

    /** 게임 중 터치: 일시정지 버튼이면 일시정지, 아니면 들고 있는 과일을 움직이고 손을 떼면 떨어뜨린다. */
    private void handleGameTouch(Input input) {
        if (input.type == Input.DOWN) {
            touchStartedOnPauseButton = isOnPauseButton(input.x, input.y);
        }
        if (touchStartedOnPauseButton) {
            if (input.type == Input.UP) {
                touchStartedOnPauseButton = false;
                if (isOnPauseButton(input.x, input.y)) {
                    paused = true;
                }
            }
            return;
        }
        game.moveHeld(input.x);
        if (input.type == Input.UP) {
            game.drop();
        }
    }

    /** 일시정지 중 터치: 일시정지 창 안에서 누르고 뗀 버튼을 실행한다. */
    private void handleMenuTouch(Input input) {
        if (input.type == Input.DOWN) {
            touchStartedInMenu = true;
            return;
        }
        if (input.type != Input.UP || !touchStartedInMenu) {
            return;
        }
        touchStartedInMenu = false;
        switch (PauseMenu.buttonAt(input.x, input.y)) {
            case PauseMenu.RESUME:
                paused = false;
                break;
            case PauseMenu.RESTART:
                game = new Game(random);
                paused = false;
                break;
            case PauseMenu.SOUND:
                soundOn = !soundOn;
                prefs.edit().putBoolean(KEY_SOUND_ON, soundOn).apply();
                break;
            case PauseMenu.EXIT:
                // Activity는 UI 스레드에서 끝내야 한다.
                post(() -> ((Activity) getContext()).finish());
                break;
            default:
                break;
        }
    }

    private static boolean isOnPauseButton(float x, float y) {
        float half = PAUSE_BUTTON_TOUCH_SIZE / 2f;
        return Math.abs(x - PAUSE_BUTTON_X) <= half && Math.abs(y - PAUSE_BUTTON_Y) <= half;
    }

    /** 고정 스텝 1번. 게임 스레드에서 불린다. 일시정지 중에는 게임이 멈춘다. */
    void step() {
        if (!paused) {
            game.step();
        }
    }

    /** 한 프레임을 그린다. 게임 스레드에서 불린다. */
    void render(Canvas canvas) {
        Viewport current = viewport;
        if (current == null) {
            // 스레드가 surfaceChanged보다 먼저 돌 수 있다. 크기를 알 때까지 검은 화면으로 둔다.
            canvas.drawColor(Color.BLACK);
            return;
        }
        renderer.draw(canvas, current, game, paused, soundOn);
    }
}
