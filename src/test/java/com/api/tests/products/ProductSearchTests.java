
package com.api.tests.products;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.api.automation.services.ProductService;
import com.api.automation.utils.ExcelUtils;

import io.restassured.response.Response;

import java.util.List;

public class ProductSearchTests {

    ProductService productService = new ProductService();

    // Excel file location
    private static final String FILE_PATH =
            "src/test/resources/testdata/ProductSearchData.xlsx";

    // Worksheet name
    private static final String SHEET_NAME = "SearchData";


    // ==========================================
    // DATA PROVIDER
    // ==========================================

    @DataProvider(name = "productSearchData")
    public Object[][] getProductSearchData() {

        return ExcelUtils.readExcelData(
                FILE_PATH,
                SHEET_NAME
        );
    }


    // ==========================================
    // DATA-DRIVEN PRODUCT SEARCH TEST
    // ==========================================

    @Test(dataProvider = "productSearchData")
    public void verifyProductSearchUsingExcel(
            String searchTerm,
            String expectedStatus,
            String expectedHasResults) {

        System.out.println("--------------------------------");
        System.out.println("Search Term: " + searchTerm);

        Response response =
                productService.searchProducts(searchTerm);

        // Validate HTTP status
        Assert.assertEquals(
                response.statusCode(),
                Integer.parseInt(expectedStatus),
                "Unexpected status for search: " + searchTerm
        );

        // Extract products from response
        List<?> products =
                response.jsonPath().getList("data");

        Assert.assertNotNull(
                products,
                "Product data is missing from response"
        );

        // Validate whether products exist
        boolean actualHasResults = !products.isEmpty();

        Assert.assertEquals(
                actualHasResults,
                Boolean.parseBoolean(expectedHasResults),
                "Unexpected search results for: " + searchTerm
        );

        System.out.println("Actual Results Found: "
                + actualHasResults);

        System.out.println("PASSED: " + searchTerm);
    }
}
