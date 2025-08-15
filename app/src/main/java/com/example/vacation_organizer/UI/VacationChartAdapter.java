package com.example.vacation_organizer.UI;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.model.VacationReportRow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class VacationChartAdapter extends RecyclerView.Adapter<VacationChartAdapter.ChartViewHolder> {

    private List<VacationReportRow> reportData = new ArrayList<>();

    public void setReportData(List<VacationReportRow> data) {
        reportData = new ArrayList<>(data);
        Collections.sort(reportData, Comparator.comparing(VacationReportRow::getStartDate));
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.vacation_report_row, parent, false);
        return new ChartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChartViewHolder holder, int position) {
        VacationReportRow row = reportData.get(position);

        holder.title.setText(row.getTitle());
        holder.destination.setText(row.getDestination());
        holder.startDate.setText(row.getStartDate());
        holder.endDate.setText(row.getEndDate());
        holder.excursionCount.setText(String.valueOf(row.getExcursionCount()));

        // Toggle excursion visibility
        boolean expanded = row.isExpanded();
        holder.excursionContainer.setVisibility(expanded ? View.VISIBLE : View.GONE);
        holder.expandButton.setImageResource(expanded ? R.drawable.ic_expand_less : R.drawable.ic_expand_more);

        holder.expandButton.setOnClickListener(v -> {
            row.setExpanded(!expanded);
            notifyItemChanged(position);
        });

        // Populate excursion details
        holder.excursionContainer.removeAllViews();
        if (expanded) {
            List<String> details = row.getExcursionDetails();
            for (String detail : details) {
                TextView excursionView = new TextView(holder.itemView.getContext());
                excursionView.setText("• " + detail);
                excursionView.setTextColor(holder.itemView.getResources().getColor(R.color.black));
                excursionView.setPadding(16, 4, 16, 4);
                holder.excursionContainer.addView(excursionView);
            }
        }
    }

    @Override
    public int getItemCount() {
        return reportData.size();
    }

    static class ChartViewHolder extends RecyclerView.ViewHolder {
        TextView title, destination, startDate, endDate, excursionCount;
        ImageButton expandButton;
        LinearLayout excursionContainer;

        public ChartViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.columnTitle);
            destination = itemView.findViewById(R.id.columnDestination);
            startDate = itemView.findViewById(R.id.columnStartDate);
            endDate = itemView.findViewById(R.id.columnEndDate);
            excursionCount = itemView.findViewById(R.id.columnExcursionCount);
            expandButton = itemView.findViewById(R.id.expandButton);
            excursionContainer = itemView.findViewById(R.id.excursionContainer);
        }
    }
}