package com.gathin.tvhome.m3;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The apps offered for the Live tab, by setup and by Launcher settings: the likely ones first, then the rest by name. */
final class LiveApps {
    final List<String> suggested = new ArrayList<>(), others = new ArrayList<>();

    LiveApps(Context c, Set<String> chosen) {
        PackageManager pm = c.getPackageManager();
        Set<String> tvInputApps = new LinkedHashSet<>();
        for (ResolveInfo ri : pm.queryIntentServices(new Intent("android.media.tv.TvInputService"), 0))
            tvInputApps.add(ri.serviceInfo.packageName);
        for (ResolveInfo ri : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) {
            String p = ri.activityInfo.packageName;
            if (p.equals(c.getPackageName()) || suggested.contains(p) || others.contains(p)) continue;
            if (M3Data.KNOWN_LIVE.contains(p) || tvInputApps.contains(p) || chosen.contains(p)) suggested.add(p);
            else others.add(p);
        }
        others.sort((a, b) -> M3Data.appLabel(c, a).compareToIgnoreCase(M3Data.appLabel(c, b)));
    }

    /** The chosen ones, in the order they are offered. */
    List<String> kept(Set<String> chosen) {
        List<String> kept = new ArrayList<>();
        for (String p : suggested) if (chosen.contains(p)) kept.add(p);
        for (String p : others) if (chosen.contains(p)) kept.add(p);
        return kept;
    }
}
