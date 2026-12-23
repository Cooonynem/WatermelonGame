package com.sejin.watermelon.ranking;

import static com.sejin.watermelon.game.GameConstants.RANKING_MAX_SCORE;
import static com.sejin.watermelon.game.GameConstants.RANKING_TOP_COUNT;

import java.util.Collections;
import java.util.List;

/**
 * 랭킹 등록과 보기의 상태를 관리한다. 화면(GameView, GameRenderer)은 이 상태를 보고 버튼과 창을 그린다.
 * android나 Firebase에 의존하지 않아서 JUnit에서 가짜 RankingService로 테스트한다.
 * 모든 메서드와 callback은 게임 스레드에서 불린다고 가정한다 (FirestoreRankingService가 그렇게 맞춰 준다).
 */
public final class RankingController {

    /** 이번 판의 등록 상태. */
    public enum SubmitState {
        /** 아직 등록하지 않음. "랭킹 등록" 버튼을 누를 수 있다. */
        READY,
        /** 닉네임 입력 창이 떠 있음. */
        ASKING_NICKNAME,
        /** 서버에 보내고 결과를 기다리는 중. */
        SUBMITTING,
        /** 등록 완료. 이번 판에는 다시 등록할 수 없다. */
        DONE
    }

    /** 랭킹 창의 상태. */
    public enum BoardState {
        CLOSED,
        LOADING,
        LOADED,
        OFFLINE,
        FAILED
    }

    public static final String MESSAGE_OFFLINE_SUBMIT = "오프라인이라 등록할 수 없어요";
    public static final String MESSAGE_SUBMIT_FAILED = "등록하지 못했어요. 다시 시도해 주세요";
    public static final String MESSAGE_SUBMITTED = "랭킹에 등록했어요";
    public static final String MESSAGE_SCORE_TOO_HIGH = "점수가 너무 커서 등록할 수 없어요";

    private final RankingService service;

    private SubmitState submitState = SubmitState.READY;
    /** 등록 버튼 아래에 보여줄 안내 문구. 없으면 null. */
    private String submitMessage;

    private BoardState boardState = BoardState.CLOSED;
    private List<RankingEntry> entries = Collections.emptyList();
    /**
     * 랭킹 창을 열 때마다 1씩 늘린다. 창을 닫았다 다시 연 뒤에 예전 요청의 결과가 늦게 와도
     * 번호가 달라서 무시한다.
     */
    private int boardRequest;

    public RankingController(RankingService service) {
        this.service = service;
    }

    // ===== 등록 =====

    /** 새 판을 시작하면 부른다. 새 판에서는 다시 등록할 수 있다. */
    public void resetForNewGame() {
        submitState = SubmitState.READY;
        submitMessage = null;
    }

    /**
     * "랭킹 등록" 버튼을 눌렀을 때 부른다. 닉네임 입력 창을 띄워도 되면 true.
     * 이미 등록했거나, 오프라인이거나, 점수가 규칙의 상한보다 크면 false이고 안내 문구를 남긴다.
     */
    public boolean requestSubmit(int score) {
        if (submitState != SubmitState.READY) {
            return false;
        }
        if (score > RANKING_MAX_SCORE) {
            submitMessage = MESSAGE_SCORE_TOO_HIGH;
            return false;
        }
        // Firestore는 오프라인일 때 쓰기를 대기열에 넣고 성공을 바로 알려주지 않는다. 그래서 먼저 확인한다.
        if (!service.isOnline()) {
            submitMessage = MESSAGE_OFFLINE_SUBMIT;
            return false;
        }
        submitState = SubmitState.ASKING_NICKNAME;
        submitMessage = null;
        return true;
    }

    /** 닉네임 입력 창에서 취소했을 때 부른다. */
    public void cancelSubmit() {
        if (submitState == SubmitState.ASKING_NICKNAME) {
            submitState = SubmitState.READY;
        }
    }

    /**
     * 닉네임 입력 창에서 확인을 눌렀을 때 부른다. 닉네임이 올바르면 true (입력 창을 닫는다). 이때 온라인이면 서버에 보낸다.
     * 닉네임이 틀렸으면 아무것도 하지 않고 false (입력 창이 그대로 남아 있어야 한다).
     */
    public boolean submit(String nicknameInput, int score) {
        if (submitState != SubmitState.ASKING_NICKNAME) {
            return false;
        }
        String nickname = Nickname.normalize(nicknameInput);
        if (nickname == null) {
            return false;
        }
        // 입력 창이 떠 있는 동안 연결이 끊겼을 수 있으므로 보내기 직전에 한 번 더 확인한다.
        if (!service.isOnline()) {
            submitState = SubmitState.READY;
            submitMessage = MESSAGE_OFFLINE_SUBMIT;
            return true;
        }
        submitState = SubmitState.SUBMITTING;
        submitMessage = null;
        service.submit(nickname, score, new RankingService.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                submitState = SubmitState.DONE;
                submitMessage = MESSAGE_SUBMITTED;
            }

            @Override
            public void onFailure() {
                // 실패하면 다시 누를 수 있게 한다. 등록된 것이 없으므로 한 판 한 번 규칙에 걸리지 않는다.
                submitState = SubmitState.READY;
                submitMessage = MESSAGE_SUBMIT_FAILED;
            }
        });
        return true;
    }

    public SubmitState submitState() {
        return submitState;
    }

    /** "랭킹 등록" 버튼을 누를 수 있으면 true. */
    public boolean canSubmit() {
        return submitState == SubmitState.READY;
    }

    public String submitMessage() {
        return submitMessage;
    }

    // ===== 보기 =====

    /** 랭킹 창을 연다. 온라인이면 상위 기록을 불러오고, 오프라인이면 안내만 보여준다. */
    public void openBoard() {
        boardRequest++;
        entries = Collections.emptyList();
        if (!service.isOnline()) {
            boardState = BoardState.OFFLINE;
            return;
        }
        boardState = BoardState.LOADING;
        final int request = boardRequest;
        service.loadTop(RANKING_TOP_COUNT, new RankingService.Callback<List<RankingEntry>>() {
            @Override
            public void onSuccess(List<RankingEntry> result) {
                if (request == boardRequest && boardState == BoardState.LOADING) {
                    entries = result;
                    boardState = BoardState.LOADED;
                }
            }

            @Override
            public void onFailure() {
                if (request == boardRequest && boardState == BoardState.LOADING) {
                    boardState = BoardState.FAILED;
                }
            }
        });
    }

    public void closeBoard() {
        boardRequest++;
        boardState = BoardState.CLOSED;
        entries = Collections.emptyList();
    }

    public boolean isBoardOpen() {
        return boardState != BoardState.CLOSED;
    }

    public BoardState boardState() {
        return boardState;
    }

    /** 불러온 기록 (점수 높은 순). 불러오기 전이면 비어 있다. */
    public List<RankingEntry> entries() {
        return entries;
    }
}
