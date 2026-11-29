package com.example.myapplication.utils;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.util.Log;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;
public class ScreenContentBounds {
    private static final String TAG = "ScreenContentBounds";
    private static final double MAX_CHROME_FRACTION = 0.35;
    private ScreenContentBounds(){
    }
    public static Rect getContentRect(Context context,int screenshotWidth, int screenshotHeight){
        int left = 0, top = 0, right = screenshotWidth, bottom = screenshotHeight;

        WindowManager windowManager = context.getSystemService(WindowManager.class);
        if(windowManager != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R){
            Log.i(TAG,"Android version >= 11, using windowInsets");
            try{
                WindowMetrics metrics = windowManager.getCurrentWindowMetrics();
                Insets insets = metrics.getWindowInsets().getInsets(
                        WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars() | WindowInsets.Type.displayCutout()
                );

                Rect bounds = metrics.getBounds();

                float scaleX = screenshotWidth/(float)Math.max(1,bounds.width());
                float scaleY = screenshotHeight/(float)Math.max(1,bounds.height());

                left = Math.round(insets.left*scaleX);
                top = Math.round(insets.top*scaleY);
                right = screenshotWidth - Math.round(insets.right*scaleX);
                bottom = screenshotHeight - Math.round(insets.bottom*scaleY);
            } catch(RuntimeException error){
                Log.w(TAG,"Could not read Window insets; keeping full screen", error);
            }
        }
        else{
            Log.i(TAG,"Android version < 11, using getResources");
            try{
                Resources resources = context.getResources();
                int statusBarId = resources.getIdentifier("status_bar_height","dimen","android");
                int navBarId = resources.getIdentifier("navigation_bar_height","dimen","android");
                if(statusBarId>0){
                    top =  resources.getDimensionPixelSize(statusBarId);
                }
                if(navBarId>0){
                    bottom = screenshotHeight - resources.getDimensionPixelSize(navBarId);
                }
            } catch(RuntimeException error){
                Log.w(TAG,"Could not read Window insets; keeping full screen", error);
            }
        }
        Rect content = new Rect(left,top,right,bottom);
        content.intersect(0,0,screenshotWidth,screenshotHeight);

        double chromeFraction = 1.0 - (content.width()*(double)content.height())/((double)screenshotWidth*screenshotHeight);

        if(content.isEmpty() || chromeFraction > MAX_CHROME_FRACTION){
            Log.w(TAG,"Content rect too small. Keeping full height");
            return new Rect(0,0,screenshotWidth,screenshotHeight);
        }
        return content;
    }
}
