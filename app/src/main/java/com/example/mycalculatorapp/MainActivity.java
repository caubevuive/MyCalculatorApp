package com.example.mycalculatorapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.example.mycalculatorapp.R;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult;
    private String currentNumber = "";
    private String operator = "";

    private double firstOperand = 0;
    private boolean isNewOperation = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvResult = findViewById(R.id.tvResult);

        // 1. Ánh xạ tất cả các nút và gán Listener chung
        // Danh sách ID của các nút số và dấu chấm (Number/Dot Buttons)
        int[] numberButtonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        };

        // Danh sách ID của các nút phép toán (Operator Buttons)
        int[] operatorButtonIds = {
                R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide
        };

        // Gán Listener cho tất cả các nút số và phép toán
        for (int id : numberButtonIds) {
            findViewById(id).setOnClickListener(numberButtonClickListener);
        }
        for (int id : operatorButtonIds) {
            findViewById(id).setOnClickListener(operatorButtonClickListener);
        }

        // 2. Ánh xạ và gán lắng nghe sự kiện cho NÚT BẰNG và XÓA (sử dụng Lambda vì logic riêng)
        findViewById(R.id.btnEquals).setOnClickListener(v -> calculateResult());
        findViewById(R.id.btnClear).setOnClickListener(v -> clearCalculator());
    }

    // LISTENER CHUNG cho các nút số và dấu chấm
    private final View.OnClickListener numberButtonClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            Button button = (Button) v;
            String buttonText = button.getText().toString();

            if (buttonText.equals(".")) {
                appendDot();
            } else {
                appendNumber(buttonText);
            }
        }
    };

    // LISTENER CHUNG cho các nút phép toán
    private final View.OnClickListener operatorButtonClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            Button button = (Button) v;
            String op = button.getText().toString(); // Lấy toán tử (+, -, *, /)
            setOperator(op);
        }
    };

    // ----------------------------------------------------------------------
    // PHẦN LOGIC TÍNH TOÁN (Giữ nguyên như mã cũ vì nó đã rất tốt)
    // ----------------------------------------------------------------------

    private void appendNumber(String number) {
        if (isNewOperation) {
            currentNumber = number;
            isNewOperation = false;
        } else {
            if (currentNumber.equals("0") && !number.equals(".")) {
                currentNumber = number;
            } else {
                currentNumber += number;
            }
        }
        tvResult.setText(currentNumber);
    }

    private void appendDot() {
        if (!currentNumber.contains(".")) {
            if (isNewOperation || currentNumber.isEmpty()) {
                currentNumber = "0.";
                isNewOperation = false;
            } else {
                currentNumber += ".";
            }
        }
        tvResult.setText(currentNumber);
    }

    private void setOperator(String op) {
        if (currentNumber.isEmpty() && firstOperand == 0) return;

        if (operator.isEmpty() || isNewOperation) {
            if (!currentNumber.isEmpty()) {
                firstOperand = Double.parseDouble(currentNumber);
            }
        } else {
            calculateResult();
            try {
                firstOperand = Double.parseDouble(tvResult.getText().toString());
            } catch (NumberFormatException e) {
                return;
            }
        }

        operator = op;
        currentNumber = "";
        isNewOperation = true;
    }

    private void calculateResult() {
        if (currentNumber.isEmpty() && !operator.isEmpty()) {
            currentNumber = String.valueOf(firstOperand);
        }
        if (currentNumber.isEmpty() || operator.isEmpty()) return;

        double secondOperand;
        try {
            secondOperand = Double.parseDouble(currentNumber);
        } catch (NumberFormatException e) {
            tvResult.setText("Error");
            clearState();
            return;
        }

        double result = 0;

        switch (operator) {
            case "+":
                result = firstOperand + secondOperand;
                break;
            case "-":
                result = firstOperand - secondOperand;
                break;
            case "*":
                result = firstOperand * secondOperand;
                break;
            case "/":
                if (secondOperand != 0) {
                    result = firstOperand / secondOperand;
                } else {
                    tvResult.setText("Error: Div by zero");
                    clearState();
                    return;
                }
                break;
        }

        if (result == (long) result) {
            tvResult.setText(String.format("%d", (long) result));
        } else {
            tvResult.setText(String.valueOf(result));
        }

        clearState();
        try {
            firstOperand = Double.parseDouble(tvResult.getText().toString());
        } catch (NumberFormatException e) {
        }
    }

    private void clearCalculator() {
        tvResult.setText("0");
        clearState();
    }

    private void clearState() {
        currentNumber = "";
        operator = "";
        firstOperand = 0;
        isNewOperation = true;
    }
}