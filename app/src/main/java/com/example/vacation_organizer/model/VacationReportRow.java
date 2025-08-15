package com.example.vacation_organizer.model;

import java.util.List;

public class VacationReportRow {
    private String title;
    private String destination;
    private String startDate;
    private String endDate;
    private int excursionCount;
    private List<String> excursionDetails;
    private boolean isExpanded = false;

    public VacationReportRow(String title, String destination, String startDate, String endDate, int excursionCount, List<String> excursionDetails) {
        this.title = title;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.excursionCount = excursionCount;
        this.excursionDetails = excursionDetails;
    }

    public String getTitle() { return title; }
    public String getDestination() { return destination; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public int getExcursionCount() { return excursionCount; }
    public List<String> getExcursionDetails() { return excursionDetails; }
    public boolean isExpanded() { return isExpanded; }
    public void setExpanded(boolean expanded) { isExpanded = expanded; }
}