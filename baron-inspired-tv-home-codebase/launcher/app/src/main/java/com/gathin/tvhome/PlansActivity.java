package com.gathin.tvhome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.SoundEffectConstants;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/**
 * Dedicated full-screen Android TV Plans & Benefits page listing Basic (Free),
 * Pro Monthly (Rs. 94 / $5.19), and Pro Lifetime (Rs. 199 / $6.99) with full
 * feature comparison and license-key activation.
 */
public final class PlansActivity extends Activity {

    private TextView tvActiveBadge;
    private TextView tvActiveNotice;
    private Button btnBasic;
    private Button btnMonthly;
    private Button btnLifetime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plans);

        tvActiveBadge = findViewById(R.id.plansPageActiveBadge);
        tvActiveNotice = findViewById(R.id.tvPlansActiveNotice);
        btnBasic = findViewById(R.id.btnPlansCardBasic);
        btnMonthly = findViewById(R.id.btnPlansCardMonthly);
        btnLifetime = findViewById(R.id.btnPlansCardLifetime);

        Button btnEnterKey = findViewById(R.id.btnPlansEnterKey);
        Button btnBack = findViewById(R.id.btnPlansBack);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                finish();
            });
        }
        if (btnEnterKey != null) {
            btnEnterKey.setOnClickListener(v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                CleanTvProDialog.promptKeyEntry(this, null, this::refreshPlanUI);
            });
        }
        if (btnMonthly != null) {
            btnMonthly.setOnClickListener(v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                showCheckoutInfo(
                        "CleanTV Pro Monthly",
                        "Plan: Pro Monthly (Durable Microsoft Store Add-on)\n"
                                + "Price: \u20B994 (India) \u00B7 $5.19 USD (International)\n"
                                + "Store ID: 9NDPHQ4LM9W7 (CleanTV.Pro.Monthly)\n\n"
                                + "Complete purchase inside CleanTV Desktop Manager on Windows (Microsoft Store), "
                                + "then enter the license key sent to your email."
                );
            });
        }
        if (btnLifetime != null) {
            btnLifetime.setOnClickListener(v -> {
                v.playSoundEffect(SoundEffectConstants.CLICK);
                showCheckoutInfo(
                        "CleanTV Pro Lifetime (Best Value)",
                        "Plan: Pro Lifetime (One-Time Durable Microsoft Store Add-on)\n"
                                + "Price: \u20B9199 One-Time (India) \u00B7 $6.99 USD (International)\n"
                                + "Store ID: 9N9KZQBGRXTV (CleanTV.Pro.Lifetime)\n\n"
                                + "Zero recurring fees forever. Complete purchase inside CleanTV Desktop Manager "
                                + "on Windows (Microsoft Store), then enter the license key sent to your email."
                );
            });
        }

        View[] focusables = { btnLifetime, btnMonthly, btnEnterKey, btnBack };
        for (View f : focusables) {
            if (f != null) {
                f.setOnFocusChangeListener((v, hasFocus) -> {
                    float s = hasFocus ? 1.05f : 1.0f;
                    v.animate().scaleX(s).scaleY(s).setDuration(110).start();
                });
            }
        }

        refreshPlanUI();
        if (btnLifetime != null && btnLifetime.isEnabled()) {
            btnLifetime.requestFocus();
        } else if (btnBack != null) {
            btnBack.requestFocus();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshPlanUI();
    }

    private void showCheckoutInfo(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Enter License Key", (d, w) ->
                        CleanTvProDialog.promptKeyEntry(this, null, this::refreshPlanUI))
                .setNegativeButton("Close", null)
                .show();
    }

    private void refreshPlanUI() {
        String plan = CleanTvProDialog.getActivePlan(this);
        String key = CleanTvProDialog.getLicenseKey(this);

        if (CleanTvProDialog.PLAN_LIFETIME.equals(plan)) {
            if (tvActiveBadge != null) {
                tvActiveBadge.setText("PRO LIFETIME (ACTIVE)");
                tvActiveBadge.setTextColor(0xFF35D0A0);
            }
            if (tvActiveNotice != null) {
                tvActiveNotice.setText("Active Plan: CleanTV Pro Lifetime \u00B7 Key: " + (key.isEmpty() ? "Verified Lifetime" : key));
                tvActiveNotice.setTextColor(0xFF35D0A0);
            }
            if (btnLifetime != null) {
                btnLifetime.setText("\u2713 Active Lifetime Plan");
                btnLifetime.setEnabled(false);
            }
            if (btnMonthly != null) {
                btnMonthly.setText("Included in Lifetime");
                btnMonthly.setEnabled(false);
            }
            if (btnBasic != null) btnBasic.setText("Basic Features Included");
        } else if (CleanTvProDialog.PLAN_MONTHLY.equals(plan)) {
            if (tvActiveBadge != null) {
                tvActiveBadge.setText("PRO MONTHLY (ACTIVE)");
                tvActiveBadge.setTextColor(0xFF49B6FF);
            }
            if (tvActiveNotice != null) {
                tvActiveNotice.setText("Active Plan: CleanTV Pro Monthly \u00B7 Key: " + (key.isEmpty() ? "Verified Monthly" : key));
                tvActiveNotice.setTextColor(0xFF49B6FF);
            }
            if (btnMonthly != null) {
                btnMonthly.setText("\u2713 Active Monthly Plan");
                btnMonthly.setEnabled(false);
            }
            if (btnLifetime != null) {
                btnLifetime.setText("Upgrade to Lifetime (\u20B9199 / $6.99)");
                btnLifetime.setEnabled(true);
            }
            if (btnBasic != null) btnBasic.setText("Basic Features Included");
        } else {
            if (tvActiveBadge != null) {
                tvActiveBadge.setText("BASIC PLAN (FREE)");
                tvActiveBadge.setTextColor(0xFFA1AAB5);
            }
            if (tvActiveNotice != null) {
                tvActiveNotice.setText("Current Plan: Basic (Free). Purchase Pro Monthly (\u20B994 / $5.19) or Pro Lifetime (\u20B9199 / $6.99) via Microsoft Store in CleanTV Desktop Manager, then activate here.");
                tvActiveNotice.setTextColor(0xB3FFFFFF);
            }
            if (btnBasic != null) btnBasic.setText("\u2713 Current Plan (Active)");
            if (btnMonthly != null) {
                btnMonthly.setText("Choose Monthly (\u20B994 / $5.19)");
                btnMonthly.setEnabled(true);
            }
            if (btnLifetime != null) {
                btnLifetime.setText("Get Lifetime (\u20B9199 / $6.99)");
                btnLifetime.setEnabled(true);
            }
        }
    }

    public static void open(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        activity.startActivity(new Intent(activity, PlansActivity.class));
    }
}
