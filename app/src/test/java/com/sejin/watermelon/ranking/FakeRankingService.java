package com.sejin.watermelon.ranking;

import java.util.ArrayList;
import java.util.List;

/**
 * 테스트용 가짜 랭킹 저장소. 네트워크 없이 메모리에만 저장한다.
 * 결과는 바로 알려주지 않고 들고 있다가, 테스트가 succeed...()/fail...()을 부를 때 알려준다.
 * 실제 Firestore처럼 결과가 나중에 오는 상황을 흉내 내기 위해서다.
 */
final class FakeRankingService implements RankingService {

    boolean online = true;
    /** 서버에 저장된 기록 (등록 성공한 것만). */
    final List<RankingEntry> saved = new ArrayList<>();
    /** submit이 불린 횟수. */
    int submitCalls;

    private RankingEntry pendingEntry;
    private Callback<Void> pendingSubmit;
    private Callback<List<RankingEntry>> pendingLoad;
    private int pendingLimit;

    @Override
    public boolean isOnline() {
        return online;
    }

    @Override
    public void submit(String nickname, int score, Callback<Void> callback) {
        submitCalls++;
        pendingEntry = new RankingEntry(nickname, score);
        pendingSubmit = callback;
    }

    @Override
    public void loadTop(int limit, Callback<List<RankingEntry>> callback) {
        pendingLimit = limit;
        pendingLoad = callback;
    }

    void succeedSubmit() {
        saved.add(pendingEntry);
        pendingSubmit.onSuccess(null);
        pendingSubmit = null;
    }

    void failSubmit() {
        pendingSubmit.onFailure();
        pendingSubmit = null;
    }

    /** 저장된 기록을 점수 높은 순으로 최대 limit개 돌려준다. */
    void succeedLoad() {
        List<RankingEntry> sorted = new ArrayList<>(saved);
        sorted.sort((a, b) -> Integer.compare(b.score, a.score));
        pendingLoad.onSuccess(new ArrayList<>(sorted.subList(0, Math.min(pendingLimit, sorted.size()))));
    }

    void failLoad() {
        pendingLoad.onFailure();
    }

    boolean hasPendingLoad() {
        return pendingLoad != null;
    }
}
