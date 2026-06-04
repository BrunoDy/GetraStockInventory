package com.getra.stockinventory.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.getra.stockinventory.R;
import com.getra.stockinventory.models.InventoryItem;

import java.util.ArrayList;
import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    public interface OnItemActionListener {
        void onDelete(InventoryItem item);
        void onEditQuantity(InventoryItem item);
    }

    private List<InventoryItem> items = new ArrayList<>();
    private final OnItemActionListener listener;
    private final Context context;

    public InventoryAdapter(Context context, OnItemActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setItems(List<InventoryItem> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<InventoryItem> getItems() {
        return items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_inventory_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InventoryItem item = items.get(position);
        holder.bind(item, position + 1);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRowNum, tvBarcode, tvArticleNumber, tvDescription, tvQuantity;
        ImageButton btnDelete, btnEdit;

        ViewHolder(View v) {
            super(v);
            tvRowNum = v.findViewById(R.id.tv_row_num);
            tvBarcode = v.findViewById(R.id.tv_barcode);
            tvArticleNumber = v.findViewById(R.id.tv_article_number);
            tvDescription = v.findViewById(R.id.tv_description);
            tvQuantity = v.findViewById(R.id.tv_quantity);
            btnDelete = v.findViewById(R.id.btn_delete_item);
            btnEdit = v.findViewById(R.id.btn_edit_quantity);
        }

        void bind(InventoryItem item, int position) {
            tvRowNum.setText(String.valueOf(position));
            tvBarcode.setText(item.getBarcode());
            tvArticleNumber.setText(item.getArticleNumber() != null ? item.getArticleNumber() : "-");
            tvDescription.setText(item.getArticleDescription() != null ? item.getArticleDescription() : "-");
            tvQuantity.setText(String.valueOf(item.getQuantity()));

            // Highlight newly scanned items
            if (System.currentTimeMillis() - item.getLastScanned() < 2000) {
                itemView.setBackgroundColor(context.getColor(R.color.scan_highlight));
            } else {
                itemView.setBackgroundColor(position % 2 == 0
                        ? context.getColor(R.color.row_even)
                        : context.getColor(R.color.row_odd));
            }

            btnDelete.setOnClickListener(v -> listener.onDelete(item));
            btnEdit.setOnClickListener(v -> listener.onEditQuantity(item));
        }
    }
}
