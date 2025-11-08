package com.wPedometer_9069284;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText inputLoanAmount, inputInterestRate, inputDuration;
    private CardView resultCardLoan;
    private TextView textLoanResult, textLoanSchedule;
    private AppCompatButton btnCalculateLoan, btnCopyLoan, btnShareLoan, btnResetLoan;

    private final DecimalFormat df = new DecimalFormat("#0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputLoanAmount = findViewById(R.id.inputLoanAmount);
        inputInterestRate = findViewById(R.id.inputInterestRate);
        inputDuration = findViewById(R.id.inputDuration);
        resultCardLoan = findViewById(R.id.resultCardLoan);
        textLoanResult = findViewById(R.id.textLoanResult);
        textLoanSchedule = findViewById(R.id.textLoanSchedule);

        btnCalculateLoan = findViewById(R.id.btnCalculateLoan);
        btnCopyLoan = findViewById(R.id.btnCopyLoan);
        btnShareLoan = findViewById(R.id.btnShareLoan);
        btnResetLoan = findViewById(R.id.btnResetLoan);

        btnCalculateLoan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateLoan();
            }
        });

        btnCopyLoan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResultToClipboard();
            }
        });

        btnShareLoan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnResetLoan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForm();
            }
        });
    }

    private void calculateLoan() {
        String amtStr = inputLoanAmount.getText().toString().trim();
        String rateStr = inputInterestRate.getText().toString().trim();
        String durStr = inputDuration.getText().toString().trim();

        boolean hasError = false;

        if (TextUtils.isEmpty(amtStr)) {
            inputLoanAmount.setError("Enter loan amount");
            hasError = true;
        }
        if (TextUtils.isEmpty(rateStr)) {
            inputInterestRate.setError("Enter interest rate");
            hasError = true;
        }
        if (TextUtils.isEmpty(durStr)) {
            inputDuration.setError("Enter duration in months");
            hasError = true;
        }
        if (hasError) return;

        double amount;
        double rate;
        int months;

        try {
            amount = Double.parseDouble(amtStr);
            if (amount < 100) throw new NumberFormatException();
        } catch (Exception e) {
            inputLoanAmount.setError("Amount must be at least 100");
            return;
        }

        try {
            rate = Double.parseDouble(rateStr);
            if (rate < 0) throw new NumberFormatException();
        } catch (Exception e) {
            inputInterestRate.setError("Rate must be positive");
            return;
        }

        try {
            months = Integer.parseInt(durStr);
            if (months < 1) throw new NumberFormatException();
        } catch (Exception e) {
            inputDuration.setError("Duration must be 1 or more months");
            return;
        }

        double monthlyRate = rate / 12.0 / 100.0;
        double monthlyPayment = 0;
        double totalPaid = 0;
        double totalInterest = 0;

        StringBuilder schedule = new StringBuilder("Payoff schedule:\n");
        if (monthlyRate > 0) {
            monthlyPayment = (amount * monthlyRate) /
                    (1 - Math.pow(1 + monthlyRate, -months));
            double principal = amount;
            for (int m = 1; m <= months; m++) {
                double interestComponent = principal * monthlyRate;
                double principalComponent = monthlyPayment - interestComponent;
                principal -= principalComponent;
                totalPaid += monthlyPayment;
                totalInterest += interestComponent;
                schedule.append("Month ").append(m)
                        .append(": Payment ").append(df.format(monthlyPayment))
                        .append(", Interest ").append(df.format(interestComponent))
                        .append(", Remaining ").append(df.format(Math.max(principal, 0))).append("\n");
            }
        } else {
            monthlyPayment = amount / months;
            double principal = amount;
            for (int m = 1; m <= months; m++) {
                double principalComponent = monthlyPayment;
                double interestComponent = 0;
                principal -= principalComponent;
                totalPaid += monthlyPayment;
                schedule.append("Month ").append(m)
                        .append(": Payment ").append(df.format(monthlyPayment))
                        .append(", Interest 0.00")
                        .append(", Remaining ").append(df.format(Math.max(principal, 0))).append("\n");
            }
            totalInterest = 0;
        }

        String resultText = "Monthly Payment: " + df.format(monthlyPayment)
                + "\nTotal Interest: " + df.format(totalInterest)
                + "\nTotal Paid: " + df.format(totalPaid);

        textLoanResult.setText(resultText);
        textLoanSchedule.setText(schedule.toString());
        resultCardLoan.setVisibility(View.VISIBLE);
        btnCopyLoan.setVisibility(View.VISIBLE);
        btnShareLoan.setVisibility(View.VISIBLE);
    }

    private void copyResultToClipboard() {
        String result = textLoanResult.getText().toString() + "\n" + textLoanSchedule.getText().toString();
        if (TextUtils.isEmpty(result)) {
            Toast.makeText(this, "No result to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("LoanSnap Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textLoanResult.getText().toString() + "\n" + textLoanSchedule.getText().toString();
        if (TextUtils.isEmpty(result)) {
            Toast.makeText(this, "No result to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "LoanSnap breakdown:\n" + result);
        sendIntent.setType("text/plain");
        Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
        startActivity(shareIntent);
    }

    private void resetForm() {
        inputLoanAmount.setText("");
        inputInterestRate.setText("");
        inputDuration.setText("");
        resultCardLoan.setVisibility(View.GONE);
        btnCopyLoan.setVisibility(View.GONE);
        btnShareLoan.setVisibility(View.GONE);
    }
}