package com.sparkflow.quickmart.admin.ui.splash;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.ScaleAnimation;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.sparkflow.quickmart.admin.R;
import com.sparkflow.quickmart.admin.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.admin.ui.auth.LoginActivity;
import com.sparkflow.quickmart.admin.ui.main.MainActivity;
import com.sparkflow.quickmart.admin.ui.noInternet.NoInternetActivity;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hide status bar and navigation bar
        hideSystemUI();

        setContentView(R.layout.activity_splash);

        animateSplash();

        new Handler(Looper.getMainLooper()).postDelayed(this::navigateNext, 2000);
    }

    private void hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(
                getWindow(),
                getWindow().getDecorView()
        );

        // Hide status bar and navigation bar
        controller.hide(WindowInsetsCompat.Type.systemBars());

        // Bars will appear temporarily on swipe, then hide again
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );
    }

    private void animateSplash() {
        View logo = findViewById(R.id.ivLogo);
        View appName = findViewById(R.id.tvAppName);
        View subtitle = findViewById(R.id.tvSubtitle);
        View progressBar = findViewById(R.id.progressBar);

        // Scale + fade in for logo
        AnimationSet logoAnim = new AnimationSet(true);
        ScaleAnimation scale = new ScaleAnimation(0.5f, 1f, 0.5f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scale.setDuration(800);
        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(800);
        logoAnim.addAnimation(scale);
        logoAnim.addAnimation(fade);
        logo.startAnimation(logoAnim);

        // Fade in for text
        AlphaAnimation textFade = new AlphaAnimation(0f, 1f);
        textFade.setDuration(800);
        textFade.setStartOffset(400);
        appName.startAnimation(textFade);

        AlphaAnimation subtitleFade = new AlphaAnimation(0f, 1f);
        subtitleFade.setDuration(800);
        subtitleFade.setStartOffset(600);
        subtitle.startAnimation(subtitleFade);

        // Fade in for progress bar
        AlphaAnimation progressFade = new AlphaAnimation(0f, 1f);
        progressFade.setDuration(800);
        progressFade.setStartOffset(800);
        progressBar.startAnimation(progressFade);
    }

    private void navigateNext() {
        if (!isNetworkAvailable()) {
            startActivity(new Intent(this, NoInternetActivity.class));
            finish();
            return;
        }

        if (PreferenceManager.getInstance().isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
        } else {
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected();
        }
        return false;
    }
}