package org.me.gcu.aidan_traffic.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.me.gcu.aidan_traffic.R;
import org.me.gcu.aidan_traffic.viewmodel.TrafficViewModel;

public class ListFragment extends Fragment {
    private TrafficViewModel viewModel;
    private SituationAdapter adapter;
    private TextView statusText;
    private ProgressBar progressBar;
    private boolean suppressSpinnerCallback = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(TrafficViewModel.class);

        statusText = view.findViewById(R.id.statusText);
        progressBar = view.findViewById(R.id.progressBar);
        RecyclerView recycler = view.findViewById(R.id.situationList);
        EditText roadSearch = view.findViewById(R.id.roadSearch);
        Spinner categorySpinner = view.findViewById(R.id.categorySpinner);
        Spinner distanceSpinner = view.findViewById(R.id.distanceSpinner);
        Button btnLegend = view.findViewById(R.id.btnLegend);
        Button btnClearFilters = view.findViewById(R.id.btnClearFilters);
        TextView acknowledgement = view.findViewById(R.id.acknowledgement);
        acknowledgement.setText(R.string.acknowledgement);

        adapter = new SituationAdapter(situation -> {
            viewModel.selectSituation(situation);
            if (getResources().getBoolean(R.bool.is_portrait)) {
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.listContainer, new DetailFragment())
                        .addToBackStack("detail")
                        .commit();
            }
        }, viewModel);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);
        recycler.setHasFixedSize(false);
        recycler.setNestedScrollingEnabled(true);
        recycler.setOverScrollMode(View.OVER_SCROLL_ALWAYS);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.category_filters, android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!suppressSpinnerCallback) {
                    viewModel.setCategorySpinnerIndex(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        ArrayAdapter<CharSequence> distanceAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.distance_filters, android.R.layout.simple_spinner_dropdown_item);
        distanceSpinner.setAdapter(distanceAdapter);
        distanceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!suppressSpinnerCallback) {
                    viewModel.setDistanceSpinnerIndex(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        roadSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String current = viewModel.getRoadQueryLive().getValue();
                if (current == null) {
                    current = "";
                }
                if (!current.equals(s.toString())) {
                    viewModel.setRoadQuery(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnLegend.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.listContainer, new LegendFragment())
                        .addToBackStack("legend")
                        .commit());

        btnClearFilters.setOnClickListener(v -> {
            viewModel.clearFilters();
            Toast.makeText(requireContext(), "Filters cleared", Toast.LENGTH_SHORT).show();
        });

        viewModel.getVisibleSituations().observe(getViewLifecycleOwner(), adapter::submit);
        viewModel.getStatusMessage().observe(getViewLifecycleOwner(), statusText::setText);
        viewModel.getLoading().observe(getViewLifecycleOwner(), loading ->
                progressBar.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), err -> {
            if (err != null && !err.isEmpty()) {
                statusText.setText(err);
            }
        });

        viewModel.getCategorySpinnerIndex().observe(getViewLifecycleOwner(), index -> {
            if (index != null && categorySpinner.getSelectedItemPosition() != index) {
                suppressSpinnerCallback = true;
                categorySpinner.setSelection(index);
                suppressSpinnerCallback = false;
            }
        });
        viewModel.getDistanceSpinnerIndex().observe(getViewLifecycleOwner(), index -> {
            if (index != null && distanceSpinner.getSelectedItemPosition() != index) {
                suppressSpinnerCallback = true;
                distanceSpinner.setSelection(index);
                suppressSpinnerCallback = false;
            }
        });
        viewModel.getRoadQueryLive().observe(getViewLifecycleOwner(), query -> {
            if (query != null && !query.equals(roadSearch.getText().toString())) {
                roadSearch.setText(query);
                roadSearch.setSelection(query.length());
            }
        });
    }
}
