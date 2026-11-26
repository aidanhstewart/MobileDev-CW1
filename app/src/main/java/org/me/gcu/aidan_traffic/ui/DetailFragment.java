package org.me.gcu.aidan_traffic.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import org.me.gcu.aidan_traffic.R;
import org.me.gcu.aidan_traffic.model.DelayLevel;
import org.me.gcu.aidan_traffic.model.Situation;
import org.me.gcu.aidan_traffic.util.IconHelper;
import org.me.gcu.aidan_traffic.viewmodel.TrafficViewModel;

public class DetailFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TrafficViewModel viewModel = new ViewModelProvider(requireActivity()).get(TrafficViewModel.class);

        ImageView icon = view.findViewById(R.id.detailIcon);
        TextView title = view.findViewById(R.id.detailTitle);
        TextView body = view.findViewById(R.id.detailBody);
        View delayBanner = view.findViewById(R.id.delayBanner);
        TextView delayText = view.findViewById(R.id.delayText);
        TextView empty = view.findViewById(R.id.detailEmpty);

        viewModel.getSelectedSituation().observe(getViewLifecycleOwner(), situation -> {
            if (situation == null) {
                empty.setVisibility(View.VISIBLE);
                title.setVisibility(View.GONE);
                body.setVisibility(View.GONE);
                icon.setVisibility(View.GONE);
                delayBanner.setVisibility(View.GONE);
                return;
            }
            empty.setVisibility(View.GONE);
            title.setVisibility(View.VISIBLE);
            body.setVisibility(View.VISIBLE);
            icon.setVisibility(View.VISIBLE);

            icon.setImageResource(IconHelper.iconFor(situation));
            title.setText(situation.getShortTitle());
            body.setText(buildDetails(situation));

            if (situation.getDelayLevel() == DelayLevel.LONG) {
                delayBanner.setVisibility(View.VISIBLE);
                delayBanner.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.delay_long_bg));
                delayText.setText("Long delays");
            } else if (situation.getDelayLevel() == DelayLevel.SHORT) {
                delayBanner.setVisibility(View.VISIBLE);
                delayBanner.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.delay_short_bg));
                delayText.setText("Short / moderate delays");
            } else {
                delayBanner.setVisibility(View.GONE);
            }
        });
    }

    private String buildDetails(Situation s) {
        StringBuilder sb = new StringBuilder();
        sb.append(nullToDash(s.getDescription())).append("\n\n");
        sb.append("Category: ").append(s.getCategory()).append('\n');
        sb.append("Record type: ").append(nullToDash(s.getRecordType())).append('\n');
        sb.append("Management / traffic type: ").append(nullToDash(s.getManagementType())).append('\n');
        sb.append("Road: ").append(nullToDash(s.getRoadName())).append('\n');
        sb.append("Direction: ").append(nullToDash(s.getDirection())).append('\n');
        sb.append("Probability: ").append(nullToDash(s.getProbability())).append('\n');
        sb.append("Validity: ").append(nullToDash(s.getValidityStatus())).append('\n');
        sb.append("Start: ").append(nullToDash(s.getStartTime())).append('\n');
        sb.append("End: ").append(nullToDash(s.getEndTime())).append('\n');
        sb.append("Impact: ").append(nullToDash(s.getImpactSummary())).append('\n');
        sb.append("Delays: ").append(nullToDash(s.getDelaysType())).append('\n');
        sb.append("From: ").append(nullToDash(s.getFromLabel()));
        if (!Double.isNaN(s.getFromLat())) {
            sb.append(" (").append(s.getFromLat()).append(", ").append(s.getFromLon()).append(')');
        }
        sb.append('\n');
        sb.append("To: ").append(nullToDash(s.getToLabel()));
        if (!Double.isNaN(s.getToLat())) {
            sb.append(" (").append(s.getToLat()).append(", ").append(s.getToLon()).append(')');
        }
        sb.append('\n');
        sb.append("ID: ").append(nullToDash(s.getId()));
        return sb.toString();
    }

    private String nullToDash(String value) {
        return value == null || value.isEmpty() ? "—" : value;
    }
}
