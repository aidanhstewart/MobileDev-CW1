package org.me.gcu.aidan_traffic.util;

import org.me.gcu.aidan_traffic.R;
import org.me.gcu.aidan_traffic.model.DelayLevel;
import org.me.gcu.aidan_traffic.model.Situation;
import org.me.gcu.aidan_traffic.model.SituationCategory;

/**
 * Maps a situation to one of several type icons.
 * Icons are original vector drawables created for this coursework (no third-party licence needed).
 */
public final class IconHelper {
    private IconHelper() {
    }

    public static int iconFor(Situation situation) {
        if (situation == null) {
            return R.drawable.ic_unknown;
        }

        String management = situation.getManagementType() == null
                ? "" : situation.getManagementType().toLowerCase();
        String recordType = situation.getRecordType() == null
                ? "" : situation.getRecordType().toLowerCase();

        if (management.contains("closed") || management.contains("roadclosed")) {
            return R.drawable.ic_road_closed;
        }
        if (management.contains("queuing") || recordType.contains("abnormal")) {
            return R.drawable.ic_queuing;
        }
        if (management.contains("lane") || management.contains("carriageway")) {
            return R.drawable.ic_lanes;
        }
        if (situation.getCategory() == SituationCategory.ROADWORKS) {
            if (situation.getDelayLevel() == DelayLevel.LONG) {
                return R.drawable.ic_long_delays;
            }
            if (situation.getDelayLevel() == DelayLevel.SHORT) {
                return R.drawable.ic_short_delays;
            }
            return R.drawable.ic_roadworks;
        }
        if (recordType.contains("maintenance") || management.contains("roadworks")) {
            return R.drawable.ic_roadworks;
        }
        return R.drawable.ic_incident;
    }
}
