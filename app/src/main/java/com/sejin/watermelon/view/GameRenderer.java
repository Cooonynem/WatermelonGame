package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;

import com.sejin.watermelon.game.Fruit;
import com.sejin.watermelon.game.Game;
import com.sejin.watermelon.game.Viewport;
import com.sejin.watermelon.ranking.RankingController;
import com.sejin.watermelon.ranking.RankingEntry;

import java.util.List;

/** 게임 화면을 그린다. 캔버스에 배율을 걸어 두므로 그리는 코드는 논리 좌표만 쓴다. */
final class GameRenderer {

    /** 방향 표시선의 굵기 (반지름 대비). */
    private static final float MARK_WIDTH_RATIO = 0.12f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint guidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final FruitImages images;
    private final Path arrowPath = new Path();

    GameRenderer(Resources resources, String packageName) {
        images = new FruitImages(resources, packageName);
        paint.setStrokeCap(Paint.Cap.ROUND);

        guidePaint.setStyle(Paint.Style.STROKE);
        guidePaint.setStrokeWidth(GUIDE_LINE_WIDTH);
        guidePaint.setColor(COLOR_GUIDE_LINE);
        guidePaint.setPathEffect(new DashPathEffect(
                new float[]{GUIDE_DASH_LENGTH, GUIDE_GAP_LENGTH}, 0f));

        textPaint.setColor(COLOR_HUD_TEXT);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
    }

