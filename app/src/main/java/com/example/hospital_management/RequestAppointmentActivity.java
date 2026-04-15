package com.example.hospital_management;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RequestAppointmentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_appointment);

        EditText edtName = findViewById(R.id.edtName);
        EditText edtReason = findViewById(R.id.edtReason);
        EditText edtDoctor = findViewById(R.id.edtDoctor);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        String hospital = getIntent().getStringExtra("hospital_name");

        btnSubmit.setOnClickListener(v -> {
            Map<String, Object> data = new HashMap<>();
            data.put("hospital", hospital);
            data.put("user", edtName.getText().toString());
            data.put("reason", edtReason.getText().toString());
            data.put("doctor", edtDoctor.getText().toString());
            data.put("status", "requested");

            FirebaseFirestore.getInstance()
                    .collection("appointments")
                    .add(data)
                    .addOnSuccessListener(d -> Toast.makeText(this, "Request sent!", Toast.LENGTH_SHORT).show());
        });
    }
}
