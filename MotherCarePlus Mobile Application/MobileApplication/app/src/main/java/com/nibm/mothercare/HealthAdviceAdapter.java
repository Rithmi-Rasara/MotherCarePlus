package com.nibm.mothercare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HealthAdviceAdapter extends RecyclerView.Adapter<HealthAdviceAdapter.VH> {

    private final List<HealthAdvice> data = new ArrayList<>();

    public void setData(List<HealthAdvice> list) {
        data.clear();
        if (list != null) {
            data.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.health_advice_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        HealthAdvice ha = data.get(position);
        String cat = ha.getCategory() != null ? ha.getCategory() : "Care Advice";
        String target = ha.getMotherName() != null && !ha.getMotherName().isEmpty()
                ? ha.getMotherName()
                : "Assigned Mothers";
        holder.meta.setText(cat + "  •  " + target);
        holder.title.setText(ha.getTitle() != null ? ha.getTitle() : "");
        holder.desc.setText(ha.getDescription() != null ? ha.getDescription() : "");

        String date = ha.getCreatedAt() != null ? ha.getCreatedAt() : "";
        String by = ha.getMidwifeName() != null ? ("By " + ha.getMidwifeName()) : "";
        holder.date.setText((!by.isEmpty() ? by + "  •  " : "") + date);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView meta, title, desc, date;

        VH(View itemView) {
            super(itemView);
            meta = itemView.findViewById(R.id.tvAdviceMeta);
            title = itemView.findViewById(R.id.tvAdviceTitle);
            desc = itemView.findViewById(R.id.tvAdviceDesc);
            date = itemView.findViewById(R.id.tvAdviceDate);
        }
    }
}
