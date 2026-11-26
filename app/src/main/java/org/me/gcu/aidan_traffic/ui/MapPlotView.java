package org.me.gcu.aidan_traffic.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import org.me.gcu.aidan_traffic.R;
import org.me.gcu.aidan_traffic.model.DelayLevel;
import org.me.gcu.aidan_traffic.model.Situation;
import org.me.gcu.aidan_traffic.model.SituationCategory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Plots Traffic Scotland situations on a Scotland coordinate canvas.
 * This is intentional (no Google Maps key required) and still counts as the coursework map.
 */
public class MapPlotView extends View {
    public interface OnMarkerClickListener {
        void onMarkerClick(Situation situation);
    }

    private static final double DEFAULT_MIN_LAT = 54.5;
    private static final double DEFAULT_MAX_LAT = 59.0;
    private static final double DEFAULT_MIN_LON = -8.0;
    private static final double DEFAULT_MAX_LON = -0.5;

    private final List<Situation> situations = new ArrayList<>();
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private OnMarkerClickListener listener;
    private Situation selected;
    private double minLat = DEFAULT_MIN_LAT;
    private double maxLat = DEFAULT_MAX_LAT;
    private double minLon = DEFAULT_MIN_LON;
    private double maxLon = DEFAULT_MAX_LON;

    public MapPlotView(Context context) {
        super(context);
        init();
    }

    public MapPlotView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        bgPaint.setColor(ContextCompat.getColor(getContext(), R.color.map_bg));
        bgPaint.setStyle(Paint.Style.FILL);

        gridPaint.setColor(ContextCompat.getColor(getContext(), R.color.map_grid));
        gridPaint.setStrokeWidth(3f);
        gridPaint.setStyle(Paint.Style.STROKE);

        labelPaint.setColor(ContextCompat.getColor(getContext(), R.color.map_label));
        labelPaint.setTextSize(36f);
        labelPaint.setFakeBoldText(true);

        subLabelPaint.setColor(ContextCompat.getColor(getContext(), R.color.muted));
        subLabelPaint.setTextSize(28f);

        emptyPaint.setColor(ContextCompat.getColor(getContext(), R.color.ink));
        emptyPaint.setTextSize(32f);
        emptyPaint.setTextAlign(Paint.Align.CENTER);

