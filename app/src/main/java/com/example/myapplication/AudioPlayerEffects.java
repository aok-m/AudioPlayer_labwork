package com.example.myapplication;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Path;
import android.content.Context;

// Класс для обработки изображений с эффектами
public class AudioPlayerEffects {

    private static final String TAG = "AudioPlayerEffects";

    // Настройки эффектов
    private final float backgroundAlpha;
    private final int cornerRadius;
    private final int blurScale;

    private Context context;

     // Конструктор
     // context контекст приложения
     // backgroundAlpha прозрачность фона (0.1 - 0.6)
     // cornerRadius радиус закругления
     // blurScale степень размытия
    public AudioPlayerEffects(Context context, float backgroundAlpha, int cornerRadius, int blurScale) {
        this.context = context;
        this.backgroundAlpha = backgroundAlpha;
        this.cornerRadius = cornerRadius;
        this.blurScale = blurScale;
    }
     // Применить все эффекты к изображению
     // imageResource ID ресурса изображения
     // @return объект с обработанными изображениями
    public ProcessedImages applyEffects(int imageResource) {
        try {
            Bitmap originalBitmap = BitmapFactory.decodeResource(context.getResources(), imageResource);

            Bitmap roundedBitmap = createRoundedImage(originalBitmap);
            Bitmap blurredBitmap = createBlurredBackground(originalBitmap);

            return new ProcessedImages(roundedBitmap, blurredBitmap, backgroundAlpha);

        } catch (Exception e) {
            return null;
        }
    }

    // Создание закругленного изображения
    private Bitmap createRoundedImage(Bitmap bitmap) {
        try {
            return getRoundedCornerBitmapCustom(bitmap, cornerRadius, true);
        } catch (Exception e) {
            return bitmap;
        }
    }

    // Создание размытого фона
    private Bitmap createBlurredBackground(Bitmap bitmap) {
        try {
            return createBlurredBitmap(bitmap);
        } catch (Exception e) {
            return bitmap;
        }
    }

    // Создание bitmap с настраиваемыми закруглёнными углами
    private Bitmap getRoundedCornerBitmapCustom(Bitmap bitmap, float radius, boolean roundBottomOnly) {
        Bitmap output = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        final RectF rectF = new RectF(rect);

        Path path = new Path();

        if (roundBottomOnly) {
            float[] radii = {
                    0f, 0f,          // верхний левый угол
                    0f, 0f,          // верхний правый угол
                    radius, radius,  // нижний правый угол
                    radius, radius   // нижний левый угол
            };
            path.addRoundRect(rectF, radii, Path.Direction.CW);
        } else {
            path.addRoundRect(rectF, radius, radius, Path.Direction.CW);
        }

        paint.setColor(0xFFFFFFFF);
        canvas.drawPath(path, paint);

        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);

        return output;
    }

    // Создание размытого bitmap
    private Bitmap createBlurredBitmap(Bitmap bitmap) {
        int width = Math.max(bitmap.getWidth() / blurScale, 1);
        int height = Math.max(bitmap.getHeight() / blurScale, 1);

        Bitmap smallBitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);
        return Bitmap.createScaledBitmap(smallBitmap, bitmap.getWidth(), bitmap.getHeight(), true);
    }

    // Внутренний класс для хранения обработанных изображений
    public static class ProcessedImages {
        public final Bitmap roundedImage;
        public final Bitmap blurredBackground;
        public final float backgroundAlpha;

        public ProcessedImages(Bitmap roundedImage, Bitmap blurredBackground, float backgroundAlpha) {
            this.roundedImage = roundedImage;
            this.blurredBackground = blurredBackground;
            this.backgroundAlpha = backgroundAlpha;
        }
    }
}