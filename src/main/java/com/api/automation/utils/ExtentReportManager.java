
package com.api.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentReportManager {

    private static ExtentReports extent;

    public static ExtentReports getExtentReports() {

        if (extent == null) {

            String reportPath =
                    System.getProperty("user.dir")
                    + "/reports/Toolshop-ExtentReport.html";

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(reportPath);

            sparkReporter.config()
                    .setDocumentTitle("Toolshop API Automation Report");

            sparkReporter.config()
                    .setReportName("REST Assured API Test Results");

            extent = new ExtentReports();

            extent.attachReporter(sparkReporter);

            extent.setSystemInfo("Project", "Toolshop API Automation");
            extent.setSystemInfo("Framework", "REST Assured");
            extent.setSystemInfo("Test Runner", "TestNG");
            extent.setSystemInfo("Language", "Java");
        }

        return extent;
    }

    public static void flushReport() {

        if (extent != null) {
            extent.flush();
        }
    }
}
