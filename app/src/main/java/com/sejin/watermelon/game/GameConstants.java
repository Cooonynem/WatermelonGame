package com.sejin.watermelon.game;

/** 조정 가능한 수치를 모아 둔 곳. 코드가 생긴 뒤에는 이 클래스가 기준이다. */
public final class GameConstants {

    private GameConstants() {
    }

    // ===== 시간 =====

    /** 물리·게임 로직 1스텝의 길이 (초당 60스텝). */
    public static final long STEP_NANOS = 1_000_000_000L / 60;
    public static final float STEP_SECONDS = STEP_NANOS / 1_000_000_000f;

    /** 과일을 떨어뜨린 뒤 다음 과일을 들 때까지의 시간. */
    public static final float DROP_COOLDOWN_SECONDS = 0.5f;

    /** 한 프레임에서 따라잡는 시간의 상한. 렉이 걸려도 스텝이 한꺼번에 몰리지 않게 한다. */
    public static final long MAX_FRAME_NANOS = 250_000_000L;

    /** 과일 윗부분이 제한선을 LIMIT_LINE_MARGIN보다 더 넘은 채로 이만큼 연속으로 있으면 게임 오버. */
    public static final float GAME_OVER_SECONDS = 3f;
    /** 막 떨어뜨린 과일을 게임 오버 판정에서 빼 주는 시간. */
    public static final float DROP_GRACE_SECONDS = 1f;

    // ===== 논리 좌표 (9:17, 원점은 왼쪽 위, y는 아래로 증가) =====
    // 처음에는 9:16(900×1600)이었다. 용기 아래에 과일 족보를 넣으려고 세로를 100칸 늘렸다.

    public static final float LOGICAL_WIDTH = 900f;
    public static final float LOGICAL_HEIGHT = 1700f;

    // ===== 용기 (안쪽 면 기준) =====

    public static final float CONTAINER_LEFT = 60f;
    public static final float CONTAINER_RIGHT = 840f;
    public static final float CONTAINER_TOP = 320f;
    public static final float CONTAINER_BOTTOM = 1500f;
    public static final float WALL_THICKNESS = 20f;

    /** 게임 오버 제한선의 높이. */
    public static final float LIMIT_LINE_Y = 380f;
    public static final float LIMIT_LINE_THICKNESS = 4f;
    /**
     * 제한선을 이만큼까지 넘는 것은 봐준다. 모든 과일에 똑같이 적용한다.
     * 넘을 수 있는 높이(y = 300)가 들고 있는 5단계 과일의 아랫부분(y ≈ 335)보다 조금 위라서,
     * 바로 위에서 떨어뜨리면 조금 겹친 채로 생긴다. 튀지 않는 것을 GameTest에서 확인한다.
     */
    public static final float LIMIT_LINE_MARGIN = 80f;

    /** 게임 오버 카운트다운 숫자 (용기 위쪽 가운데, 제한선 아래). y는 글자 기준선. */
    public static final float COUNTDOWN_Y = 600f;
    public static final float COUNTDOWN_TEXT_SIZE = 220f;
    /** 카운트다운 숫자의 흰 테두리 두께. */
    public static final float COUNTDOWN_OUTLINE_WIDTH = 16f;
    /** 카운트다운 중 제한선이 깜빡이는 간격(초). */
    public static final float COUNTDOWN_BLINK_SECONDS = 0.25f;

    /** 투하 전 과일을 들고 있는 높이 (과일 중심). */
    public static final float HOLD_Y = 240f;

    // ===== HUD (용기 위 공간. 들고 있는 5단계 과일의 윗부분(y≈145)보다 위에 둔다) =====

    /** 왼쪽 위: 최고점수(작게)와 그 아래 현재 점수(크게). 값은 글자 기준선의 위치. */
    public static final float HUD_LEFT = 40f;
    public static final float HUD_BEST_Y = 52f;
    public static final float HUD_BEST_TEXT_SIZE = 32f;
    public static final float HUD_SCORE_Y = 122f;
    public static final float HUD_SCORE_TEXT_SIZE = 64f;

