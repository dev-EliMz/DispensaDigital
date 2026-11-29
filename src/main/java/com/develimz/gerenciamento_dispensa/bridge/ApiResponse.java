package com.develimz.gerenciamento_dispensa.bridge;

public class ApiResponse {
	private boolean success;
    private Object data;
    private String error;

    public static ApiResponse ok(Object data) {
        ApiResponse res = new ApiResponse();
        res.success = true;
        res.data = data;
        return res;
    }

    public static ApiResponse fail(String error) {
        ApiResponse res = new ApiResponse();
        res.success = false;
        res.error = error;
        return res;
    }
}
