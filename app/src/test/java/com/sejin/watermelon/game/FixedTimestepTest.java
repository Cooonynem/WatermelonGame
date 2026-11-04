package com.sejin.watermelon.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FixedTimestepTest {

    private static final long STEP = GameConstants.STEP_NANOS;
    private static final long MAX_FRAME = GameConstants.MAX_FRAME_NANOS;

    /** frameNanos 간격으로 1초 동안 프레임을 돌렸을 때의 총 스텝 수. */
    private int stepsInOneSecond(long frameNanos) {
        FixedTimestep timestep = new FixedTimestep(STEP, MAX_FRAME);
        int total = 0;
        for (long t = 0; t < 1_000_000_000L; t += frameNanos) {
            total += timestep.advance(frameNanos);
        }
        return total;
    }

    @Test
    public void 주사율이_달라도_초당_스텝_수가_같다() {
        int at60Hz = stepsInOneSecond(1_000_000_000L / 60);
        int at120Hz = stepsInOneSecond(1_000_000_000L / 120);
        // 나머지 때문에 생기는 1스텝 차이까지만 허용한다.
        assertTrue("60Hz: " + at60Hz, Math.abs(at60Hz - 60) <= 1);
        assertTrue("120Hz: " + at120Hz, Math.abs(at120Hz - 60) <= 1);
    }

    @Test
    public void 스텝보다_짧은_시간은_다음_프레임으로_넘어간다() {
        FixedTimestep timestep = new FixedTimestep(100, 1000);
        assertEquals(0, timestep.advance(60)); // 60 쌓임
        assertEquals(1, timestep.advance(60)); // 120 → 1스텝, 20 남음
        assertEquals(1, timestep.advance(80)); // 남은 20 + 80 = 100 → 1스텝
    }

    @Test
    public void 긴_렉이_있어도_스텝이_상한을_넘지_않는다() {
        FixedTimestep timestep = new FixedTimestep(STEP, MAX_FRAME);
        int steps = timestep.advance(10_000_000_000L);
        assertEquals((int) (MAX_FRAME / STEP), steps);
    }
}
