package com.example.manager.appbandienthoai.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.manager.appbandienthoai.R;
import com.example.manager.appbandienthoai.model.GioHang;
import com.example.manager.appbandienthoai.model.SanPhamMoi;
import com.example.manager.appbandienthoai.utils.Utils;
import com.nex3z.notificationbadge.NotificationBadge;

import java.text.DecimalFormat;

public class DetailActivity extends AppCompatActivity {
    TextView tensp,giasp,motasp;
    Button bttThem;
    ImageView imghinhanh;
    Spinner spinner;
    Toolbar toolbar;
    SanPhamMoi sanPhamMoi;
    NotificationBadge badge;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        AnhXa();
        ActionToolBar();
        initData();
        initControl();
    }
    private void initControl() {
        bttThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                themGioHang();
            }
        });
    }
    private void themGioHang() {
        if(Utils.mangiohang.size() >0){
            boolean flag = false;
            int soluong = Integer.parseInt(spinner.getSelectedItem().toString());
            for(int i =0;i<Utils.mangiohang.size();i++){
                if(Utils.mangiohang.get(i).getIdsp() == sanPhamMoi.getId()){
                    Utils.mangiohang.get(i).setSoluong(soluong+Utils.mangiohang.get(i).getSoluong());
                    long gia = Long.parseLong( sanPhamMoi.getGiasp()) * Utils.mangiohang.get(i).getSoluong();
                    Utils.mangiohang.get(i).setGiasp(gia);
                    flag = true;
                }
            }
            if(flag == false){
                long gia = Long.parseLong(sanPhamMoi.getGiasp())*soluong;
                GioHang gioHang = new GioHang();
                gioHang.setGiasp(gia);
                gioHang.setSoluong(soluong);
                gioHang.setIdsp(sanPhamMoi.getId());
                gioHang.setTensp(sanPhamMoi.getTensp());
                gioHang.setHinhsp(sanPhamMoi.getHinhanh());
                Utils.mangiohang.add(gioHang);
            }
        }else{
            int soluong = Integer.parseInt(spinner.getSelectedItem().toString());
            long gia = Long.parseLong( sanPhamMoi.getGiasp()) * soluong;
            GioHang gioHang = new GioHang();
            gioHang.setGiasp(gia);
            gioHang.setSoluong(soluong);
            gioHang.setIdsp(sanPhamMoi.getId());
            gioHang.setTensp(sanPhamMoi.getTensp());
            gioHang.setHinhsp(sanPhamMoi.getHinhanh());
            Utils.mangiohang.add(gioHang);
        }
        int totalItem = 0;
        for(int i=0;i<Utils.mangiohang.size();i++){
            totalItem = totalItem+ Utils.mangiohang.get(i).getSoluong();
        }
        badge.setText(String.valueOf(totalItem));
    }
    private void initData() {
        sanPhamMoi= (SanPhamMoi) getIntent().getSerializableExtra("chitiet");
        tensp.setText(sanPhamMoi.getTensp());
        giasp.setText(sanPhamMoi.getGiasp());
        motasp.setText(sanPhamMoi.getMota());
        if(sanPhamMoi.getHinhanh().contains("http")){
            Glide.with(getApplicationContext()).load(sanPhamMoi.getHinhanh()).into(imghinhanh);
        }else{
            String hinh = Utils.BASE_URL+"images/"+sanPhamMoi.getHinhanh();
            Glide.with(getApplicationContext()).load(hinh).into(imghinhanh);
        }
        //Glide.with(getApplicationContext()).load(sanPhamMoi.getHinhanh()).into(imghinhanh);
        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");
        giasp.setText("Giá: "+ decimalFormat.format(Double.parseDouble(sanPhamMoi.getGiasp()))+"Đ");
        Integer[] so = new Integer[]{1,2,3,4,5,6,7,8,9,10};
        ArrayAdapter<Integer> adapterspin = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,so);
        spinner.setAdapter(adapterspin);

    }

    private void AnhXa() {
        tensp           = findViewById(R.id.ten_chitiet);
        giasp           = findViewById(R.id.gia_chitiet);
        motasp          = findViewById(R.id.mota_chitiet);
        bttThem         = findViewById(R.id.button_chitiet);
        imghinhanh      = findViewById(R.id.image_chitiet);
        spinner         = findViewById(R.id.spinner_chitiet);
        toolbar         = findViewById(R.id.toolbar_chitiet);
        badge           = findViewById(R.id.menu_sl);
        FrameLayout frameLayout =findViewById(R.id.freamGioHang);
        frameLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent giohang = new Intent(getApplicationContext(), GioHangActivity.class);
                startActivity(giohang);
            }
        });
        if(Utils.mangiohang != null){
            int totalItem = 0;
            for(int i=0;i<Utils.mangiohang.size();i++){
                totalItem = totalItem+ Utils.mangiohang.get(i).getSoluong();
            }
            badge.setText(String.valueOf(totalItem));
        }

    }
    private void ActionToolBar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        if(Utils.mangiohang != null){
            int totalItem = 0;
            for(int i=0;i<Utils.mangiohang.size();i++){
                totalItem = totalItem+ Utils.mangiohang.get(i).getSoluong();
            }
            badge.setText(String.valueOf(totalItem));
        }
    }
}