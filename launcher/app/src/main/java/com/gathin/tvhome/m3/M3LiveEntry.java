package com.gathin.tvhome.m3;

import android.content.Context;
import android.content.Intent;
import com.gathin.tvhome.R;
import com.fenyx.jtv.LiveDestination;
import java.util.ArrayList;
import java.util.List;

/** Entry points into the channel browser/player bundled inside this APK. No external app required. */
final class M3LiveEntry {
    private M3LiveEntry() { }

    static List<M3Data.Item> items(Context context) {
        List<M3Data.Item> items = new ArrayList<>();
        items.add(item(context, "All channels", "Browse your channels and keep watching as you explore.", LiveDestination.CHANNELS, R.drawable.m3_ic_live));
        items.add(item(context, "Programme guide", "See what's on now and next, and available replays.", LiveDestination.GUIDE, R.drawable.m3_ic_live));
        items.add(item(context, "Search channels", "Find a channel or programme using your remote.", LiveDestination.SEARCH, R.drawable.m3_ic_search));
        items.add(item(context, "Favourites", "Your favourite channels, in your order.", LiveDestination.FAVOURITES, R.drawable.m3_ic_live));
        return items;
    }

    private static M3Data.Item item(Context context, String title, String description, LiveDestination destination, int icon) {
        M3Data.Item item = new M3Data.Item();
        item.title = title;
        item.subtitle = "Built-in Live TV";
        item.meta = "LIVE TV";
        item.description = description;
        item.icon = context.getDrawable(icon);
        item.intent = new Intent(context, com.fenyx.jtv.MainActivity.class)
                .putExtra(LiveDestination.EXTRA, destination.getKey());
        item.play = item.intent;
        item.playLabel = "Open";
        return item;
    }
}
