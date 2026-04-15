package com.example.hospital_management;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class HospitalDetailsActivity extends AppCompatActivity {

    TextView tvName, tvCity, tvAddress, tvServices, tvFacilities;
    LinearLayout doctorContainer;
    FirebaseFirestore db;
    String hospitalName;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_details);

        tvName = findViewById(R.id.tvName);
        tvCity = findViewById(R.id.tvCity);
        tvAddress = findViewById(R.id.tvAddress);
        tvServices = findViewById(R.id.tvServices);
        tvFacilities = findViewById(R.id.tvFacilities);
        doctorContainer = findViewById(R.id.doctorContainer);

        db = FirebaseFirestore.getInstance();
        hospitalName = getIntent().getStringExtra("hospital_name");

        if (hospitalName == null) {
            Toast.makeText(this, "No hospital selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadHospital();
        loadDoctors();
    }

    private void loadHospital() {
        db.collection("hospitals")
                .whereEqualTo("name", hospitalName)
                .get()
                .addOnSuccessListener(query -> {
                    if (!query.isEmpty()) {
                        DocumentSnapshot doc = query.getDocuments().get(0);

                        tvName.setText(doc.getString("name"));
                        tvCity.setText("City: " + doc.getString("city"));
                        tvAddress.setText("Address: " + doc.getString("address"));
                        tvServices.setText("Services: " + doc.get("services"));
                        tvFacilities.setText("Facilities: " + doc.get("facilities"));
                    } else {
                        Toast.makeText(this, "No data found for " + hospitalName, Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load hospital data", Toast.LENGTH_SHORT).show()
                );
    }

    private void loadDoctors() {
        db.collection("doctors")
                .whereEqualTo("hospitalName", hospitalName)   // ⚠ make sure field name is "hospital" in Firebase
                .get()
                .addOnSuccessListener(query -> {
                    doctorContainer.removeAllViews();

                    if (query.isEmpty()) {
                        Toast.makeText(this, "No doctors found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (DocumentSnapshot doc : query.getDocuments()) {

                        View v = getLayoutInflater().inflate(R.layout.item_doctor, doctorContainer, false);

                        ((TextView) v.findViewById(R.id.tvDoctorName)).setText(doc.getString("name"));
                        ((TextView) v.findViewById(R.id.tvSpec)).setText(doc.getString("specilization"));

                        String fees = doc.getString("fees");  // ✅ FIXED
                        ((TextView) v.findViewById(R.id.tvFees)).setText("₹" + fees);

                        v.setOnClickListener(view -> openBooking(doc.getString("name")));

                        doctorContainer.addView(v);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load doctors", Toast.LENGTH_SHORT).show()
                );
    }

    private void openBooking(String doctorName) {
        Intent i = new Intent(this, RequestAppointmentActivity.class);
        i.putExtra("hospital", hospitalName);
        i.putExtra("doctor", doctorName);
        startActivity(i);
    }
}
