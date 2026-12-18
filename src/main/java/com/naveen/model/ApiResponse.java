package com.naveen.model;

public class ApiResponse {
    private int statusCode;
    private String body;
    public ApiResponse(){

    }
    public ApiResponse(int statusCode,String body){
        this.statusCode = statusCode;
        this.body = body;
    }
    public void setStatusCode(int statusCode){
        this.statusCode = statusCode;
    }
    public void setBody(String body){
        this.body = body;
    }
    public int getStatusCode(){
        return statusCode;
    }
    public String getBody(){
        return body;

    }
}
