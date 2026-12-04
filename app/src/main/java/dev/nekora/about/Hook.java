package dev.nekora.about;

import android.content.res.Configuration;
import android.view.View;
import android.widget.ImageView;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Runs only inside com.android.settings. Changes what the My Phone screen shows
 * (XOS/itelOS/HiOS -> Nekora OS). Nothing on disk is modified.
 */
public class Hook implements IXposedHookLoadPackage {
    private static final String PKG = "com.android.settings";
    private static final String NAME = "Nekora OS";
    private static final String OSVC = "com.transsion.aboutphone.OsVersionController";
    private static final String DIP = "com.transsion.aboutphone.TranDeviceInfoPreference";
    private static final String LOGO_ID = "tran_iv_os_brand";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!PKG.equals(lpparam.packageName)) return;
        final ClassLoader cl = lpparam.classLoader;

        // Row title: "XOS version" / "itelOS version"
        try {
            XposedHelpers.findAndHookMethod(OSVC, cl, "getTitle", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object r = param.getResult();
                    if (r instanceof String) {
                        param.setResult(((String) r).replaceAll("(?i)(itelOS|HiOS|XOS)", NAME));
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NekoraAbout: getTitle hook failed: " + t);
        }

        // Row value: "XOS V13.0.0 (OS13.0-...)"
        try {
            XposedHelpers.findAndHookMethod(OSVC, cl, "getSummary", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object r = param.getResult();
                    if (r instanceof String) {
                        param.setResult(((String) r).replaceFirst("(?i)^(XOS|itel|HiOS)\\s+", NAME + " "));
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NekoraAbout: getSummary hook failed: " + t);
        }

        // Big logo at the top of My Phone
        try {
            XposedHelpers.findAndHookMethod(DIP, cl, "onBindViewHolder",
                    "androidx.preference.PreferenceViewHolder", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object holder = param.args[0];
                        View root = (View) holder.getClass().getField("itemView").get(holder);
                        int n = replaceImages(root);
                        XposedBridge.log("NekoraAbout: replaced " + n + " logo image(s)");
                    } catch (Throwable t) {
                        XposedBridge.log("NekoraAbout: logo hook error: " + t);
                    }
                }
            });
        } catch (Throwable t) {
            XposedBridge.log("NekoraAbout: onBindViewHolder hook failed: " + t);
        }
    }

    /** Replaces only the OS brand logo (id tran_iv_os_brand), not the grid icons. */
    private static int replaceImages(View root) {
        int id = root.getResources().getIdentifier(LOGO_ID, "id", root.getContext().getPackageName());
        if (id == 0) return 0;
        View v = root.findViewById(id);
        if (!(v instanceof ImageView)) return 0;
        ImageView iv = (ImageView) v;
        int mode = iv.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean night = mode == Configuration.UI_MODE_NIGHT_YES;
        iv.setImageTintList(null);
        iv.clearColorFilter();
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setImageDrawable(new NekoraLogoDrawable(NAME, night));
        return 1;
    }
}
