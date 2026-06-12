package com.crimedb.services;

import com.crimedb.repositories.CrimeRepository;
import com.crimedb.repositories.CriminalRepository;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardService {
    private final CriminalRepository criminalRepository = new CriminalRepository();
    private final CrimeRepository crimeRepository = new CrimeRepository();

    public Map<String, Integer> metrics() throws SQLException {
        Map<String, Integer> metrics = new LinkedHashMap<>();
        metrics.put("Total Criminals", criminalRepository.countActive());
        metrics.put("Wanted", criminalRepository.countWhere("status", "Wanted"));
        metrics.put("Arrested", criminalRepository.countWhere("status", "Arrested"));
        metrics.put("Released", criminalRepository.countWhere("status", "Released"));
        metrics.put("Active Cases", crimeRepository.countActiveCases());
        metrics.put("Closed Cases", crimeRepository.countClosedCases());
        metrics.put("High Risk", criminalRepository.countWhere("risk_level", "High") + criminalRepository.countWhere("risk_level", "Critical"));
        return metrics;
    }
}
