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
import com.sejin.watermelon.firebase.FirestoreRankingService;
import com.sejin.watermelon.ranking.RankingController;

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
    private static final String KEY_BEST_SCORE = "best_score";
    /** 도움말을 한 번이라도 닫았으면 true. 처음 앱을 켰을 때만 도움말을 자동으로 띄운다. */
    private static final String KEY_HELP_SHOWN = "help_shown";
    /** 마지막으로 등록한 닉네임. 다음 닉네임 입력 창의 기본값으로 채운다. */
    private static final String KEY_LAST_NICKNAME = "last_nickname";

    private boolean activityResumed;
    private boolean surfaceReady;
    private GameThread thread;

    private final GameRenderer renderer;
    private final SoundPlayer sounds;
    private final Random random = new Random();
    private final SharedPreferences prefs;

    // ===== 아래 필드는 게임 스레드에서만 읽고 쓴다 (스레드를 시작하기 전에 만들어 둔다) =====

    /** 게임 한 판의 상태. 재시작하면 새로 만든다. */
    private Game game;
    /** 일시정지 중이면 true. 이때는 게임을 진행하지 않고 일시정지 창을 띄운다. */
    private boolean paused;
    /** 도움말 창이 떠 있으면 true. 이때도 게임을 진행하지 않는다. */
    private boolean helpOpen;
    private boolean soundOn;
    /** 지금 누르고 있는 손가락이 HUD 버튼(일시정지, 도움말)에서 시작했으면 true. 이 터치로는 과일을 움직이지 않는다. */
    private boolean touchStartedOnHudButton;
    /** 지금 누르고 있는 손가락이 일시정지 창에서 시작했으면 true. 창이 뜨기 전에 누른 손을 떼도 메뉴가 눌리지 않게 한다. */
    private boolean touchStartedInMenu;
    /** 온라인 랭킹의 등록·보기 상태. 랭킹 결과도 게임 스레드에서 반영되므로 이 필드들과 같은 스레드에서만 만진다. */
    private final RankingController ranking;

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

    /**
     * 다른 스레드(Firestore 결과, 닉네임 입력 창)에서 넘어온 할 일. 게임 스레드가 입력과 함께 꺼내 실행한다.
     * 랭킹 상태를 게임 스레드에서만 바꾸기 위해서다.
     */
    private final Queue<Runnable> pendingTasks = new ConcurrentLinkedQueue<>();

    /** UI 스레드에서 바꾸고 게임 스레드에서 읽는다. */
    private volatile Viewport viewport;

    public GameView(Context context) {
        super(context);
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        soundOn = prefs.getBoolean(KEY_SOUND_ON, true);
        game = new Game(random, prefs.getInt(KEY_BEST_SCORE, 0));
        helpOpen = !prefs.getBoolean(KEY_HELP_SHOWN, false);
        renderer = new GameRenderer(context.getResources(), context.getPackageName());
        sounds = new SoundPlayer(context);
        // Firebase는 랭킹 버튼을 누를 때 처음 쓴다. 여기서는 연결하지 않으므로 앱 시작이 네트워크를 기다리지 않는다.
        ranking = new RankingController(new FirestoreRankingService(context, pendingTasks::add));
        getHolder().addCallback(this);
    }

    /**
     * 최고점수를 저장한다. 게임 오버, 재시작, 앱이 백그라운드로 갈 때 부른다.
     * game.bestScore()는 저장된 값과 이번 판 점수 중 큰 값이라 저장된 값보다 작아지지 않는다.
     */
    private void saveBestScore() {
        prefs.edit().putInt(KEY_BEST_SCORE, game.bestScore()).apply();
    }

    /** 새 판을 시작한다. 지금 판의 최고점수를 먼저 저장하고, 새 판에 넘겨준다. 새 판에서는 다시 랭킹에 등록할 수 있다. */
    private void restart() {
        saveBestScore();
        game = new Game(random, game.bestScore());
        paused = false;
        ranking.resetForNewGame();
    }

    /** Activity의 onResume에서 부른다. */
    public void resume() {
        activityResumed = true;
        updateThread();
    }

    /**
     * Activity의 onPause에서 부른다. 돌아왔을 때 일시정지 창이 떠 있도록 일시정지를 걸어 두고, 최고점수를 저장한다.
     * 앱이 백그라운드에서 그대로 종료될 수도 있기 때문이다.
     */
    public void pause() {
        pendingInputs.add(new Input(Input.APP_PAUSED, 0f, 0f));
        activityResumed = false;
        updateThread();
        // 위에서 게임 스레드가 완전히 끝났으므로, 여기서(UI 스레드) game을 읽어도 안전하다.
        saveBestScore();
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
        // 랭킹 결과, 닉네임 입력 결과처럼 다른 스레드에서 넘어온 일을 먼저 처리한다.
        Runnable task;
        while ((task = pendingTasks.poll()) != null) {
            task.run();
        }

        Input input;
        while ((input = pendingInputs.poll()) != null) {
            // 게임 오버 창이나 도움말 창이 떠 있을 때는 게임이 이미 멈춰 있으므로 일시정지를 걸지 않는다.
            // 랭킹 창은 게임 오버 창이나 일시정지 창에서만 열리므로 이때도 게임은 멈춰 있다.
            switch (input.type) {
                case Input.APP_PAUSED:
                    if (!game.isOver() && !helpOpen) {
                        paused = true;
                    }
                    break;
                case Input.BACK:
                    if (ranking.isBoardOpen()) {
                        ranking.closeBoard();
                    } else if (helpOpen) {
                        closeHelp();
                    } else if (!game.isOver()) {
                        paused = !paused;
                    }
                    break;
                default:
                    if (ranking.isBoardOpen()) {
                        handleBoardTouch(input);
                    } else if (game.isOver()) {
                        handleGameOverTouch(input);
                    } else if (helpOpen) {
                        handleHelpTouch(input);
                    } else if (paused) {
                        handleMenuTouch(input);
                    } else {
                        handleGameTouch(input);
                    }
                    break;
            }
        }
    }

    /**
     * 게임 중 터치: 일시정지 버튼이면 일시정지, 도움말 버튼이면 도움말,
     * 아니면 들고 있는 과일을 움직이고 손을 떼면 떨어뜨린다.
     * 버튼은 누른 버튼 위에서 손을 뗐을 때만 실행한다.
     */
    private void handleGameTouch(Input input) {
        if (input.type == Input.DOWN) {
            touchStartedOnHudButton = isOnPauseButton(input.x, input.y) || isOnHelpButton(input.x, input.y);
            touchStartedInMenu = false; // 게임 화면에서 시작한 터치는 창의 버튼을 누르지 않는다
        }
        if (touchStartedOnHudButton) {
            if (input.type == Input.UP) {
                touchStartedOnHudButton = false;
                if (isOnPauseButton(input.x, input.y)) {
                    playClick();
                    paused = true;
                } else if (isOnHelpButton(input.x, input.y)) {
                    playClick();
                    helpOpen = true;
                }
            }
            return;
        }
        game.moveHeld(input.x);
        if (input.type == Input.UP) {
            game.drop();
        }
    }

    /**
     * 창(일시정지 창, 게임 오버 창)이 뜬 뒤에 누르고 뗀 터치이면 true.
     * 창이 뜨기 전부터 누르고 있던 손을 떼서 버튼이 잘못 눌리는 것을 막는다.
     */
    private boolean isTapInWindow(Input input) {
        if (input.type == Input.DOWN) {
            touchStartedInMenu = true;
            return false;
        }
        if (input.type != Input.UP || !touchStartedInMenu) {
            return false;
        }
        touchStartedInMenu = false;
        return true;
    }

    /** 게임 오버 중 터치: 다시하기, 랭킹 등록, 랭킹 버튼. */
    private void handleGameOverTouch(Input input) {
        if (!isTapInWindow(input)) {
            return;
        }
        switch (GameOverPanel.buttonAt(input.x, input.y)) {
            case GameOverPanel.RESTART:
                playClick();
                restart();
                break;
            case GameOverPanel.SUBMIT:
                // 등록 중이거나 이미 등록했으면 버튼이 꺼져 있으므로 아무 일도 하지 않는다.
                if (ranking.canSubmit()) {
                    playClick();
                    // 오프라인이면 false이고, 안내 문구가 게임 오버 창에 나온다.
                    if (ranking.requestSubmit(game.score())) {
                        showNicknameDialog(game.score());
                    }
                }
                break;
            case GameOverPanel.RANKING:
                playClick();
                ranking.openBoard();
                break;
            default:
                break;
        }
    }

    /**
     * 닉네임 입력 창을 띄운다. 창은 UI 스레드에서 띄우고, 결과는 pendingTasks로 게임 스레드에 넘긴다.
     * 기본값은 마지막으로 등록한 닉네임이다.
     */
    private void showNicknameDialog(int score) {
        String lastNickname = prefs.getString(KEY_LAST_NICKNAME, "");
        post(() -> NicknameDialog.show(getContext(), score, lastNickname, new NicknameDialog.Listener() {
            @Override
            public void onConfirm(String nickname) {
                prefs.edit().putString(KEY_LAST_NICKNAME, nickname).apply();
                pendingTasks.add(() -> ranking.submit(nickname, score));
            }

            @Override
            public void onCancel() {
                pendingTasks.add(ranking::cancelSubmit);
            }
        }));
    }

    /** 랭킹 창 중 터치: 닫기 버튼을 누르고 떼면 닫는다. 아래에 있던 창(게임 오버, 일시정지)으로 돌아간다. */
    private void handleBoardTouch(Input input) {
        if (isTapInWindow(input) && RankingPanel.isOnCloseButton(input.x, input.y)) {
            playClick();
            ranking.closeBoard();
        }
    }

    /** 도움말 중 터치: 확인 버튼을 누르고 떼면 닫는다. */
    private void handleHelpTouch(Input input) {
        if (isTapInWindow(input) && HelpPanel.isOnCloseButton(input.x, input.y)) {
            playClick();
            closeHelp();
        }
    }

    /** 도움말을 닫고, 다음에 앱을 켤 때는 자동으로 띄우지 않도록 기록한다. */
    private void closeHelp() {
        helpOpen = false;
        prefs.edit().putBoolean(KEY_HELP_SHOWN, true).apply();
    }

    /** 일시정지 중 터치: 일시정지 창 안에서 누르고 뗀 버튼을 실행한다. */
    private void handleMenuTouch(Input input) {
        if (!isTapInWindow(input)) {
            return;
        }
        int button = PauseMenu.buttonAt(input.x, input.y);
        if (button == PauseMenu.SOUND) {
            // 효과음은 바꾼 뒤에 클릭 소리를 낸다. 켤 때는 소리로 켜진 것을 알 수 있고, 끌 때는 조용하다.
            soundOn = !soundOn;
            prefs.edit().putBoolean(KEY_SOUND_ON, soundOn).apply();
            playClick();
            return;
        }
        if (button != PauseMenu.NONE) {
            playClick();
        }
        switch (button) {
            case PauseMenu.RESUME:
                paused = false;
                break;
            case PauseMenu.RESTART:
                restart();
                break;
            case PauseMenu.RANKING:
                ranking.openBoard();
                break;
            case PauseMenu.EXIT:
                // Activity는 UI 스레드에서 끝내야 한다.
                post(() -> ((Activity) getContext()).finish());
                break;
            default:
                break;
        }
    }

    /** 버튼 누르는 소리. 효과음이 꺼져 있으면 내지 않는다. */
    private void playClick() {
        if (soundOn) {
            sounds.playClick();
        }
    }

    private static boolean isOnPauseButton(float x, float y) {
        return isOnHudButton(x, y, PAUSE_BUTTON_X, PAUSE_BUTTON_Y);
    }

    private static boolean isOnHelpButton(float x, float y) {
        return isOnHudButton(x, y, HELP_BUTTON_X, HELP_BUTTON_Y);
    }

    /** 중심이 (cx, cy)인 HUD 버튼의 터치 영역 안인지. 손가락으로 누르기 쉽게 그림보다 넓다. */
    private static boolean isOnHudButton(float x, float y, float cx, float cy) {
        float half = PAUSE_BUTTON_TOUCH_SIZE / 2f;
        return Math.abs(x - cx) <= half && Math.abs(y - cy) <= half;
    }

    /** 고정 스텝 1번. 게임 스레드에서 불린다. 일시정지나 도움말 중에는 게임이 멈춘다. 게임 오버가 되는 순간 최고점수를 저장한다. */
    void step() {
        if (paused || helpOpen) {
            return;
        }
        boolean wasOver = game.isOver();
        game.step();
        if (!wasOver && game.isOver()) {
            saveBestScore();
        }
        // 이번 스텝과 직전 입력 처리(투하)에서 생긴 사건의 효과음을 낸다. 효과음이 꺼져 있으면 버리기만 한다.
        game.pollEvents(event -> {
            if (soundOn) {
                sounds.play(event);
            }
        });
    }

    /** Activity의 onDestroy에서 부른다. 이때는 게임 스레드가 이미 끝나 있다. */
    public void release() {
        sounds.release();
    }

    /** 한 프레임을 그린다. 게임 스레드에서 불린다. */
    void render(Canvas canvas) {
        Viewport current = viewport;
        if (current == null) {
            // 스레드가 surfaceChanged보다 먼저 돌 수 있다. 크기를 알 때까지 검은 화면으로 둔다.
            canvas.drawColor(Color.BLACK);
            return;
        }
        renderer.draw(canvas, current, game, paused, helpOpen, soundOn, ranking);
    }
}
