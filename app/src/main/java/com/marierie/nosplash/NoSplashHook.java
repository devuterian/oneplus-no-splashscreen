package com.marierie.nosplash;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class NoSplashHook implements IXposedHookLoadPackage {
    private static final Set<String> TARGETS = new HashSet<>();
    private static final Map<String, String[]> FINISHES = new HashMap<>();

    static {
        TARGETS.add("com.skt.tmap.ku");
        TARGETS.add("com.nhn.android.nmap");
        TARGETS.add("com.sampleapp");

        FINISHES.put("com.sampleapp", new String[] {
                "com.baemin.curation.presentation.ui.component.fullscreen.storyad.StoryAdFullScreenActivity"
        });
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGETS.contains(lpparam.packageName)) return;

        if ("com.skt.tmap.ku".equals(lpparam.packageName)) {
            hookTmapSplash(lpparam);
        } else if ("com.nhn.android.nmap".equals(lpparam.packageName)) {
            hookNaverStartup(lpparam);
            hookNaverRotation(lpparam);
        }

        hookFinish(lpparam, "com.google.android.gms.ads.AdActivity");
        String[] finishes = FINISHES.get(lpparam.packageName);
        if (finishes != null) {
            for (String activity : finishes) hookFinish(lpparam, activity);
        }
        hookHideStartupImages(lpparam);
    }

    private static void hookTmapSplash(XC_LoadPackage.LoadPackageParam lpparam) {
        XposedHelpers.findAndHookMethod("com.skt.tmap.activity.TmapIntroActivity", lpparam.classLoader, "W", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                Object presenter = XposedHelpers.getObjectField(param.thisObject, "a0");
                if (presenter != null) XposedHelpers.callMethod(presenter, "j");
                param.setResult(null);
            }
        });
    }

    private static void hookFinish(XC_LoadPackage.LoadPackageParam lpparam, String activityClass) {
        try {
            XposedHelpers.findAndHookMethod(activityClass, lpparam.classLoader, "onCreate", Bundle.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    Activity activity = (Activity) param.thisObject;
                    activity.finish();
                    activity.overridePendingTransition(0, 0);
                    param.setResult(null);
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NoSplash: hook failed for " + lpparam.packageName + "/" + activityClass + ": " + t);
        }
    }

    private static void hookNaverStartup(XC_LoadPackage.LoadPackageParam lpparam) {
        XposedHelpers.findAndHookMethod("com.naver.map.MainActivity", lpparam.classLoader, "onCreate", Bundle.class, new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                Activity activity = (Activity) param.thisObject;
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                XposedHelpers.setStaticBooleanField(param.thisObject.getClass(), "S0", false);
            }
        });
    }

    private static void hookNaverRotation(XC_LoadPackage.LoadPackageParam lpparam) {
        XposedHelpers.findAndHookMethod(Settings.System.class, "putInt", ContentResolver.class, String.class, int.class, new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if ("accelerometer_rotation".equals(param.args[1]) && Integer.valueOf(1).equals(param.args[2])) param.setResult(true);
            }
        });
        XposedHelpers.findAndHookMethod(Settings.System.class, "putString", ContentResolver.class, String.class, String.class, new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if ("accelerometer_rotation".equals(param.args[1]) && "1".equals(param.args[2])) param.setResult(true);
            }
        });
        XposedHelpers.findAndHookMethod(Activity.class, "setRequestedOrientation", int.class, new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                Activity activity = (Activity) param.thisObject;
                if (!lpparam.packageName.equals(activity.getPackageName())) return;
                int orientation = (Integer) param.args[0];
                // ponytail: lock only sensor-like requests; add per-activity exceptions if navigation needs landscape.
                if (orientation == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        || orientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR
                        || orientation == ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
                        || orientation == ActivityInfo.SCREEN_ORIENTATION_USER
                        || orientation == ActivityInfo.SCREEN_ORIENTATION_FULL_USER) {
                    param.args[0] = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
                }
            }
        });
    }

    private static void hookHideStartupImages(XC_LoadPackage.LoadPackageParam lpparam) {
        XposedHelpers.findAndHookMethod(Activity.class, "onResume", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Activity activity = (Activity) param.thisObject;
                if (!lpparam.packageName.equals(activity.getPackageName())) return;
                for (long delay : new long[] { 0, 100, 300, 700, 1500, 3000 }) {
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        hideStartupImages(activity, lpparam.packageName);
                        if ("com.nhn.android.nmap".equals(lpparam.packageName)) forceAutoRotateOff(activity);
                    }, delay);
                }
            }
        });
    }

    private static void forceAutoRotateOff(Activity activity) {
        try {
            Settings.System.putInt(activity.getContentResolver(), "accelerometer_rotation", 0);
        } catch (Throwable t) {
            try {
                // ponytail: app lacks WRITE_SETTINGS on OOS; root shell is the smallest reliable fallback.
                Runtime.getRuntime().exec(new String[] { "su", "-c", "settings put system accelerometer_rotation 0" });
            } catch (Throwable rootError) {
                XposedBridge.log("NoSplash: failed to restore rotation lock: " + rootError);
            }
        }
    }

    private static void hideStartupImages(Activity activity, String packageName) {
        Window window = activity.getWindow();
        if (window == null) return;

        View root = window.getDecorView();
        int area = root.getWidth() * root.getHeight();
        if (area <= 0) return;
        // ponytail: Naver splash has weak resource names, so use a startup-size heuristic only for this package.
        int minArea = "com.nhn.android.nmap".equals(packageName) ? area / 10 : area / 3;
        hideLargeAdLikeViews(activity, root, minArea, "com.nhn.android.nmap".equals(packageName));
    }

    private static boolean hideLargeAdLikeViews(Activity activity, View view, int minArea, boolean hideUnnamedLargeImages) {
        if (view == null) return false;
        boolean hidden = false;

        if (view instanceof ImageView || view.getClass().getName().contains("PlayerView")) {
            String name = resourceName(activity, view.getId());
            int area = view.getWidth() * view.getHeight();
            if (area >= minArea && (hideUnnamedLargeImages || looksLikeAd(name))) {
                view.setVisibility(View.GONE);
                hidden = true;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                hidden |= hideLargeAdLikeViews(activity, group.getChildAt(i), minArea, hideUnnamedLargeImages);
            }
            // ponytail: startup heuristic only; use exact Naver resource IDs if this ever hides real UI.
            if (hidden && hideUnnamedLargeImages) view.setBackgroundColor(Color.TRANSPARENT);
        }
        return hidden;
    }

    private static boolean looksLikeAd(String name) {
        String s = name.toLowerCase();
        return s.contains("ad") || s.contains("splash") || s.contains("intro") || s.contains("story") || s.contains("promotion");
    }

    private static String resourceName(Activity activity, int id) {
        if (id == View.NO_ID) return "";
        try {
            return activity.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
            return "";
        }
    }
}
