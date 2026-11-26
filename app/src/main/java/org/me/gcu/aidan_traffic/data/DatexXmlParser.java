package org.me.gcu.aidan_traffic.data;

import android.util.Log;

import org.me.gcu.aidan_traffic.model.Situation;
import org.me.gcu.aidan_traffic.model.SituationCategory;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/**
 * PullParser-based DATEX II SituationPublication parser.
 * Parses a complete XML String (not the network stream), as required by the coursework.
 */
public class DatexXmlParser {
    private static final String TAG = "DatexXmlParser";

    public List<Situation> parse(String xml, SituationCategory category)
            throws XmlPullParserException, IOException {
        List<Situation> situations = new ArrayList<>();
        if (xml == null || xml.trim().isEmpty()) {
            return situations;
        }

        int start = xml.indexOf("<?");
        if (start < 0) {
            start = xml.indexOf("<");
        }
        if (start > 0) {
            xml = xml.substring(start);
        }

        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        // false matches the coursework examples more reliably for local tag names
        factory.setNamespaceAware(false);
        XmlPullParser xpp = factory.newPullParser();
        xpp.setInput(new StringReader(xml));

        Situation current = null;
        boolean inSituationRecord = false;
        boolean inGeneralPublicComment = false;
        boolean inImpact = false;
        boolean inValidity = false;
        boolean inTo = false;
        boolean inFrom = false;
        boolean inIlc = false;
        boolean capturingValue = false;
        StringBuilder textBuffer = new StringBuilder();
        String pendingImpactKey = null;

        int eventType = xpp.getEventType();
        while (eventType != XmlPullParser.END_DOCUMENT) {
            String rawName = xpp.getName();
            String name = localName(rawName);

            if (eventType == XmlPullParser.START_TAG) {
                textBuffer.setLength(0);

                if ("situationRecord".equalsIgnoreCase(name)) {
                    current = new Situation();
                    current.setCategory(category);
                    inSituationRecord = true;
                    String typeAttr = readTypeAttribute(xpp);
                    current.setRecordType(typeAttr);
                    String idAttr = readNamedAttribute(xpp, "id");
                    if (idAttr != null) {
                        current.setId(idAttr);
                    }
                } else if (inSituationRecord && current != null) {
                    if ("generalPublicComment".equalsIgnoreCase(name)) {
                        inGeneralPublicComment = true;
                    } else if ("impact".equalsIgnoreCase(name)) {
                        inImpact = true;
                    } else if ("validity".equalsIgnoreCase(name)) {
                        inValidity = true;
                    } else if ("to".equalsIgnoreCase(name)) {
                        inTo = true;
                        inFrom = false;
                    } else if ("from".equalsIgnoreCase(name)) {
                        inFrom = true;
                        inTo = false;
                    } else if ("ilc".equalsIgnoreCase(name)) {
                        inIlc = true;
                    } else if ("value".equalsIgnoreCase(name)) {
                        capturingValue = true;
                    } else if (inImpact) {
                        pendingImpactKey = name;
                    }
                }
            } else if (eventType == XmlPullParser.TEXT || eventType == XmlPullParser.CDSECT) {
                if (current != null && inSituationRecord) {
                    textBuffer.append(xpp.getText());
                }
            } else if (eventType == XmlPullParser.END_TAG && current != null) {
                String text = textBuffer.toString().trim();

                if ("situationRecord".equalsIgnoreCase(name)) {
                    current.inferRoadNameIfMissing();
                    situations.add(current);
                    current = null;
                    inSituationRecord = false;
                    inGeneralPublicComment = false;
                    inImpact = false;
                    inValidity = false;
                    inTo = false;
                    inFrom = false;
                    inIlc = false;
                } else if ("generalPublicComment".equalsIgnoreCase(name)) {
                    inGeneralPublicComment = false;
                } else if ("impact".equalsIgnoreCase(name)) {
                    inImpact = false;
                    pendingImpactKey = null;
                } else if ("validity".equalsIgnoreCase(name)) {
                    inValidity = false;
                } else if ("to".equalsIgnoreCase(name)) {
                    inTo = false;
                } else if ("from".equalsIgnoreCase(name)) {
                    inFrom = false;
                } else if ("ilc".equalsIgnoreCase(name)) {
                    inIlc = false;
                } else if ("value".equalsIgnoreCase(name) && capturingValue) {
                    capturingValue = false;
                    if (inGeneralPublicComment && (current.getDescription() == null || current.getDescription().isEmpty())) {
                        current.setDescription(text);
                    } else if (inIlc && (current.getRoadName() == null || current.getRoadName().isEmpty())) {
                        current.setRoadName(text);
                    } else if (inTo && (current.getToLabel() == null || current.getToLabel().isEmpty())) {
                        current.setToLabel(text);
                    } else if (inFrom && (current.getFromLabel() == null || current.getFromLabel().isEmpty())) {
                        current.setFromLabel(text);
                    }
                } else if (!text.isEmpty()) {
                    applySimpleField(current, name, text, inValidity, inImpact, inTo, inFrom, pendingImpactKey);
                }

                textBuffer.setLength(0);
            }

            eventType = xpp.next();
        }

        Log.d(TAG, "Parsed " + situations.size() + " situations for " + category);
        return situations;
    }

