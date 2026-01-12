package id.farhan.mapgempa;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class DetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Earthquake gempa = (Earthquake) getIntent().getSerializableExtra("gempa");

        TextView tvTitle = findViewById(R.id.detail_title);
        TextView tvFull = findViewById(R.id.detail_full_info);
        ImageView imgShakemap = findViewById(R.id.img_shakemap);

        if (gempa != null) {
            tvTitle.setText("Gempa " + gempa.Magnitude + " SR");
            String info = "Waktu: " + gempa.Tanggal + " " + gempa.Jam + "\n" +
                    "Koordinat: " + gempa.Coordinates + " (" + gempa.Lintang + ", " + gempa.Bujur + ")\n" +
                    "Kedalaman: " + gempa.Kedalaman + "\n" +
                    "Wilayah: " + gempa.Wilayah + "\n" +
                    "Potensi: " + gempa.Potensi + "\n" +
                    "Keterangan: " + (gempa.Dirasakan != null ? gempa.Dirasakan : "-");
            tvFull.setText(info);

            // Load Shakemap dari BMKG
            String imageUrl = "https://data.bmkg.go.id/DataMKG/TEWS/" + gempa.Shakemap;
            Glide.with(this).load(imageUrl).into(imgShakemap);
        }
    }
}