    /** 오른쪽 맨 위: 일시정지 버튼 (중심 위치). 손가락으로 누르기 쉽게 터치 영역은 그림보다 넓다. */
    public static final float PAUSE_BUTTON_X = 830f;
    public static final float PAUSE_BUTTON_Y = 50f;
    public static final float PAUSE_BUTTON_SIZE = 60f;
    public static final float PAUSE_BUTTON_TOUCH_SIZE = 100f;

    /** 일시정지 버튼 왼쪽: 도움말(?) 버튼. 크기는 일시정지 버튼과 같고, 터치 영역이 서로 겹치지 않게 띄운다. */
    public static final float HELP_BUTTON_X = 720f;
    public static final float HELP_BUTTON_Y = PAUSE_BUTTON_Y;

    /**
     * 일시정지 버튼 아래: 다음 과일. 실제 크기의 NEXT_FRUIT_SCALE배로 줄여 그린다.
     * 5단계 과일을 들고 오른쪽 끝에 붙여도 겹치지 않을 만큼 작게 한다.
     */
    public static final float NEXT_FRUIT_X = 830f;
    public static final float NEXT_FRUIT_Y = 135f;
    public static final float NEXT_FRUIT_SCALE = 0.45f;
    public static final float HUD_NEXT_LABEL_X = 770f;
    public static final float HUD_NEXT_LABEL_TEXT_SIZE = 32f;

    // ===== 일시정지 창 =====

    public static final float MENU_BUTTON_WIDTH = 520f;
    public static final float MENU_BUTTON_HEIGHT = 110f;
    public static final float MENU_BUTTON_GAP = 30f;
    public static final float MENU_TITLE_TEXT_SIZE = 72f;
    public static final float MENU_BUTTON_TEXT_SIZE = 44f;

    // ===== 도움말 창 (가운데 정렬. y는 글자 기준선, 버튼은 윗변) =====

    public static final float HELP_TITLE_Y = 470f;
    /** 제목 아래 크게 보여주는 한 줄 (HelpPanel.HEADLINE). */
    public static final float HELP_HEADLINE_Y = 600f;
    public static final float HELP_HEADLINE_TEXT_SIZE = 52f;
    public static final float HELP_FIRST_LINE_Y = 720f;
    public static final float HELP_TEXT_SIZE = 40f;
    /** 한 문단 안의 줄 간격. */
    public static final float HELP_LINE_HEIGHT = 58f;
    /** 문단 사이에 더 띄우는 간격. */
    public static final float HELP_PARAGRAPH_GAP = 36f;
    public static final float HELP_BUTTON_TOP = 1320f;

    // ===== 게임 오버 창 (가운데 정렬. y는 글자 기준선, 버튼은 윗변) =====

    public static final float GAME_OVER_TITLE_Y = 560f;
    public static final float GAME_OVER_SCORE_Y = 700f;
    public static final float GAME_OVER_SCORE_TEXT_SIZE = 60f;
    public static final float GAME_OVER_BEST_Y = 780f;
    public static final float GAME_OVER_BEST_TEXT_SIZE = 40f;
    public static final float GAME_OVER_NEW_BEST_Y = 870f;
    public static final float GAME_OVER_NEW_BEST_TEXT_SIZE = 52f;
    /** 첫 버튼(다시하기)의 윗변. 그 아래로 랭킹 등록, 랭킹 버튼이 MENU_BUTTON_GAP 간격으로 이어진다. */
    public static final float GAME_OVER_BUTTON_TOP = 950f;
    /** 버튼 아래 안내 문구 (예: "오프라인이라 등록할 수 없어요"). */
    public static final float GAME_OVER_MESSAGE_Y = 1420f;
    public static final float GAME_OVER_MESSAGE_TEXT_SIZE = 36f;

    // ===== 랭킹 창 (y는 글자 기준선, 버튼은 윗변) =====

