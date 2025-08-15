package com.example.vacation_organizer.UI;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.entities.Excursion;
import com.example.vacation_organizer.entities.Vacation;
import com.example.vacation_organizer.entities.VacationWithExcursions;

import java.util.List;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {

    private List<VacationWithExcursions> vacationList;
    private final OnItemClickListener listener;
    private final int currentUserId;

    public interface OnItemClickListener {
        void onItemClick(Vacation vacation, int userId);
        void onItemLongClick(Vacation vacation, int userId);
    }

    public VacationAdapter(List<VacationWithExcursions> vacationList, int currentUserId, OnItemClickListener listener) {
        this.vacationList = vacationList;
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setVacationList(List<VacationWithExcursions> vacationList) {
        this.vacationList = vacationList;
        notifyDataSetChanged();
    }

    public void setSearchResults(List<VacationWithExcursions> searchResults) {
        this.vacationList = searchResults;
        notifyDataSetChanged();
    }

    @Override
    public VacationViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.vacation_list_item, parent, false);
        return new VacationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(VacationViewHolder holder, int position) {
        VacationWithExcursions vacationWithExcursions = vacationList.get(position);
        Vacation vacation = vacationWithExcursions.vacation;
        List<Excursion> excursions = vacationWithExcursions.excursions;

        String titleText = (vacation.title != null && !vacation.title.isEmpty())
                ? vacation.title : vacation.destination;
        holder.titleView.setText(titleText);
        holder.destinationView.setText("Destination: " + vacation.destination);

        if (excursions != null && !excursions.isEmpty()) {
            StringBuilder formattedList = new StringBuilder();
            for (Excursion e : excursions) {
                formattedList.append("• ").append(e.title).append("\n");
            }
            holder.excursionListView.setText(formattedList.toString().trim());
        } else {
            holder.excursionListView.setText("No excursions added");
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(vacation, currentUserId));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onItemLongClick(vacation, currentUserId);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return vacationList != null ? vacationList.size() : 0;
    }

    static class VacationViewHolder extends RecyclerView.ViewHolder {
        TextView titleView;
        TextView destinationView;
        TextView excursionListView;

        VacationViewHolder(View itemView) {
            super(itemView);
            titleView = itemView.findViewById(R.id.vacationTitle);
            destinationView = itemView.findViewById(R.id.vacationDestination);
            excursionListView = itemView.findViewById(R.id.excursionList);
        }
    }
}