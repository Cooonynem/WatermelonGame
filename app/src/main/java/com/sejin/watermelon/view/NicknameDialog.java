package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.NICKNAME_MAX_LENGTH;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputFilter;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;

import com.sejin.watermelon.ranking.Nickname;

/**
 * 랭킹 등록 때 닉네임을 입력받는 창. 한글 입력(키보드)이 필요해서 캔버스에 그리지 않고 Android 기본 대화상자를 쓴다.
 * UI 스레드에서 띄우고, 결과도 UI 스레드에서 Listener로 알려준다.
 */
final class NicknameDialog {

    interface Listener {
        /** 올바른 닉네임(앞뒤 공백을 뺀 1~10자)으로 "등록"을 눌렀다. */
        void onConfirm(String nickname);

        /** "취소"를 누르거나 창 밖을 눌러 닫았다. */
        void onCancel();
    }

    private NicknameDialog() {
    }

    static void show(Context context, int score, String defaultNickname, Listener listener) {
        // 입력 칸은 대화상자와 같은 밝은 테마로 만든다. 앱 테마(어두움)로 만들면 글자가 흰색이라 보이지 않는다.
        AlertDialog.Builder builder = new AlertDialog.Builder(context, android.R.style.Theme_Material_Light_Dialog_Alert);
        Context dialogContext = builder.getContext();
        EditText input = new EditText(dialogContext);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(NICKNAME_MAX_LENGTH)});
        input.setHint("닉네임 (1~" + NICKNAME_MAX_LENGTH + "자)");
        input.setText(defaultNickname);
        input.selectAll();

        // 입력 칸 양옆에 여백을 둔다.
        FrameLayout container = new FrameLayout(dialogContext);
        int padding = (int) (20 * context.getResources().getDisplayMetrics().density);
        container.setPadding(padding, 0, padding, 0);
        container.addView(input);

        AlertDialog dialog = builder
                .setTitle("랭킹 등록")
                .setMessage("점수 " + score + "점을 등록할 닉네임을 입력하세요.")
                .setView(container)
                .setPositiveButton("등록", null) // 아래에서 직접 처리한다 (틀린 닉네임이면 창을 닫지 않기 위해)
                .setNegativeButton("취소", null)
                .create();
        // 취소 버튼, 뒤로 가기, 창 밖 터치를 모두 여기서 받는다. 등록으로 닫을 때는 먼저 리스너를 지운다.
        dialog.setOnCancelListener(d -> listener.onCancel());
        dialog.setOnShowListener(d -> {
            Button register = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            register.setOnClickListener(v -> {
                String nickname = Nickname.normalize(input.getText().toString());
                if (nickname == null) {
                    input.setError("1~" + NICKNAME_MAX_LENGTH + "자로 입력해 주세요");
                    return;
                }
                dialog.setOnCancelListener(null);
                dialog.dismiss();
                listener.onConfirm(nickname);
            });
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v -> dialog.cancel());
        });
        // 창이 뜨면 바로 키보드를 올린다.
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
        dialog.show();
    }
}
