package com.sejin.watermelon.ranking;

/** 랭킹 기록 하나 (닉네임, 점수). */
public final class RankingEntry {

    public final String nickname;
    public final int score;

    public RankingEntry(String nickname, int score) {
        this.nickname = nickname;
        this.score = score;
    }
}
