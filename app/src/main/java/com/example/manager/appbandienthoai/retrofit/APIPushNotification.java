package com.example.manager.appbandienthoai.retrofit;

import com.example.manager.appbandienthoai.model.MessageData;
import com.example.manager.appbandienthoai.model.NotiResponse;
import com.example.manager.appbandienthoai.model.NotiSendData;

import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface APIPushNotification {
    @Headers(
            {
                 "Content-Type: application/json",
                    //"Authorization: key="
            }
    )
    @POST("projects/appbandienthoai-80c1e/messages:send")
    Observable<NotiResponse> sendNotification(@Body MessageData data);
}
