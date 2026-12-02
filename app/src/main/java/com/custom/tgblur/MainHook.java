package com.custom.tgblur;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.contains("telegram") && 
            !lpparam.packageName.contains("nekogram") && 
            !lpparam.packageName.contains("exteragram") &&
            !lpparam.packageName.contains("ayugram")) {
            return;
        }

        XposedHelpers.findAndHookMethod(
            "org.telegram.ui.ActionBar.ActionBar",
            lpparam.classLoader,
            "onLayout",
            boolean.class, int.class, int.class, int.class, int.class,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    View actionBar = (View) param.thisObject;
                    applyProgressiveBlur(actionBar, true);
                }
            }
        );

        XposedHelpers.findAndHookMethod(
            "org.telegram.ui.Components.ChatActivityEnterView",
            lpparam.classLoader,
            "onLayout",
            boolean.class, int.class, int.class, int.class, int.class,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    View bottomBar = (View) param.thisObject;
                    applyProgressiveBlur(bottomBar, false);
                }
            }
        );
    }

    private void applyProgressiveBlur(View targetView, boolean isTopBar) {
        if (targetView == null) return;

        GradientDrawable.Orientation orientation = isTopBar 
            ? GradientDrawable.Orientation.TOP_BOTTOM 
            : GradientDrawable.Orientation.BOTTOM_TOP;

        GradientDrawable gradient = new GradientDrawable(
            orientation,
            new int[]{
                Color.parseColor("#CC141414"),
                Color.parseColor("#80141414"),
                Color.parseColor("#00141414")
            }
        );

        targetView.setBackground(gradient);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                View parent = (View) targetView.getParent();
                if (parent instanceof ViewGroup) {
                    targetView.setElevation(0f);
                }
            } catch (Throwable ignored) {}
        }
    }
}
