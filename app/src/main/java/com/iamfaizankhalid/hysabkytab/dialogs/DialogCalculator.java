package com.iamfaizankhalid.hysabkytab.dialogs;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.helper.InputFilterEditText;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.CalculatorValueListener;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class DialogCalculator extends DialogFragment {
    private TextView textView;
    private EditText edittext;
    private ImageView imageView;
    private CalculatorValueListener calculatorValueListener;
    private TextView infoTextView;
    private int calculatorValue;
    private TextView rsTextView;
    private PrefManager prefManager;
    private Double calculatorAmount;
    private StringBuilder builder;
    private String calculatorText;
    private String currency;
    private View calculatorView;
    private TextView buttonzeroTextView;
    private TextView buttononeTextView;
    private TextView buttontwoTextView;
    private TextView buttonthreeTextView;
    private TextView buttonfourTextView;
    private TextView buttonfiveTextView;
    private TextView buttonsixTextView;
    private TextView buttonsevenTextView;
    private TextView buttoneightTextView;
    private TextView buttonnineTextView;
    private TextView buttonaddTextView;
    private TextView buttonsubtractTextView;
    private TextView buttondivideTextView;
    private TextView buttonmultiplyTextView;
    private TextView buttonequalTextView;
    private TextView calculatorTextView;
    private TextView doneTextView;

    private String currentOperator = "";
    private String previousOperator = "";
    private List<Double> amountList = new ArrayList<>();
    private List<String> calculatorTextList = new ArrayList<>();

    private void handleDigit(String digit) {
        if (!this.previousOperator.equals("")) {
            this.edittext.setText("");
            this.previousOperator = "";
        }
        this.edittext.setText(this.edittext.getText().toString() + digit);
        this.calculatorTextList.add(digit);
    }

    private void appendOperatorToInfo(char operator, String operatorText) {
        if (this.edittext.getText().toString().equals("")) {
            return;
        }
        if (this.checkState()) {
            this.amountList.add(FormatUtils.parseAmount(this.edittext.getText().toString().trim()));
            this.infoTextView.setText(this.infoTextView.getText().toString()
                    + this.edittext.getText().toString() + " " + operatorText + " ");
        } else {
            try {
                this.builder = new StringBuilder(this.infoTextView.getText().toString());
                this.builder.setCharAt(this.infoTextView.length() - 2, operator);
                this.infoTextView.setText(this.builder);
            } catch (StringIndexOutOfBoundsException unused) {
                this.infoTextView.setText(this.edittext.getText().toString() + " " + operatorText + " ");
            }
        }
    }

    private int currentOperationCode() {
        String operator = this.currentOperator;
        if (operator.equals("*")) {
            return 0;
        }
        if (operator.equals("+")) {
            return 1;
        }
        if (operator.equals("-")) {
            return 2;
        }
        if (operator.equals("/")) {
            return 3;
        }
        return -1;
    }

    private boolean isDivideByZero(int operation) {
        return operation == 3 && this.amountList.get(1) == 0.0d;
    }

    private void calculate(int operation) {
        double first = this.amountList.get(0);
        double second = this.amountList.get(1);
        switch (operation) {
            case 0:
                this.calculatorAmount = first * second;
                break;
            case 1:
                this.calculatorAmount = first + second;
                break;
            case 2:
                this.calculatorAmount = first - second;
                break;
            case 3:
                this.calculatorAmount = first / second;
                break;
        }
    }

    private void displayCalculatorAmount() {
        if (this.calculatorAmount % 1.0d == 0.0d) {
            this.edittext.setText(new DecimalFormat("#").format(this.calculatorAmount));
        } else {
            this.edittext.setText(String.valueOf(this.calculatorAmount));
        }
    }

    private void replaceAmountsWithResult() {
        this.amountList.clear();
        this.amountList.add(this.calculatorAmount);
    }

    private void clearForDivisionByZero() {
        Toast.makeText(getActivity(), "Can not divide by 0", Toast.LENGTH_SHORT).show();
        this.infoTextView.setText("");
        this.edittext.setText("");
        this.amountList.clear();
        this.currentOperator = "";
        this.previousOperator = "";
        this.calculatorTextList.clear();
    }

    private void handlePlus() {
        appendOperatorToInfo('+', "+");
        if (this.amountList.size() > 1 && this.checkState()) {
            int operation = currentOperationCode();
            if (isDivideByZero(operation)) {
                clearForDivisionByZero();
                return;
            }
            if (operation >= 0) {
                calculate(operation);
            }
            displayCalculatorAmount();
            replaceAmountsWithResult();
            return;
        }
        this.calculatorTextList.add("+");
        this.currentOperator = "+";
        this.previousOperator = "+";
    }

    private void handleMinus() {
        appendOperatorToInfo('-', "-");
        if (this.amountList.size() > 1) {
            if (this.checkState()) {
                int operation = currentOperationCode();
                if (isDivideByZero(operation)) {
                    clearForDivisionByZero();
                    return;
                }
                if (operation >= 0) {
                    calculate(operation);
                }
                return;
            }
            if (this.calculatorAmount > 0.0d) {
                displayCalculatorAmount();
            }
            this.amountList.clear();
            this.amountList.add(this.calculatorAmount);
        }
        this.calculatorTextList.add("-");
        this.currentOperator = "-";
        this.previousOperator = "+";
    }

    private void handleMultiply() {
        appendOperatorToInfo('*', "*");
        if (this.amountList.size() > 1 && this.checkState()) {
            int operation = currentOperationCode();
            if (isDivideByZero(operation)) {
                clearForDivisionByZero();
                return;
            }
            if (operation >= 0) {
                calculate(operation);
            }
            if (this.calculatorAmount != null) {
                displayCalculatorAmount();
                replaceAmountsWithResult();
            }
            return;
        }
        this.calculatorTextList.add("*");
        this.currentOperator = "*";
        this.previousOperator = "*";
    }

    private void handleDivide() {
        appendOperatorToInfo('/', "/");
        if (this.amountList.size() > 1 && this.checkState()) {
            int operation = currentOperationCode();
            if (isDivideByZero(operation)) {
                clearForDivisionByZero();
                return;
            }
            if (operation >= 0) {
                calculate(operation);
            }
            displayCalculatorAmount();
            replaceAmountsWithResult();
            return;
        }
        this.calculatorTextList.add("/");
        this.currentOperator = "/";
        this.previousOperator = "/";
    }

    private void handleEquals() {
        if (!this.edittext.getText().toString().equals("")
                && !this.currentOperator.equals("")
                && this.checkState()) {
            this.amountList.add(FormatUtils.parseAmount(this.edittext.getText().toString().trim()));
        }
        if (this.amountList.size() > 1 && !this.currentOperator.equals("")) {
            int operation = currentOperationCode();
            if (isDivideByZero(operation)) {
                clearForDivisionByZero();
                return;
            }
            if (operation >= 0) {
                calculate(operation);
            }
            if (this.calculatorAmount != null) {
                displayCalculatorAmount();
            }
            this.amountList.clear();
            this.amountList.add(this.calculatorAmount);
            return;
        }
        this.infoTextView.setText("");
        this.currentOperator = "";
        this.previousOperator = "";
    }

    private void handleBackspace() {
        if (this.edittext.getText().toString().length() != 0) {
            this.edittext.setText(formatText(this.edittext.getText().toString()));
        }
    }

    private void handleClear() {
        this.infoTextView.setText("");
        this.edittext.setText("");
        this.amountList.clear();
        this.currentOperator = "";
        this.previousOperator = "";
        this.calculatorTextList.clear();
    }

    private void handleDecimal() {
        if (this.edittext.getText().toString().contains(".")) {
            return;
        }
        this.edittext.setText(this.edittext.getText().toString() + ".");
    }

    private void handleConfirm() {
        if (this.calculatorValue != 0) {
            this.calculatorValueListener.onCalculatorResult(String.valueOf(this.calculatorValue));
        } else if (this.calculatorValueListener != null) {
            this.calculatorValueListener.onCalculatorResult(this.edittext.getText().toString());
        }
        getDialog().dismiss();
    }

    private void handleCancel() {
        getDialog().dismiss();
    }

    @SuppressLint({"ValidFragment"})
    public DialogCalculator(CalculatorValueListener calculatorValueListener) {
        this.calculatorValueListener = calculatorValueListener;
    }

    public String formatText(String edittextText) {
        return edittextText.substring(0, edittextText.length() - 1);
    }

    private void loadArguments() {
        Bundle arguments = getArguments();
        if (arguments != null) {
            this.calculatorText = arguments.getString("value");
            this.currency = arguments.getString("currency");
        }
    }

    private void restoreCalculatorState() {
        if (this.prefManager.getUserCurrecny() != null) {
            this.rsTextView.setText(this.currency);
        }
        String restoreText = this.calculatorText;
        if (restoreText != null) {
            this.edittext.setText(restoreText);
            String restoreValue = this.calculatorText.replaceAll(",", "");
            this.calculatorText = restoreValue;
            this.calculatorTextList.add(restoreValue);
        }
    }

    public boolean checkState() {
        try {
            List<String> list = this.calculatorTextList;
            if (!list.get(list.size() - 1).equals("+")) {
                List<String> textlist = this.calculatorTextList;
                if (!textlist.get(textlist.size() - 1).equals("-")) {
                    List<String> starCheckTokens = this.calculatorTextList;
                    if (!starCheckTokens.get(starCheckTokens.size() - 1).equals("*")) {
                        List<String> slashCheckTokens = this.calculatorTextList;
                        if (!slashCheckTokens.get(slashCheckTokens.size() - 1).equals("/")) {
                            return true;
                        }
                    }
                }
            }
            return false;
        } catch (Exception unused) {
            return true;
        }
    }

    private void bindViews(View bindView) {
        this.buttonzeroTextView = (TextView) bindView.findViewById(R.id.buttonZero);
        this.buttononeTextView = (TextView) bindView.findViewById(R.id.buttonOne);
        this.buttontwoTextView = (TextView) bindView.findViewById(R.id.buttonTwo);
        this.buttonthreeTextView = (TextView) bindView.findViewById(R.id.buttonThree);
        this.buttonfourTextView = (TextView) bindView.findViewById(R.id.buttonFour);
        this.buttonfiveTextView = (TextView) bindView.findViewById(R.id.buttonFive);
        this.buttonsixTextView = (TextView) bindView.findViewById(R.id.buttonSix);
        this.buttonsevenTextView = (TextView) bindView.findViewById(R.id.buttonSeven);
        this.buttoneightTextView = (TextView) bindView.findViewById(R.id.buttonEight);
        this.buttonnineTextView = (TextView) bindView.findViewById(R.id.buttonNine);
        this.buttonaddTextView = (TextView) bindView.findViewById(R.id.buttonAdd);
        this.buttonsubtractTextView = (TextView) bindView.findViewById(R.id.buttonSubtract);
        this.buttondivideTextView = (TextView) bindView.findViewById(R.id.buttonDivide);
        this.buttonmultiplyTextView = (TextView) bindView.findViewById(R.id.buttonMultiply);
        this.buttonequalTextView = (TextView) bindView.findViewById(R.id.buttonEqual);
        this.edittext = (EditText) bindView.findViewById(R.id.editText);
        this.imageView = (ImageView) bindView.findViewById(R.id.iv_clear);
        this.doneTextView = (TextView) bindView.findViewById(R.id.tv_done);
        this.textView = (TextView) bindView.findViewById(R.id.tv_cancel);
        this.infoTextView = (TextView) bindView.findViewById(R.id.tv_info);
        this.calculatorTextView = (TextView) bindView.findViewById(R.id.buttonDot);
        this.rsTextView = (TextView) bindView.findViewById(R.id.tv_rs);
    }

    private void setupCalculatorListeners() {
        this.buttonzeroTextView.setOnClickListener(clickedView -> handleDigit("0"));
        this.buttononeTextView.setOnClickListener(clickedView -> handleDigit("1"));
        this.buttontwoTextView.setOnClickListener(clickedView -> handleDigit("2"));
        this.buttonthreeTextView.setOnClickListener(clickedView -> handleDigit("3"));
        this.buttonfourTextView.setOnClickListener(clickedView -> handleDigit("4"));
        this.buttonfiveTextView.setOnClickListener(clickedView -> handleDigit("5"));
        this.buttonsixTextView.setOnClickListener(clickedView -> handleDigit("6"));
        this.buttonsevenTextView.setOnClickListener(clickedView -> handleDigit("7"));
        this.buttoneightTextView.setOnClickListener(clickedView -> handleDigit("8"));
        this.buttonnineTextView.setOnClickListener(clickedView -> handleDigit("9"));
        this.buttonaddTextView.setOnClickListener(clickedView -> handlePlus());
        this.buttonsubtractTextView.setOnClickListener(clickedView -> handleMinus());
        this.buttonmultiplyTextView.setOnClickListener(clickedView -> handleMultiply());
        this.buttondivideTextView.setOnClickListener(clickedView -> handleDivide());
        this.buttonequalTextView.setOnClickListener(clickedView -> handleEquals());
        this.imageView.setOnClickListener(clickedView -> handleBackspace());
        this.imageView.setOnLongClickListener(longClickedView -> {
            handleClear();
            return true;
        });
        this.calculatorTextView.setOnClickListener(clickedView -> handleDecimal());
        this.doneTextView.setOnClickListener(clickedView -> handleConfirm());
        this.textView.setOnClickListener(clickedView -> handleCancel());
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.calculatorView = layoutInflater.inflate(R.layout.dialog_calculator, viewGroup, false);
        getDialog().getWindow().requestFeature(1);
        this.prefManager = new PrefManager(getActivity());
        loadArguments();
        bindViews(this.calculatorView);
        restoreCalculatorState();
        setupCalculatorListeners();
        this.edittext.setFilters(new InputFilter[]{new InputFilterEditText(2, 9, true, "")});
        return this.calculatorView;
    }

    public DialogCalculator() {
    }
}
