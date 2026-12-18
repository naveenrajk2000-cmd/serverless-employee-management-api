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


public class UpdateEmployeeHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final EmployeeService employeeService = new EmployeeService();


    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {

        if (!AuthorizationUtil.hasRole(input,"Admin")&& !AuthorizationUtil.hasRole(input,"HR")) {
            return new APIGatewayProxyResponseEvent().withStatusCode(403).withBody("Access denied");
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            Employee employee = mapper.readValue(input.getBody(),Employee.class);
            employeeService.updateEmployee(employee);
            return new APIGatewayProxyResponseEvent().withStatusCode(200).withBody("employee updated successfully");
        }catch(Exception e){
            return new APIGatewayProxyResponseEvent().withStatusCode(404).withBody(e.getMessage());

        }

    }

}
