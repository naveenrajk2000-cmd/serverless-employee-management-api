package com.naveen.util;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;

import java.util.Map;

public class AuthorizationUtil {

    public static boolean hasRole(APIGatewayProxyRequestEvent input,String role){

        Map<String,Object> authorizer = input.getRequestContext().getAuthorizer();
        if (authorizer == null){
            return false;
        }
        Object claimsObject = authorizer.get("claims");
        if (!(claimsObject instanceof Map)){
            return false;
        }
        Map<?,?> claims = (Map<?, ?>) claimsObject;
        Object groupsObject = claims.get("cognito:groups");
        if (groupsObject==null){
            return false;
        }
        String groups = groupsObject.toString();
        return groups.contains(role);

    }
}
