package org.me.gcu.aidan_traffic;

//
// Name                 Aidan (rename to Surname_GivenName_StudentID before submission)
// Student ID           _________________
// Programme of Study   Mobile Platform Development
//

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.me.gcu.aidan_traffic.ui.DetailFragment;
import org.me.gcu.aidan_traffic.ui.LegendFragment;
import org.me.gcu.aidan_traffic.ui.ListFragment;
import org.me.gcu.aidan_traffic.ui.MapFragment;
import org.me.gcu.aidan_traffic.util.GeoUtils;
import org.me.gcu.aidan_traffic.viewmodel.TrafficViewModel;

/**
 * Single-Activity host. Fragments + shared ViewModel = MVVM architecture.
 */
public class MainActivity extends AppCompatActivity {
    private static final int LOCATION_REQUEST = 42;

    private TrafficViewModel viewModel;
    private FusedLocationProviderClient fusedLocationClient;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }

        viewModel = new ViewModelProvider(this).get(TrafficViewModel.class);
        viewModel.setReferenceLocation(GeoUtils.DEFAULT_LAT, GeoUtils.DEFAULT_LON);

        try {
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
            requestCoarseLocation();
        } catch (Exception e) {
            // Emulator without Play Services: keep Glasgow default
            viewModel.setReferenceLocation(GeoUtils.DEFAULT_LAT, GeoUtils.DEFAULT_LON);
        }

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(this::onNavItemSelected);

        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            boolean canUp = getSupportFragmentManager().getBackStackEntryCount() > 0;
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(canUp);
            }
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.listContainer, new ListFragment())
                    .commit();
            ensureLandscapeDetailPane();
            bottomNav.setSelectedItemId(R.id.nav_list);
            viewModel.startAutoUpdates();
        } else {
            ensureLandscapeDetailPane();
            viewModel.startAutoUpdates();
        }
    }

    private void ensureLandscapeDetailPane() {
        if (!getResources().getBoolean(R.bool.is_portrait)
                && findViewById(R.id.detailContainer) != null) {
            Fragment existing = getSupportFragmentManager().findFragmentById(R.id.detailContainer);
            if (!(existing instanceof DetailFragment)) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.detailContainer, new DetailFragment())
                        .commit();
            }
        }
    }

    private boolean onNavItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_list) {
            showList();
            return true;
        }
        if (id == R.id.nav_map) {
            showMap();
            return true;
        }
        if (id == R.id.nav_refresh) {
            viewModel.refreshNow();
            Toast.makeText(this, "Refreshing traffic data…", Toast.LENGTH_SHORT).show();
            return false;
        }
        return false;
    }

    private void showList() {
        getSupportFragmentManager().popBackStack(null,
                androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        swapPrimary(new ListFragment());
        ensureLandscapeDetailPane();
    }

    private void showMap() {
        getSupportFragmentManager().popBackStack(null,
                androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        swapPrimary(new MapFragment());
        ensureLandscapeDetailPane();
    }

    private void swapPrimary(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.listContainer, fragment)
                .commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        if (id == R.id.action_refresh) {
            viewModel.refreshNow();
            Toast.makeText(this, "Refreshing traffic data…", Toast.LENGTH_SHORT).show();
            return true;
        }
        if (id == R.id.action_clear_filters) {
            viewModel.clearFilters();
            Toast.makeText(this, "Filters cleared", Toast.LENGTH_SHORT).show();
            return true;
        }
        if (id == R.id.action_legend) {
            getSupportFragmentManager().popBackStack(null,
                    androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.listContainer, new LegendFragment())
                    .addToBackStack("legend")
                    .commit();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void requestCoarseLocation() {
        if (fusedLocationClient == null) {
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_REQUEST
            );
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null
                    && GeoUtils.isPlausibleUkLocation(location.getLatitude(), location.getLongitude())) {
                viewModel.setReferenceLocation(location.getLatitude(), location.getLongitude());
            } else {
                // Keep Glasgow default (common on emulators with a US/null last location).
                viewModel.setReferenceLocation(GeoUtils.DEFAULT_LAT, GeoUtils.DEFAULT_LON);
            }
        }).addOnFailureListener(e ->
                viewModel.setReferenceLocation(GeoUtils.DEFAULT_LAT, GeoUtils.DEFAULT_LON));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            requestCoarseLocation();
        }
    }
}
