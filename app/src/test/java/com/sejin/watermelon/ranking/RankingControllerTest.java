package com.sejin.watermelon.ranking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.sejin.watermelon.ranking.RankingController.BoardState;
import com.sejin.watermelon.ranking.RankingController.SubmitState;

import org.junit.Test;

public class RankingControllerTest {

    private final FakeRankingService service = new FakeRankingService();
    private final RankingController ranking = new RankingController(service);

    // ===== 닉네임 =====

    @Test
    public void 닉네임은_앞뒤_공백을_빼고_1에서_10자다() {
        assertEquals("수박", Nickname.normalize("  수박 "));
        assertEquals("가나다라마바사아자차", Nickname.normalize("가나다라마바사아자차"));
        assertEquals("a b", Nickname.normalize(" a b "));
        assertNull(Nickname.normalize(""));
        assertNull(Nickname.normalize("    "));
        assertNull(Nickname.normalize(null));
        assertNull(Nickname.normalize("가나다라마바사아자차카"));
    }

    // ===== 등록 =====

    @Test
    public void 등록하면_저장되고_완료_상태가_된다() {
        assertTrue(ranking.requestSubmit(120));
        assertEquals(SubmitState.ASKING_NICKNAME, ranking.submitState());

        assertTrue(ranking.submit(" 수박왕 ", 120));
        assertEquals(SubmitState.SUBMITTING, ranking.submitState());

        service.succeedSubmit();
        assertEquals(SubmitState.DONE, ranking.submitState());
        assertEquals(RankingController.MESSAGE_SUBMITTED, ranking.submitMessage());
        assertEquals(1, service.saved.size());
        assertEquals("수박왕", service.saved.get(0).nickname);
        assertEquals(120, service.saved.get(0).score);
    }

    @Test
    public void 한_판에_한_번만_등록할_수_있다() {
        ranking.requestSubmit(50);
        ranking.submit("하나", 50);
        // 결과를 기다리는 중에도 다시 누를 수 없다
        assertFalse(ranking.canSubmit());
        assertFalse(ranking.requestSubmit(50));
        service.succeedSubmit();

        assertFalse(ranking.canSubmit());
        assertFalse(ranking.requestSubmit(50));
        assertFalse(ranking.submit("둘", 50));
        assertEquals(1, service.submitCalls);
    }

    @Test
    public void 새_판을_시작하면_다시_등록할_수_있다() {
        ranking.requestSubmit(50);
        ranking.submit("하나", 50);
        service.succeedSubmit();

        ranking.resetForNewGame();
        assertTrue(ranking.canSubmit());
        assertNull(ranking.submitMessage());
        assertTrue(ranking.requestSubmit(80));
    }

    @Test
    public void 오프라인이면_입력_창을_띄우지_않고_안내한다() {
        service.online = false;
        assertFalse(ranking.requestSubmit(50));
        assertEquals(SubmitState.READY, ranking.submitState());
        assertEquals(RankingController.MESSAGE_OFFLINE_SUBMIT, ranking.submitMessage());
        assertEquals(0, service.submitCalls);
    }

    @Test
    public void 입력_중에_오프라인이_되면_보내지_않고_안내한다() {
        ranking.requestSubmit(50);
        service.online = false;
        assertTrue(ranking.submit("하나", 50)); // 입력 창은 닫는다
        assertEquals(0, service.submitCalls);
        assertEquals(SubmitState.READY, ranking.submitState());
        assertEquals(RankingController.MESSAGE_OFFLINE_SUBMIT, ranking.submitMessage());
    }

    @Test
    public void 닉네임이_틀리면_보내지_않고_입력_창을_유지한다() {
        ranking.requestSubmit(50);
        assertFalse(ranking.submit("   ", 50));
        assertFalse(ranking.submit("가나다라마바사아자차카", 50));
        assertEquals(SubmitState.ASKING_NICKNAME, ranking.submitState());
        assertEquals(0, service.submitCalls);
    }

    @Test
    public void 입력을_취소하면_다시_누를_수_있다() {
        ranking.requestSubmit(50);
        ranking.cancelSubmit();
        assertTrue(ranking.canSubmit());
        assertEquals(0, service.submitCalls);
    }

    @Test
    public void 등록에_실패하면_다시_시도할_수_있다() {
        ranking.requestSubmit(50);
        ranking.submit("하나", 50);
        service.failSubmit();
        assertTrue(ranking.canSubmit());
        assertEquals(RankingController.MESSAGE_SUBMIT_FAILED, ranking.submitMessage());
        assertTrue(service.saved.isEmpty());

        assertTrue(ranking.requestSubmit(50));
        ranking.submit("하나", 50);
        service.succeedSubmit();
        assertEquals(1, service.saved.size());
    }

    @Test
    public void 규칙의_상한보다_큰_점수는_등록하지_않는다() {
        assertFalse(ranking.requestSubmit(100001));
        assertEquals(RankingController.MESSAGE_SCORE_TOO_HIGH, ranking.submitMessage());
        assertTrue(ranking.requestSubmit(100000));
    }

    // ===== 보기 =====

    @Test
    public void 랭킹은_점수_높은_순으로_최대_20개를_보여준다() {
        for (int i = 1; i <= 25; i++) {
            service.saved.add(new RankingEntry("p" + i, i * 10));
        }
        ranking.openBoard();
        assertEquals(BoardState.LOADING, ranking.boardState());
        service.succeedLoad();

        assertEquals(BoardState.LOADED, ranking.boardState());
        assertEquals(20, ranking.entries().size());
        assertEquals(250, ranking.entries().get(0).score);
        assertEquals(60, ranking.entries().get(19).score);
    }

    @Test
    public void 오프라인이면_랭킹_대신_안내를_보여준다() {
        service.online = false;
        ranking.openBoard();
        assertTrue(ranking.isBoardOpen());
        assertEquals(BoardState.OFFLINE, ranking.boardState());
        assertFalse(service.hasPendingLoad());
    }

    @Test
    public void 불러오기에_실패하면_실패_상태가_된다() {
        ranking.openBoard();
        service.failLoad();
        assertEquals(BoardState.FAILED, ranking.boardState());
    }

    @Test
    public void 창을_닫은_뒤에_온_결과는_무시한다() {
        service.saved.add(new RankingEntry("하나", 10));
        ranking.openBoard();
        ranking.closeBoard();
        service.succeedLoad();
        assertFalse(ranking.isBoardOpen());
        assertTrue(ranking.entries().isEmpty());
    }
}
