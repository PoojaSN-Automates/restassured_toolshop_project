
package com.api.tests.categories;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.automation.models.Category;
import com.api.automation.services.CategoryService;

import io.restassured.response.Response;
import io.restassured.common.mapper.TypeRef;

public class CategoryTests {

    CategoryService categoryService = new CategoryService();

    // TC_CAT_001 - Get all categories
    @Test
    public void verifyGetAllCategories() {

        Response response =
                categoryService.getAllCategories();

        Assert.assertEquals(response.statusCode(), 200);

        List<Category> categories =
                response.as(new TypeRef<List<Category>>() {});

        Assert.assertNotNull(categories);

        Assert.assertFalse(categories.isEmpty(),
                "Category list should not be empty");

        for (Category category : categories) {

            Assert.assertNotNull(category.getId());
            Assert.assertNotNull(category.getName());
            Assert.assertNotNull(category.getSlug());
        }

        System.out.println("Total categories: "
                + categories.size());

        System.out.println("First category: "
                + categories.get(0).getName());
    }

    // TC_CAT_002 - Get category tree
    @Test
    public void verifyGetCategoryTree() {

        Response response =
                categoryService.getCategoryTree();

        Assert.assertEquals(response.statusCode(), 200);

        List<Category> categories =
                response.as(new TypeRef<List<Category>>() {});

        Assert.assertNotNull(categories);

        Assert.assertFalse(categories.isEmpty());

        System.out.println("Category tree retrieved successfully.");

        // Check whether the response contains subcategories
        for (Category category : categories) {

            if (category.getSubCategories() != null
                    && !category.getSubCategories().isEmpty()) {

                System.out.println(
                        "Category: " + category.getName());

                System.out.println(
                        "Subcategories: "
                        + category.getSubCategories().size());
            }
        }
    }

    // TC_CAT_003 - Get category by ID
    @Test
    public void verifyGetCategoryById() {

        // Retrieve available categories
        Response listResponse =
                categoryService.getAllCategories();

        Assert.assertEquals(listResponse.statusCode(), 200);

        List<Category> categories =
                listResponse.as(new TypeRef<List<Category>>() {});

        Assert.assertFalse(categories.isEmpty());

        // Extract an existing category ID
        String categoryId = categories.get(0).getId();

        // Retrieve specific category
        Response response =
                categoryService.getCategoryById(categoryId);

        Assert.assertEquals(response.statusCode(), 200);

        Category category = response.as(Category.class);

        Assert.assertEquals(category.getId(), categoryId);

        Assert.assertNotNull(category.getName());

        Assert.assertNotNull(category.getSlug());

        System.out.println("Category details: "
                + category.getName());
    }

    // TC_CAT_004 - Invalid category ID
    @Test
    public void verifyInvalidCategoryId() {

        Response response =
                categoryService.getCategoryById(
                        "invalid-category-id-12345");

        Assert.assertEquals(response.statusCode(), 404);

        System.out.println(
                "Invalid category ID handled successfully.");
    }

    // TC_CAT_005 - Search categories
    @Test
    public void verifySearchCategories() {

        // Retrieve existing category name
        Response listResponse =
                categoryService.getAllCategories();

        Assert.assertEquals(listResponse.statusCode(), 200);

        List<Category> categories =
                listResponse.as(new TypeRef<List<Category>>() {});

        Assert.assertFalse(categories.isEmpty());

        String searchText = categories.get(0).getName();

        // Search using existing category name
        Response response =
                categoryService.searchCategories(searchText);

        Assert.assertEquals(response.statusCode(), 200);

        List<Category> searchResults =
                response.as(new TypeRef<List<Category>>() {});

        Assert.assertNotNull(searchResults);

        Assert.assertFalse(searchResults.isEmpty());

        boolean matchingCategoryFound =
                searchResults.stream()
                    .anyMatch(category ->
                        category.getName()
                            .equalsIgnoreCase(searchText));

        Assert.assertTrue(matchingCategoryFound,
                "Matching category should be present");

        System.out.println("Category search successful: "
                + searchText);
    }

    // TC_CAT_006 - Search with no matching category
    @Test
    public void verifySearchWithNoMatchingCategory() {

        Response response =
                categoryService.searchCategories(
                        "xyz-no-category-match-987654");

        Assert.assertEquals(response.statusCode(), 200);

        List<Category> searchResults =
                response.as(new TypeRef<List<Category>>() {});

        Assert.assertNotNull(searchResults);

        Assert.assertTrue(searchResults.isEmpty(),
                "Search should return an empty list");
    }
}
