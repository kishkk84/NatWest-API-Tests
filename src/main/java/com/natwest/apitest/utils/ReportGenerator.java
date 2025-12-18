package com.natwest.apitest.utils;

import net.masterthought.cucumber.Configuration;
import net.masterthought.cucumber.ReportBuilder;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ReportGenerator {

    public static void main(String[] args) {
        File reportOutputDirectory = new File("build/reports/cucumber-report");

        if (!reportOutputDirectory.exists()) {
            reportOutputDirectory.mkdirs();
        }

        List<String> jsonFiles = new ArrayList<>();
        jsonFiles.add("build/reports/cucumber-report/cucumber-json-report.json");

        Configuration configuration = new Configuration(reportOutputDirectory, "NatWest API Testing");
        configuration.setBuildNumber("1");

        ReportBuilder reportBuilder = new ReportBuilder(jsonFiles, configuration);
        reportBuilder.generateReports();
    }
}

