package com.example.czerwiec22zp2;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "ZapisyNaKurs";
    private static final String PREFS_NAME = "KursyPrefs";
    private static final String KEY_ENROLLMENTS = "enrollments_json";

    // Tablica kursów — zmiana jej długości automatycznie aktualizuje nagłówek i listę
    private final String[] courses = {
            "Programowanie w C#",
            "Angular dla początkujących",
            "Kurs Django"
    };

    private final List<String> enrollments = new ArrayList<>();

    private EditText etStudentName;
    private EditText etCourseNumber;
    private TextView tvStatusMessage;
    private TextView tvEnrollmentsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tvCoursesCount = findViewById(R.id.tvCoursesCount);
        TextView tvCoursesList = findViewById(R.id.tvCoursesList);
        etStudentName = findViewById(R.id.etStudentName);
        etCourseNumber = findViewById(R.id.etCourseNumber);
        Button btnEnroll = findViewById(R.id.btnEnroll);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        tvEnrollmentsList = findViewById(R.id.tvEnrollmentsList);

        renderCourses(tvCoursesCount, tvCoursesList);
        loadEnrollments();
        updateEnrollmentsView();

        btnEnroll.setOnClickListener(v -> handleEnrollment());
    }

    private void renderCourses(TextView tvCoursesCount, TextView tvCoursesList) {
        tvCoursesCount.setText("Liczba kursów: " + courses.length);

        StringBuilder numberedList = new StringBuilder();
        for (int i = 0; i < courses.length; i++) {
            numberedList.append(i + 1).append(". ").append(courses[i]);
            if (i < courses.length - 1) {
                numberedList.append("\n");
            }
        }
        tvCoursesList.setText(numberedList.toString());
    }

    private void handleEnrollment() {
        String studentName = etStudentName.getText().toString().trim();
        String courseNumberRaw = etCourseNumber.getText().toString().trim();

        if (studentName.isEmpty()) {
            etStudentName.setError("Podaj imię i nazwisko");
            tvStatusMessage.setTextColor(Color.parseColor("#B02A37"));
            tvStatusMessage.setText("Błąd: pole imienia i nazwiska nie może być puste.");
            return;
        }

        if (courseNumberRaw.isEmpty()) {
            etCourseNumber.setError("Podaj numer kursu");
            Log.i(TAG, "Nieprawidłowy numer kursu");
            tvStatusMessage.setTextColor(Color.parseColor("#B02A37"));
            tvStatusMessage.setText("Nieprawidłowy numer kursu");
            return;
        }

        int courseNumber = Integer.parseInt(courseNumberRaw);
        if (courseNumber < 1 || courseNumber > courses.length) {
            Log.i(TAG, "Nieprawidłowy numer kursu");
            tvStatusMessage.setTextColor(Color.parseColor("#B02A37"));
            tvStatusMessage.setText("Nieprawidłowy numer kursu");
            return;
        }

        String selectedCourse = courses[courseNumber - 1];

        Log.i(TAG, studentName);
        Log.i(TAG, selectedCourse);

        enrollments.add(studentName + " -> " + selectedCourse);
        saveEnrollments();
        updateEnrollmentsView();

        tvStatusMessage.setTextColor(Color.parseColor("#0A3622"));
        tvStatusMessage.setText("Zapisano: " + studentName + " na kurs \"" + selectedCourse + "\"");
        Toast.makeText(this, "Zapisano do kursu: " + selectedCourse, Toast.LENGTH_SHORT).show();

        etStudentName.setText("");
        etCourseNumber.setText("");
    }

    private void saveEnrollments() {
        JSONArray jsonArray = new JSONArray(enrollments);
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString(KEY_ENROLLMENTS, jsonArray.toString()).apply();
    }

    private void loadEnrollments() {
        enrollments.clear();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedJson = prefs.getString(KEY_ENROLLMENTS, "[]");

        try {
            JSONArray jsonArray = new JSONArray(savedJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                enrollments.add(jsonArray.getString(i));
            }
        } catch (JSONException e) {
            Log.e(TAG, "Błąd podczas wczytywania zapisów", e);
        }
    }

    private void updateEnrollmentsView() {
        if (enrollments.isEmpty()) {
            tvEnrollmentsList.setText("Brak zapisów.");
            return;
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < enrollments.size(); i++) {
            builder.append(i + 1).append(". ").append(enrollments.get(i));
            if (i < enrollments.size() - 1) {
                builder.append("\n");
            }
        }
        tvEnrollmentsList.setText(builder.toString());
    }
}