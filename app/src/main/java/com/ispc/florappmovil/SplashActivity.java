package com.ispc.florappmovil;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private static final long MIN_SPLASH_TIME_MS = 5000;
    private final Handler splashHandler = new Handler(Looper.getMainLooper());
    private Runnable splashRunnable;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        animateWelcome();

        // Runnable controlado para evitar fugas de memoria si la Activity se destruye
        splashRunnable = this::evaluarSesionYNavegar;
        splashHandler.postDelayed(splashRunnable, MIN_SPLASH_TIME_MS);
    }

    private void animateWelcome() {
        View halo = findViewById(R.id.viewHalo);
        View logo = findViewById(R.id.florapp_logo);
        View appName = findViewById(R.id.txtAppName);
        View tagline = findViewById(R.id.txtTagline);
        View progress = findViewById(R.id.progressSplash);

        ObjectAnimator haloFade = ObjectAnimator.ofFloat(halo, View.ALPHA, 0f, 1f);
        haloFade.setDuration(1000); // Un poco más suave

        ObjectAnimator logoFade = ObjectAnimator.ofFloat(logo, View.ALPHA, 0f, 1f);
        ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.6f, 1f);
        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.6f, 1f);

        AnimatorSet logoSet = new AnimatorSet();
        logoSet.playTogether(logoFade, logoScaleX, logoScaleY);
        logoSet.setDuration(1200);
        logoSet.setInterpolator(new DecelerateInterpolator());

        ObjectAnimator nameFade = ObjectAnimator.ofFloat(appName, View.ALPHA, 0f, 1f);
        nameFade.setDuration(800);

        ObjectAnimator taglineFade = ObjectAnimator.ofFloat(tagline, View.ALPHA, 0f, 1f);
        taglineFade.setDuration(800);

        ObjectAnimator progressFade = ObjectAnimator.ofFloat(progress, View.ALPHA, 0f, 1f);
        progressFade.setDuration(800);

        AnimatorSet textSet = new AnimatorSet();
        textSet.playTogether(nameFade, taglineFade, progressFade);

        AnimatorSet fullSequence = new AnimatorSet();
        fullSequence.playSequentially(haloFade, logoSet, textSet);
        fullSequence.start();
    }

    private void evaluarSesionYNavegar() {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        SessionManager sessionManager = new SessionManager(this);
        Intent intent;

        // Comprobación de estado de autenticación en EncryptedSharedPreferences
        if (sessionManager.haySesion()) {
            // Usuario con token JWT activo -&gt; Ingreso directo a la Galería
            intent = new Intent(SplashActivity.this, GaleriaActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        } else {
            // Sin sesión previa -&gt; Pantalla de bienvenida / opciones de acceso
            intent = new Intent(SplashActivity.this, IngresoActivity.class);
        }

        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish(); // Garantiza la remoción de SplashActivity de la pila de navegación
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cancela callbacks pendientes para prevenir memory leaks
        if (splashHandler != null && splashRunnable != null) {
            splashHandler.removeCallbacks(splashRunnable);
        }
    }
}