    void draw(Canvas canvas, Viewport viewport, Game game, boolean paused, boolean helpOpen, boolean soundOn,
              RankingController ranking) {
        canvas.drawColor(COLOR_OUTSIDE);

        canvas.save();
        canvas.translate(viewport.offsetX, viewport.offsetY);
        canvas.scale(viewport.scale, viewport.scale);

        fillRect(canvas, COLOR_BACKGROUND, 0f, 0f, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        drawContainer(canvas);
        drawFruitChart(canvas);
        // 게임 오버 뒤에는 들고 있는 과일과 가이드선을 그리지 않는다.
        boolean showHeld = game.hasHeldFruit() && !game.isOver();
        // 가이드선을 과일보다 먼저 그려서, 쌓인 과일에 가려 그 위까지만 보이게 한다.
        if (showHeld) {
            drawGuideLine(canvas, game);
        }
        for (Fruit fruit : game.fruits()) {
            drawFruit(canvas, fruit.level, fruit.x(), fruit.y(), fruit.radius(), fruit.angle());
        }
        if (showHeld) {
            int level = game.heldLevel();
            drawFruit(canvas, level, game.holdX(), HOLD_Y, fruitRadius(level), 0f);
        }
        float countdown = game.gameOverCountdown();
        drawLimitLine(canvas, countdown);
        if (countdown > 0f) {
            drawCountdown(canvas, countdown);
        }
        drawHud(canvas, game);
        // 랭킹 창은 게임 오버 창이나 일시정지 창 위에서 열리고, 그 창 대신 그린다.
        if (ranking.isBoardOpen()) {
            drawRankingBoard(canvas, ranking);
        } else if (game.isOver()) {
            drawGameOver(canvas, game, ranking);
        } else if (helpOpen) {
            drawHelp(canvas);
        } else if (paused) {
            drawPauseMenu(canvas, soundOn);
        }

        canvas.restore();
    }

    private void drawContainer(Canvas canvas) {
        fillRect(canvas, COLOR_CONTAINER_INSIDE,
                CONTAINER_LEFT, CONTAINER_TOP, CONTAINER_RIGHT, CONTAINER_BOTTOM);

        float wallBottom = CONTAINER_BOTTOM + WALL_THICKNESS;
        // 왼쪽 벽, 오른쪽 벽, 바닥
        fillRect(canvas, COLOR_CONTAINER_WALL,
                CONTAINER_LEFT - WALL_THICKNESS, CONTAINER_TOP, CONTAINER_LEFT, wallBottom);
        fillRect(canvas, COLOR_CONTAINER_WALL,
                CONTAINER_RIGHT, CONTAINER_TOP, CONTAINER_RIGHT + WALL_THICKNESS, wallBottom);
        fillRect(canvas, COLOR_CONTAINER_WALL,
                CONTAINER_LEFT, CONTAINER_BOTTOM, CONTAINER_RIGHT, wallBottom);
    }

    /**
     * 용기 아래에 과일 족보(체리 → 수박 진화 순서)를 한 줄로 그린다.
     * 과일은 오른쪽으로 갈수록 조금씩 커진다. 과일 가장자리 사이의 간격은 모두 같고,
     * 그 간격 가운데에 작은 화살표를 둔다.
     */
    private void drawFruitChart(Canvas canvas) {
        // 과일 지름의 합을 먼저 구해서, 전체 폭에서 남는 만큼을 간격에 똑같이 나눈다.
        float diameterSum = 0f;
        for (int level = 1; level <= FRUIT_LEVEL_COUNT; level++) {
            diameterSum += chartDiameter(level);
        }
        float gap = (CHART_WIDTH - diameterSum) / (FRUIT_LEVEL_COUNT - 1);

        float left = (LOGICAL_WIDTH - CHART_WIDTH) / 2f; // 다음 과일의 왼쪽 끝
        for (int level = 1; level <= FRUIT_LEVEL_COUNT; level++) {
            float diameter = chartDiameter(level);
            drawFruit(canvas, level, left + diameter / 2f, CHART_CENTER_Y, diameter / 2f, 0f);
            left += diameter + gap;
            if (level < FRUIT_LEVEL_COUNT) {
                drawChartArrow(canvas, left - gap / 2f, CHART_CENTER_Y);
            }
        }
    }

    /** 족보에서 level 과일의 지름. 체리(가장 작게)에서 수박(가장 크게)까지 고르게 커진다. */
    private static float chartDiameter(int level) {
        float t = (level - 1) / (float) (FRUIT_LEVEL_COUNT - 1); // 체리 0 → 수박 1
        return CHART_MIN_DIAMETER + (CHART_MAX_DIAMETER - CHART_MIN_DIAMETER) * t;
    }

    /** (x, y)를 중심으로 오른쪽을 가리키는 작은 삼각형. */
    private void drawChartArrow(Canvas canvas, float x, float y) {
        float s = CHART_ARROW_SIZE;
        arrowPath.reset();
        arrowPath.moveTo(x - s * 0.6f, y - s);
        arrowPath.lineTo(x + s * 0.8f, y);
        arrowPath.lineTo(x - s * 0.6f, y + s);
        arrowPath.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(COLOR_CHART_ARROW);
        canvas.drawPath(arrowPath, paint);
    }

    /** 들고 있는 과일 아래로 바닥까지 세로 점선을 그린다. */
    private void drawGuideLine(Canvas canvas, Game game) {
        float x = game.holdX();
        float top = HOLD_Y + fruitRadius(game.heldLevel());
        canvas.drawLine(x, top, x, CONTAINER_BOTTOM, guidePaint);
    }

    /**
     * 과일 하나를 그린다. 이미지가 있으면 이미지를 돌려 그리고,
     * 없으면 단계별 색 원 + 중심에서 가장자리로 가는 방향 표시선(회전 확인용)으로 그린다.
     */
    private void drawFruit(Canvas canvas, int level, float x, float y, float r, float angle) {
        if (images.has(level)) {
            images.draw(canvas, level, x, y, r, angle);
            return;
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(FRUIT_COLORS[level - 1]);
        canvas.drawCircle(x, y, r, paint);

        // 논리 좌표는 y가 아래로 증가하므로 각도가 커지면 시계 방향으로 돈다. 물리 엔진과 같은 방향이다.
        float markLength = r * 0.8f;
        float endX = x + (float) Math.cos(angle) * markLength;
        float endY = y + (float) Math.sin(angle) * markLength;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * MARK_WIDTH_RATIO);
        paint.setColor(COLOR_FRUIT_MARK);
        canvas.drawLine(x, y, endX, endY, paint);
    }

    /** 제한선. 게임 오버 카운트다운 중에는 깜빡인다. */
    private void drawLimitLine(Canvas canvas, float countdown) {
        boolean blinkOff = countdown > 0f && (int) (countdown / COUNTDOWN_BLINK_SECONDS) % 2 == 1;
        float halfThickness = LIMIT_LINE_THICKNESS / 2f;
        fillRect(canvas, blinkOff ? COLOR_LIMIT_LINE_BLINK : COLOR_LIMIT_LINE,
                CONTAINER_LEFT, LIMIT_LINE_Y - halfThickness,
                CONTAINER_RIGHT, LIMIT_LINE_Y + halfThickness);
    }

    /** 게임 오버까지 남은 시간을 3, 2, 1로 보여준다 (남은 초를 올림). */
    private void drawCountdown(Canvas canvas, float countdown) {
        String text = String.valueOf((int) Math.ceil(countdown)); // Game.countdownSecond()와 같은 계산
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(COUNTDOWN_TEXT_SIZE);

        // 흰 테두리를 먼저 굵게 그리고 그 위에 빨간 숫자를 그린다. 빨간 과일 위에서도 숫자 모양이 보인다.
        textPaint.setStyle(Paint.Style.STROKE);
        textPaint.setStrokeWidth(COUNTDOWN_OUTLINE_WIDTH);
        textPaint.setStrokeJoin(Paint.Join.ROUND);
        textPaint.setColor(COLOR_COUNTDOWN_OUTLINE);
        canvas.drawText(text, LOGICAL_WIDTH / 2f, COUNTDOWN_Y, textPaint);

        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setColor(COLOR_COUNTDOWN);
        canvas.drawText(text, LOGICAL_WIDTH / 2f, COUNTDOWN_Y, textPaint);
        textPaint.setColor(COLOR_HUD_TEXT);
    }

    /** 왼쪽 위에 최고점수와 현재 점수, 오른쪽 맨 위에 일시정지 버튼, 그 아래에 다음 과일을 그린다. */
    private void drawHud(Canvas canvas, Game game) {
        drawPauseButton(canvas);
        drawHelpButton(canvas);

        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTextSize(HUD_BEST_TEXT_SIZE);
        canvas.drawText("최고 " + game.bestScore(), HUD_LEFT, HUD_BEST_Y, textPaint);
        textPaint.setTextSize(HUD_SCORE_TEXT_SIZE);
        canvas.drawText(String.valueOf(game.score()), HUD_LEFT, HUD_SCORE_Y, textPaint);

        textPaint.setTextAlign(Paint.Align.RIGHT);
        textPaint.setTextSize(HUD_NEXT_LABEL_TEXT_SIZE);
        canvas.drawText("다음", HUD_NEXT_LABEL_X, NEXT_FRUIT_Y + HUD_NEXT_LABEL_TEXT_SIZE / 3f, textPaint);
        int next = game.nextLevel();
        drawFruit(canvas, next, NEXT_FRUIT_X, NEXT_FRUIT_Y, fruitRadius(next) * NEXT_FRUIT_SCALE, 0f);
    }

    /** 일시정지 버튼과 같은 모양의 둥근 사각형 안에 "?"를 그린다. */
    private void drawHelpButton(Canvas canvas) {
        float half = PAUSE_BUTTON_SIZE / 2f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(COLOR_PAUSE_BUTTON);
        canvas.drawRoundRect(HELP_BUTTON_X - half, HELP_BUTTON_Y - half,
                HELP_BUTTON_X + half, HELP_BUTTON_Y + half, 12f, 12f, paint);

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(PAUSE_BUTTON_SIZE * 0.7f);
        textPaint.setColor(COLOR_MENU_BUTTON);
        // 글자 높이의 약 1/3만큼 내리면 세로 가운데에 온다.
        canvas.drawText("?", HELP_BUTTON_X, HELP_BUTTON_Y + PAUSE_BUTTON_SIZE * 0.7f / 3f, textPaint);
        textPaint.setColor(COLOR_HUD_TEXT);
    }

    /** 게임 화면을 어둡게 덮고 도움말 문단과 확인 버튼을 그린다. */
    private void drawHelp(Canvas canvas) {
        fillRect(canvas, COLOR_DIM, 0f, 0f, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        float centerX = LOGICAL_WIDTH / 2f;

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(COLOR_MENU_TITLE);
        textPaint.setTextSize(MENU_TITLE_TEXT_SIZE);
        canvas.drawText("도움말", centerX, HELP_TITLE_Y, textPaint);

        // 첫 줄은 제목처럼 크게, 강조 색으로 보여준다.
        textPaint.setColor(COLOR_NEW_BEST);
        textPaint.setTextSize(HELP_HEADLINE_TEXT_SIZE);
        canvas.drawText(HelpPanel.HEADLINE, centerX, HELP_HEADLINE_Y, textPaint);

        textPaint.setColor(COLOR_MENU_TITLE);
        textPaint.setTextSize(HELP_TEXT_SIZE);
        float y = HELP_FIRST_LINE_Y;
        for (String[] paragraph : HelpPanel.PARAGRAPHS) {
            for (String line : paragraph) {
                canvas.drawText(line, centerX, y, textPaint);
                y += HELP_LINE_HEIGHT;
            }
            y += HELP_PARAGRAPH_GAP;
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(COLOR_MENU_BUTTON);
        canvas.drawRoundRect(HelpPanel.LEFT, HelpPanel.TOP, HelpPanel.RIGHT, HelpPanel.BOTTOM, 24f, 24f, paint);
        textPaint.setColor(COLOR_MENU_BUTTON_TEXT);
        textPaint.setTextSize(MENU_BUTTON_TEXT_SIZE);
        float baseline = HelpPanel.TOP + MENU_BUTTON_HEIGHT / 2f + MENU_BUTTON_TEXT_SIZE / 3f;
        canvas.drawText("확인", centerX, baseline, textPaint);
        textPaint.setColor(COLOR_HUD_TEXT);
    }

    /** 둥근 사각형 안에 세로 막대 두 개(Ⅱ)를 그린다. */
    private void drawPauseButton(Canvas canvas) {
        float half = PAUSE_BUTTON_SIZE / 2f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(COLOR_PAUSE_BUTTON);
        canvas.drawRoundRect(PAUSE_BUTTON_X - half, PAUSE_BUTTON_Y - half,
                PAUSE_BUTTON_X + half, PAUSE_BUTTON_Y + half, 12f, 12f, paint);

        float barWidth = PAUSE_BUTTON_SIZE * 0.15f;
        float barHeight = PAUSE_BUTTON_SIZE * 0.5f;
        float barOffset = PAUSE_BUTTON_SIZE * 0.14f; // 버튼 중심에서 막대 중심까지
        paint.setColor(COLOR_MENU_BUTTON);
        for (int side = -1; side <= 1; side += 2) {
            float cx = PAUSE_BUTTON_X + side * barOffset;
            canvas.drawRect(cx - barWidth / 2f, PAUSE_BUTTON_Y - barHeight / 2f,
                    cx + barWidth / 2f, PAUSE_BUTTON_Y + barHeight / 2f, paint);
        }
    }

    /** 게임 화면을 어둡게 덮고 가운데에 일시정지 창을 그린다. */
    private void drawPauseMenu(Canvas canvas, boolean soundOn) {
        fillRect(canvas, COLOR_DIM, 0f, 0f, LOGICAL_WIDTH, LOGICAL_HEIGHT);

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(COLOR_MENU_TITLE);
        textPaint.setTextSize(MENU_TITLE_TEXT_SIZE);
        canvas.drawText("일시정지", LOGICAL_WIDTH / 2f, PauseMenu.TITLE_Y, textPaint);

        String[] labels = {"계속하기", "재시작", "온라인 랭킹", soundOn ? "효과음 켜짐" : "효과음 꺼짐", "게임 종료"};
        textPaint.setColor(COLOR_MENU_BUTTON_TEXT);
        textPaint.setTextSize(MENU_BUTTON_TEXT_SIZE);
        for (int i = 0; i < PauseMenu.BUTTON_COUNT; i++) {
            float top = PauseMenu.buttonTop(i);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(COLOR_MENU_BUTTON);
            canvas.drawRoundRect(PauseMenu.LEFT, top, PauseMenu.RIGHT, top + MENU_BUTTON_HEIGHT,
                    24f, 24f, paint);
            // 글자 높이의 약 1/3만큼 내리면 세로 가운데에 온다.
            float baseline = top + MENU_BUTTON_HEIGHT / 2f + MENU_BUTTON_TEXT_SIZE / 3f;
            canvas.drawText(labels[i], LOGICAL_WIDTH / 2f, baseline, textPaint);
        }
        textPaint.setColor(COLOR_HUD_TEXT);
    }

    /**
     * 게임 화면을 어둡게 덮고 점수, 최고점수, 신기록이면 "New Best!",
     * 다시하기·랭킹 등록·랭킹 버튼과 랭킹 안내 문구를 그린다.
     */
    private void drawGameOver(Canvas canvas, Game game, RankingController ranking) {
        fillRect(canvas, COLOR_DIM, 0f, 0f, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        float centerX = LOGICAL_WIDTH / 2f;

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(COLOR_MENU_TITLE);
        textPaint.setTextSize(MENU_TITLE_TEXT_SIZE);
        canvas.drawText("게임 오버", centerX, GAME_OVER_TITLE_Y, textPaint);
        textPaint.setTextSize(GAME_OVER_SCORE_TEXT_SIZE);
        canvas.drawText("점수 " + game.score(), centerX, GAME_OVER_SCORE_Y, textPaint);
        textPaint.setTextSize(GAME_OVER_BEST_TEXT_SIZE);
        canvas.drawText("최고점수 " + game.bestScore(), centerX, GAME_OVER_BEST_Y, textPaint);
        if (game.isNewBest()) {
            textPaint.setColor(COLOR_NEW_BEST);
            textPaint.setTextSize(GAME_OVER_NEW_BEST_TEXT_SIZE);
            canvas.drawText("New Best!", centerX, GAME_OVER_NEW_BEST_Y, textPaint);
        }

        drawButton(canvas, "다시하기", GameOverPanel.LEFT, GameOverPanel.buttonTop(GameOverPanel.RESTART),
                GameOverPanel.RIGHT, true);
        drawButton(canvas, submitLabel(ranking.submitState()), GameOverPanel.LEFT,
                GameOverPanel.buttonTop(GameOverPanel.SUBMIT), GameOverPanel.RIGHT, ranking.canSubmit());
        drawButton(canvas, "온라인 랭킹", GameOverPanel.LEFT, GameOverPanel.buttonTop(GameOverPanel.RANKING),
                GameOverPanel.RIGHT, true);

        String message = ranking.submitMessage();
        if (message != null) {
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setColor(COLOR_MENU_TITLE);
            textPaint.setTextSize(GAME_OVER_MESSAGE_TEXT_SIZE);
            canvas.drawText(message, centerX, GAME_OVER_MESSAGE_Y, textPaint);
        }
        textPaint.setColor(COLOR_HUD_TEXT);
    }

    /** "랭킹 등록" 버튼의 글자. 등록 중이거나 끝나면 글자가 바뀌고 버튼이 꺼진다. */
    private static String submitLabel(RankingController.SubmitState state) {
        switch (state) {
            case SUBMITTING:
                return "등록 중…";
            case DONE:
                return "등록 완료";
            default:
                return "랭킹 등록";
        }
    }

    /** 창의 버튼 하나. 누를 수 없는 버튼(enabled = false)은 흐리게 그린다. */
    private void drawButton(Canvas canvas, String label, float left, float top, float right, boolean enabled) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(enabled ? COLOR_MENU_BUTTON : COLOR_MENU_BUTTON_DISABLED);
        canvas.drawRoundRect(left, top, right, top + MENU_BUTTON_HEIGHT, 24f, 24f, paint);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(COLOR_MENU_BUTTON_TEXT);
        textPaint.setTextSize(MENU_BUTTON_TEXT_SIZE);
        // 글자 높이의 약 1/3만큼 내리면 세로 가운데에 온다.
        float baseline = top + MENU_BUTTON_HEIGHT / 2f + MENU_BUTTON_TEXT_SIZE / 3f;
        canvas.drawText(label, (left + right) / 2f, baseline, textPaint);
    }

    /**
     * 게임 화면을 어둡게 덮고 랭킹 창을 그린다: 제목, 상위 20개 기록(순위, 닉네임, 점수) 또는 안내 문구, 닫기 버튼.
     */
    private void drawRankingBoard(Canvas canvas, RankingController ranking) {
        fillRect(canvas, COLOR_DIM, 0f, 0f, LOGICAL_WIDTH, LOGICAL_HEIGHT);
        float centerX = LOGICAL_WIDTH / 2f;

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(COLOR_MENU_TITLE);
        textPaint.setTextSize(MENU_TITLE_TEXT_SIZE);
        canvas.drawText("온라인 랭킹", centerX, RANKING_TITLE_Y, textPaint);

        String message = boardMessage(ranking);
        if (message != null) {
            textPaint.setTextSize(RANKING_TEXT_SIZE);
            canvas.drawText(message, centerX, RANKING_MESSAGE_Y, textPaint);
        } else {
            List<RankingEntry> entries = ranking.entries();
            textPaint.setTextSize(RANKING_TEXT_SIZE);
            for (int i = 0; i < entries.size(); i++) {
                RankingEntry entry = entries.get(i);
                float y = RANKING_FIRST_ROW_Y + i * RANKING_ROW_HEIGHT;
                textPaint.setColor(i < 3 ? COLOR_RANKING_TOP3 : COLOR_MENU_TITLE);
                textPaint.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText((i + 1) + "위", RANKING_RANK_RIGHT_X, y, textPaint);
                textPaint.setTextAlign(Paint.Align.LEFT);
                canvas.drawText(entry.nickname, RANKING_NAME_X, y, textPaint);
                textPaint.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText(String.valueOf(entry.score), RANKING_SCORE_RIGHT_X, y, textPaint);
            }
        }

        drawButton(canvas, "닫기", RankingPanel.LEFT, RankingPanel.TOP, RankingPanel.RIGHT, true);
        textPaint.setColor(COLOR_HUD_TEXT);
    }

    /** 기록 대신 보여줄 안내 문구. 기록을 보여줄 때는 null. */
    private static String boardMessage(RankingController ranking) {
        switch (ranking.boardState()) {
            case LOADING:
                return "불러오는 중…";
            case OFFLINE:
                return "오프라인이라 랭킹을 볼 수 없어요";
            case FAILED:
                return "랭킹을 불러오지 못했어요";
            default:
                return ranking.entries().isEmpty() ? "아직 등록된 기록이 없어요" : null;
        }
    }

    private void fillRect(Canvas canvas, int color,
                          float left, float top, float right, float bottom) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawRect(left, top, right, bottom, paint);
    }
}
