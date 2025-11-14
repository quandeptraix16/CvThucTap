package com.example.manager.appbandienthoai.retrofit;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthorizationInterceptor implements Interceptor {
    private String authorToken;

    public AuthorizationInterceptor(String authorToken) {
        this.authorToken = authorToken;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request orignal = chain.request();
        Request.Builder builder = orignal.newBuilder()
                .header("Authorization","Bearer "+authorToken)
                .method(orignal.method(),orignal.body());
        Request request = builder.build();
        return chain.proceed(request);
    }
}
