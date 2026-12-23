package com.sejin.watermelon.view;

import static com.sejin.watermelon.game.GameConstants.*;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/**
 * 과일 이미지를 읽어 두고, 몸통이 충돌 원과 맞게 회전해서 그린다.
 * 이미지가 없는 단계는 null로 두고, 그 단계는 GameRenderer가 색 원으로 그린다.
 */
final class FruitImages {

    /** 단계(1~11)별 이미지. 인덱스는 단계 − 1. 파일이 없으면 null. */
    private final Bitmap[] bitmaps = new Bitmap[FRUIT_LEVEL_COUNT];
    /** 줄여 그릴 때 매끄럽게 보이도록 필터를 켠다. */
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final RectF dst = new RectF();

    /**
     * 이미지를 이름으로 찾아 읽는다. R.drawable.fruit_01_cherry처럼 직접 쓰면 파일이 없을 때 빌드가 실패하므로,
     * 이름으로 찾아서 이미지가 없어도 빌드와 실행이 되게 한다.
     */
    @SuppressWarnings("DiscouragedApi")
    FruitImages(Resources resources, String packageName) {
        for (int i = 0; i < FRUIT_LEVEL_COUNT; i++) {
            String name = String.format("fruit_%02d_%s", i + 1, FRUIT_IMAGE_NAMES[i]);
            int id = resources.getIdentifier(name, "drawable", packageName);
            if (id != 0) {
                bitmaps[i] = BitmapFactory.decodeResource(resources, id);
            }
        }
    }

    boolean has(int level) {
        return bitmaps[level - 1] != null;
    }

    /**
     * 중심 (x, y), 반지름 r인 충돌 원에 맞춰 과일 이미지를 angle(라디안)만큼 돌려 그린다.
     * 이미지 안 몸통의 지름이 2r이 되도록 키우고, 몸통 중심이 (x, y)에 오도록 옮긴다.
     * 이미지가 정사각형이 아니어도 되도록 가로·세로 비율을 그대로 지킨다.
     * (몸통 지름과 중심 x는 이미지 가로 대비, 중심 y는 이미지 세로 대비 비율이다.)
     */
    void draw(Canvas canvas, int level, float x, float y, float r, float angle) {
        int i = level - 1;
        Bitmap bitmap = bitmaps[i];
        float width = 2f * r / FRUIT_IMAGE_BODY_SIZE[i]; // 그릴 이미지의 가로
        float height = width * bitmap.getHeight() / bitmap.getWidth(); // 비율을 지킨 세로
        float left = -FRUIT_IMAGE_BODY_CENTER_X[i] * width;
        float top = -FRUIT_IMAGE_BODY_CENTER_Y[i] * height;
        dst.set(left, top, left + width, top + height);

        // 몸통 중심으로 원점을 옮기고 돌린다. 논리 좌표는 y가 아래로 증가해서
        // 각도가 커지면 시계 방향인데, 캔버스 회전도 시계 방향이라 그대로 쓴다.
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate((float) Math.toDegrees(angle));
        canvas.drawBitmap(bitmap, null, dst, paint);
        canvas.restore();
    }
}
