package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

import android.content.Context;
import android.content.res.Resources;
import android.media.AudioAttributes;
import android.media.SoundPool;

import com.sejin.watermelon.game.GameEvent;

/**
 * 게임 사건(GameEvent)마다 효과음을 낸다. 짧은 소리를 여러 개 겹쳐 낼 수 있는 SoundPool을 쓴다.
 * 효과음 파일은 res/raw/에 넣는다 (ogg, wav, mp3 모두 된다). 파일이 없는 사건은 소리 없이 넘어간다.
 */
final class SoundPlayer {

    private final SoundPool pool;
    /** 사건별로 읽어 둔 소리의 번호. 인덱스는 GameEvent.ordinal(). 파일이 없으면 0. */
    private final int[] soundIds = new int[GameEvent.values().length];

    /**
     * 효과음을 이름으로 찾아 읽는다. R.raw.sfx_drop처럼 직접 쓰면 파일이 없을 때 빌드가 실패하므로,
     * 이름으로 찾아서 파일이 없어도 빌드와 실행이 되게 한다. 읽기는 백그라운드에서 진행된다.
     */
    @SuppressWarnings("DiscouragedApi")
    SoundPlayer(Context context) {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        pool = new SoundPool.Builder()
                .setMaxStreams(SOUND_MAX_STREAMS)
                .setAudioAttributes(attributes)
                .build();

        Resources resources = context.getResources();
        for (GameEvent event : GameEvent.values()) {
            int id = resources.getIdentifier(fileName(event), "raw", context.getPackageName());
            if (id != 0) {
                soundIds[event.ordinal()] = pool.load(context, id, 1);
            }
        }
    }

    /** 사건별 효과음 파일 이름 (확장자 제외). */
    private static String fileName(GameEvent event) {
        switch (event) {
            case DROP:
                return "sfx_drop";
            case MERGE:
                return "sfx_merge";
            case WATERMELON_PAIR:
                return "sfx_watermelon";
            case GAME_OVER:
                return "sfx_game_over";
            default:
                throw new IllegalArgumentException(event.toString());
        }
    }

    /** 사건의 효과음을 한 번 낸다. 파일이 없거나 아직 읽는 중이면 아무 소리도 나지 않는다. */
    void play(GameEvent event) {
        int soundId = soundIds[event.ordinal()];
        if (soundId != 0) {
            pool.play(soundId, SOUND_VOLUME, SOUND_VOLUME, 1, 0, 1f);
        }
    }

    /** 앱이 끝날 때 소리 자원을 돌려준다. */
    void release() {
        pool.release();
    }
}
