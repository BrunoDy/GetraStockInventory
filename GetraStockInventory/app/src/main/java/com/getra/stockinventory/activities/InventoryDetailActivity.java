package com.getra.stockinventory.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.getra.stockinventory.R;
import com.getra.stockinventory.database.AppDatabase;
import com.getra.stockinventory.models.InventorySession;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class InventoryDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_detail);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Inventory History");
        }

        RecyclerView rv = findViewById(R.id.recycler_sessions);
        rv.setLayoutManager(new LinearLayoutManager(this));

        AppDatabase.getInstance(this).inventorySessionDao().getAllSessions()
                .observe(this, sessions -> rv.setAdapter(new SessionAdapter(sessions)));
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }

    static class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.VH> {
        private final List<InventorySession> sessions;
        SessionAdapter(List<InventorySession> s) { this.sessions = s; }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            View v = LayoutInflater.from(p.getContext())
                    .inflate(R.layout.item_session_row, p, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int i) {
            InventorySession s = sessions.get(i);
            h.tvName.setText(s.getName());
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            h.tvDate.setText(sdf.format(new Date(s.getCreatedAt())));
            h.tvStatus.setText(s.isCompleted() ? "✓ Completed" : "● Active");
            h.tvStatus.setTextColor(h.tvStatus.getContext().getColor(
                    s.isCompleted() ? R.color.success_green : R.color.getra_blue));
        }

        @Override public int getItemCount() { return sessions.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvDate, tvStatus;
            VH(View v) {
                super(v);
                tvName = v.findViewById(R.id.tv_session_name);
                tvDate = v.findViewById(R.id.tv_session_date);
                tvStatus = v.findViewById(R.id.tv_session_status);
            }
        }
    }
}
