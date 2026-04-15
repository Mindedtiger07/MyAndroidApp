package com.example.hospital_management;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class FindDoctor extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_doctor);

        CardView back = findViewById(R.id.cardFDBack);
        back.setOnClickListener(v -> finish());

        CardView familyPhysician = findViewById(R.id.cardFDFamiliyPhysician);
        familyPhysician.setOnClickListener(v -> openDoctorList("Family Physicians"));

        CardView dietician = findViewById(R.id.cardFDDietician);
        dietician.setOnClickListener(v -> openDoctorList("Dietician"));

        CardView dentist = findViewById(R.id.cardFDDentist);
        dentist.setOnClickListener(v -> openDoctorList("Dentist"));

        CardView surgeon = findViewById(R.id.cardFDSurgeon);
        surgeon.setOnClickListener(v -> openDoctorList("Surgeon"));

        CardView cardiologists = findViewById(R.id.cardFDCardiologists);
        cardiologists.setOnClickListener(v -> openDoctorList("Cardiologist"));
    }

    private void openDoctorList(String category) {
        Intent intent = new Intent(this, DoctorDetailsActivity.class);
        intent.putExtra("category", category);
        startActivity(intent);
    }
}
