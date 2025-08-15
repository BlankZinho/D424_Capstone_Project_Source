package com.example.vacation_organizer.repository;

import com.example.vacation_organizer.dao.VacationDao;
import com.example.vacation_organizer.entities.Excursion;
import com.example.vacation_organizer.entities.Vacation;
import com.example.vacation_organizer.entities.VacationWithExcursions;
import com.example.vacation_organizer.model.VacationReportRow;

import java.util.ArrayList;
import java.util.List;

public class VacationRepository {

    private final VacationDao vacationDao;

    public VacationRepository(VacationDao vacationDao) {
        this.vacationDao = vacationDao;
    }

    public boolean tryDeleteVacation(Vacation vacation, int userId) {
        Vacation resolvedVacation = vacationDao.getVacationByIdForUser(vacation.vacationId, userId);
        if (resolvedVacation == null) return false;

        int count = vacationDao.getExcursionCountForVacationByUser(vacation.vacationId, userId);
        if (count > 0) return false;

        vacationDao.deleteVacation(vacation);
        return true;
    }

    public List<VacationWithExcursions> searchVacationsWithExcursions(String query, int userId) {
        return vacationDao.searchVacationsWithExcursionsForUser(query, userId);
    }

    public List<VacationReportRow> generateVacationReport(String month, String year, int userId) {
        List<VacationWithExcursions> vacations = vacationDao.getVacationsWithExcursionsByMonthAndYearForUser(month, year, userId);
        List<VacationReportRow> report = new ArrayList<>();

        for (VacationWithExcursions vwe : vacations) {
            Vacation v = vwe.vacation;
            List<String> excursionDetails = new ArrayList<>();
            for (Excursion e : vwe.excursions) {
                excursionDetails.add(e.title + " (" + e.excursionDate + ")");
            }

            report.add(new VacationReportRow(
                    v.title,
                    v.destination,
                    v.startDate,
                    v.endDate,
                    vwe.excursions.size(),
                    excursionDetails
            ));
        }

        return report;
    }
}