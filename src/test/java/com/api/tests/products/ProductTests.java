
package com.api.tests.products;

import java.math.BigDecimal;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.automation.models.Product;
import com.api.automation.models.ProductListResponse;
import com.api.automation.services.ProductService;

import io.restassured.response.Response;

public class ProductTests {

    ProductService productService = new ProductService();

    // TC_PROD_001 - Get all products
    @Test
    public void verifyGetAllProducts() {

        Response response = productService.getAllProducts();

        Assert.assertEquals(response.statusCode(), 200);

        ProductListResponse productResponse =
                response.as(ProductListResponse.class);

        Assert.assertNotNull(productResponse.getData());
        Assert.assertFalse(productResponse.getData().isEmpty());

        Product firstProduct = productResponse.getData().get(0);

        Assert.assertNotNull(firstProduct.getId());
        Assert.assertNotNull(firstProduct.getName());
        Assert.assertNotNull(firstProduct.getPrice());

        System.out.println("Total products: "
                + productResponse.getTotal());

        System.out.println("First product: "
                + firstProduct.getName());
    }

    // TC_PROD_002 - Get product by ID
    @Test
    public void verifyGetProductById() {

        Response listResponse = productService.getAllProducts();

        Assert.assertEquals(listResponse.statusCode(), 200);

        ProductListResponse productList =
                listResponse.as(ProductListResponse.class);

        String productId = productList.getData().get(0).getId();

        Response response =
                productService.getProductById(productId);

        Assert.assertEquals(response.statusCode(), 200);

        Product product = response.as(Product.class);

        Assert.assertEquals(product.getId(), productId);
        Assert.assertNotNull(product.getName());
        Assert.assertNotNull(product.getPrice());

        System.out.println("Product details: "
                + product.getName());
    }

    // TC_PROD_003 - Invalid product ID
    @Test
    public void verifyInvalidProductId() {

        Response response =
                productService.getProductById(
                        "invalid-product-id-12345");

        Assert.assertEquals(response.statusCode(), 404);

        System.out.println("Invalid product ID handled successfully.");
    }

    // TC_PROD_004 - Search products
    @Test
    public void verifySearchProducts() {

        Response response =
                productService.searchProducts("pliers");

        Assert.assertEquals(response.statusCode(), 200);

        ProductListResponse searchResponse =
                response.as(ProductListResponse.class);

        Assert.assertNotNull(searchResponse.getData());
        Assert.assertFalse(searchResponse.getData().isEmpty());

        System.out.println("Search results: "
                + searchResponse.getData().size());
    }

    // TC_PROD_005 - Search with no matching results
    @Test
    public void verifySearchWithNoMatchingProducts() {

        Response response =
                productService.searchProducts(
                        "xyz-no-product-match-987654");

        Assert.assertEquals(response.statusCode(), 200);

        ProductListResponse searchResponse =
                response.as(ProductListResponse.class);

        Assert.assertNotNull(searchResponse.getData());

        Assert.assertTrue(
                searchResponse.getData().isEmpty(),
                "Search should return no matching products");
    }

    // TC_PROD_006 - Filter products by price
    @Test
    public void verifyFilterProductsByPrice() {

        int minimumPrice = 10;
        int maximumPrice = 100;

        Response response =
                productService.filterProductsByPrice(
                        minimumPrice, maximumPrice);

        Assert.assertEquals(response.statusCode(), 200);

        ProductListResponse filterResponse =
                response.as(ProductListResponse.class);

        Assert.assertNotNull(filterResponse.getData());

        for (Product product : filterResponse.getData()) {

            Assert.assertTrue(
                    product.getPrice().compareTo(
                            BigDecimal.valueOf(minimumPrice)) >= 0,
                    "Product price should be at least minimum price");

            Assert.assertTrue(
                    product.getPrice().compareTo(
                            BigDecimal.valueOf(maximumPrice)) <= 0,
                    "Product price should not exceed maximum price");
        }

        System.out.println("Price filtering validated.");
    }

    // TC_PROD_007 - Sort products by price ascending
    @Test
    public void verifySortProductsByPrice() {

        Response response =
                productService.sortProductsByPrice();

        Assert.assertEquals(response.statusCode(), 200);

        ProductListResponse sortResponse =
                response.as(ProductListResponse.class);

        Assert.assertNotNull(sortResponse.getData());

        List<Product> products = sortResponse.getData();

        for (int i = 0; i < products.size() - 1; i++) {

            BigDecimal currentPrice =
                    products.get(i).getPrice();

            BigDecimal nextPrice =
                    products.get(i + 1).getPrice();

            Assert.assertTrue(
                    currentPrice.compareTo(nextPrice) <= 0,
                    "Products should be sorted by ascending price");
        }

        System.out.println("Product price sorting validated.");
    }

    // TC_PROD_008 - Pagination
    @Test
    public void verifyProductPagination() {

        Response pageOneResponse =
                productService.getProductsByPage(1);

        Response pageTwoResponse =
                productService.getProductsByPage(2);

        Assert.assertEquals(pageOneResponse.statusCode(), 200);
        Assert.assertEquals(pageTwoResponse.statusCode(), 200);

        ProductListResponse pageOne =
                pageOneResponse.as(ProductListResponse.class);

        ProductListResponse pageTwo =
                pageTwoResponse.as(ProductListResponse.class);

        Assert.assertEquals(pageOne.getCurrentPage(), 1);
        Assert.assertEquals(pageTwo.getCurrentPage(), 2);

        Assert.assertNotNull(pageOne.getData());
        Assert.assertNotNull(pageTwo.getData());

        Assert.assertNotEquals(
                pageOne.getData().get(0).getId(),
                pageTwo.getData().get(0).getId(),
                "First product on each page should differ");

        System.out.println("Pagination validated.");
    }

    // TC_PROD_009 - Invalid page number
    @Test
    public void verifyInvalidPageNumber() {

        Response response =
                productService.getProductsByPage(999999);

        Assert.assertEquals(response.statusCode(), 200);

        ProductListResponse pageResponse =
                response.as(ProductListResponse.class);

        Assert.assertNotNull(pageResponse.getData());

        System.out.println("Invalid page returned "
                + pageResponse.getData().size()
                + " products.");
    }
}
