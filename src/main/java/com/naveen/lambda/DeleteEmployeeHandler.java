package com.naveen.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.naveen.model.ApiResponse;
import com.naveen.service.EmployeeService;
import com.naveen.util.AuthorizationUtil;

public class DeleteEmployeeHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final EmployeeService employeeService = new EmployeeService();

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context){

        System.out.println("Delete employee request received");

        if(!AuthorizationUtil.hasRole(input,"Admin")){
            return new APIGatewayProxyResponseEvent().withStatusCode(403).withBody("Access denied");   }


        try {
            Integer id = Integer.parseInt(input.getPathParameters().get("id"));
            System.out.println("Deleting employee with id:" + id);
            employeeService.deleteEmployee(id);
            System.out.println("Employee deleted successfully:"+id);
            return new APIGatewayProxyResponseEvent().withStatusCode(200).withBody("Employee deleted successfully");
        }catch (Exception e){
            System.out.println("Failed to delete employee:"+e.getMessage());
            return new APIGatewayProxyResponseEvent().withStatusCode(404).withBody(e.getMessage());
        }
    }
}
