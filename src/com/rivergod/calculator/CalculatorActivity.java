/*
 * RiverGod OS - RiverGod Calculator
 */
package com.rivergod.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class CalculatorActivity extends Activity {

    private TextView mDisplay;
    private TextView mExpression;
    private String mCurrent = "0";
    private String mExpr = "";
    private double mMemory = 0;
    private boolean mNewInput = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);
        mDisplay = findViewById(R.id.display);
        mExpression = findViewById(R.id.expression);
        updateDisplay();
        setupButtons();
    }

    private void setupButtons() {
        // Цифры 0-9
        int[] numIds = {R.id.btn_0,R.id.btn_1,R.id.btn_2,R.id.btn_3,R.id.btn_4,
                        R.id.btn_5,R.id.btn_6,R.id.btn_7,R.id.btn_8,R.id.btn_9};
        for (int i = 0; i < numIds.length; i++) {
            final String digit = String.valueOf(i);
            Button btn = findViewById(numIds[i]);
            if (btn != null) btn.setOnClickListener(v -> inputDigit(digit));
        }

        // Операции
        bindOp(R.id.btn_plus, "+");
        bindOp(R.id.btn_minus, "-");
        bindOp(R.id.btn_mul, "×");
        bindOp(R.id.btn_div, "÷");

        // Точка
        Button dot = findViewById(R.id.btn_dot);
        if (dot != null) dot.setOnClickListener(v -> inputDot());

        // Равно
        Button eq = findViewById(R.id.btn_equals);
        if (eq != null) eq.setOnClickListener(v -> calculate());

        // Очистить
        Button cls = findViewById(R.id.btn_clear);
        if (cls != null) cls.setOnClickListener(v -> clear());

        // +/-
        Button sign = findViewById(R.id.btn_sign);
        if (sign != null) sign.setOnClickListener(v -> toggleSign());

        // % процент
        Button pct = findViewById(R.id.btn_percent);
        if (pct != null) pct.setOnClickListener(v -> percent());

        // Backspace
        Button bsp = findViewById(R.id.btn_backspace);
        if (bsp != null) bsp.setOnClickListener(v -> backspace());

        // Скобки
        Button lp = findViewById(R.id.btn_lparen);
        if (lp != null) lp.setOnClickListener(v -> inputChar("("));
        Button rp = findViewById(R.id.btn_rparen);
        if (rp != null) rp.setOnClickListener(v -> inputChar(")"));
    }

    private void bindOp(int id, String op) {
        Button btn = findViewById(id);
        if (btn != null) btn.setOnClickListener(v -> inputOperator(op));
    }

    private void inputDigit(String d) {
        if (mNewInput) { mCurrent = d; mNewInput = false; }
        else if (mCurrent.equals("0")) mCurrent = d;
        else mCurrent += d;
        updateDisplay();
    }

    private void inputDot() {
        if (mNewInput) { mCurrent = "0."; mNewInput = false; return; }
        if (!mCurrent.contains(".")) mCurrent += ".";
        updateDisplay();
    }

    private void inputChar(String c) {
        mExpr += c;
        mExpression.setText(mExpr);
    }

    private void inputOperator(String op) {
        mExpr += mCurrent + " " + op + " ";
        mExpression.setText(mExpr);
        mNewInput = true;
    }

    private void calculate() {
        String expr = mExpr + mCurrent;
        mExpression.setText(expr + " =");
        try {
            double result = evalSimple(expr);
            if (result == (long) result)
                mCurrent = String.valueOf((long) result);
            else
                mCurrent = String.valueOf(result);
        } catch (Exception e) {
            mCurrent = "Ошибка";
        }
        mExpr = "";
        mNewInput = true;
        updateDisplay();
    }

    private void clear() {
        mCurrent = "0"; mExpr = ""; mNewInput = true;
        mExpression.setText("");
        updateDisplay();
    }

    private void toggleSign() {
        if (mCurrent.startsWith("-")) mCurrent = mCurrent.substring(1);
        else if (!mCurrent.equals("0")) mCurrent = "-" + mCurrent;
        updateDisplay();
    }

    private void percent() {
        try { mCurrent = String.valueOf(Double.parseDouble(mCurrent) / 100); }
        catch (Exception e) { mCurrent = "0"; }
        updateDisplay();
    }

    private void backspace() {
        if (mCurrent.length() > 1) mCurrent = mCurrent.substring(0, mCurrent.length()-1);
        else mCurrent = "0";
        updateDisplay();
    }

    private void updateDisplay() {
        mDisplay.setText(mCurrent);
    }

    // Простой eval для выражений вида "a op b op c..."
    private double evalSimple(String expr) {
        expr = expr.replace("×","*").replace("÷","/").trim();
        // Токенизируем
        List<String> tokens = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (char c : expr.toCharArray()) {
            if (c == '+' || c == '-' || c == '*' || c == '/') {
                if (cur.length() > 0) { tokens.add(cur.toString().trim()); cur.setLength(0); }
                tokens.add(String.valueOf(c));
            } else cur.append(c);
        }
        if (cur.length() > 0) tokens.add(cur.toString().trim());

        // Сначала * и /
        for (int i = 1; i < tokens.size()-1; i += 2) {
            String op = tokens.get(i);
            if ("*".equals(op) || "/".equals(op)) {
                double a = Double.parseDouble(tokens.get(i-1));
                double b = Double.parseDouble(tokens.get(i+1));
                double r = "*".equals(op) ? a*b : a/b;
                tokens.set(i-1, String.valueOf(r));
                tokens.remove(i); tokens.remove(i);
                i -= 2;
            }
        }
        // Потом + и -
        double result = Double.parseDouble(tokens.get(0));
        for (int i = 1; i < tokens.size()-1; i += 2) {
            String op = tokens.get(i);
            double b = Double.parseDouble(tokens.get(i+1));
            if ("+".equals(op)) result += b;
            else result -= b;
        }
        return result;
    }
}
