package com.fintuto.fin_lib_common.dto;

import lombok.Data;

@Data 
public class HttpGlobalResponseDTO <T> {

    private String message;

    private  T data;

    private Boolean success;

    private  Integer statusCode;

    
}