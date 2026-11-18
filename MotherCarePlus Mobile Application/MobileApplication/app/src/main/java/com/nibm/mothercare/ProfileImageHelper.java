package com.nibm.mothercare;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Base64;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Shared helper for decoding, encoding, and rendering Base64/URL profile avatars.
 */
public final class ProfileImageHelper {

    public static final int AVATAR_OUTPUT_PX = 512;
    private static final int JPEG_QUALITY = 82;

    private ProfileImageHelper() {
    }

    /**
     * Decodes an image Uri with EXIF rotation applied, downsampled so the longest edge is at most maxDimensionPx.
     */
    public static Bitmap decodeOrientedBitmap(Context context, Uri uri, int maxDimensionPx) {
        if (context == null || uri == null) {
            return null;
        }
        ContentResolver resolver = context.getContentResolver();
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = resolver.openInputStream(uri)) {
                if (in == null) return null;
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }

            BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
            decodeOpts.inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimensionPx);
            Bitmap decoded;
            try (InputStream in = resolver.openInputStream(uri)) {
                if (in == null) return null;
                decoded = BitmapFactory.decodeStream(in, null, decodeOpts);
            }
            if (decoded == null) {
                return null;
            }

            int rotation = readExifRotation(resolver, uri);
            Bitmap rotated = rotateIfNeeded(decoded, rotation);
            if (rotated != decoded) {
                decoded.recycle();
            }

            Bitmap scaled = scaleDownIfNeeded(rotated, maxDimensionPx);
            if (scaled != rotated) {
                rotated.recycle();
            }
            return scaled;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Encodes a JPEG/PNG file on disk into a Base64 JPEG data URL.
     */
    public static String encodeFileToDataUrl(String filePath) {
        if (!hasText(filePath)) {
            return null;
        }
        File file = new File(filePath);
        if (!file.exists()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            Bitmap bmp = BitmapFactory.decodeStream(fis);
            if (bmp == null) {
                return null;
            }
            Bitmap scaled = scaleDownIfNeeded(bmp, AVATAR_OUTPUT_PX);
            if (scaled != bmp) {
                bmp.recycle();
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, baos);
            scaled.recycle();
            String base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
            return "data:image/jpeg;base64," + base64;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Loads a Base64 data URL or HTTP/relative image URL into an avatar ImageView,
     * falling back to the default tinted person icon when empty or unreadable.
     */
    public static void loadIntoAvatar(ImageView imageView, int defaultPaddingDp, String imageDataOrUrl) {
        if (imageView == null) {
            return;
        }
        resetDefaultAvatar(imageView, defaultPaddingDp);
        if (!hasText(imageDataOrUrl)) {
            return;
        }

        String trimmed = imageDataOrUrl.trim();
        imageView.setTag(trimmed);

        if (trimmed.startsWith("data:image/")) {
            int commaIdx = trimmed.indexOf(',');
            if (commaIdx > 0 && commaIdx + 1 < trimmed.length()) {
                try {
                    byte[] decoded = Base64.decode(trimmed.substring(commaIdx + 1), Base64.DEFAULT);
                    Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                    if (bmp != null) {
                        applyLoadedAvatar(imageView, bmp);
                    }
                } catch (Exception ignored) {
                    resetDefaultAvatar(imageView, defaultPaddingDp);
                }
            }
            return;
        }

        String imageUrl;
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            imageUrl = trimmed;
        } else {
            String base = RetrofitClient.getBaseUrl();
            String path = trimmed.startsWith("/") ? trimmed.substring(1) : trimmed;
            imageUrl = base + path;
        }

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(imageUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                String token = SessionManager.getToken();
                if (hasText(token) && imageUrl.startsWith(RetrofitClient.getBaseUrl())) {
                    conn.setRequestProperty("Authorization", "Bearer " + token);
                }
                int code = conn.getResponseCode();
                if (code >= 200 && code < 300) {
                    try (InputStream in = conn.getInputStream()) {
                        Bitmap bmp = BitmapFactory.decodeStream(in);
                        if (bmp != null) {
                            imageView.post(() -> {
                                if (trimmed.equals(imageView.getTag())) {
                                    applyLoadedAvatar(imageView, bmp);
                                }
                            });
                        }
                    }
                }
            } catch (Exception ignored) {
                // Keep default avatar if remote image cannot be fetched
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }

    public static void resetDefaultAvatar(ImageView imageView, int defaultPaddingDp) {
        if (imageView == null) return;
        imageView.setTag(null);
        int pad = Math.round(defaultPaddingDp * imageView.getResources().getDisplayMetrics().density);
        imageView.setPadding(pad, pad, pad, pad);
        imageView.setImageResource(R.drawable.ic_person);
        imageView.setColorFilter(0xFF985AB5);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
    }

    private static void applyLoadedAvatar(ImageView imageView, Bitmap bmp) {
        imageView.setPadding(0, 0, 0, 0);
        imageView.setImageTintList(null);
        imageView.clearColorFilter();
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setImageBitmap(bmp);
    }

    private static int calculateInSampleSize(int width, int height, int maxDim) {
        int inSampleSize = 1;
        int maxSide = Math.max(width, height);
        while ((maxSide / inSampleSize) > maxDim * 2) {
            inSampleSize *= 2;
        }
        return inSampleSize;
    }

    private static int readExifRotation(ContentResolver resolver, Uri uri) {
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) return 0;
            ExifInterface exif = new ExifInterface(in);
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    return 90;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    return 180;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    return 270;
                default:
                    return 0;
            }
        } catch (Exception e) {
            return 0;
        }
    }

    private static Bitmap rotateIfNeeded(Bitmap bitmap, int degrees) {
        if (degrees == 0) {
            return bitmap;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    private static Bitmap scaleDownIfNeeded(Bitmap bitmap, int maxDim) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width <= maxDim && height <= maxDim) {
            return bitmap;
        }
        float ratio = Math.min((float) maxDim / width, (float) maxDim / height);
        int newW = Math.max(1, Math.round(width * ratio));
        int newH = Math.max(1, Math.round(height * ratio));
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true);
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty() && !"null".equalsIgnoreCase(value.trim());
    }
}
