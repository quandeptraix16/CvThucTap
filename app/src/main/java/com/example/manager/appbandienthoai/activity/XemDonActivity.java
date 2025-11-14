package com.example.manager.appbandienthoai.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.manager.appbandienthoai.R;
import com.example.manager.appbandienthoai.adapter.DonHangAdapter;
import com.example.manager.appbandienthoai.model.DonHang;
import com.example.manager.appbandienthoai.model.EventBus.DonHangEvent;
import com.example.manager.appbandienthoai.model.EventBus.TinhTongEvent;
import com.example.manager.appbandienthoai.model.Message;
import com.example.manager.appbandienthoai.model.MessageData;
import com.example.manager.appbandienthoai.model.Notification;
import com.example.manager.appbandienthoai.retrofit.APIPushNotification;
import com.example.manager.appbandienthoai.retrofit.ApiBanHang;
import com.example.manager.appbandienthoai.retrofit.AuthorizationInterceptor;
import com.example.manager.appbandienthoai.retrofit.RetrofitClient;
import com.example.manager.appbandienthoai.retrofit.RetrofitClientNoti;
import com.example.manager.appbandienthoai.utils.Utils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.OkHttpClient;

public class  XemDonActivity extends AppCompatActivity {
    CompositeDisposable compositeDisposable = new CompositeDisposable();
    ApiBanHang apiBanHang;
    RecyclerView redonhang;
    Toolbar toolbar;
    DonHang donHang;
    OkHttpClient client;
    int tinhtrang;
    AlertDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_xem_don);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        AnhXa();
        initToolbar();
        getDonhang();
    }

    private void getDonhang() {
        compositeDisposable.add(apiBanHang.xemDonHang(0)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        donHangModel -> {
                            DonHangAdapter adapter = new DonHangAdapter(getApplicationContext(),donHangModel.getResult());
                            redonhang.setAdapter(adapter);

                        },throwable -> {

                        }
                ));

    }

    private void initToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }

    private void AnhXa() {
        toolbar = findViewById(R.id.toolbarDonhang);
        redonhang = findViewById(R.id.recyclerview_donhang);
        apiBanHang = RetrofitClient.getInstance(Utils.BASE_URL).create(ApiBanHang.class);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        redonhang.setLayoutManager(layoutManager);
    }

    @Override
    protected void onDestroy() {
        compositeDisposable.clear();
        super.onDestroy();
    }

    private void showCustomDialog() {
        LayoutInflater inflater = getLayoutInflater();
        View view =  inflater.inflate(R.layout.dialog_donhang,null);
        Spinner spinner = view.findViewById(R.id.spinner_dialog);
        AppCompatButton btnDongY = view.findViewById(R.id.btt_dialog);
        List<String> list = new ArrayList<>();

        list.add("Chờ xác nhận");
        list.add("Đơn hàng đã được chấp nhận");
        list.add("Đơn hàng đã giao cho đơn hàng vận chuyển");
        list.add("Đơn hàng đã giao thành công");
        list.add("Đơn hàng đã hủy");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,list);
        spinner.setAdapter(adapter);
        spinner.setSelection(donHang.getTrangthai());
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    tinhtrang = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        btnDongY.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                capnhatDonHang();
            }
        });
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(view);
        dialog = builder.create();
        dialog.show();



    }

    private void capnhatDonHang() {
        compositeDisposable.add(apiBanHang.updateDonHang(donHang.getId(),tinhtrang)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        messageModel -> {
                            getDonhang();
                            dialog.dismiss();
                            pushNotiToUser();



                        },throwable -> {

                        }
                ));

    }
    private void pushNotiToUser() {
        if(Utils.tokenSend !=null){
            client = new OkHttpClient.Builder()
                    .addInterceptor(new AuthorizationInterceptor(Utils.tokenSend))
                    .build();
        }
        //gettoken
        compositeDisposable.add(apiBanHang.getToken(0,donHang.getIduser())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        userModel -> {
                            if(userModel.isSuccess()){
                                for(int i=0;i<userModel.getResult().size();i++){
                                    Notification notification = new Notification("Thông báo",trangthaiDon(tinhtrang));
                                    Message message = new Message(userModel.getResult().get(i).getToken(),notification);
                                    MessageData messageData = new MessageData(message);

                                    APIPushNotification apiPushNotification = RetrofitClientNoti.getInstance(client).create(APIPushNotification.class);
                                    compositeDisposable.add(apiPushNotification.sendNotification(messageData)
                                            .subscribeOn(Schedulers.io())
                                            .observeOn(AndroidSchedulers.mainThread())
                                            .subscribe(
                                                    notiResponse -> {

                                                    },throwable -> {
                                                        Log.d("loggg",throwable.getMessage());
                                                    }
                                            ));
                                }

                            }

                        },throwable -> {
                            Log.d("logggg",throwable.getMessage());
                        }
                ));
    }
    private String trangthaiDon(int status){
        String result ="";
        switch (status){
            case 0:
                result = "Chờ xác nhận";
                break;
            case 1:
                result = "Đơn hàng đã được chấp nhận";
                break;
            case 2:
                result = "Đơn hàng đã giao cho đơn hàng vận chuyển";
                break;
            case 3:
                result = "Đơn hàng đã giao thành công";
                break;
            case 4:
                result = "Đơn hàng đã hủy";
                break;
        }
        return  result;
    }

    @Subscribe(sticky = false,threadMode = ThreadMode.MAIN)
    public void eventDonHang(DonHangEvent event){
        if(event != null){
            donHang = event.getDonHang();
            // hien thi dialog
            showCustomDialog();

        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }
}