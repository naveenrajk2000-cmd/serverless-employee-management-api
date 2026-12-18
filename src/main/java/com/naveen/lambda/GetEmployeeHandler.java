package com.naveen.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.naveen.model.Employee;
import com.naveen.service.EmployeeService;

import java.util.List;



public class GetEmployeeHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent>{

    private final EmployeeService employeeService = new EmployeeService();

    @Override

    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context)
    {
        try {
            List<Employee> employees = employeeService.getEmployees();
            ObjectMapper mapper = new ObjectMapper();
            return new APIGatewayProxyResponseEvent().withStatusCode(200).withBody(mapper.writeValueAsString(employees));
        }catch (Exception e){
            return new APIGatewayProxyResponseEvent().withStatusCode(404).withBody(e.getMessage());
        }

    }
}
