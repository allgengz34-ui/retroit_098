package com.bmkg.retrofit;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;

import com.bmkg.retrofit.model.Location;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView rvLokasi;
    LocationAdapter adapter;
    List<Location> allLocations;

    String currentLevel = "provinsi";   // level awal
    String selectedParent = "";         // induk yang sedang dipilih

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvLokasi = findViewById(R.id.rvLokasi);
        rvLokasi.setLayoutManager(new LinearLayoutManager(this));

        allLocations = loadLocations();

        adapter = new LocationAdapter(filter("provinsi", ""), this::onLocationClick);
        rvLokasi.setAdapter(adapter);
    }

    private void onLocationClick(Location loc) {

        switch (loc.getType()) {

            case "provinsi":
                currentLevel = "kabupaten";
                selectedParent = loc.getCode();
                adapter.updateList(filter("kabupaten", loc.getCode()));
                break;

            case "kabupaten":
                currentLevel = "kecamatan";
                selectedParent = loc.getCode();
                adapter.updateList(filter("kecamatan", loc.getCode()));
                break;

            case "kecamatan":
                currentLevel = "desa";
                selectedParent = loc.getCode();
                adapter.updateList(filter("desa", loc.getCode()));
                break;

            case "desa":
                // DI SINI PANGGIL CUACA
                Intent intent = new Intent(MainActivity.this, WeatherActivity.class);
                intent.putExtra("kode_wilayah", loc.getCode());
                startActivity(intent);
                break;
        }
    }

    private List<Location> filter(String type, String parentCode) {
        List<Location> result = new ArrayList<>();
        for (Location l : allLocations) {
            if (l.getType().equals(type)) {
                if (parentCode.equals("") || l.getParentCode().equals(parentCode)) {
                    result.add(l);
                }
            }
        }
        return result;
    }

    private List<Location> loadLocations() {
        try {
            InputStream is = getAssets().open("lokasi.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String json = new String(buffer, "UTF-8");
            Gson gson = new Gson();

            Type listType = new TypeToken<List<Location>>() {}.getType();
            return gson.fromJson(json, listType);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ArrayList<>();
    }

}
