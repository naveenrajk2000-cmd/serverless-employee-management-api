# Serverless Employee Management API

An end-to-end serverless application built using **Java 17 and AWS**,
providing RESTful APIs to manage employee records with secure
authentication, email notifications, and Infrastructure as Code.

## Project Overview

The Serverless Employee Management API performs employee management
operations using a serverless AWS architecture.

The application provides CRUD (Create, Read, Update, Delete) operations
through Amazon API Gateway, with AWS Lambda handling the business logic
and Amazon DynamoDB storing employee information.

Amazon Cognito provides API authentication, while Amazon SES sends
welcome emails when new employees are created.

Terraform is used to manage the AWS infrastructure.

## Architecture

``` text
                  Client
                    |
                    v
             Amazon API Gateway
                    |
                    v
             Cognito Authorizer
                    |
                    v
               AWS Lambda
                    |
                    v
             EmployeeService
               /       \\
              v         v
         DynamoDB    Amazon SES

    CloudWatch - Logging and Monitoring
    AWS X-Ray  - Distributed Tracing
    Terraform  - Infrastructure as Code
```

## Technologies

-   Java 17
-   AWS Lambda
-   Amazon API Gateway (REST API)
-   Amazon DynamoDB
-   Amazon Cognito
-   Amazon SES
-   Amazon CloudWatch
-   AWS X-Ray
-   AWS SDK for Java 2.x
-   Maven
-   Terraform
-   Postman
-   Git and GitHub

## AWS Services and Implementation

### 1. AWS Lambda

Implemented five Lambda functions to handle employee management
operations:

-   `CreateEmployeeLambda`
-   `GetEmployeesLambda`
-   `GetEmployeeByIdLambda`
-   `UpdateEmployeeLambda`
-   `DeleteEmployeeLambda`

The business logic is maintained separately in the `EmployeeService`
class.

### 2. Amazon API Gateway

Created a REST API named `EmployeeManagementAPI` to expose employee
management operations.

  HTTP Method   Endpoint            Operation
  ------------- ------------------- -------------------------
  POST          `/employees`        Create employee
  GET           `/employees`        Retrieve all employees
  GET           `/employees/{id}`   Retrieve employee by ID
  PUT           `/employees`        Update employee
  DELETE        `/employees/{id}`   Delete employee

Configured Lambda proxy integrations to connect API Gateway with the
corresponding Lambda functions.

### 3. Amazon DynamoDB

Created a DynamoDB table named `Employees` to store employee
information.

Employee attributes:

-   ID
-   Name
-   Email
-   Department
-   Salary

Implemented DynamoDB operations using AWS SDK for Java 2.x.

### 4. Amazon Cognito

Integrated an Amazon Cognito User Pool with API Gateway using a Cognito
authorizer.

All five API methods require authentication through a valid Cognito
token.

### 5. Amazon SES

Integrated Amazon Simple Email Service (SES) to send automated welcome
emails when a new employee is successfully created.

### 6. Monitoring and Tracing

-   Amazon CloudWatch for application logs and monitoring.
-   AWS X-Ray for distributed tracing.

## Application Workflow

1.  The client sends an HTTP request through Postman.
2.  API Gateway receives the request.
3.  The Cognito authorizer validates the authentication token.
4.  API Gateway forwards the request to the corresponding Lambda
    function.
5.  Lambda invokes the `EmployeeService` business logic.
6.  `EmployeeService` performs the required operation on DynamoDB.
7.  Amazon SES sends a welcome email during employee creation.
8.  Lambda returns the response through API Gateway to the client.

## API Testing

Used Postman to test and validate all five REST API operations.

Testing included:

-   Employee creation.
-   Retrieving all employees.
-   Retrieving an employee by ID.
-   Updating employee information.
-   Deleting employee records.
-   Testing authenticated API requests using Cognito tokens.

## Infrastructure as Code -- Terraform

Implemented Terraform to manage the existing AWS infrastructure.

Terraform configuration includes:

-   IAM roles and policies.
-   DynamoDB table.
-   Lambda functions.
-   API Gateway REST API.
-   API Gateway resources, methods, and integrations.
-   Cognito authorizer.
-   API Gateway deployment and stage.

Useful Terraform commands:

``` bash
terraform init
terraform fmt
terraform validate
terraform plan
```

## Project Structure

``` text
serverless-employee-management-api/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/naveen/
│   │           ├── lambda/
│   │           ├── model/
│   │           ├── service/
│   │           └── util/
│   │
│   └── test/
│       └── java/
│
├── terraform/
│   └── main.tf
│
├── pom.xml
└── README.md
```

## Build and Package

The project uses Maven and the Maven Shade Plugin to package application
dependencies into a deployable JAR.

Run the following command from the project root:

``` bash
mvn clean package
```

The generated JAR is available in the `target/` directory.

## Key Learnings

-   Building serverless applications using AWS Lambda and API Gateway.
-   Implementing CRUD operations using Java and DynamoDB.
-   Integrating Amazon Cognito for API authentication.
-   Sending automated emails using Amazon SES.
-   Implementing IAM roles and least-privilege permissions.
-   Monitoring and tracing applications using CloudWatch and X-Ray.
-   Managing existing AWS infrastructure using Terraform.
-   Testing REST APIs using Postman.

## Author

**Naveen Raj K.**

