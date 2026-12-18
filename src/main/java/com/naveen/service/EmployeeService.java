package com.naveen.service;
import com.naveen.model.Employee;
import java.util.ArrayList;
import java.util.List;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import java.util.HashMap;
import java.util.Map;
import com.amazonaws.xray.interceptors.TracingInterceptor;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;

import software.amazon.awssdk.services.dynamodb.model.*;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.Body;
import software.amazon.awssdk.services.ses.model.Content;
import software.amazon.awssdk.services.ses.model.Destination;
import software.amazon.awssdk.services.ses.model.Message;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;


public class EmployeeService {


    private final DynamoDbClient dynamoDbClient = DynamoDbClient.builder().region(Region.AP_SOUTH_1).overrideConfiguration(ClientOverrideConfiguration.builder().addExecutionInterceptor(new TracingInterceptor()).build()).build();
    private final SesClient sesClient = SesClient.builder().region(Region.AP_SOUTH_1).build();
    private void validateCreateEmployee(Employee employee){
        if(employee.getId()==null){
            throw new IllegalArgumentException("Employee id is required");
        }
        if (employee.getName()==null||employee.getName().trim().isEmpty()){
            throw new IllegalArgumentException("Employee name is required");
        }
        if (employee.getDepartment()==null||employee.getDepartment().trim().isEmpty()){
            throw new IllegalArgumentException("Department is required");
        }
        if(employee.getSalary() <= 0){
            throw new IllegalArgumentException("Salary must be greater than 0");
        }
    }


    public Employee createEmployee(Employee employee) {
        validateCreateEmployee(employee);
        Map<String, AttributeValue> item = new HashMap<>();

        Employee existingemployee = getEmployeeById(employee.getId());
        if(existingemployee!=null){
            throw new RuntimeException("Employee already exits");
        }
        item.put("id", AttributeValue.builder().n(String.valueOf(employee.getId())).build());
        item.put("name", AttributeValue.builder().s(employee.getName().toUpperCase()).build());
        item.put("email", AttributeValue.builder().s(employee.getEmail()).build());
        item.put("department", AttributeValue.builder().s(employee.getDepartment()).build());
        item.put("salary", AttributeValue.builder().n(String.valueOf(employee.getSalary())).build());
        PutItemRequest request = PutItemRequest.builder().tableName("Employees").item(item).build();
        dynamoDbClient.putItem(request);
        sendWelcomeEmail(employee);
        return employee;
    }

    public List<Employee> getEmployees() {
        ScanRequest request = ScanRequest.builder().tableName("Employees").build();
        ScanResponse response = dynamoDbClient.scan(request);
        List<Map<String, AttributeValue>> items = response.items();
        List<Employee> employees = new ArrayList<>();
        for (Map<String, AttributeValue> item : items) {
            Employee employee = new Employee();
            employee.setId(Integer.parseInt(item.get("id").n()));
            employee.setName(item.get("name").s());
            employee.setEmail(item.get("email").s());
            employee.setDepartment(item.get("department").s());
            employee.setSalary(Double.parseDouble(item.get("salary").n()));
            employees.add(employee);
        }
        return employees;
    }

    public Employee getEmployeeById(Integer id) {
        if(id==null){
            throw new RuntimeException("Employee id is required");
        }
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("id", AttributeValue.builder().n(String.valueOf(id)).build());
        GetItemRequest request1 = GetItemRequest.builder().tableName("Employees").key(key).build();
        GetItemResponse response1 = dynamoDbClient.getItem(request1);
        Map<String, AttributeValue> item = response1.item();
        if (item == null || item.isEmpty()) {
            return null;
        }
        Employee employee = new Employee();
        employee.setId(Integer.parseInt(item.get("id").n()));
        employee.setName(item.get("name").s());
        employee.setEmail(item.get("email").s());
        employee.setDepartment(item.get("department").s());
        employee.setSalary(Double.parseDouble(item.get("salary").n()));
        return employee;

    }


    public Employee updateEmployee(Employee employee) {

        if(employee.getId() == null){
            throw new RuntimeException("Employee id is required");
        }
        Employee existingEmployee = getEmployeeById(employee.getId());
        if(existingEmployee == null){
            throw new RuntimeException("Employee not found");
        }
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("id", AttributeValue.builder().n(String.valueOf(employee.getId())).build());

        StringBuilder updateExpression = new StringBuilder("SET");
        Map<String,String> expressionNames = new HashMap<>();
        Map<String,AttributeValue> expressionValues = new HashMap<>();
        if(employee.getName() != null){
            updateExpression.append("#n = :name, ");
            expressionNames.put("#n", "name");
            expressionValues.put(":name",AttributeValue.builder().s(employee.getName()).build());
        }
        if (employee.getEmail() != null){
            updateExpression.append("#e = :email, ");
            expressionNames.put("#e", "email");
            expressionValues.put(":email",AttributeValue.builder().s(employee.getEmail()).build());
        }
        if(employee.getDepartment() != null){
            updateExpression.append("#d = :department, ");
            expressionNames.put("#d", "department");
            expressionValues.put(":department",AttributeValue.builder().s(employee.getDepartment()).build());
        }
        if(employee.getSalary() != null){
            updateExpression.append("#s = :salary, ");
            expressionNames.put("#s", "salary");
            expressionValues.put(":salary",AttributeValue.builder().n(String.valueOf(employee.getSalary())).build());

        }
        if(expressionValues.isEmpty()){
           throw new RuntimeException("No fields provided to update");
        }
        updateExpression.setLength(updateExpression.length()-2);
        UpdateItemRequest request = UpdateItemRequest.builder().tableName("Employees").key(key).updateExpression(updateExpression.toString()).expressionAttributeValues(expressionValues).expressionAttributeNames(expressionNames).build();
        UpdateItemResponse response = dynamoDbClient.updateItem(request);
        return employee;


    }

         public void deleteEmployee(Integer id){

        if (id==null){
            throw new RuntimeException("Employee id is required");
        }
        Employee existingEmployee = getEmployeeById(id);
        if (existingEmployee==null){
            throw new RuntimeException("Employee not found");
        }

        Map<String,AttributeValue> key = new HashMap<>();
        key.put("id",AttributeValue.builder().n(String.valueOf(id)).build());
        DeleteItemRequest request = DeleteItemRequest.builder().tableName("Employees").key(key).build();
        DeleteItemResponse response = dynamoDbClient.deleteItem(request);

    }


        private void sendWelcomeEmail(Employee employee){

        String sender = "naveenraj2000k@gmail.com";
        Destination destination = Destination.builder().toAddresses(employee.getEmail()).build();
        Content subject = Content.builder().data("Welcome to the Company").build();
        String emailBody = "Hello" + employee.getName() + ",\n\n" + "Welcome to the Company!\n" + "Your employee ID is:" + employee.getId()
                + "\n" + "Department:" + employee.getDepartment() + "\n\n" + "Regards\n" + "Employee Management System";
        Content bodyContent = Content.builder().data(emailBody).build();
        Body body = Body.builder().text(bodyContent).build();
        Message message = Message.builder().subject(subject).body(body).build();
        SendEmailRequest request = SendEmailRequest.builder().source(sender).destination(destination).message(message).build();
        sesClient.sendEmail(request);
            }

        }









