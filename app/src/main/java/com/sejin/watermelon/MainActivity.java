package com.sejin.watermelon;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.window.OnBackInvokedDispatcher;

import com.sejin.watermelon.view.GameView;

/** 앱의 유일한 화면. 창 설정만 담당하고 게임은 GameView에 맡긴다. */
public class MainActivity extends Activity {

    private GameView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 게임 화면이 켜져 있는 동안 화면이 꺼지지 않게 한다.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // 카메라 구멍이 있는 영역까지 화면 전체를 쓴다.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }

        gameView = new GameView(this);
        setContentView(gameView);
        hideSystemBars();

        // 뒤로 가기 버튼은 앱을 끄지 않고 일시정지 창을 열고 닫는다. 앱은 일시정지 창의 "게임 종료"로 끈다.
        // Android 13 이상은 이 방식으로 받아야 한다 (예측형 뒤로 가기에서는 onBackPressed가 불리지 않는다).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, gameView::onBackPressed);
        }
    }

    /** Android 12 이하의 뒤로 가기 버튼. */
    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        gameView.onBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.resume();
    }

    @Override
    protected void onPause() {
        gameView.pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        gameView.release();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // 다른 창에 가려졌다가 돌아오면 시스템 바가 다시 보일 수 있으므로 또 숨긴다.
        if (hasFocus) {
            hideSystemBars();
        }
    }

    /** 상태 표시줄과 내비게이션 바를 숨긴다. 가장자리를 스와이프하면 잠깐 나타난다. */
    @SuppressWarnings("deprecation") // API 24~29에는 setSystemUiVisibility 말고 다른 방법이 없다.
    private void hideSystemBars() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.systemBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }
}
