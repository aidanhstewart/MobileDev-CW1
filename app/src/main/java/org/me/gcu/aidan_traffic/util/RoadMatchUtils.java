package org.me.gcu.aidan_traffic.util;

import org.me.gcu.aidan_traffic.model.Situation;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Road-name matching that avoids false hits (e.g. query "M74" matching an "M73" item
 * just because the description mentions another road).
 */
public final class RoadMatchUtils {
    private static final Pattern ROAD_CODE = Pattern.compile(
            "\\b([AM]\\d+[A-Z]?(?:\\([A-Z]\\))?)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private RoadMatchUtils() {
    }

    public static boolean matches(Situation situation, String rawQuery) {
        if (rawQuery == null) {
            return true;
        }
        String query = normalize(rawQuery);
        if (query.isEmpty()) {
            return true;
        }

        String roadName = situation.getRoadName();
        if (roadName != null && !roadName.trim().isEmpty()) {
            return fieldMatchesRoadQuery(roadName, query);
        }

        // No parsed road name — fall back to labels/description with whole-code rules.
        return fieldMatchesRoadQuery(situation.getFromLabel(), query)
                || fieldMatchesRoadQuery(situation.getToLabel(), query)
                || fieldMatchesRoadQuery(situation.getDescription(), query);
    }

    private static boolean fieldMatchesRoadQuery(String field, String query) {
        if (field == null || field.isEmpty()) {
            return false;
        }

        Matcher matcher = ROAD_CODE.matcher(field);
        boolean sawCode = false;
        while (matcher.find()) {
            sawCode = true;
            if (codeMatches(normalize(matcher.group(1)), query)) {
                return true;
            }
        }

        // Free-text road label without a clear A/M code.
        return !sawCode && digitAwareContains(normalize(field), query);
    }

    /**
     * "m7" must not match "m73"; "m74" must not match "m740".
     */
    static boolean codeMatches(String code, String query) {
        if (code.equals(query)) {
            return true;
        }
        if (!code.startsWith(query) || query.isEmpty()) {
            return false;
        }
        char next = code.charAt(query.length());
        char lastQuery = query.charAt(query.length() - 1);
        // Block extending a numeric run: M7 vs M73, M74 vs M740
        return !(Character.isDigit(lastQuery) && Character.isDigit(next));
    }

    private static boolean digitAwareContains(String haystack, String query) {
        int index = haystack.indexOf(query);
        while (index >= 0) {
            boolean okStart = index == 0 || !Character.isLetterOrDigit(haystack.charAt(index - 1));
            int end = index + query.length();
            boolean okEnd = end >= haystack.length()
                    || !(Character.isDigit(query.charAt(query.length() - 1))
                    && Character.isDigit(haystack.charAt(end)));
            if (okStart && okEnd) {
                return true;
            }
            index = haystack.indexOf(query, index + 1);
        }
        return false;
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.UK).replace(" ", "");
    }
}
