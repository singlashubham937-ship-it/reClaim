package com.reclaim.service;

import com.reclaim.model.LostReport;
import com.reclaim.repository.LostReportRepository;
import com.reclaim.util.IdGenerator;
import java.util.ArrayList;

public class LostReportService {
    private LostReportRepository lostReportRepository;

    public LostReportService(LostReportRepository lostReportRepository) {
        this.lostReportRepository = lostReportRepository;
    }

    public LostReport reportLostItem(int finderId, int itemId, String description) {
        if (description == null || description.trim().isEmpty()) {
            System.out.println("Report description cannot be empty.");
            return null;
        }
        int reportId = IdGenerator.nextLostReportId();
        LostReport report = new LostReport(reportId, itemId, finderId, description);
        lostReportRepository.addReport(report);
        System.out.println("Lost report submitted. Report ID: " + reportId);
        return report;
    }

    public ArrayList<LostReport> getReportsByFinderId(int finderId) {
        return lostReportRepository.getReportsByFinderId(finderId);
    }

    public ArrayList<LostReport> getAllReports() { return lostReportRepository.getAllReports(); }

    public LostReport getReportById(int reportId) { return lostReportRepository.getReportById(reportId); }
}
