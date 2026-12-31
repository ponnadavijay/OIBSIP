package com.oibsip.unitconverter.features.converter;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.oibsip.unitconverter.R;
import com.oibsip.unitconverter.features.converter.model.Category;
import com.oibsip.unitconverter.features.converter.model.Converter;
import com.oibsip.unitconverter.features.converter.model.MeasurementUnit;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class ConverterActivity extends Activity {
    private static final String STATE_RESULT = "result";
    private static final String STATE_FROM = "from";
    private static final String STATE_TO = "to";

    private Spinner categoryView;
    private Spinner fromView;
    private Spinner toView;
    private EditText valueView;
    private TextView resultView;
    private Category shownCategory;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_converter);
        categoryView = findViewById(R.id.category);
        fromView = findViewById(R.id.from);
        toView = findViewById(R.id.to);
        valueView = findViewById(R.id.value);
        resultView = findViewById(R.id.result);

        categoryView.setAdapter(adapter(Arrays.asList(Category.values())));
        showCategory(Category.LENGTH);
        categoryView.setOnItemSelectedListener(new OnSelected() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Category category = Category.values()[position];
                if (category != shownCategory) showCategory(category);
            }
        });
        findViewById(R.id.convert).setOnClickListener(view -> convert());
        valueView.setOnEditorActionListener((view, action, event) -> {
            convert();
            return false;
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString(STATE_RESULT, resultView.getText().toString());
        state.putInt(STATE_FROM, fromView.getSelectedItemPosition());
        state.putInt(STATE_TO, toView.getSelectedItemPosition());
    }

    @Override
    protected void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        showCategory((Category) categoryView.getSelectedItem());
        fromView.setSelection(state.getInt(STATE_FROM));
        toView.setSelection(state.getInt(STATE_TO));
        resultView.setText(state.getString(STATE_RESULT));
    }

    /** Fills both unit lists for the category and starts with two different units. */
    private void showCategory(Category category) {
        shownCategory = category;
        fromView.setAdapter(adapter(category.units()));
        toView.setAdapter(adapter(category.units()));
        toView.setSelection(1);
        resultView.setText(R.string.result_hint);
    }

    private void convert() {
        String text = valueView.getText().toString().trim();
        if (text.isEmpty()) {
            showToast(R.string.error_empty);
            return;
        }
        BigDecimal value;
        try {
            value = new BigDecimal(text);
        } catch (NumberFormatException e) {
            showToast(R.string.error_number);
            return;
        }

        MeasurementUnit from = (MeasurementUnit) fromView.getSelectedItem();
        MeasurementUnit to = (MeasurementUnit) toView.getSelectedItem();
        if (!Converter.isPossible(value, from)) {
            showToast(shownCategory == Category.TEMPERATURE ? R.string.error_absolute_zero : R.string.error_negative);
            return;
        }
        String result = Converter.format(Converter.convert(value, from, to));
        resultView.setText(getString(R.string.result, Converter.format(value), from.symbol(), result, to.symbol()));
    }

    private void showToast(int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private <T> ArrayAdapter<T> adapter(List<T> items) {
        return new ArrayAdapter<>(this, R.layout.spinner_item, items);
    }

    private abstract static class OnSelected implements AdapterView.OnItemSelectedListener {
        @Override
        public void onNothingSelected(AdapterView<?> parent) {}
    }
}
