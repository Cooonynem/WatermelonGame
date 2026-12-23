package com.sejin.watermelon.firebase;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Source;
import com.sejin.watermelon.ranking.RankingEntry;
import com.sejin.watermelon.ranking.RankingService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

/**
 * Firestore로 만든 온라인 랭킹. Firebase를 쓰는 코드는 이 패키지에만 있다.
 * 기록은 rankings 컬렉션에 문서 하나씩 추가한다 (nickname, score, createdAt). 수정·삭제는 하지 않는다.
 * 보내는 필드는 Firestore 보안 규칙(progress.md)과 맞아야 한다.
 */
public final class FirestoreRankingService implements RankingService {

    private static final String COLLECTION = "rankings";
    private static final String FIELD_NICKNAME = "nickname";
    private static final String FIELD_SCORE = "score";
    private static final String FIELD_CREATED_AT = "createdAt";

    private final ConnectivityManager connectivity;
    /** callback을 부를 곳. GameView가 게임 스레드에서 실행되도록 넘겨준다. */
    private final Executor callbackExecutor;

    public FirestoreRankingService(Context context, Executor callbackExecutor) {
        this.connectivity = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        this.callbackExecutor = callbackExecutor;
    }

    /**
     * Firestore를 처음 쓸 때 가져온다. 앱 시작이 Firebase를 기다리지 않게 하기 위해서다.
     * 설정 파일이 없는 등 Firebase를 쓸 수 없으면 null을 돌려주고, 랭킹만 실패로 처리한다.
     */
    private static FirebaseFirestore firestore() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** 인터넷에 연결되어 있고, 실제로 인터넷에 닿는 것이 확인된(VALIDATED) 네트워크가 있으면 true. */
    @Override
    public boolean isOnline() {
        if (connectivity == null) {
            return false;
        }
        Network network = connectivity.getActiveNetwork();
        NetworkCapabilities caps = network == null ? null : connectivity.getNetworkCapabilities(network);
        return caps != null
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    @Override
    public void submit(String nickname, int score, Callback<Void> callback) {
        FirebaseFirestore db = firestore();
        if (db == null) {
            callbackExecutor.execute(callback::onFailure);
            return;
        }
        // 보안 규칙: 필드는 이 3개만, score는 0 이상 정수, nickname은 1~10자 문자열, createdAt은 시각.
        // createdAt은 기기 시계가 아니라 서버가 저장하는 순간의 시각을 넣는다.
        Map<String, Object> data = new HashMap<>();
        data.put(FIELD_NICKNAME, nickname);
        data.put(FIELD_SCORE, (long) score);
        data.put(FIELD_CREATED_AT, FieldValue.serverTimestamp());

        db.collection(COLLECTION).add(data)
                .addOnSuccessListener(callbackExecutor, ref -> callback.onSuccess(null))
                .addOnFailureListener(callbackExecutor, e -> callback.onFailure());
    }

    @Override
    public void loadTop(int limit, Callback<List<RankingEntry>> callback) {
        FirebaseFirestore db = firestore();
        if (db == null) {
            callbackExecutor.execute(callback::onFailure);
            return;
        }
        // Source.SERVER: 기기에 남은 예전 결과가 아니라 서버의 최신 결과만 받는다.
        db.collection(COLLECTION)
                .orderBy(FIELD_SCORE, Query.Direction.DESCENDING)
                .limit(limit)
                .get(Source.SERVER)
                .addOnSuccessListener(callbackExecutor, snapshot -> {
                    List<RankingEntry> entries = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        String nickname = doc.getString(FIELD_NICKNAME);
                        Long score = doc.getLong(FIELD_SCORE);
                        if (nickname != null && score != null) {
                            entries.add(new RankingEntry(nickname, score.intValue()));
                        }
                    }
                    callback.onSuccess(entries);
                })
                .addOnFailureListener(callbackExecutor, e -> callback.onFailure());
    }
}
