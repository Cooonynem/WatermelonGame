package com.sejin.watermelon.game;

/**
 * 흘러간 실제 시간을 고정 길이 스텝 수로 바꾼다.
 * 프레임 간격과 상관없이 같은 시간에 같은 수의 스텝이 돌기 때문에 60Hz와 120Hz 기기에서 똑같이 움직인다.
 */
public final class FixedTimestep {

    private final long stepNanos;
    private final long maxFrameNanos;

    /** 아직 스텝으로 바꾸지 못하고 남은 시간. */
    private long accumulatedNanos;

    public FixedTimestep(long stepNanos, long maxFrameNanos) {
        this.stepNanos = stepNanos;
        this.maxFrameNanos = maxFrameNanos;
    }

    /** 지난 프레임 이후 흐른 시간을 넣으면 이번 프레임에 돌릴 스텝 수를 돌려준다. */
    public int advance(long elapsedNanos) {
        accumulatedNanos += Math.min(elapsedNanos, maxFrameNanos);
        int steps = (int) (accumulatedNanos / stepNanos);
        accumulatedNanos -= steps * stepNanos;
        return steps;
    }
}
