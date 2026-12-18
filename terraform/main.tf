terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }
}

provider "aws" {
  region = "ap-south-1"
}

resource "aws_dynamodb_table" "employees" {
  name         = "Employees"
  billing_mode = "PAY_PER_REQUEST"

  hash_key = "id"

  attribute {
    name = "id"
    type = "N"
  }
}

resource "aws_iam_role" "employee_management_lambda" {
  name        = "EmployeeManagementLambdaRole"
  description = "Allows Lambda functions to call AWS services on your behalf."
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect = "Allow"
        Principal = {
          Service = "lambda.amazonaws.com"
        }
        Action = "sts:AssumeRole"
      }
    ]
  })
}

resource "aws_iam_role_policy" "dynamodb_policy" {

  name = "EmployeeLambdaDynamoDBPolicy"

  role = aws_iam_role.employee_management_lambda.id

  policy = jsonencode({
    Version = "2012-10-17"

    Statement = [
      {
        Effect = "Allow"

        Action = [
          "dynamodb:GetItem",
          "dynamodb:PutItem",
          "dynamodb:UpdateItem",
          "dynamodb:DeleteItem",
          "dynamodb:Scan"
        ]

        Resource = "arn:aws:dynamodb:ap-south-1:833237060481:table/Employees"
      }
    ]
  })
}

resource "aws_iam_role_policy" "ses_policy" {
  name = "SESSendEmailPolicy"

  role = aws_iam_role.employee_management_lambda.id

  policy = jsonencode({
    Version = "2012-10-17"

    Statement = [
      {
        Effect = "Allow"

        Action = [
          "ses:SendEmail"
        ]

        Resource = "arn:aws:ses:ap-south-1:833237060481:identity/naveenrajk2000@gmail.com"
      }
    ]
  })
}

resource "aws_lambda_function" "create_employee" {
  function_name = "CreateEmployeeLambda"

  role = aws_iam_role.employee_management_lambda.arn

  runtime = "java17"
  handler = "com.naveen.lambda.CreateEmployeeHandler::handleRequest"

  filename = "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"

  source_code_hash = filebase64sha256(
    "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"
  )

  memory_size = 512
  timeout     = 15

  architectures = ["x86_64"]
}

resource "aws_lambda_function" "get_employee_by_id" {
  function_name = "GetEmployeeByIdLambda"

  role = aws_iam_role.employee_management_lambda.arn

  runtime = "java17"
  handler = "com.naveen.lambda.GetEmployeeByIdHandler::handleRequest"

  filename = "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"

  source_code_hash = filebase64sha256(
    "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"
  )

  memory_size = 512
  timeout     = 15

  architectures = ["x86_64"]
}

resource "aws_lambda_function" "delete_employee" {
  function_name = "DeleteEmployeeLambda"

  role = aws_iam_role.employee_management_lambda.arn

  runtime = "java17"
  handler = "com.naveen.lambda.DeleteEmployeeHandler::handleRequest"

  filename = "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"

  source_code_hash = filebase64sha256(
    "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"
  )

  memory_size = 512
  timeout     = 15

  architectures = ["x86_64"]
}

resource "aws_lambda_function" "get_employee" {
  function_name = "GetEmployeesLambda"

  role = aws_iam_role.employee_management_lambda.arn

  runtime = "java17"
  handler = "com.naveen.lambda.GetEmployeeHandler::handleRequest"

  filename = "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"

  source_code_hash = filebase64sha256(
    "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"
  )

  memory_size = 512
  timeout     = 15

  architectures = ["x86_64"]
}

resource "aws_lambda_function" "update_employee" {
  function_name = "UpdateEmployeeLambda"

  role = aws_iam_role.employee_management_lambda.arn

  runtime = "java17"
  handler = "com.naveen.lambda.UpdateEmployeeHandler::handleRequest"

  filename = "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"

  source_code_hash = filebase64sha256(
    "../target/serverless-employee-management-api-1.0-SNAPSHOT.jar"
  )

  memory_size = 512
  timeout     = 15

  architectures = ["x86_64"]
}

resource "aws_api_gateway_rest_api" "employee_api" {
  name        = "EmployeeManagementAPI"
  description = "Employee CRUD API"

  endpoint_configuration {
    types = ["REGIONAL"]
  }

  security_policy = "TLS_1_0"
}

resource "aws_api_gateway_resource" "employees" {
  rest_api_id = aws_api_gateway_rest_api.employee_api.id
  parent_id   = aws_api_gateway_rest_api.employee_api.root_resource_id
  path_part   = "employees"
}

resource "aws_api_gateway_resource" "employee_id" {
  rest_api_id = aws_api_gateway_rest_api.employee_api.id
  parent_id   = aws_api_gateway_resource.employees.id
  path_part   = "{id}"
}

resource "aws_api_gateway_authorizer" "cognito" {
  name            = "CognitoAuthorizer"
  rest_api_id     = aws_api_gateway_rest_api.employee_api.id
  type            = "COGNITO_USER_POOLS"
  provider_arns   = ["arn:aws:cognito-idp:ap-south-1:833237060481:userpool/ap-south-1_1jNvkO7mr"]
  identity_source = "method.request.header.Authorization"
}

