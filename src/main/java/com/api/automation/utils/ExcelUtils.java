
package com.api.automation.utils;

import java.io.FileInputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public class ExcelUtils {

    public static Object[][] readExcelData(
            String filePath,
            String sheetName) {

        try (FileInputStream file =
                     new FileInputStream(filePath);

             Workbook workbook =
                     WorkbookFactory.create(file)) {

            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                throw new IllegalArgumentException(
                        "Sheet not found: " + sheetName);
            }

            int rowCount = sheet.getLastRowNum();

            int columnCount =
                    sheet.getRow(0).getLastCellNum();

            Object[][] data =
                    new Object[rowCount][columnCount];

            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= rowCount; i++) {

                Row row = sheet.getRow(i);

                for (int j = 0; j < columnCount; j++) {

                    if (row == null || row.getCell(j) == null) {
                        data[i - 1][j] = "";
                    } else {
                        data[i - 1][j] =
                                formatter.formatCellValue(
                                        row.getCell(j));
                    }
                }
            }

            return data;

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to read Excel file: " + filePath,
                    e);
        }
    }
}
