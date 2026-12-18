package com.naveen.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.naveen.model.ApiResponse;
import com.naveen.model.Employee;
import com.naveen.service.EmployeeService;
import com.naveen.util.AuthorizationUtil;

import java.util.List;

public class CreateEmployeeHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent>{

   private final EmployeeService employeeService = new EmployeeService();
@Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input,Context context)
    {

        if (!AuthorizationUtil.hasRole(input,"Admin")&& !AuthorizationUtil.hasRole(input,"HR")){
            return new APIGatewayProxyResponseEvent().withStatusCode(403).withBody("Access denied");
    }

        try {
            ObjectMapper mapper = new ObjectMapper();
            Employee employee = mapper.readValue(input.getBody(), Employee.class);
            employeeService.createEmployee(employee);
            return new APIGatewayProxyResponseEvent().withStatusCode(201).withBody("Employee created successfully");
        }catch(IllegalArgumentException e){
            return new APIGatewayProxyResponseEvent().withStatusCode(400).withBody(e.getMessage());
        }catch (Exception e){
            e.printStackTrace();
            return new APIGatewayProxyResponseEvent().withStatusCode(500).withBody("Internal server error:" + e.getMessage());
        }

    }
}

