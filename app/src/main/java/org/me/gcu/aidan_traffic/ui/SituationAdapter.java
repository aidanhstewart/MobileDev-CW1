package org.me.gcu.aidan_traffic.ui;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.me.gcu.aidan_traffic.R;
import org.me.gcu.aidan_traffic.model.DelayLevel;
import org.me.gcu.aidan_traffic.model.Situation;
import org.me.gcu.aidan_traffic.model.SituationCategory;
import org.me.gcu.aidan_traffic.util.IconHelper;
import org.me.gcu.aidan_traffic.viewmodel.TrafficViewModel;

import java.util.ArrayList;
import java.util.List;

public class SituationAdapter extends RecyclerView.Adapter<SituationAdapter.Holder> {

    public interface OnSituationClickListener {
        void onSituationClick(Situation situation);
    }

    private final List<Situation> items = new ArrayList<>();
    private final OnSituationClickListener listener;
    private final TrafficViewModel viewModel;

    public SituationAdapter(OnSituationClickListener listener, TrafficViewModel viewModel) {
        this.listener = listener;
        this.viewModel = viewModel;
    }

    public void submit(List<Situation> situations) {
        items.clear();
        if (situations != null) {
            items.addAll(situations);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_situation, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Situation situation = items.get(position);

        String categoryLabel = situation.getCategory() == SituationCategory.ROADWORKS
                ? "Roadworks" : "Incident";
        holder.typeText.setText(categoryLabel + " · " + situation.getDisplayType());

        String road = situation.getRoadName() == null ? "Road unknown" : situation.getRoadName();
        String distance = viewModel.formatDistanceLabel(situation);
        holder.roadText.setText(distance == null ? road : road + " · " + distance);

        holder.commentText.setText(situation.getDescription() == null
                ? "No public comment available" : situation.getDescription());
        holder.icon.setImageResource(IconHelper.iconFor(situation));

        int bg = Color.TRANSPARENT;
        if (situation.getDelayLevel() == DelayLevel.LONG) {
            bg = ContextCompat.getColor(holder.itemView.getContext(), R.color.delay_long_bg);
        } else if (situation.getDelayLevel() == DelayLevel.SHORT) {
            bg = ContextCompat.getColor(holder.itemView.getContext(), R.color.delay_short_bg);
        } else if (situation.getCategory() != null) {
            bg = ContextCompat.getColor(holder.itemView.getContext(), R.color.row_default_bg);
        }
        holder.itemView.setBackgroundColor(bg);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSituationClick(situation);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView typeText;
        final TextView roadText;
        final TextView commentText;

        Holder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.itemIcon);
            typeText = itemView.findViewById(R.id.itemType);
            roadText = itemView.findViewById(R.id.itemRoad);
            commentText = itemView.findViewById(R.id.itemComment);
        }
    }
}