    public static final float RANKING_TITLE_Y = 260f;
    /** 1위 줄의 기준선. 아래로 RANKING_ROW_HEIGHT씩 20줄. */
    public static final float RANKING_FIRST_ROW_Y = 370f;
    public static final float RANKING_ROW_HEIGHT = 50f;
    public static final float RANKING_TEXT_SIZE = 38f;
    /** 순위(오른쪽 정렬), 닉네임(왼쪽 정렬), 점수(오른쪽 정렬)의 x. */
    public static final float RANKING_RANK_RIGHT_X = 230f;
    public static final float RANKING_NAME_X = 270f;
    public static final float RANKING_SCORE_RIGHT_X = 750f;
    /** 불러오는 중, 오프라인 등의 안내 문구. */
    public static final float RANKING_MESSAGE_Y = 760f;
    public static final float RANKING_BUTTON_TOP = 1400f;

    // ===== 온라인 랭킹 =====

    /** 닉네임 최대 글자 수. Firestore 보안 규칙(nickname.size() <= 10)과 같아야 한다. */
    public static final int NICKNAME_MAX_LENGTH = 10;
    /** 등록할 수 있는 최대 점수. Firestore 보안 규칙(score <= 100000)과 같아야 한다. */
    public static final int RANKING_MAX_SCORE = 100000;
    /** 랭킹 창에 보여주는 기록 수. */
    public static final int RANKING_TOP_COUNT = 20;

    // ===== 효과음 (res/raw/ 의 파일 이름은 SoundPlayer 참고) =====

    /** 효과음 크기 (0~1). */
    public static final float SOUND_VOLUME = 1f;
    /** 동시에 낼 수 있는 효과음 수. 연쇄 합체로 소리가 겹칠 수 있다. */
    public static final int SOUND_MAX_STREAMS = 6;

    // ===== 과일 족보 (용기 아래, 체리 → 수박 진화 순서) =====

    /** 족보 줄의 세로 중심. 용기 바닥(벽 포함 1520)과 화면 아래(1700) 사이 가운데. */
    public static final float CHART_CENTER_Y = 1610f;
    /**
     * 족보 전체의 가로 폭 (왼쪽 체리의 왼쪽 끝부터 오른쪽 수박의 오른쪽 끝까지). 화면 가운데에 놓는다.
     * 과일 크기가 달라도 과일 가장자리 사이의 간격이 모두 같도록, 남는 폭을 10칸의 간격에 똑같이 나눈다.
     */
    public static final float CHART_WIDTH = 840f;
    /** 족보의 과일 지름. 체리(가장 작게)에서 수박(가장 크게)까지 점점 커진다. */
    public static final float CHART_MIN_DIAMETER = 44f;
    public static final float CHART_MAX_DIAMETER = 70f;
    /** 과일 사이 화살표(▶)의 크기. */
    public static final float CHART_ARROW_SIZE = 7f;

    /** 낙하 가이드선 (세로 점선). */
    public static final float GUIDE_LINE_WIDTH = 4f;
    public static final float GUIDE_DASH_LENGTH = 16f;
    public static final float GUIDE_GAP_LENGTH = 12f;

    // ===== 물리 =====

    /** 논리 좌표 몇 칸이 물리 엔진의 1m인지. 엔진은 0.1~10m 크기의 물체에서 가장 안정적이다. */
    public static final float PIXELS_PER_METER = 100f;

    /** 들고 있는 높이에서 바닥까지 떨어지는 데 걸리는 시간(초). 이 값으로 중력을 정한다. */
    public static final float FALL_TIME_SECONDS = 1.5f;

    /** 중력 가속도 (논리 좌표/초², 아래 방향). 거리 = ½·g·t² 를 g에 대해 푼 값. */
    public static final float GRAVITY = gravityForFallTime(FALL_TIME_SECONDS);

    /** 들고 있는 높이에서 바닥까지 fallTime초가 걸리는 중력. */
    public static float gravityForFallTime(float fallTime) {
        return 2f * (CONTAINER_BOTTOM - HOLD_Y) / (fallTime * fallTime);
    }

    /** 엔진의 계산 반복 횟수 (엔진 권장 기본값). 떨림·겹침이 보이면 늘린다. */
    public static final int VELOCITY_ITERATIONS = 8;
    public static final int POSITION_ITERATIONS = 3;