resource "aws_api_gateway_method" "get_employees" {
  rest_api_id   = aws_api_gateway_rest_api.employee_api.id
  resource_id   = aws_api_gateway_resource.employees.id
  http_method   = "GET"
  authorization = "COGNITO_USER_POOLS"
  authorizer_id = aws_api_gateway_authorizer.cognito.id
}

resource "aws_api_gateway_integration" "get_employees" {
  rest_api_id             = aws_api_gateway_rest_api.employee_api.id
  resource_id             = aws_api_gateway_resource.employees.id
  http_method             = aws_api_gateway_method.get_employees.http_method
  integration_http_method = "POST"
  type                    = "AWS_PROXY"
  uri                     = aws_lambda_function.get_employee.invoke_arn
  content_handling        = "CONVERT_TO_TEXT"
}

resource "aws_api_gateway_method" "create_employee" {
  rest_api_id   = aws_api_gateway_rest_api.employee_api.id
  resource_id   = aws_api_gateway_resource.employees.id
  http_method   = "POST"
  authorization = "COGNITO_USER_POOLS"
  authorizer_id = aws_api_gateway_authorizer.cognito.id
}

resource "aws_api_gateway_integration" "create_employee" {
  rest_api_id             = aws_api_gateway_rest_api.employee_api.id
  resource_id             = aws_api_gateway_resource.employees.id
  http_method             = aws_api_gateway_method.create_employee.http_method
  integration_http_method = "POST"
  type                    = "AWS_PROXY"
  uri                     = aws_lambda_function.create_employee.invoke_arn
  content_handling        = "CONVERT_TO_TEXT"
}

resource "aws_api_gateway_method" "update_employee" {
  rest_api_id   = aws_api_gateway_rest_api.employee_api.id
  resource_id   = aws_api_gateway_resource.employees.id
  http_method   = "PUT"
  authorization = "COGNITO_USER_POOLS"
  authorizer_id = aws_api_gateway_authorizer.cognito.id
}

resource "aws_api_gateway_integration" "update_employee" {
  rest_api_id             = aws_api_gateway_rest_api.employee_api.id
  resource_id             = aws_api_gateway_resource.employees.id
  http_method             = aws_api_gateway_method.update_employee.http_method
  integration_http_method = "POST"
  type                    = "AWS_PROXY"
  uri                     = aws_lambda_function.update_employee.invoke_arn
  content_handling        = "CONVERT_TO_TEXT"
}

resource "aws_api_gateway_method" "get_employee_by_id" {
  rest_api_id   = aws_api_gateway_rest_api.employee_api.id
  resource_id   = aws_api_gateway_resource.employee_id.id
  http_method   = "GET"
  authorization = "COGNITO_USER_POOLS"
  authorizer_id = aws_api_gateway_authorizer.cognito.id

  request_parameters = {
    "method.request.path.id" = true
  }
}

resource "aws_api_gateway_integration" "get_employee_by_id" {
  rest_api_id             = aws_api_gateway_rest_api.employee_api.id
  resource_id             = aws_api_gateway_resource.employee_id.id
  http_method             = aws_api_gateway_method.get_employee_by_id.http_method
  integration_http_method = "POST"
  type                    = "AWS_PROXY"
  uri                     = aws_lambda_function.get_employee_by_id.invoke_arn
  content_handling        = "CONVERT_TO_TEXT"
}

resource "aws_api_gateway_method" "delete_employee" {
  rest_api_id   = aws_api_gateway_rest_api.employee_api.id
  resource_id   = aws_api_gateway_resource.employee_id.id
  http_method   = "DELETE"
  authorization = "COGNITO_USER_POOLS"
  authorizer_id = aws_api_gateway_authorizer.cognito.id
  request_parameters = {
    "method.request.path.id" = true
  }
}

resource "aws_api_gateway_integration" "delete_employee" {
  rest_api_id             = aws_api_gateway_rest_api.employee_api.id
  resource_id             = aws_api_gateway_resource.employee_id.id
  http_method             = aws_api_gateway_method.delete_employee.http_method
  integration_http_method = "POST"
  type                    = "AWS_PROXY"
  uri                     = aws_lambda_function.delete_employee.invoke_arn
  content_handling        = "CONVERT_TO_TEXT"
}

resource "aws_api_gateway_deployment" "employee_api" {
  rest_api_id = aws_api_gateway_rest_api.employee_api.id

  depends_on = [
    aws_api_gateway_integration.get_employees,
    aws_api_gateway_integration.create_employee,
    aws_api_gateway_integration.update_employee,
    aws_api_gateway_integration.get_employee_by_id,
    aws_api_gateway_integration.delete_employee
  ]
}

resource "aws_api_gateway_stage" "dev" {
  rest_api_id   = aws_api_gateway_rest_api.employee_api.id
  stage_name    = "dev"
  deployment_id = aws_api_gateway_deployment.employee_api.id

  xray_tracing_enabled = true
}



