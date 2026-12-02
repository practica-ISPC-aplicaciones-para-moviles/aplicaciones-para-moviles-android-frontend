package com.ispc.florappmovil.accesibilidad;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.accessibility.AccessibilityChecks;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.ispc.florappmovil.GaleriaActivity;
import com.ispc.florappmovil.IngresoActivity;
import com.ispc.florappmovil.R;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

/*
* Suite de Validación Automatizada de Accesibilidad Móvil (WCAG 2.1 Nivel AA).
* Evalúa contrastes, tamaños mínimos de toque (48x48dp) y descripciones TalkBack.
*/

@RunWith(AndroidJUnit4.class)
@LargeTest
public class AccesibilidadCompletaTest {
    @BeforeClass
    public static void configurarChequeosDeAccesibilidad() {
        // Habilita el escaneo estricto de accesibilidad desde la raíz de la jerarquía de vistas
        AccessibilityChecks.enable().setRunChecksFromRootView(true);
    }

    @Test
    public void auditarAccesibilidad_PantallaIngreso() {
        try (ActivityScenario<IngresoActivity> scenario = ActivityScenario.launch(IngresoActivity.class)) {
            // Cada acción de Espresso dispara la auditoría completa de WCAG en la pantalla actual
            onView(withId(R.id.btnLogin)).check(matches(isDisplayed())).perform(click());
        }
    }

    @Test
    public void auditarAccesibilidad_PantallaGaleriaYNavbar() {
        try (ActivityScenario<GaleriaActivity> scenario = ActivityScenario.launch(GaleriaActivity.class)) {
            // Verifica que los botones de la navbar cumplan el target táctil y contraste
            onView(withId(R.id.btnNavFichas)).check(matches(isDisplayed()));
            onView(withId(R.id.btnNavContacto)).check(matches(isDisplayed())).perform(click());
        }
    }
}
