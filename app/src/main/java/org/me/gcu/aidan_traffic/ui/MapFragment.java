package org.me.gcu.aidan_traffic.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import org.me.gcu.aidan_traffic.R;
import org.me.gcu.aidan_traffic.model.Situation;
import org.me.gcu.aidan_traffic.viewmodel.TrafficViewModel;

import java.util.List;

/**
 * Custom Scotland plot of filtered situations (no Google Maps API key required).
 * Allowed by the coursework brief; plots the same filtered set as the list/search.
 */
public class MapFragment extends Fragment {
    private TrafficViewModel viewModel;
    private MapPlotView mapPlot;
    private TextView hint;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(TrafficViewModel.class);
        hint = view.findViewById(R.id.mapHint);
        mapPlot = view.findViewById(R.id.mapPlot);

        hint.setText(R.string.map_shows_filtered);

        mapPlot.setOnMarkerClickListener(situation -> {
            viewModel.selectSituation(situation);
            mapPlot.setSelected(situation);
            hint.setText(situation.getShortTitle());
            Toast.makeText(requireContext(), situation.getShortTitle(), Toast.LENGTH_SHORT).show();
            if (getResources().getBoolean(R.bool.is_portrait)) {
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.listContainer, new DetailFragment())
                        .addToBackStack("detail")
                        .commit();
            }
        });

        viewModel.getVisibleSituations().observe(getViewLifecycleOwner(), this::renderMarkers);
        viewModel.getSelectedSituation().observe(getViewLifecycleOwner(), selected -> {
            if (mapPlot != null) {
                mapPlot.setSelected(selected);
            }
        });
    }

    private void renderMarkers(List<Situation> list) {
        if (mapPlot == null) {
            return;
        }
        mapPlot.setSituations(list);

        if (list == null || list.isEmpty()) {
            hint.setText("No situations in the current filter. Clear filters or Refresh.");
            return;
        }

        int plotted = 0;
        for (Situation s : list) {
            if (s != null && s.hasLocation()
                    && !Double.isNaN(s.getCentreLat())
                    && !Double.isNaN(s.getCentreLon())) {
                plotted++;
            }
        }

        if (plotted == 0) {
            hint.setText(list.size()
                    + " in filter, but none have map coordinates. Try Clear filters / Refresh.");
        } else {
            hint.setText(list.size() + " in filter, " + plotted
                    + " markers on Scotland plot. Tap a marker for details.");
        }
    }
}
