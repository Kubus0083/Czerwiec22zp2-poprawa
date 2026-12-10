package com.example.czerwiec22zp2;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CourseEnrollment";

    private final String[] courses = {
            "Programowanie w C#",
            "Angular dla początkujących",
            "Kurs Django"
    };

    private TextView tvCourseCount;
    private LinearLayout layoutCoursesList;
    private TextInputLayout tilFullName;
    private TextInputLayout tilCourseNumber;
    private TextInputEditText etFullName;
    private TextInputEditText etCourseNumber;
    private MaterialButton btnSubmit;

    private MaterialCardView cardResult;
    private TextView tvResultName;
    private TextView tvResultCourse;
    private TextView tvResultPdfStatus;
    private MaterialButton btnOpenPdf;

    private File lastGeneratedPdfFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        displayCoursesList();
        setupListeners();
    }

    private void initViews() {
        tvCourseCount = findViewById(R.id.tvCourseCount);
        layoutCoursesList = findViewById(R.id.layoutCoursesList);
        tilFullName = findViewById(R.id.tilFullName);
        tilCourseNumber = findViewById(R.id.tilCourseNumber);
        etFullName = findViewById(R.id.etFullName);
        etCourseNumber = findViewById(R.id.etCourseNumber);
        btnSubmit = findViewById(R.id.btnSubmit);

        cardResult = findViewById(R.id.cardResult);
        tvResultName = findViewById(R.id.tvResultName);
        tvResultCourse = findViewById(R.id.tvResultCourse);
        tvResultPdfStatus = findViewById(R.id.tvResultPdfStatus);
        btnOpenPdf = findViewById(R.id.btnOpenPdf);
    }

    private void displayCoursesList() {
        tvCourseCount.setText(getString(R.string.course_count_format, courses.length));
        layoutCoursesList.removeAllViews();

        for (int i = 0; i < courses.length; i++) {
            MaterialCardView itemCard = new MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, dpToPx(8));
            itemCard.setLayoutParams(cardParams);
            itemCard.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
            itemCard.setRadius(dpToPx(10));
            itemCard.setStrokeWidth(0);

            LinearLayout itemLayout = new LinearLayout(this);
            itemLayout.setOrientation(LinearLayout.HORIZONTAL);
            itemLayout.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));

            TextView tvNumber = new TextView(this);
            tvNumber.setText(String.valueOf(i + 1));
            tvNumber.setTextColor(Color.WHITE);
            tvNumber.setTextSize(14);
            tvNumber.setTypeface(Typeface.DEFAULT_BOLD);
            tvNumber.setGravity(Gravity.CENTER);

            LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(dpToPx(28), dpToPx(28));
            tvNumber.setLayoutParams(badgeParams);

            GradientDrawable badgeDrawable = new GradientDrawable();
            badgeDrawable.setShape(GradientDrawable.OVAL);
            badgeDrawable.setColor(Color.parseColor("#2563EB"));
            tvNumber.setBackground(badgeDrawable);

            TextView tvName = new TextView(this);
            tvName.setText(courses[i]);
            tvName.setTextColor(Color.parseColor("#0F172A"));
            tvName.setTextSize(15);
            tvName.setTypeface(Typeface.DEFAULT_BOLD);

            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            nameParams.setMargins(dpToPx(12), 0, 0, 0);
            nameParams.gravity = Gravity.CENTER_VERTICAL;
            tvName.setLayoutParams(nameParams);

            itemLayout.addView(tvNumber);
            itemLayout.addView(tvName);
            itemCard.addView(itemLayout);

            layoutCoursesList.addView(itemCard);
        }
    }

    private void setupListeners() {
        btnSubmit.setOnClickListener(v -> handleFormSubmission());

        btnOpenPdf.setOnClickListener(v -> {
            if (lastGeneratedPdfFile != null) {
                openPdfFile(lastGeneratedPdfFile);
            }
        });
    }

    private void handleFormSubmission() {
        tilFullName.setError(null);
        tilCourseNumber.setError(null);

        String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String courseNumberStr = etCourseNumber.getText() != null ? etCourseNumber.getText().toString().trim() : "";

        if (fullName.isEmpty()) {
            tilFullName.setError(getString(R.string.error_empty_name));
            return;
        }

        if (courseNumberStr.isEmpty()) {
            tilCourseNumber.setError(getString(R.string.error_empty_number));
            return;
        }

        int courseNumber;
        try {
            courseNumber = Integer.parseInt(courseNumberStr);
        } catch (NumberFormatException e) {
            handleInvalidCourseNumber(fullName);
            return;
        }

        if (courseNumber >= 1 && courseNumber <= courses.length) {
            String selectedCourse = courses[courseNumber - 1];

            Log.d(TAG, "Imię i nazwisko: " + fullName);
            Log.d(TAG, "Wybrany kurs: " + selectedCourse);
            System.out.println("Imię i nazwisko: " + fullName);
            System.out.println("Wybrany kurs: " + selectedCourse);

            lastGeneratedPdfFile = generatePdfTicket(fullName, selectedCourse, courseNumber);

            tvResultName.setText(getString(R.string.result_name_format, fullName));
            tvResultCourse.setText(getString(R.string.result_course_format, courseNumber, selectedCourse));

            if (lastGeneratedPdfFile != null) {
                tvResultPdfStatus.setText(getString(R.string.result_pdf_status_format, lastGeneratedPdfFile.getName()));
            } else {
                tvResultPdfStatus.setText(R.string.result_pdf_error);
            }

            cardResult.setVisibility(View.VISIBLE);
            Toast.makeText(this, R.string.pdf_generated_success, Toast.LENGTH_LONG).show();

        } else {
            handleInvalidCourseNumber(fullName);
        }
    }

    private void handleInvalidCourseNumber(String fullName) {
        String invalidMsg = getString(R.string.invalid_course_number);

        Log.d(TAG, "Imię i nazwisko: " + fullName);
        Log.d(TAG, "Komunikat: " + invalidMsg);
        System.out.println("Imię i nazwisko: " + fullName);
        System.out.println("Komunikat: " + invalidMsg);

        tilCourseNumber.setError(invalidMsg);
        Toast.makeText(this, invalidMsg, Toast.LENGTH_SHORT).show();
        cardResult.setVisibility(View.GONE);
    }

    private File generatePdfTicket(String fullName, String courseName, int courseNumber) {
        PdfDocument pdfDocument = new PdfDocument();

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint cardBg = new Paint();
        cardBg.setColor(Color.parseColor("#F8FAFC"));
        cardBg.setStyle(Paint.Style.FILL);

        Paint cardBorder = new Paint();
        cardBorder.setColor(Color.parseColor("#2563EB"));
        cardBorder.setStyle(Paint.Style.STROKE);
        cardBorder.setStrokeWidth(3f);

        RectF ticketBox = new RectF(40, 50, 555, 430);
        canvas.drawRoundRect(ticketBox, 16, 16, cardBg);
        canvas.drawRoundRect(ticketBox, 16, 16, cardBorder);

        Paint headerBg = new Paint();
        headerBg.setColor(Color.parseColor("#2563EB"));
        headerBg.setStyle(Paint.Style.FILL);

        Path headerPath = new Path();
        headerPath.addRoundRect(new RectF(40, 50, 555, 120), new float[]{16, 16, 16, 16, 0, 0, 0, 0}, Path.Direction.CW);
        canvas.drawPath(headerPath, headerBg);

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(24);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("WEJŚCIÓWKA NA KURS", 595 / 2f, 95, titlePaint);

        Paint labelPaint = new Paint();
        labelPaint.setColor(Color.parseColor("#475569"));
        labelPaint.setTextSize(14);
        labelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        Paint valuePaint = new Paint();
        valuePaint.setColor(Color.parseColor("#0F172A"));
        valuePaint.setTextSize(15);
        valuePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#E2E8F0"));
        linePaint.setStrokeWidth(1f);

        int startY = 160;
        int spacing = 45;

        canvas.drawText("Imię i nazwisko:", 70, startY, labelPaint);
        canvas.drawText(fullName, 220, startY, valuePaint);
        canvas.drawLine(70, startY + 15, 525, startY + 15, linePaint);

        canvas.drawText("Wybrany kurs:", 70, startY + spacing, labelPaint);
        canvas.drawText(courseName, 220, startY + spacing, valuePaint);
        canvas.drawLine(70, startY + spacing + 15, 525, startY + spacing + 15, linePaint);

        canvas.drawText("Numer kursu:", 70, startY + 2 * spacing, labelPaint);
        canvas.drawText(String.valueOf(courseNumber), 220, startY + 2 * spacing, valuePaint);
        canvas.drawLine(70, startY + 2 * spacing + 15, 525, startY + 2 * spacing + 15, linePaint);

        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        String currentDateStr = sdf.format(new Date());

        canvas.drawText("Data wystawienia:", 70, startY + 3 * spacing, labelPaint);
        canvas.drawText(currentDateStr, 220, startY + 3 * spacing, valuePaint);
        canvas.drawLine(70, startY + 3 * spacing + 15, 525, startY + 3 * spacing + 15, linePaint);

        Paint footerPaint = new Paint();
        footerPaint.setColor(Color.parseColor("#16A34A"));
        footerPaint.setTextSize(13);
        footerPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        footerPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("OFICJALNE POTWIERDZENIE ZAPISU / WEJŚCIÓWKA", 595 / 2f, 395, footerPaint);

        pdfDocument.finishPage(page);

        File pdfFile = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Wejsciowka_" + System.currentTimeMillis() + ".pdf");
        try (FileOutputStream out = new FileOutputStream(pdfFile)) {
            pdfDocument.writeTo(out);
        } catch (IOException e) {
            Log.e(TAG, "Błąd podczas generowania pliku PDF", e);
            return null;
        } finally {
            pdfDocument.close();
        }

        return pdfFile;
    }

    private void openPdfFile(File file) {
        if (file == null || !file.exists()) {
            Toast.makeText(this, "Plik PDF nie istnieje.", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(Intent.createChooser(intent, "Otwórz wejściówkę (PDF)"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Brak aplikacji do otwierania plików PDF na urządzeniu.", Toast.LENGTH_LONG).show();
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}