package com.example.manager.appbandienthoai.activity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.manager.appbandienthoai.R;
import com.example.manager.appbandienthoai.adapter.LoaiSpAdapter;
import com.example.manager.appbandienthoai.adapter.SanPhamMoiAdapter;
import com.example.manager.appbandienthoai.model.LoaiSp;
import com.example.manager.appbandienthoai.model.SanPhamMoi;
import com.example.manager.appbandienthoai.model.User;
import com.example.manager.appbandienthoai.retrofit.ApiBanHang;
import com.example.manager.appbandienthoai.retrofit.RetrofitClient;
import com.example.manager.appbandienthoai.utils.Utils;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.messaging.FirebaseMessaging;
import com.nex3z.notificationbadge.NotificationBadge;

import java.util.ArrayList;
import java.util.List;

import io.paperdb.Paper;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class MainActivity extends AppCompatActivity {

    Toolbar toolbar;
    ViewFlipper viewFlipper;
    RecyclerView recyclerViewManHinhChinh;
    NavigationView navigationView;
    ListView listViewManHinhChinh;
    NotificationBadge badge;
    FrameLayout frameLayout;
    DrawerLayout drawerLayout;
    LoaiSpAdapter loaiSpAdapter;
    List<LoaiSp> mangloaiSp;
    CompositeDisposable compositeDisposable = new CompositeDisposable();
    ApiBanHang apiBanHang;
    List<SanPhamMoi> mangspMoi;
    SanPhamMoiAdapter spAdapter;
    ImageView imgsearch;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        apiBanHang = RetrofitClient.getInstance(Utils.BASE_URL).create(ApiBanHang.class);
        Paper.init(this);
        if(Paper.book().read("user")!= null){
            User user = Paper.book().read("user");
            Utils.user_current = user;
        }
        getToken();
        AnhXa();
        ActionBar();
        if(isConnected(this)){
            ActionViewFlipper();
            getloaiSanPham();
            getSpMoi();
            getSkClick();
        }else{
            Toast.makeText(this, "Không có Internet , Vui lòng kết nối lại!!", Toast.LENGTH_SHORT).show();
        }
    }

    private void getToken(){
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(new OnSuccessListener<String>() {
                    @Override
                    public void onSuccess(String s) {
                        if(!TextUtils.isEmpty(s)){
                            compositeDisposable.add(apiBanHang.updateToken(Utils.user_current.getId(),s)
                                    .subscribeOn(Schedulers.io())
                                    .observeOn(AndroidSchedulers.mainThread())
                                    .subscribe(
                                          messageModel -> {


                                          }  ,throwable -> {
                                                Log.d("log",throwable.getMessage());
                                            }
                                    ));


                        }

                    }
                });


    }

    private void getSkClick() {
        listViewManHinhChinh.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                switch (position){
                    case 0:
                        Intent trangchu = new Intent(getApplicationContext(), MainActivity.class);
                        startActivity(trangchu);
                        break;
                    case 1:
                        Intent apple = new Intent(getApplicationContext(), AppleActivity.class);
                        apple.putExtra("loai",1);
                        startActivity(apple);
                        break;
                    case 2:
                        Intent samsung = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.SamSungActivity.class);
                        samsung.putExtra("loai",2);
                        startActivity(samsung);
                        break;
                    case 3:
                        Intent realme = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.RealmeActivity.class);
                        realme.putExtra("loai",3);
                        startActivity(realme);
                        break;
                    case 4:
                        Intent xiaomi = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.XiaomiActivity.class);
                        xiaomi.putExtra("loai",4);
                        startActivity(xiaomi);
                        break;
                    case 5:
                        Intent oppo = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.OppoActivity.class);
                        oppo.putExtra("loai",5);
                        startActivity(oppo);
                        break;
                    case 6:
                        Intent phuKien = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.PhuKienActivity.class);
                        phuKien.putExtra("loai",6);
                        startActivity(phuKien);
                        break;
                    case 9:
                        Intent donhang = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.XemDonActivity.class);
                        startActivity(donhang);
                        break;
                    case 10:
                        Intent quanli = new Intent(getApplicationContext(),com.example.manager.appbandienthoai.activity.QuanLiActivity.class);
                        startActivity(quanli);
                        break;
                    case 11:
                        Intent chat = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.ChatActivity.class);
                        startActivity(chat);
                        break;
                    case 12:
                        Intent thongke = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.ThongKeActivity.class);
                        startActivity(thongke);
                        break;
                    case 13:
                        // xoa key user
                        Paper.book().delete("user");
                        FirebaseAuth.getInstance().signOut();
                        Intent dangnhap = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.DangNhapActivity.class);
                        startActivity(dangnhap);
                        finish();
                        break;
                }
            }
        });
    }

    private void getSpMoi() {
        compositeDisposable.add(apiBanHang.getSpMoi()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        sanPhamMoiModel -> {
                            if(sanPhamMoiModel.isSuccess()){
                                mangspMoi = sanPhamMoiModel.getResult();
                                spAdapter = new SanPhamMoiAdapter(getApplicationContext(),mangspMoi);
                                recyclerViewManHinhChinh.setAdapter(spAdapter);

                            }

                        },
                        throwable -> {
                            Toast.makeText(getApplicationContext(),"Không kết nối được, Vui lòng kế nối lại sever"+throwable.getMessage(),Toast.LENGTH_LONG).show();
                        }
                ));
    }

    private void getloaiSanPham() {
        compositeDisposable.add(apiBanHang.getLoaiSp()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        loaiSpModel -> {
                            if(loaiSpModel.isSuccess()){
                                // Khoi tao adapter
                                mangloaiSp = loaiSpModel.getResult();
                                mangloaiSp.add(new LoaiSp("Quản lí",""));
                                mangloaiSp.add(new LoaiSp("Chat",""));
                                mangloaiSp.add(new LoaiSp("Thống kê",""));
                                mangloaiSp.add(new LoaiSp("Đăng xuất",""));
                                loaiSpAdapter = new LoaiSpAdapter(getApplicationContext(),mangloaiSp);
                                listViewManHinhChinh.setAdapter(loaiSpAdapter);
                            }
                        }
                ));
    }

    private void ActionViewFlipper() {
        List<String> mangquangcao = new ArrayList<>();
        //mangquangcao.add("https://i.imgur.com/JQYU7HZ.jpeg");
        //mangquangcao.add("https://i.imgur.com/xJd7McY.jpeg");
        //mangquangcao.add("https://i.imgur.com/w9DHtEQ.jpeg");
        for(int i =0 ; i<mangquangcao.size();i++){
            ImageView imageView = new ImageView(getApplicationContext());
            Glide.with(getApplicationContext()).load(mangquangcao.get(i)).into(imageView);
            imageView.setScaleType(ImageView.ScaleType.FIT_XY);
            viewFlipper.addView(imageView);
        }
        viewFlipper.setFlipInterval(3000);
        viewFlipper.setAutoStart(true);
        Animation slide_in = AnimationUtils.loadAnimation(getApplicationContext(),R.anim.slide_in_right);
        Animation slide_out = AnimationUtils.loadAnimation(getApplicationContext(),R.anim.slide_out_right);
        viewFlipper.setInAnimation(slide_in);
        viewFlipper.setOutAnimation(slide_out);
    }

    private void ActionBar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_sort_by_size);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
    }

    private void AnhXa() {
        imgsearch                   = findViewById(R.id.imgsearch);
        toolbar                     = findViewById(R.id.toolbarmanhinhchinh);
        viewFlipper                 = findViewById(R.id.viewflippermanhinhchinh);
        recyclerViewManHinhChinh    = findViewById(R.id.recyclerview);
        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(this,2);
        recyclerViewManHinhChinh.setLayoutManager(layoutManager);
        recyclerViewManHinhChinh.setHasFixedSize(true);
        badge = findViewById(R.id.menu_sl);
        frameLayout = findViewById(R.id.freamGioHang);
        listViewManHinhChinh        = findViewById(R.id.listviewmanhinhchinh);
        navigationView              = findViewById(R.id.navigationview);
        drawerLayout                = findViewById(R.id.drawerlayout);
        // khoi tao List
        mangloaiSp = new ArrayList<>();
        mangspMoi = new ArrayList<>();
        if(Utils.mangiohang == null){
            Utils.mangiohang = new ArrayList<>();
        }else{
            int totalItem = 0;
            for(int i=0;i<Utils.mangiohang.size();i++){
                totalItem = totalItem+ Utils.mangiohang.get(i).getSoluong();
            }
            badge.setText(String.valueOf(totalItem));
        }
        frameLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent gioHang = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.GioHangActivity.class);
                startActivity(gioHang);
            }
        });
        imgsearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), com.example.manager.appbandienthoai.activity.SearchActivity.class);
                startActivity(intent);


            }
        });



    }

    @Override
    protected void onResume() {
        super.onResume();
        int totalItem = 0;
        for(int i=0;i<Utils.mangiohang.size();i++){
            totalItem = totalItem+ Utils.mangiohang.get(i).getSoluong();
        }
        badge.setText(String.valueOf(totalItem));
    }

    private  boolean isConnected(Context context){
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo wifi = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        NetworkInfo mobile = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
        if(wifi != null && wifi.isConnected()||(mobile != null && mobile.isConnected())){
            return true;
        }else{
            return false;
        }
    }

    @Override
    protected void onDestroy() {
        compositeDisposable.clear();
        super.onDestroy();
    }
}