    /** 물리용 벽·바닥 상자의 두께. 그리는 벽보다 두껍게 해서 빠른 과일도 뚫지 못하게 한다. */
    public static final float PHYSICS_WALL_THICKNESS = 200f;

    /** 모든 과일이 같은 밀도. 그래서 큰 과일이 더 무겁다. */
    public static final float FRUIT_DENSITY = 1.0f;
    /**
     * 마찰 (0 = 얼음, 1 = 고무). 엔진은 닿은 두 물체의 마찰을 √(a × b)로 섞는다.
     * 그래서 과일끼리는 FRUIT_FRICTION, 과일과 옆 벽 사이는 √(FRUIT_FRICTION × WALL_FRICTION)이다. 바닥은 FLOOR_FRICTION을 따로 쓴다.
     */
    public static final float FRUIT_FRICTION = 0.2f;
    public static final float WALL_FRICTION = 0.2f;
    /**
     * 바닥 마찰. 과일과 바닥 사이는 √(FRUIT_FRICTION × FLOOR_FRICTION) ≈ 0.63이다.
     * 바닥에 놓인 과일이 떨어지는 과일에 스쳤을 때 회전 없이 쭉 미끄러지지 않고 금방 바닥을 잡고 구르게 한다.
     * (√ 로 섞이기 때문에 과일 마찰 0.2와 섞어 0.6 정도가 되려면 1보다 큰 값이 필요하다.)
     */
    public static final float FLOOR_FRICTION = 2.0f;
    /** 튀는 정도 (0 = 안 튐, 1 = 그대로 튐). */
    public static final float FRUIT_RESTITUTION = 0.01f;
    /** 회전 감쇠. 클수록 구르다 빨리 멈춘다. */
    public static final float FRUIT_ANGULAR_DAMPING = 1.0f;

    // ===== 과일 =====

    public static final int FRUIT_LEVEL_COUNT = 11;
    /** 1단계(체리)의 반지름. */
    public static final float CHERRY_RADIUS = 34f;
    /** 한 단계 올라갈 때마다 체리 반지름의 몇 배씩 커지는지. */
    public static final float RADIUS_GROWTH_PER_LEVEL = 0.45f;
    /** 다음 과일로 나올 수 있는 가장 높은 단계 (1~5단계 중 무작위). */
    public static final int MAX_SPAWN_LEVEL = 5;

    // ===== 점수 =====

    /** 수박 두 개가 합쳐져 사라질 때의 점수. 최종 목표이므로 가장 크다. */
    public static final int WATERMELON_PAIR_SCORE = 1000;

    /** k단계 과일 두 개가 합쳐질 때의 점수: k(k+1)/2 (1, 3, 6, … 55). */
    public static int mergeScore(int level) {
        return level * (level + 1) / 2;
    }

    /** 단계(1~11)별 반지름. 체리 기준 1.0 + 0.45 × (단계 − 1)배. */
    public static float fruitRadius(int level) {
        return CHERRY_RADIUS * (1f + RADIUS_GROWTH_PER_LEVEL * (level - 1));
    }

    // ===== 색 (0xAARRGGBB) =====

