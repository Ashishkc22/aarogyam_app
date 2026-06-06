package com.aarogyam7r.test.helpers;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ImageCompressor {

    public static void compressImage(File inputFile, String name, final OnCompressionListener listener) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(inputFile.getAbsolutePath(), options);

            // Calculate the sample size to scale down the image
            options.inSampleSize = calculateInSampleSize(options, 1280, 1280); // Adjust the dimensions as per your requirement

            options.inJustDecodeBounds = false;
            Bitmap bitmap = BitmapFactory.decodeFile(inputFile.getAbsolutePath(), options);

            // Compress the bitmap
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 30, byteArrayOutputStream);
            byte[] bitmapData = byteArrayOutputStream.toByteArray();

            // Create a new file to store the compressed image
            File compressedImageFile = new File(inputFile.getParent(), name);
            FileOutputStream fos = new FileOutputStream(compressedImageFile);
            fos.write(bitmapData);
            fos.flush();
            fos.close();

            listener.onCompressionComplete(compressedImageFile);
        } catch (IOException e) {
            listener.onCompressionFailed(e.getMessage());
        }
    }

    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }

    public interface OnCompressionListener {
        void onCompressionComplete(File file);

        void onCompressionFailed(String error);
    }
}