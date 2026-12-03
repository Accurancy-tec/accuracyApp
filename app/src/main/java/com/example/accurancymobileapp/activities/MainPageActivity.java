package com.example.accurancymobileapp.activities;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.accurancymobileapp.R;
import com.example.accurancymobileapp.fragments.AportesFragment;
import com.example.accurancymobileapp.fragments.CriarWalletFragment;
import com.example.accurancymobileapp.fragments.DashboardFragment;
import com.example.accurancymobileapp.fragments.HistoricFragment;
import com.example.accurancymobileapp.fragments.ProfileFragment;
import com.example.accurancymobileapp.notifications.PhoneNotifications;
import com.example.accurancymobileapp.notifications.FcmTokenManager;
import com.example.accurancymobileapp.utils.TermsGate;
import com.example.accurancymobileapp.utils.TutorialPrefs;
import com.example.accurancymobileapp.utils.TutorialTour;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

/**
 * Main screen: a floating bar with four fixed tabs (home, wallets, Aportes, history) and a round
 * "+" button whose menu opens the profile, the video courses and the account report.
 */
public class MainPageActivity extends AppCompatActivity {

    private static final String STATE_SECTION = "section";

    private BottomNavigationView bottomNavigation;
    private MaterialCardView btnMore;
    private ImageView imgMore;
    private View moreMenu, moreMenuScrim;
    private @IdRes int currentSection = 0;
    private OnBackPressedCallback backCallback;
    private boolean termsFlowReady;
    private boolean firstUseTutorialRequested;
    private boolean firstUseTutorialStarted;
    // Android 13+ asks before an app can show notifications on the phone.
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    PhoneNotifications.checkNow(this);
                    FcmTokenManager.syncCurrentToken(this);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bottomNavigation = findViewById(R.id.bottomNavigation);
        // The root already keeps clear of the system bars; the floating bar must not add them again.
        ViewCompat.setOnApplyWindowInsetsListener(bottomNavigation, (v, insets) -> WindowInsetsCompat.CONSUMED);
        btnMore = findViewById(R.id.btnMore);
        imgMore = findViewById(R.id.imgMore);
        moreMenu = findViewById(R.id.moreMenu);
        moreMenuScrim = findViewById(R.id.moreMenuScrim);
        setUpNavigation();
        setUpMoreMenu();
        setUpBack();
        PhoneNotifications.start(this);
        FcmTokenManager.syncCurrentToken(this);

