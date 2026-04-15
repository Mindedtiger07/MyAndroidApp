package com.example.hospital_management;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class DoctorDetailsActivity extends AppCompatActivity {

    LinearLayout container;
    String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_details);

        container = findViewById(R.id.containerDoctors);
        category = getIntent().getStringExtra("category");

        setTitle(category);

        loadDoctorsFromFirebase();
    }

    private void loadDoctorsFromFirebase() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("doctors")
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(query -> {

                    if (query.isEmpty()) {
                        Toast.makeText(this, "No doctors found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (QueryDocumentSnapshot doc : query) {
                        String name = doc.getString("name");
                        String speciality = doc.getString("speciality");
                        String experience = doc.getString("experience");
                        String fee = doc.getString("fee");

                        addDoctor(name, speciality, experience, fee);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading doctors", Toast.LENGTH_SHORT).show()
                );
    }

    private void addDoctor(String name, String speciality, String experience, String fee) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(32, 32, 32, 32);
        card.setBackgroundColor(0xFFEDE7F6);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 24);
        card.setLayoutParams(params);

        TextView tvName = new TextView(this);
        tvName.setText("👨‍⚕ " + name);
        tvName.setTextSize(18);
        tvName.setTextColor(0xFF4A148C);
        tvName.setPadding(0,0,0,8);

        TextView tvSpec = new TextView(this);
        tvSpec.setText("Speciality: " + speciality);

        TextView tvExp = new TextView(this);
        tvExp.setText("Experience: " + experience);

        TextView tvFee = new TextView(this);
        tvFee.setText("Consultation Fee: " + fee);
        tvFee.setGravity(Gravity.END);

        card.addView(tvName);
        card.addView(tvSpec);
        card.addView(tvExp);
        card.addView(tvFee);

        container.addView(card);
    }
}
