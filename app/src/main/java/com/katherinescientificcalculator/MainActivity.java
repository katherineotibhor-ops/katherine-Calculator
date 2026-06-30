package com.katherinescientificcalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpression, tvResult;
    private final StringBuilder expression = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        tvExpression = findViewById(R.id.tv_expression);
        tvResult = findViewById(R.id.tv_result);

        setClickListeners();
    }

    private void setClickListeners() {
        int[] buttonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
                R.id.btn_plus, R.id.btn_minus, R.id.btn_multiply, R.id.btn_divide,
                R.id.btn_dot, R.id.btn_comma, R.id.btn_bracket_open, R.id.btn_bracket_close,
                R.id.btn_sin, R.id.btn_cos, R.id.btn_tan, R.id.btn_log, R.id.btn_ln,
                R.id.btn_sqrt, R.id.btn_pow, R.id.btn_fact, R.id.btn_pi, R.id.btn_e,
                R.id.btn_nCr, R.id.btn_nPr
        };

        for (int id : buttonIds) {
            View view = findViewById(id);
            if (view instanceof Button) {
                Button btn = (Button) view;
                btn.setOnClickListener(v -> {
                    String text = btn.getText().toString();
                    handleInput(text);
                });
            }
        }

        findViewById(R.id.btn_clear).setOnClickListener(v -> {
            expression.setLength(0);
            tvExpression.setText("");
            tvResult.setText(getString(R.string.btn_0));
        });

        findViewById(R.id.btn_backspace).setOnClickListener(v -> {
            if (expression.length() > 0) {
                expression.deleteCharAt(expression.length() - 1);
                tvExpression.setText(expression.toString());
            }
        });

        findViewById(R.id.btn_equal).setOnClickListener(v -> evaluate());

        findViewById(R.id.btn_matrix).setOnClickListener(v -> showMatrixDialog());
    }

    private void handleInput(String text) {
        switch (text) {
            case "sin":
            case "cos":
            case "tan":
            case "nCr":
            case "nPr":
            case "fact":
                expression.append(text).append("(");
                break;
            case "log":
                expression.append("log10(");
                break;
            case "ln":
                expression.append("log(");
                break;
            case "√":
                expression.append("sqrt(");
                break;
            case "π":
                expression.append("pi");
                break;
            default:
                expression.append(text);
                break;
        }
        tvExpression.setText(expression.toString());
    }

    private void showMatrixDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.btn_matrix);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 40);

        final EditText a11 = new EditText(this); a11.setHint("a11"); layout.addView(a11);
        final EditText a12 = new EditText(this); a12.setHint("a12"); layout.addView(a12);
        final EditText a21 = new EditText(this); a21.setHint("a21"); layout.addView(a21);
        final EditText a22 = new EditText(this); a22.setHint("a22"); layout.addView(a22);

        builder.setView(layout);

        builder.setPositiveButton(R.string.calculate, (dialog, which) -> {
            try {
                double v11 = Double.parseDouble(a11.getText().toString());
                double v12 = Double.parseDouble(a12.getText().toString());
                double v21 = Double.parseDouble(a21.getText().toString());
                double v22 = Double.parseDouble(a22.getText().toString());
                double det = (v11 * v22) - (v12 * v21);
                tvResult.setText(getString(R.string.det_result, String.valueOf(det)));
            } catch (Exception e) {
                Toast.makeText(this, R.string.invalid_input, Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void evaluate() {
        String exprStr = expression.toString();
        if (exprStr.isEmpty()) return;

        try {
            Expression e = new ExpressionBuilder(exprStr)
                    .functions(getFactFunction(), getnCrFunction(), getnPrFunction())
                    .build();
            double result = e.evaluate();
            tvResult.setText(String.format(Locale.getDefault(), "%g", result));
        } catch (Exception ex) {
            tvResult.setText(R.string.error);
        }
    }

    private Function getFactFunction() {
        return new Function("fact", 1) {
            @Override
            public double apply(double... args) {
                return factorial((int) args[0]);
            }
        };
    }

    private Function getnCrFunction() {
        return new Function("nCr", 2) {
            @Override
            public double apply(double... args) {
                int n = (int) args[0];
                int r = (int) args[1];
                return factorial(n) / (factorial(r) * factorial(n - r));
            }
        };
    }

    private Function getnPrFunction() {
        return new Function("nPr", 2) {
            @Override
            public double apply(double... args) {
                int n = (int) args[0];
                int r = (int) args[1];
                return factorial(n) / factorial(n - r);
            }
        };
    }

    private double factorial(int n) {
        if (n < 0) return 0;
        double res = 1;
        for (int i = 2; i <= n; i++) {
            res *= i;
        }
        return res;
    }
}