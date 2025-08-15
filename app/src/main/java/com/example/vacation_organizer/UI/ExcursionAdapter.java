package com.example.vacation_organizer.UI;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.vacation_organizer.entities.Excursion;
import com.example.vacation_organizer.R;

import java.util.List;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ViewHolder> {

    private List<Excursion> excursionList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Excursion excursion);
    }

    public ExcursionAdapter(List<Excursion> excursionList, OnItemClickListener listener) {
        this.excursionList = excursionList;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.excursion_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Excursion excursion = excursionList.get(position);
        holder.title.setText(excursion.title);
        holder.date.setText(excursion.excursionDate);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(excursion));
    }

    @Override
    public int getItemCount() {
        return excursionList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, date;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.excursionItemTitle);
            date = itemView.findViewById(R.id.excursionItemDate);
        }
    }
}