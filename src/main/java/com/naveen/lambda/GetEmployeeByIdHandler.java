package com.naveen.lambda;


import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.naveen.util.AuthorizationUtil;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.naveen.model.ApiResponse;
import com.naveen.model.Employee;
import com.naveen.service.EmployeeService;

public class GetEmployeeByIdHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final EmployeeService employeeService = new EmployeeService();


    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context){

        try {
            Integer id = Integer.parseInt(input.getPathParameters().get("id"));
            Employee employee= employeeService.getEmployeeById(id);
           ObjectMapper mapper = new ObjectMapper();
           return  new APIGatewayProxyResponseEvent().withStatusCode(200).withBody(mapper.writeValueAsString(employee));
        }catch (Exception e){
            return new APIGatewayProxyResponseEvent().withStatusCode(404).withBody(e.getMessage());
        }
    }
}
