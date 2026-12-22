# Toolshop REST Assured API Automation Framework

## 1. Project Overview

This project is an API automation framework developed using Java, REST Assured, Maven, and TestNG.

It automates the APIs of the [Practice Software Testing Toolshop](https://practicesoftwaretesting.com/), an e-commerce practice application.

The framework covers functional testing, negative testing, authentication, data-driven testing, API chaining, and end-to-end purchase workflows.

## 2. Technologies Used

| Technology | Purpose |
|---|---|
| Java 25 | Programming language |
| Maven | Build and dependency management |
| REST Assured 6.3.0 | API automation |
| TestNG 7.12.0 | Test execution and test management |
| Jackson | JSON serialization and deserialization |
| Apache POI | Excel data-driven testing |
| ExtentReports 5.1.2 | HTML test reporting |
| Log4j2 | Logging |
| JSON Schema Validator | API response schema validation |
| Eclipse IDE | Development environment |

## 3. Application Details

**Frontend:** https://practicesoftwaretesting.com/

**API Base URL:** https://api.practicesoftwaretesting.com

**API Documentation:** https://api.practicesoftwaretesting.com/api/documentation

## 4. Project Structure

```text
restassured-toolshop-project
│
├── src/main/java
│   └── com.api.automation
│       ├── clients
│       │   └── RequestSpec.java
│       │
│       ├── config
│       │   └── ConfigReader.java
│       │
│       ├── models
│       │   ├── LoginRequest.java
│       │   ├── LoginResponse.java
│       │   ├── RegisterRequest.java
│       │   ├── RegisterResponse.java
│       │   ├── Product.java
│       │   ├── Brand.java
│       │   ├── Category.java
│       │   ├── Cart models
│       │   └── Invoice models
│       │
│       ├── services
│       │   ├── AuthService.java
│       │   ├── UserService.java
│       │   ├── ProductService.java
│       │   ├── BrandService.java
│       │   ├── CategoryService.java
│       │   ├── CartService.java
│       │   └── InvoiceService.java
│       │
│       └── utils
│           ├── ExcelUtils.java
│           ├── ExtentReportManager.java
│           └── TestListener.java
│
├── src/main/resources
│   └── config.properties
│
├── src/test/java
│   └── com.api.tests
│       ├── auth
│       ├── products
│       ├── brands
│       ├── categories
│       ├── cart
│       ├── checkout
│       └── E2ETests.java
│
├── src/test/resources
│   ├── schemas
│   │   └── invoice-schema.json
│   │
│   └── testdata
│       └── ProductSearchData.xlsx
│
├── reports
│   └── Toolshop-ExtentReport.html
│
├── pom.xml
├── testng.xml
└── README.md
```

## 5. Modules and Test Coverage

| Module | Test Coverage |
|---|---|
| Authentication | Registration, login, invalid credentials, token reuse |
| Products | Listing, search, filtering, sorting, pagination, product details |
| Brands | Listing, search, brand details |
| Categories | Listing, search, category details, category tree |
| Cart | Create cart, add product, update quantity, remove product, delete cart |
| Checkout and Invoice | Checkout, invoice creation, invoice retrieval, negative scenarios |
| End-to-End | Register → Login → Product → Cart → Checkout → Invoice |

## 6. Framework Features

- Reusable request specifications.
- Centralized configuration management.
- Service layer for API operations.
- POJOs for request and response handling.
- Authentication token management and reuse.
- Positive and negative API testing.
- API response assertions.
- API chaining.
- JSON Schema validation.
- Excel-based data-driven testing using TestNG DataProvider.
- ExtentReports HTML reporting.
- TestNG listeners.
- Maven-based execution.

## 7. Configuration

The API base URL is maintained in:

`src/main/resources/config.properties`

```properties
baseUrl=https://api.practicesoftwaretesting.com
```

Authentication credentials are supplied through environment variables:

```text
TOOLSHOP_EMAIL
TOOLSHOP_PASSWORD
```

Do not commit passwords, access tokens, or other sensitive credentials to GitHub.

## 8. How to Run the Project

### Prerequisites

- Java 25
- Maven
- Eclipse IDE or another Java IDE
- Git

### Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### Navigate to the project

```bash
cd restassured-toolshop-project
```

### Configure environment variables

Set the following environment variables before executing the tests:

```text
TOOLSHOP_EMAIL
TOOLSHOP_PASSWORD
```

### Execute the complete TestNG suite

```bash
mvn clean test
```

The Maven Surefire plugin uses `testng.xml` to execute the configured test suite.

## 9. Test Reports

ExtentReports generates an HTML execution report.

Report location:

```text
reports/Toolshop-ExtentReport.html
```

The report contains:

- Test names
- Passed test cases
- Failed test cases
- Skipped test cases
- Failure details and exceptions

Open the generated HTML file in a browser to view the report.

## 10. Future Enhancements

- GitHub Actions CI/CD integration.
- Docker-based test execution.
- Improved parallel execution.
- Additional API coverage and validations.
