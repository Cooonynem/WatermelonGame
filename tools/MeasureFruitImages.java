import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Locale;
import javax.imageio.ImageIO;

/**
 * 과일 이미지에서 둥근 몸통(꼭지·잎 제외)의 지름과 중심을 재서 GameConstants에 넣을 값을 출력한다.
 * 앱에는 들어가지 않는 개발용 도구다. 이미지를 바꾸면 다시 돌려서 값을 갱신한다.
 *
 * 실행 (프로젝트 루트에서): java tools/MeasureFruitImages.java [확인 이미지를 저장할 폴더]
 *
 * 재는 방법: 꼭지·잎은 몸통 위에만 있고 몸통보다 좁다고 본다.
 * - 지름: 불투명한 픽셀이 가로로 가장 넓게 퍼진 줄의 폭
 * - 중심 x: 그 줄의 가운데
 * - 중심 y: 맨 아래 불투명한 줄에서 반지름만큼 위
 * 값은 이미지 한 변에 대한 비율(0~1)이다.
 */
public class MeasureFruitImages {

    private static final String DIR = "app/src/main/res/drawable-nodpi";
    private static final String[] NAMES = {
            "cherry", "strawberry", "grape", "tangerine", "persimmon", "apple",
            "pear", "peach", "pineapple", "melon", "watermelon",
    };
    /** 이보다 불투명하면 과일의 일부로 본다 (0~255). 가장자리의 흐린 픽셀은 뺀다. */
    private static final int ALPHA_THRESHOLD = 128;

    public static void main(String[] args) throws Exception {
        File checkDir = args.length > 0 ? new File(args[0]) : null;
        StringBuilder size = new StringBuilder();
        StringBuilder cx = new StringBuilder();
        StringBuilder cy = new StringBuilder();

        for (int i = 0; i < NAMES.length; i++) {
            String file = String.format("fruit_%02d_%s.png", i + 1, NAMES[i]);
            BufferedImage image = ImageIO.read(new File(DIR, file));
            int w = image.getWidth();
            int h = image.getHeight();

            int bestSpan = -1;
            float bestCenterX = 0;
            int bottom = -1;
            for (int y = 0; y < h; y++) {
                int left = -1;
                int right = -1;
                for (int x = 0; x < w; x++) {
                    if ((image.getRGB(x, y) >>> 24) > ALPHA_THRESHOLD) {
                        if (left < 0) {
                            left = x;
                        }
                        right = x;
                    }
                }
                if (left < 0) {
                    continue;
                }
                bottom = y;
                int span = right - left + 1;
                if (span > bestSpan) {
                    bestSpan = span;
                    bestCenterX = (left + right + 1) / 2f;
                }
            }
            float diameter = bestSpan;
            float centerX = bestCenterX;
            float centerY = bottom + 1 - diameter / 2f;

            System.out.printf(Locale.ROOT, "%-24s 지름 %.0fpx, 중심 (%.0f, %.0f)px / %dx%d%n",
                    file, diameter, centerX, centerY, w, h);
            size.append(String.format(Locale.ROOT, "%.3ff, ", diameter / w));
            cx.append(String.format(Locale.ROOT, "%.3ff, ", centerX / w));
            cy.append(String.format(Locale.ROOT, "%.3ff, ", centerY / h));

            if (checkDir != null) {
                writeCheckImage(image, centerX, centerY, diameter, new File(checkDir, "check_" + file));
            }
        }
        System.out.println();
        System.out.println("FRUIT_IMAGE_BODY_SIZE     = {" + size + "}");
        System.out.println("FRUIT_IMAGE_BODY_CENTER_X = {" + cx + "}");
        System.out.println("FRUIT_IMAGE_BODY_CENTER_Y = {" + cy + "}");
    }

    /** 잰 몸통 원을 이미지 위에 빨간 선으로 그려 저장한다. 눈으로 확인하기 위한 것이다. */
    private static void writeCheckImage(BufferedImage source, float cx, float cy, float d, File out)
            throws Exception {
        BufferedImage copy = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = copy.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, copy.getWidth(), copy.getHeight());
        g.drawImage(source, 0, 0, null);
        g.setColor(Color.RED);
        g.setStroke(new BasicStroke(3f));
        g.drawOval(Math.round(cx - d / 2), Math.round(cy - d / 2), Math.round(d), Math.round(d));
        g.fillOval(Math.round(cx) - 4, Math.round(cy) - 4, 8, 8);
        g.dispose();
        out.getParentFile().mkdirs();
        ImageIO.write(copy, "png", out);
    }
}
