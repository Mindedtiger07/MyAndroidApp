package com.example.hospital_management;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Geocoder;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.json.JSONArray;
import org.json.JSONObject;

public class MapActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private ArrayAdapter<String> adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        db = FirebaseFirestore.getInstance();

        // Log hospitals from Firestore (debug)
        db.collection("hospitals")
                .get()
                .addOnSuccessListener(query -> {
                    for (QueryDocumentSnapshot doc : query) {
                        String name = doc.getString("name");
                        String city = doc.getString("city");
                        android.util.Log.d("HOSPITAL", "Hospital: " + name + " (" + city + ")");
                    }
                })
                .addOnFailureListener(e ->
                        android.util.Log.e("HOSPITAL", "Error fetching hospitals", e)
                );

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        AutoCompleteTextView searchBox = findViewById(R.id.searchBox);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line);
        searchBox.setAdapter(adapter);

        searchBox.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                searchLocation(v.getText().toString());
                return true;
            }
            return false;
        });

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                fetchSuggestions(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        mMap.setOnMarkerClickListener(marker -> {
            openHospitalDetails(marker.getTitle());
            return true;
        });

        showUserLocation();
    }

    private void openHospitalDetails(String hospitalName) {
        Intent intent = new Intent(this, HospitalDetailsActivity.class);
        intent.putExtra("hospital_name", hospitalName);
        startActivity(intent);
    }

    private void showUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null && mMap != null) {
                LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14));
                mMap.setMyLocationEnabled(true);
                fetchNearbyHospitals(latLng.latitude, latLng.longitude);
            }
        });
    }

    private void fetchNearbyHospitals(double lat, double lng) {
        String query = "[out:json];node[\"amenity\"=\"hospital\"](around:5000," + lat + "," + lng + ");out;";
        String url = "https://overpass-api.de/api/interpreter?data=" + query;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray elements = response.getJSONArray("elements");
                        for (int i = 0; i < elements.length(); i++) {
                            JSONObject obj = elements.getJSONObject(i);
                            double hLat = obj.getDouble("lat");
                            double hLng = obj.getDouble("lon");
                            String name = obj.optJSONObject("tags") != null
                                    ? obj.getJSONObject("tags").optString("name", "Hospital")
                                    : "Hospital";

                            mMap.addMarker(new MarkerOptions()
                                    .position(new LatLng(hLat, hLng))
                                    .title(name));
                        }
                    } catch (Exception e) {
                        android.util.Log.e("MAP", "Parsing error", e);
                    }
                },
                e -> android.util.Log.e("MAP", "Overpass error", e)
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void searchLocation(String locationName) {
        try {
            Geocoder geocoder = new Geocoder(this);
            var list = geocoder.getFromLocationName(locationName, 1);
            if (list != null && !list.isEmpty()) {
                var address = list.get(0);
                LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14));
                fetchNearbyHospitals(latLng.latitude, latLng.longitude);
            }
        } catch (Exception e) {
            android.util.Log.e("MAP", "Search error", e);
        }
    }

    private void fetchSuggestions(String query) {
        if (query.length() < 2) return;

        String url = "https://nominatim.openstreetmap.org/search?format=json&limit=10&countrycodes=in&q=" + query;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    adapter.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            adapter.add(obj.getString("display_name"));
                        } catch (Exception ignored) {}
                    }
                    adapter.notifyDataSetChanged();
                },
                e -> android.util.Log.e("MAP", "Suggestion error", e)
        ) {
            @Override
            public java.util.Map<String, String> getHeaders() {
                var map = new java.util.HashMap<String, String>();
                map.put("User-Agent", "HospitalManagementApp/1.0");
                return map;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
