package com.example.blooddoner;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.view.GravityCompat;
import androidx.core.view.WindowCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Integrated Dashboard featuring Navigation Drawer, Options Menu, TabLayout + ViewPager2,
 * live SQLite statistics, Emergency hero card, and Donor/Request/History RecyclerView tabs.
 */
public class DashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private SessionManager session;
    private BloodDonorDbHelper dbHelper;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;
    private TextView tvGreeting, tvStatDonors, tvStatRequests, tvStatHistory;
    private FloatingActionButton fabAddDonor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        session = new SessionManager(this);
        dbHelper = BloodDonorDbHelper.getInstance(this);
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_dashboard);
        SessionManager.applySystemBarInsets(findViewById(R.id.main));

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        toolbar.setNavigationOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START));

        navigationView.setNavigationItemSelectedListener(this);
        updateDrawerHeader();

        tvGreeting = findViewById(R.id.tvDashGreeting);
        tvStatDonors = findViewById(R.id.tvStatDonors);
        tvStatRequests = findViewById(R.id.tvStatRequests);
        tvStatHistory = findViewById(R.id.tvStatHistory);
        updateGreeting();
        updateStatsFromDatabase();

        FrameLayout btnProfileIcon = findViewById(R.id.btnProfileIcon);
        ConstraintLayout cardEmergencyHero = findViewById(R.id.cardEmergencyHero);
        btnProfileIcon.setOnClickListener(v -> openProfile());
        cardEmergencyHero.setOnClickListener(v -> openEmergencyDetails());

        // TabLayout + ViewPager2 (Donors / Blood Requests / History)
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        fabAddDonor = findViewById(R.id.fabAddDonor);

        DashboardPagerAdapter pagerAdapter = new DashboardPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(2);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position == DashboardPagerAdapter.TAB_DONORS) {
                tab.setText("Donors");
            } else if (position == DashboardPagerAdapter.TAB_REQUESTS) {
                tab.setText("Blood Requests");
            } else {
                tab.setText("History");
            }
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                fabAddDonor.setVisibility(position == DashboardPagerAdapter.TAB_DONORS ? View.VISIBLE : View.GONE);
            }
        });

        fabAddDonor.setOnClickListener(v -> openAddDonorDialog());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateGreeting();
        updateDrawerHeader();
        updateStatsFromDatabase();
    }

    private void updateGreeting() {
        tvGreeting.setText(getString(R.string.greeting_format, session.getActiveFirstName()));
    }

    private void updateDrawerHeader() {
        View header = navigationView.getHeaderView(0);
        if (header == null) return;
        TextView tvName = header.findViewById(R.id.tvNavUserName);
        TextView tvEmail = header.findViewById(R.id.tvNavUserEmail);
        TextView tvBlood = header.findViewById(R.id.tvNavUserBlood);
        tvName.setText(session.getActiveName());
        tvEmail.setText(session.getActiveEmail());
        tvBlood.setText("Blood Group: " + session.getActiveBloodGroup());
    }

    public void updateStatsFromDatabase() {
        if (dbHelper == null || tvStatDonors == null) return;
        tvStatDonors.setText(String.valueOf(dbHelper.getDonorCount()));
        tvStatRequests.setText(String.valueOf(dbHelper.getRequestCount()));
        tvStatHistory.setText(String.valueOf(dbHelper.getHistoryCount()));
    }

    private void refreshAllTabs() {
        for (Fragment f : getSupportFragmentManager().getFragments()) {
            if (f instanceof DonorsFragment) {
                ((DonorsFragment) f).refreshData();
            } else if (f instanceof RequestsFragment) {
                ((RequestsFragment) f).refreshData();
            } else if (f instanceof HistoryFragment) {
                ((HistoryFragment) f).refreshData();
            }
        }
        updateStatsFromDatabase();
    }

    private void openAddDonorDialog() {
        viewPager.setCurrentItem(DashboardPagerAdapter.TAB_DONORS, true);
        viewPager.post(() -> {
            for (Fragment f : getSupportFragmentManager().getFragments()) {
                if (f instanceof DonorsFragment) {
                    ((DonorsFragment) f).showDonorFormDialog(null);
                    return;
                }
            }
        });
    }

    // ==================== OPTIONS MENU ====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_home) {
            viewPager.setCurrentItem(DashboardPagerAdapter.TAB_DONORS, true);
            return true;
        } else if (id == R.id.action_refresh) {
            refreshAllTabs();
            Toast.makeText(this, "Data refreshed from SQLite", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_notifications) {
            showNotificationsDialog();
            return true;
        } else if (id == R.id.action_settings) {
            openProfile();
            return true;
        } else if (id == R.id.action_logout) {
            performLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ==================== NAVIGATION DRAWER ====================

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        drawerLayout.closeDrawer(GravityCompat.START);

        if (id == R.id.nav_home || id == R.id.nav_find_donors) {
            viewPager.setCurrentItem(DashboardPagerAdapter.TAB_DONORS, true);
        } else if (id == R.id.nav_blood_requests) {
            viewPager.setCurrentItem(DashboardPagerAdapter.TAB_REQUESTS, true);
        } else if (id == R.id.nav_become_donor) {
            openAddDonorDialog();
        } else if (id == R.id.nav_donation_history) {
            viewPager.setCurrentItem(DashboardPagerAdapter.TAB_HISTORY, true);
        } else if (id == R.id.nav_profile || id == R.id.nav_settings) {
            openProfile();
        } else if (id == R.id.nav_logout) {
            performLogout();
        }
        return true;
    }

    private void openProfile() {
        startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
    }

    private void openEmergencyDetails() {
        Intent intent = new Intent(DashboardActivity.this, EmergencyDetailsActivity.class);
        intent.putExtra(EmergencyDetailsActivity.EXTRA_BLOOD_GROUP, "O−");
        intent.putExtra(EmergencyDetailsActivity.EXTRA_HOSPITAL, "Holy Family Hospital, Rawalpindi");
        intent.putExtra(EmergencyDetailsActivity.EXTRA_UNITS, "2 Units");
        intent.putExtra(EmergencyDetailsActivity.EXTRA_POSTED, "8 mins ago");
        startActivity(intent);
    }

    private void showNotificationsDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Recent Blood Alerts")
                .setMessage("• O− Critical — Holy Family Hospital (8 mins ago)\n\n"
                        + "• B+ Urgent — Benazir Bhutto Hospital (14 mins ago)\n\n"
                        + "• A− Urgent — PIMS Hospital, Islamabad (28 mins ago)")
                .setPositiveButton("View Critical Alert", (d, w) -> openEmergencyDetails())
                .setNegativeButton("Close", null)
                .show();
    }

    private void performLogout() {
        session.logout();
        Toast.makeText(this, R.string.msg_logout_success, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