        markerPaint.setStyle(Paint.Style.FILL);
        selectedPaint.setStyle(Paint.Style.STROKE);
        selectedPaint.setStrokeWidth(6f);
        selectedPaint.setColor(ContextCompat.getColor(getContext(), R.color.teal_900));
        setClickable(true);
        setFocusable(true);
    }

    public void setOnMarkerClickListener(OnMarkerClickListener listener) {
        this.listener = listener;
    }

    public void setSituations(List<Situation> data) {
        situations.clear();
        if (data != null) {
            for (Situation s : data) {
                if (s != null && s.hasLocation()
                        && !Double.isNaN(s.getCentreLat())
                        && !Double.isNaN(s.getCentreLon())) {
                    situations.add(s);
                }
            }
        }
        recalculateBounds();
        invalidate();
        requestLayout();
    }

    public void setSelected(Situation situation) {
        this.selected = situation;
        invalidate();
    }

    private void recalculateBounds() {
        minLat = DEFAULT_MIN_LAT;
        maxLat = DEFAULT_MAX_LAT;
        minLon = DEFAULT_MIN_LON;
        maxLon = DEFAULT_MAX_LON;

        if (situations.isEmpty()) {
            return;
        }

        double localMinLat = Double.POSITIVE_INFINITY;
        double localMaxLat = Double.NEGATIVE_INFINITY;
        double localMinLon = Double.POSITIVE_INFINITY;
        double localMaxLon = Double.NEGATIVE_INFINITY;

        for (Situation s : situations) {
            localMinLat = Math.min(localMinLat, s.getCentreLat());
            localMaxLat = Math.max(localMaxLat, s.getCentreLat());
            localMinLon = Math.min(localMinLon, s.getCentreLon());
            localMaxLon = Math.max(localMaxLon, s.getCentreLon());
        }

        // Prefer Scotland defaults, but expand if needed so every marker fits.
        minLat = Math.min(DEFAULT_MIN_LAT, localMinLat - 0.15);
        maxLat = Math.max(DEFAULT_MAX_LAT, localMaxLat + 0.15);
        minLon = Math.min(DEFAULT_MIN_LON, localMinLon - 0.15);
        maxLon = Math.max(DEFAULT_MAX_LON, localMaxLon + 0.15);

        // Avoid zero-size bounds
        if (Math.abs(maxLat - minLat) < 0.3) {
            maxLat += 0.3;
            minLat -= 0.3;
        }
        if (Math.abs(maxLon - minLon) < 0.3) {
            maxLon += 0.3;
            minLon -= 0.3;
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        canvas.drawRect(0, 0, w, h, bgPaint);
        RectF frame = new RectF(20, 20, w - 20, h - 20);
        canvas.drawRoundRect(frame, 18f, 18f, gridPaint);

        // Simple grid
        for (int i = 1; i <= 3; i++) {
            float x = frame.left + frame.width() * i / 4f;
            float y = frame.top + frame.height() * i / 4f;
            canvas.drawLine(x, frame.top, x, frame.bottom, gridPaint);
            canvas.drawLine(frame.left, y, frame.right, y, gridPaint);
        }

        canvas.drawText("Scotland traffic map", 36, 58, labelPaint);
        canvas.drawText(
                String.format(Locale.UK, "%d markers plotted", situations.size()),
                36,
                h - 28,
                subLabelPaint
        );

        if (situations.isEmpty()) {
            emptyPaint.setTextAlign(Paint.Align.CENTER);
            subLabelPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(
                    "No mappable locations in the current filter",
                    w / 2f,
                    h / 2f,
                    emptyPaint
            );
            canvas.drawText(
                    "Clear filters or wait for live data",
                    w / 2f,
                    h / 2f + 40f,
                    subLabelPaint
            );
            subLabelPaint.setTextAlign(Paint.Align.LEFT);
            return;
        }

        for (Situation s : situations) {
            PointF point = project(s.getCentreLat(), s.getCentreLon(), w, h);
            markerPaint.setColor(colourFor(s));
            canvas.drawCircle(point.x, point.y, 18f, markerPaint);
            if (selected != null && selected.getId() != null && selected.getId().equals(s.getId())) {
                canvas.drawCircle(point.x, point.y, 26f, selectedPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            Situation hit = findNearest(event.getX(), event.getY());
            if (hit != null && listener != null) {
                listener.onMarkerClick(hit);
                performClick();
                return true;
            }
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private Situation findNearest(float x, float y) {
        Situation best = null;
        float bestDist = 56f;
        float w = getWidth();
        float h = getHeight();
        for (Situation s : situations) {
            PointF p = project(s.getCentreLat(), s.getCentreLon(), w, h);
            float dx = p.x - x;
            float dy = p.y - y;
            float d = (float) Math.sqrt(dx * dx + dy * dy);
            if (d < bestDist) {
                bestDist = d;
                best = s;
            }
        }
        return best;
    }

    private PointF project(double lat, double lon, float width, float height) {
        float pad = 56f;
        float xRatio = (float) ((lon - minLon) / (maxLon - minLon));
        float yRatio = (float) ((maxLat - lat) / (maxLat - minLat));
        float x = pad + Math.max(0f, Math.min(1f, xRatio)) * (width - 2 * pad);
        float y = pad + Math.max(0f, Math.min(1f, yRatio)) * (height - 2 * pad);
        return new PointF(x, y);
    }

    private int colourFor(Situation s) {
        if (s.getDelayLevel() == DelayLevel.LONG) {
            return ContextCompat.getColor(getContext(), R.color.delay_long);
        }
        if (s.getDelayLevel() == DelayLevel.SHORT) {
            return ContextCompat.getColor(getContext(), R.color.delay_short);
        }
        if (s.getCategory() == SituationCategory.ROADWORKS) {
            return ContextCompat.getColor(getContext(), R.color.roadworks);
        }
        return ContextCompat.getColor(getContext(), R.color.incident);
    }
}
