package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

import android.content.Context;
import android.content.res.Resources;
import android.media.AudioAttributes;
import android.media.SoundPool;

import com.sejin.watermelon.game.GameEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * 효과음을 낸다. 짧은 소리를 여러 개 겹쳐 낼 수 있는 SoundPool을 쓴다.
 * 효과음 파일은 res/raw/에 넣는다 (ogg, wav, mp3 모두 된다). 파일이 없는 소리는 소리 없이 넘어간다.
 *
 * 파일 이름:
 * - sfx_drop: 과일을 떨어뜨릴 때
 * - sfx_merge_01 ~ sfx_merge_10: k단계 과일 두 개가 합쳐질 때 (k = 1~10)
 * - sfx_watermelon: 수박 두 개가 합쳐져 사라질 때
 * - sfx_warning: 게임 오버 카운트다운 숫자(3, 2, 1)가 바뀔 때마다
 * - sfx_gameover: 게임 오버
 * - sfx_newbest: 게임 오버이면서 신기록일 때 (sfx_gameover 대신 난다)
 * - sfx_click: 화면의 버튼을 누를 때
 */
final class SoundPlayer {

    private static final String DROP = "sfx_drop";
    private static final String WATERMELON = "sfx_watermelon";
    private static final String WARNING = "sfx_warning";
    private static final String GAME_OVER = "sfx_gameover";
    private static final String NEW_BEST = "sfx_newbest";
    private static final String CLICK = "sfx_click";

    private final SoundPool pool;
    /** 파일 이름 → 읽어 둔 소리의 번호. 파일이 없는 소리는 들어 있지 않다. */
    private final Map<String, Integer> soundIds = new HashMap<>();

    /**
     * 효과음을 이름으로 찾아 읽는다. R.raw.sfx_drop처럼 직접 쓰면 파일이 없을 때 빌드가 실패하므로,
     * 이름으로 찾아서 파일이 없어도 빌드와 실행이 되게 한다. 읽기는 백그라운드에서 진행된다.
     */
    SoundPlayer(Context context) {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        pool = new SoundPool.Builder()
                .setMaxStreams(SOUND_MAX_STREAMS)
                .setAudioAttributes(attributes)
                .build();

        load(context, DROP);
        for (int level = 1; level < FRUIT_LEVEL_COUNT; level++) {
            load(context, mergeName(level));
        }
        load(context, WATERMELON);
        load(context, WARNING);
        load(context, GAME_OVER);
        load(context, NEW_BEST);
        load(context, CLICK);
    }

    @SuppressWarnings("DiscouragedApi")
    private void load(Context context, String name) {
        Resources resources = context.getResources();
        int id = resources.getIdentifier(name, "raw", context.getPackageName());
        if (id != 0) {
            soundIds.put(name, pool.load(context, id, 1));
        }
    }

    /** k단계 합체 소리의 파일 이름. 예: 3 → sfx_merge_03 */
    private static String mergeName(int level) {
        return String.format("sfx_merge_%02d", level);
    }

    /** 게임 사건의 효과음을 낸다. */
    void play(GameEvent event) {
        switch (event.type) {
            case DROP:
                play(DROP);
                break;
            case MERGE:
                play(mergeName(event.level));
                break;
            case WATERMELON_PAIR:
                play(WATERMELON);
                break;
            case WARNING:
                play(WARNING);
                break;
            case GAME_OVER:
                play(GAME_OVER);
                break;
            case GAME_OVER_NEW_BEST:
                play(NEW_BEST);
                break;
            default:
                break;
        }
    }

    /** 버튼 누르는 소리. */
    void playClick() {
        play(CLICK);
    }

    /** 이름의 소리를 한 번 낸다. 파일이 없거나 아직 읽는 중이면 아무 소리도 나지 않는다. */
    private void play(String name) {
        Integer soundId = soundIds.get(name);
        if (soundId != null) {
            pool.play(soundId, SOUND_VOLUME, SOUND_VOLUME, 1, 0, 1f);
        }
    }

    /** 앱이 끝날 때 소리 자원을 돌려준다. */
    void release() {
        pool.release();
    }
}
