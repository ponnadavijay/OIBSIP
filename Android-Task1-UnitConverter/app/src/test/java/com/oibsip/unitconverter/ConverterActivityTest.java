package com.oibsip.unitconverter;

import static org.junit.Assert.assertEquals;

import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import com.oibsip.unitconverter.features.converter.ConverterActivity;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
public class ConverterActivityTest {
    private ActivityController<ConverterActivity> controller;
    private ConverterActivity screen;

    @Before
    public void open() {
        controller = Robolectric.buildActivity(ConverterActivity.class).setup();
        screen = controller.get();
    }

    private void convert(String value) {
        ((EditText) screen.findViewById(R.id.value)).setText(value);
        screen.findViewById(R.id.convert).performClick();
    }

    private void select(int spinner, int position) {
        ((Spinner) screen.findViewById(spinner)).setSelection(position);
        ShadowLooper.idleMainLooper();
    }

    private String result() {
        return ((TextView) screen.findViewById(R.id.result)).getText().toString();
    }

    @Test
    public void convertsAndSwitchesCategory() {
        convert("25");
        assertEquals("25 mm = 2.5 cm", result());
        select(R.id.category, 3);
        assertEquals(3, ((Spinner) screen.findViewById(R.id.from)).getCount());
        assertEquals(screen.getString(R.string.result_hint), result());
        convert("37");
        assertEquals("37 °C = 98.6 °F", result());
    }

    @Test
    public void showsToastForBadInput() {
        convert("");
        assertEquals("Enter a value to convert", ShadowToast.getTextOfLatestToast());
        convert("-");
        assertEquals("Enter a valid number", ShadowToast.getTextOfLatestToast());
        convert("-5");
        assertEquals("This measurement cannot be negative", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void keepsChoicesAfterRotation() {
        select(R.id.category, 1);
        select(R.id.from, 5);
        select(R.id.to, 2);
        convert("10");
        String before = result();
        controller.recreate();
        ShadowLooper.idleMainLooper();
        screen = controller.get();
        assertEquals(before, result());
        assertEquals(5, ((Spinner) screen.findViewById(R.id.from)).getSelectedItemPosition());
    }
}
