package com.oibsip.calculator.features.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import com.oibsip.calculator.R;
import com.oibsip.calculator.features.calculator.model.CalculatorEngine;

public class CalculatorActivity extends Activity {
    private static final String STATE = "engine";
    private static final int[] DIGITS = {
        R.id.digit_0, R.id.digit_1, R.id.digit_2, R.id.digit_3, R.id.digit_4,
        R.id.digit_5, R.id.digit_6, R.id.digit_7, R.id.digit_8, R.id.digit_9
    };

    private final CalculatorEngine engine = new CalculatorEngine();
    private TextView expressionView;
    private TextView displayView;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_calculator);
        expressionView = findViewById(R.id.expression);
        displayView = findViewById(R.id.display);
        if (state != null) engine.restore(state.getStringArray(STATE));

        for (int i = 0; i < DIGITS.length; i++) {
            char digit = (char) ('0' + i);
            onPress(DIGITS[i], () -> engine.digit(digit));
        }
        onPress(R.id.point, engine::point);
        onPress(R.id.add, () -> engine.operator(CalculatorEngine.ADD));
        onPress(R.id.subtract, () -> engine.operator(CalculatorEngine.SUBTRACT));
        onPress(R.id.multiply, () -> engine.operator(CalculatorEngine.MULTIPLY));
        onPress(R.id.divide, () -> engine.operator(CalculatorEngine.DIVIDE));
        onPress(R.id.equals, engine::evaluate);
        onPress(R.id.clear, engine::clear);
        onPress(R.id.backspace, engine::backspace);
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putStringArray(STATE, engine.save());
    }

    private void onPress(int id, Runnable action) {
        findViewById(id).setOnClickListener(view -> {
            action.run();
            render();
        });
    }

    private void render() {
        expressionView.setText(engine.history());
        displayView.setText(engine.hasError() ? getString(R.string.error) : engine.display());
    }
}
