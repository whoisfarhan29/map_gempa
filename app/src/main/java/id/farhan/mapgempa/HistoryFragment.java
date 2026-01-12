package id.farhan.mapgempa;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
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

public class HistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private EarthquakeAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private List<Earthquake> earthquakeList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        recyclerView = view.findViewById(R.id.rv_history);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new EarthquakeAdapter(earthquakeList, gempa -> {
            Intent intent = new Intent(getActivity(), DetailActivity.class);
            intent.putExtra("gempa", gempa);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::fetchHistoryData);

        fetchHistoryData();

        return view;
    }

    private void fetchHistoryData() {
        swipeRefresh.setRefreshing(true);
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url("https://data.bmkg.go.id/DataMKG/TEWS/gempaterkini.json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> swipeRefresh.setRefreshing(false));
                }
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String jsonData = response.body().string();
                    JsonObject jsonObject = new Gson().fromJson(jsonData, JsonObject.class);
                    JsonArray gempaArray = jsonObject.getAsJsonObject("Infogempa")
                            .getAsJsonArray("gempa");

                    Type listType = new TypeToken<List<Earthquake>>() {}.getType();
                    List<Earthquake> fetchedData = new Gson().fromJson(gempaArray, listType);

                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            earthquakeList.clear();
                            earthquakeList.addAll(fetchedData);
                            adapter.notifyDataSetChanged();
                            swipeRefresh.setRefreshing(false);
                        });
                    }
                }
            }
        });
    }
}