        if (savedInstanceState == null) {
            showSection(R.id.nav_home);

            // Finish the terms flow before opening any first-use UI.
            TermsGate.check(this, this::continueAfterTerms);
        } else {
            currentSection = savedInstanceState.getInt(STATE_SECTION, R.id.nav_home);
            if (currentSection == R.id.nav_profile) markProfileSelected();
        }
    }

    private void continueAfterTerms() {
        termsFlowReady = true;
        if (TutorialPrefs.pendente(this)) {
            firstUseTutorialRequested = true;
            tryStartFirstUseTutorial();
            return;
        }

        if (PhoneNotifications.shouldAskPermission(this)) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) tryStartFirstUseTutorial();
    }

    private void tryStartFirstUseTutorial() {
        if (!termsFlowReady || !firstUseTutorialRequested || firstUseTutorialStarted
                || isFinishing() || isDestroyed() || !hasWindowFocus()) {
            return;
        }

        View root = findViewById(R.id.main);
        if (root == null) return;

        root.postDelayed(() -> {
            if (firstUseTutorialStarted || !termsFlowReady || !firstUseTutorialRequested
                    || isFinishing() || isDestroyed() || !hasWindowFocus()) {
                return;
            }
            firstUseTutorialStarted = true;
            TutorialTour.iniciar(this, true);
        }, 350L);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SECTION, currentSection);
    }

    /** Opens one of the four tabs or the profile. Used by the bar, the "+" menu and the tutorial. */
    public void showSection(@IdRes int section) {
        closeMoreMenu();
        if (section == R.id.nav_profile) {
            if (currentSection != R.id.nav_profile) {
                currentSection = R.id.nav_profile;
                replaceFragment(new ProfileFragment());
            }
            markProfileSelected();
            return;
        }
        if (currentSection == section) return;
        if (bottomNavigation.getSelectedItemId() == section) {
            // Selecting the item the bar already marks would only count as a reselection.
            openTab(section);
        } else {
            bottomNavigation.setSelectedItemId(section);
        }
    }

    public @IdRes int currentSection() {
        return currentSection;
    }

    private void setUpNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> openTab(item.getItemId()));
        bottomNavigation.setOnItemReselectedListener(item -> {
            if (currentSection == R.id.nav_profile) openTab(item.getItemId());
        });
    }

    private boolean openTab(@IdRes int itemId) {
        Fragment fragment;
        if (itemId == R.id.nav_wallet) {
            fragment = new CriarWalletFragment();
        } else if (itemId == R.id.nav_home) {
            fragment = new DashboardFragment();
        } else if (itemId == R.id.nav_aporte) {
            fragment = new AportesFragment();
        } else if (itemId == R.id.nav_historic) {
            fragment = new HistoricFragment();
        } else {
            return false;
        }
        closeMoreMenu();
        setTabsCheckable(true);
        bottomNavigation.getMenu().findItem(itemId).setChecked(true);
        imgMore.setColorFilter(ContextCompat.getColor(this, R.color.text_primary));
        btnMore.setStrokeColor(ContextCompat.getColor(this, R.color.borda));
        currentSection = itemId;
        replaceFragment(fragment);
        return true;
    }

    /** No tab is highlighted while the profile is open; the "+" button shows where the user is. */
    private void markProfileSelected() {
        setTabsCheckable(false);
        imgMore.setColorFilter(ContextCompat.getColor(this, R.color.link));
        btnMore.setStrokeColor(ContextCompat.getColor(this, R.color.link));
    }

    private void setTabsCheckable(boolean checkable) {
        if (checkable) return;
        // An exclusive group always keeps one item checked: open it, uncheck all, close it again.
        Menu menu = bottomNavigation.getMenu();
        menu.setGroupCheckable(0, true, false);
        for (int i = 0; i < menu.size(); i++) menu.getItem(i).setChecked(false);
        menu.setGroupCheckable(0, true, true);
    }

    private void setUpMoreMenu() {
        btnMore.setOnClickListener(v -> {
            if (moreMenu.getVisibility() == View.VISIBLE) closeMoreMenu();
            else openMoreMenu();
        });
        moreMenuScrim.setOnClickListener(v -> closeMoreMenu());
        findViewById(R.id.moreProfile).setOnClickListener(v -> showSection(R.id.nav_profile));
        findViewById(R.id.moreCourses).setOnClickListener(v -> {
            closeMoreMenu();
            startActivity(new Intent(this, CoursesActivity.class));
        });
        findViewById(R.id.moreReport).setOnClickListener(v -> {
            closeMoreMenu();
            startActivity(new Intent(this, ReportActivity.class));
        });
    }

    private void openMoreMenu() {
        moreMenuScrim.setAlpha(0f);
        moreMenuScrim.setVisibility(View.VISIBLE);
        moreMenuScrim.animate().alpha(1f).setDuration(180).start();
        moreMenu.setAlpha(0f);
        moreMenu.setTranslationY(moreMenu.getResources().getDisplayMetrics().density * 16);
        moreMenu.setVisibility(View.VISIBLE);
        moreMenu.animate().alpha(1f).translationY(0f).setDuration(200).start();
        imgMore.animate().rotation(45f).setDuration(200).start();
        backCallback.setEnabled(true);
    }

    private void closeMoreMenu() {
        if (moreMenu.getVisibility() != View.VISIBLE) return;
        moreMenuScrim.animate().alpha(0f).setDuration(150)
                .withEndAction(() -> moreMenuScrim.setVisibility(View.GONE)).start();
        moreMenu.animate().alpha(0f).setDuration(150)
                .withEndAction(() -> moreMenu.setVisibility(View.GONE)).start();
        imgMore.animate().rotation(0f).setDuration(200).start();
        updateBackCallback();
    }

    /** Back closes the "+" menu, then leaves the profile for the home tab, then exits. */
    private void setUpBack() {
        backCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (moreMenu.getVisibility() == View.VISIBLE) {
                    closeMoreMenu();
                } else if (currentSection == R.id.nav_profile) {
                    showSection(R.id.nav_home);
                }
                updateBackCallback();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, backCallback);
    }

    private void updateBackCallback() {
        if (backCallback == null) return;
        backCallback.setEnabled(currentSection == R.id.nav_profile);
    }

    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameContent, fragment)
                .commit();
        updateBackCallback();
    }
}
