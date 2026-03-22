package com.sparkflow.quickmart.admin.util;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.button.MaterialButton;
import com.sparkflow.quickmart.admin.R;

public class EmptyStateHelper {

    private final View container;
    private final LottieAnimationView lottieView;
    private final ImageView ivIcon;
    private final TextView tvTitle;
    private final TextView tvMessage;
    private final MaterialButton btnAction;

    public EmptyStateHelper(View rootView) {
        container = rootView.findViewById(R.id.emptyStateContainer);
        lottieView = rootView.findViewById(R.id.lottieEmpty);
        ivIcon = rootView.findViewById(R.id.ivEmptyIcon);
        tvTitle = rootView.findViewById(R.id.tvEmptyTitle);
        tvMessage = rootView.findViewById(R.id.tvEmptyMessage);
        btnAction = rootView.findViewById(R.id.btnEmptyAction);
    }

    public void show(String title, String message) {
        show(title, message, null, null);
    }

    public void show(String title, String message, String buttonText, View.OnClickListener listener) {
        if (container == null) return;

        tvTitle.setText(title);
        tvMessage.setText(message);

        if (buttonText != null && listener != null) {
            btnAction.setVisibility(View.VISIBLE);
            btnAction.setText(buttonText);
            btnAction.setOnClickListener(listener);
        } else {
            btnAction.setVisibility(View.GONE);
        }

        // Try Lottie first
        if (tryLoadLottie()) {
            lottieView.setVisibility(View.VISIBLE);
            ivIcon.setVisibility(View.GONE);
        } else {
            lottieView.setVisibility(View.GONE);
            ivIcon.setVisibility(View.VISIBLE);
        }

        container.setVisibility(View.VISIBLE);
        animateIn();
    }

    public void showForOrders() {
        show("No Orders Yet", "When customers place orders,\nthey will appear here.");
    }

    public void showForProducts() {
        show("No Products", "Add your first product to\nstart selling.");
    }

    public void showForCategories() {
        show("No Categories", "Create categories to\norganize your products.");
    }

    public void showForRiders() {
        show("No Riders", "No riders have registered yet.");
    }

    public void showForNotifications() {
        show("All Caught Up!", "You have no notifications.\nEnjoy the silence! 🎉");
    }

    public void hide() {
        if (container != null) {
            container.setVisibility(View.GONE);
            if (lottieView != null) lottieView.cancelAnimation();
        }
    }

    public boolean isVisible() {
        return container != null && container.getVisibility() == View.VISIBLE;
    }

    private boolean tryLoadLottie() {
        try {
            if (lottieView == null) return false;
            lottieView.setAnimation(R.raw.empty_orders);
            lottieView.playAnimation();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void animateIn() {
        // Icon bounce animation
        View animTarget = lottieView.getVisibility() == View.VISIBLE ? lottieView : ivIcon;

        animTarget.setScaleX(0f);
        animTarget.setScaleY(0f);
        animTarget.setAlpha(0f);

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(animTarget, "scaleX", 0f, 1.1f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(animTarget, "scaleY", 0f, 1.1f, 1f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(animTarget, "alpha", 0f, 1f);

        AnimatorSet iconAnim = new AnimatorSet();
        iconAnim.playTogether(scaleX, scaleY, alpha);
        iconAnim.setDuration(600);
        iconAnim.setInterpolator(new OvershootInterpolator(1.5f));

        // Title slide up
        tvTitle.setTranslationY(30f);
        tvTitle.setAlpha(0f);
        ObjectAnimator titleSlide = ObjectAnimator.ofFloat(tvTitle, "translationY", 30f, 0f);
        ObjectAnimator titleFade = ObjectAnimator.ofFloat(tvTitle, "alpha", 0f, 1f);
        AnimatorSet titleAnim = new AnimatorSet();
        titleAnim.playTogether(titleSlide, titleFade);
        titleAnim.setDuration(400);
        titleAnim.setStartDelay(300);

        // Message slide up
        tvMessage.setTranslationY(30f);
        tvMessage.setAlpha(0f);
        ObjectAnimator msgSlide = ObjectAnimator.ofFloat(tvMessage, "translationY", 30f, 0f);
        ObjectAnimator msgFade = ObjectAnimator.ofFloat(tvMessage, "alpha", 0f, 1f);
        AnimatorSet msgAnim = new AnimatorSet();
        msgAnim.playTogether(msgSlide, msgFade);
        msgAnim.setDuration(400);
        msgAnim.setStartDelay(450);

        // Button fade in
        if (btnAction.getVisibility() == View.VISIBLE) {
            btnAction.setAlpha(0f);
            ObjectAnimator btnFade = ObjectAnimator.ofFloat(btnAction, "alpha", 0f, 1f);
            btnFade.setDuration(400);
            btnFade.setStartDelay(600);
            btnFade.start();
        }

        // Start floating animation after entry
        iconAnim.start();
        titleAnim.start();
        msgAnim.start();

        // Continuous floating effect on icon
        animTarget.postDelayed(() -> startFloatingAnimation(animTarget), 800);
    }

    private void startFloatingAnimation(View view) {
        ObjectAnimator floatUp = ObjectAnimator.ofFloat(view, "translationY", 0f, -12f);
        floatUp.setDuration(1500);
        floatUp.setRepeatCount(ObjectAnimator.INFINITE);
        floatUp.setRepeatMode(ObjectAnimator.REVERSE);
        floatUp.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        floatUp.start();
    }
}