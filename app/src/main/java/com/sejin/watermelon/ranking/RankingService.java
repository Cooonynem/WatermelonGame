package com.sejin.watermelon.ranking;

import java.util.List;

/**
 * 온라인 랭킹 저장소. 게임 쪽(RankingController)은 이 인터페이스만 알고, Firebase는 모른다.
 * 앱에서는 firebase 패키지의 FirestoreRankingService를, JUnit에서는 가짜 구현을 넣는다.
 * 결과는 나중에 callback으로 알려준다. callback을 어느 스레드에서 부를지는 구현이 정한다.
 */
public interface RankingService {

    /** 지금 인터넷에 연결되어 있으면 true. 등록과 보기 전에 확인한다. */
    boolean isOnline();

    /** 기록 하나를 새로 등록한다. */
    void submit(String nickname, int score, Callback<Void> callback);

    /** 점수가 높은 순서로 최대 limit개를 가져온다. */
    void loadTop(int limit, Callback<List<RankingEntry>> callback);

    /** 등록·조회 결과. 둘 중 하나만 한 번 불린다. */
    interface Callback<T> {
        void onSuccess(T result);

        void onFailure();
    }
}
