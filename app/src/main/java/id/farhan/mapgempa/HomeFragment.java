package id.farhan.mapgempa;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private WebView webView;
    private TextView tvMag, tvDate, tvWilayah, tvKedalaman;
    private CardView cardLatest;
    private Earthquake latestQuake;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        webView = view.findViewById(R.id.map_webview);
        tvMag = view.findViewById(R.id.tv_magnitude);
        tvDate = view.findViewById(R.id.tv_date);
        tvWilayah = view.findViewById(R.id.tv_wilayah);
        tvKedalaman = view.findViewById(R.id.tv_kedalaman);
        cardLatest = view.findViewById(R.id.card_latest_gempa);

        setupWebView();
        fetchEarthquakeData();

        cardLatest.setOnClickListener(v -> {
            if (latestQuake != null) {
                Intent intent = new Intent(getActivity(), DetailActivity.class);
                intent.putExtra("gempa", latestQuake);
                startActivity(intent);
            }
        });

        return view;
    }

    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
    }

    private void fetchEarthquakeData() {
        OkHttpClient client = new OkHttpClient();
        // Mengambil data gempaterkini agar bisa memetakan semua titik di riwayat
        Request request = new Request.Builder()
                .url("https://data.bmkg.go.id/DataMKG/TEWS/gempaterkini.json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {}

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String jsonData = response.body().string();
                    JsonObject jsonObject = new Gson().fromJson(jsonData, JsonObject.class);
                    JsonArray gempaArray = jsonObject.getAsJsonObject("Infogempa")
                            .getAsJsonArray("gempa");

                    Type listType = new TypeToken<List<Earthquake>>() {}.getType();
                    List<Earthquake> listGempa = new Gson().fromJson(gempaArray, listType);

                    if (getActivity() != null && listGempa != null && !listGempa.isEmpty()) {
                        // Gempa terbaru adalah item pertama dalam list
                        latestQuake = listGempa.get(0);
                        getActivity().runOnUiThread(() -> updateUI(latestQuake, listGempa));
                    }
                }
            }
        });
    }

    private void updateUI(Earthquake latest, List<Earthquake> listGempa) {
        // Update tampilan card dengan informasi gempa paling baru
        tvMag.setText(latest.Magnitude + " SR");
        tvDate.setText(latest.Tanggal + " | " + latest.Jam);
        tvWilayah.setText(latest.Wilayah);
        tvKedalaman.setText("Kedalaman: " + latest.Kedalaman);

        // Membuat script JavaScript untuk menambahkan semua marker dari list gempa
        StringBuilder markersScript = new StringBuilder();
        for (Earthquake g : listGempa) {
            String[] coords = g.Coordinates.split(",");
            if (coords.length == 2) {
                markersScript.append("L.marker([").append(coords[0]).append(", ").append(coords[1]).append("])")
                        .append(".addTo(map).bindPopup('")
                        .append("<b>").append(g.Wilayah).append("</b><br>")
                        .append("Magnitudo: ").append(g.Magnitude).append(" SR<br>")
                        .append(g.Tanggal).append(" ").append(g.Jam)
                        .append("');\n");
            }
        }

        // Ambil koordinat pusat dari gempa terbaru
        String[] centerCoords = latest.Coordinates.split(",");
        String lat = centerCoords[0];
        String lon = centerCoords[1];

        // Load peta Leaflet dengan semua marker
        String html = "<html><head>" +
                "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'/>" +
                "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>" +
                "<style>#map { height: 100%; width: 100%; margin:0; padding:0; }</style>" +
                "</head><body>" +
                "<div id='map'></div>" +
                "<script>" +
                "var map = L.map('map').setView([" + lat + ", " + lon + "], 5);" +
                "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png').addTo(map);" +
                markersScript.toString() +
                "</script></body></html>";

        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
    }
}