    /** 9:17 게임 영역 바깥의 남는 여백. */
    public static final int COLOR_OUTSIDE = 0xFF3B2A1E;
    public static final int COLOR_BACKGROUND = 0xFFFFF3D6;
    public static final int COLOR_CONTAINER_INSIDE = 0xFFFFE7B3;
    public static final int COLOR_CONTAINER_WALL = 0xFF8D6E4A;
    public static final int COLOR_LIMIT_LINE = 0xFFE5533D;
    /** 과일 족보의 화살표. */
    public static final int COLOR_CHART_ARROW = 0xFF8D6E4A;
    /** 카운트다운 숫자. 빨간 과일 위에서도 보이도록 불투명한 빨강에 흰 테두리를 두른다. */
    public static final int COLOR_COUNTDOWN = 0xFFE5533D;
    public static final int COLOR_COUNTDOWN_OUTLINE = 0xFFFFFFFF;
    /** 카운트다운 중 깜빡일 때 제한선의 다른 색. */
    public static final int COLOR_LIMIT_LINE_BLINK = 0xFFFFD0C8;
    public static final int COLOR_HUD_TEXT = 0xFF5A3E2B;
    public static final int COLOR_GUIDE_LINE = 0x995A3E2B;
    public static final int COLOR_PAUSE_BUTTON = 0xFF8D6E4A;
    /** 일시정지 창 뒤로 게임 화면을 어둡게 덮는 색. */
    public static final int COLOR_DIM = 0xB3000000;
    public static final int COLOR_MENU_TITLE = 0xFFFFFFFF;
    public static final int COLOR_MENU_BUTTON = 0xFFFFF3D6;
    public static final int COLOR_MENU_BUTTON_TEXT = 0xFF5A3E2B;
    /** 게임 오버 창의 "New Best!" 글자. */
    public static final int COLOR_NEW_BEST = 0xFFFFD54F;
    /** 누를 수 없는 버튼 (등록 완료, 등록 중). */
    public static final int COLOR_MENU_BUTTON_DISABLED = 0x80FFF3D6;
    /** 랭킹 창의 1~3위 글자. */
    public static final int COLOR_RANKING_TOP3 = 0xFFFFD54F;

    /** 이미지가 없을 때 과일을 그리는 색. 1단계(체리)부터 11단계(수박)까지. */
    public static final int[] FRUIT_COLORS = {
            0xFFD7263D, // 체리
            0xFFFF5A6E, // 딸기
            0xFF8E44AD, // 포도
            0xFFFF9F1C, // 귤
            0xFFE86A17, // 감
            0xFFE63946, // 사과
            0xFFE9D66B, // 배
            0xFFFFB5A7, // 복숭아
            0xFFF4C430, // 파인애플
            0xFF9ACD32, // 멜론
            0xFF2E8B57, // 수박
    };
    /** 회전을 확인하는 방향 표시선의 색. */
    public static final int COLOR_FRUIT_MARK = 0xCCFFFFFF;

    // ===== 과일 이미지 (res/drawable-nodpi/fruit_01_cherry.png ~ fruit_11_watermelon.png) =====

    /** 이미지 파일 이름의 과일 영어 이름. 1단계부터 11단계까지. */
    public static final String[] FRUIT_IMAGE_NAMES = {
            "cherry", "strawberry", "grape", "tangerine", "persimmon", "apple",
            "pear", "peach", "pineapple", "melon", "watermelon",
    };

    /*
     * 이미지 안에서 둥근 몸통(꼭지·잎 제외)의 지름과 중심. 지름과 중심 x는 이미지 가로에 대한 비율, 중심 y는 세로에 대한 비율(0~1)이다.
     * 몸통이 충돌 원과 딱 맞게 이미지를 키우고 옮겨서 그린다. 꼭지·잎은 충돌 원 밖으로 나와서 보인다.
     * tools/MeasureFruitImages.java로 잰 값이다. 이미지를 바꾸면 다시 재서 고친다.
     * 화면에서 어긋나 보이는 과일은 이 값을 직접 조정한다 (지름을 줄이면 그림이 커진다).
     */
    public static final float[] FRUIT_IMAGE_BODY_SIZE = {
            0.987f, 0.995f, 0.990f, 0.995f, 0.996f, 0.995f, 0.991f, 0.991f, 1.000f, 0.991f, 0.996f,
    };
    public static final float[] FRUIT_IMAGE_BODY_CENTER_X = {
            0.500f, 0.502f, 0.500f, 0.498f, 0.498f, 0.498f, 0.500f, 0.500f, 0.500f, 0.500f, 0.502f,
    };
    public static final float[] FRUIT_IMAGE_BODY_CENTER_Y = {
            0.553f, 0.546f, 0.550f, 0.522f, 0.464f, 0.530f, 0.553f, 0.533f, 0.610f, 0.540f, 0.526f,
    };
}