    private void applySimpleField(Situation current, String name, String text,
                                  boolean inValidity, boolean inImpact,
                                  boolean inTo, boolean inFrom, String pendingImpactKey) {
        if ("probabilityOfOccurrence".equalsIgnoreCase(name)) {
            current.setProbability(text);
        } else if ("validityStatus".equalsIgnoreCase(name)) {
            current.setValidityStatus(text);
        } else if ("overallStartTime".equalsIgnoreCase(name)) {
            current.setStartTime(text);
        } else if ("overallEndTime".equalsIgnoreCase(name)) {
            current.setEndTime(text);
        } else if ("tpegDirection".equalsIgnoreCase(name)) {
            current.setDirection(text);
        } else if ("delaysType".equalsIgnoreCase(name)) {
            current.setDelaysType(text);
        } else if ("roadOrCarriagewayOrLaneManagementType".equalsIgnoreCase(name)
                || "abnormalTrafficType".equalsIgnoreCase(name)
                || "roadMaintenanceType".equalsIgnoreCase(name)) {
            current.setManagementType(text);
        } else if ("latitude".equalsIgnoreCase(name)) {
            double value = parseDouble(text);
            if (inTo) {
                current.setToLat(value);
            } else if (inFrom) {
                current.setFromLat(value);
            } else if (Double.isNaN(current.getFromLat())) {
                current.setFromLat(value);
            }
        } else if ("longitude".equalsIgnoreCase(name)) {
            double value = parseDouble(text);
            if (inTo) {
                current.setToLon(value);
            } else if (inFrom) {
                current.setFromLon(value);
            } else if (Double.isNaN(current.getFromLon())) {
                current.setFromLon(value);
            }
        } else if (inImpact && pendingImpactKey != null && pendingImpactKey.equalsIgnoreCase(name)) {
            String existing = current.getImpactSummary();
            String piece = name + ": " + text;
            current.setImpactSummary(existing == null || existing.isEmpty() ? piece : existing + "; " + piece);
        }
    }

    private double parseDouble(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }

    private String readTypeAttribute(XmlPullParser xpp) {
        // Coursework tip: attribute 0 is often xsi:type
        if (xpp.getAttributeCount() > 0) {
            String first = xpp.getAttributeValue(0);
            if (first != null && !first.isEmpty()) {
                return localName(first);
            }
        }
        for (int i = 0; i < xpp.getAttributeCount(); i++) {
            String attr = localName(xpp.getAttributeName(i));
            if ("type".equalsIgnoreCase(attr)) {
                return localName(xpp.getAttributeValue(i));
            }
        }
        return "Unknown";
    }

    private String readNamedAttribute(XmlPullParser xpp, String wanted) {
        for (int i = 0; i < xpp.getAttributeCount(); i++) {
            if (wanted.equalsIgnoreCase(localName(xpp.getAttributeName(i)))) {
                return xpp.getAttributeValue(i);
            }
        }
        return null;
    }

    private static String localName(String name) {
        if (name == null) {
            return "";
        }
        int colon = name.indexOf(':');
        if (colon >= 0 && colon < name.length() - 1) {
            return name.substring(colon + 1);
        }
        int hash = name.lastIndexOf('}');
        if (hash >= 0 && hash < name.length() - 1) {
            return name.substring(hash + 1);
        }
        return name;
    }
}
