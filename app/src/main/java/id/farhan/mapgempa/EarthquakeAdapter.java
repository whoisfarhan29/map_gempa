package id.farhan.mapgempa;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class EarthquakeAdapter extends RecyclerView.Adapter<EarthquakeAdapter.ViewHolder> {

    private List<Earthquake> list;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Earthquake gempa);
    }

    public EarthquakeAdapter(List<Earthquake> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_earthquake, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Earthquake gempa = list.get(position);
        holder.tvMag.setText(gempa.Magnitude);
        holder.tvWilayah.setText(gempa.Wilayah);
        holder.tvWaktu.setText(gempa.Tanggal + " " + gempa.Jam);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(gempa));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMag, tvWilayah, tvWaktu;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMag = itemView.findViewById(R.id.item_mag);
            tvWilayah = itemView.findViewById(R.id.item_wilayah);
            tvWaktu = itemView.findViewById(R.id.item_waktu);
        }
    }
}