package com.oibsip.calculator;

import static org.junit.Assert.assertEquals;

import android.widget.TextView;
import com.oibsip.calculator.features.calculator.CalculatorActivity;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;

@RunWith(RobolectricTestRunner.class)
public class CalculatorActivityTest {
    private final ActivityController<CalculatorActivity> controller =
            Robolectric.buildActivity(CalculatorActivity.class).setup();

    private void press(int... ids) {
        for (int id : ids) controller.get().findViewById(id).performClick();
    }

    private String display() {
        return ((TextView) controller.get().findViewById(R.id.display)).getText().toString();
    }

    @Test
    public void buttonsAreWired() {
        press(R.id.digit_8, R.id.divide, R.id.digit_4, R.id.point, R.id.digit_0, R.id.add, R.id.digit_7,
                R.id.multiply, R.id.digit_2, R.id.subtract, R.id.digit_1, R.id.equals);
        assertEquals("15", display());
        press(R.id.backspace);
        assertEquals("1", display());
        press(R.id.clear);
        assertEquals("0", display());
    }

    @Test
    public void divisionByZeroShowsError() {
        press(R.id.digit_9, R.id.divide, R.id.digit_0, R.id.equals);
        assertEquals("Error", display());
    }

    @Test
    public void keepsInputAfterRotation() {
        press(R.id.digit_5, R.id.add, R.id.digit_6);
        controller.recreate();
        assertEquals("5+6", display());
        press(R.id.equals);
        assertEquals("11", display());
    }
}
