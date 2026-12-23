package com.sejin.watermelon.ranking;

import static com.sejin.watermelon.game.GameConstants.NICKNAME_MAX_LENGTH;

/** 닉네임 검사. 앞뒤 공백을 빼고 1~10자여야 한다 (Firestore 보안 규칙과 같은 조건). */
public final class Nickname {

    private Nickname() {
    }

    /**
     * 입력한 닉네임에서 앞뒤 공백을 뺀 값. 쓸 수 없으면 null.
     * 글자 수는 화면에 보이는 글자 단위(코드 포인트)로 센다. 한글 한 글자도 1자다.
     */
    public static String normalize(String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim();
        int length = trimmed.codePointCount(0, trimmed.length());
        if (length < 1 || length > NICKNAME_MAX_LENGTH) {
            return null;
        }
        return trimmed;
    }
}
