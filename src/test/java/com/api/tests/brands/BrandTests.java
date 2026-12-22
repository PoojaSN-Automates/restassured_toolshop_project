
package com.api.tests.brands;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.automation.models.Brand;
import com.api.automation.services.BrandService;

import io.restassured.response.Response;

import io.restassured.common.mapper.TypeRef;

public class BrandTests {

    BrandService brandService = new BrandService();

    // TC_BRAND_001 - Get all brands
    @Test
    public void verifyGetAllBrands() {

        Response response = brandService.getAllBrands();

        Assert.assertEquals(response.statusCode(), 200);

        List<Brand> brands =
                response.as(new TypeRef<List<Brand>>() {});

        Assert.assertNotNull(brands,
                "Brand list should not be null");

        Assert.assertFalse(brands.isEmpty(),
                "Brand list should not be empty");

        for (Brand brand : brands) {

            Assert.assertNotNull(brand.getId(),
                    "Brand ID should not be null");

            Assert.assertNotNull(brand.getName(),
                    "Brand name should not be null");

            Assert.assertNotNull(brand.getSlug(),
                    "Brand slug should not be null");
        }

        System.out.println("Total brands: " + brands.size());

        System.out.println("First brand: "
                + brands.get(0).getName());
    }

    // TC_BRAND_002 - Get brand by ID
    @Test
    public void verifyGetBrandById() {

        // First retrieve the available brands
        Response listResponse = brandService.getAllBrands();

        Assert.assertEquals(listResponse.statusCode(), 200);

        List<Brand> brands =
                listResponse.as(new TypeRef<List<Brand>>() {});

        Assert.assertFalse(brands.isEmpty());

        // Extract an existing brand ID dynamically
        String brandId = brands.get(0).getId();

        // Retrieve that specific brand
        Response response =
                brandService.getBrandById(brandId);

        Assert.assertEquals(response.statusCode(), 200);

        Brand brand = response.as(Brand.class);

        Assert.assertEquals(brand.getId(), brandId);

        Assert.assertNotNull(brand.getName());

        Assert.assertNotNull(brand.getSlug());

        System.out.println("Brand details: " + brand.getName());
    }

    // TC_BRAND_003 - Invalid brand ID
    @Test
    public void verifyInvalidBrandId() {

        Response response =
                brandService.getBrandById(
                        "invalid-brand-id-12345");

        Assert.assertEquals(response.statusCode(), 404);

        System.out.println("Invalid brand ID handled successfully.");
    }

    // TC_BRAND_004 - Search brands
    @Test
    public void verifySearchBrands() {

        // Get a valid brand name first
        Response listResponse = brandService.getAllBrands();

        Assert.assertEquals(listResponse.statusCode(), 200);

        List<Brand> brands =
                listResponse.as(new TypeRef<List<Brand>>() {});

        Assert.assertFalse(brands.isEmpty());

        String searchText = brands.get(0).getName();

        // Search using the existing brand name
        Response response =
                brandService.searchBrands(searchText);

        Assert.assertEquals(response.statusCode(), 200);

        List<Brand> searchResults =
                response.as(new TypeRef<List<Brand>>() {});

        Assert.assertNotNull(searchResults);

        Assert.assertFalse(searchResults.isEmpty(),
                "Search should return matching brands");

        boolean matchingBrandFound = searchResults.stream()
                .anyMatch(brand ->
                        brand.getName().equalsIgnoreCase(searchText));

        Assert.assertTrue(matchingBrandFound,
                "Search results should contain the requested brand");

        System.out.println("Brand search successful: " + searchText);
    }

    // TC_BRAND_005 - Search with no matching brand
    @Test
    public void verifySearchWithNoMatchingBrand() {

        Response response =
                brandService.searchBrands(
                        "xyz-no-brand-match-987654");

        Assert.assertEquals(response.statusCode(), 200);

        List<Brand> searchResults =
                response.as(new TypeRef<List<Brand>>() {});

        Assert.assertNotNull(searchResults);

        Assert.assertTrue(searchResults.isEmpty(),
                "Search should return an empty array");
    }
}
