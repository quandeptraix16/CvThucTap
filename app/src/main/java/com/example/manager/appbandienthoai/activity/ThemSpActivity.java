package com.example.manager.appbandienthoai.activity;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.manager.appbandienthoai.R;
import com.example.manager.appbandienthoai.databinding.ActivityThemSpBinding;
import com.example.manager.appbandienthoai.model.MessageModel;
import com.example.manager.appbandienthoai.model.SanPhamMoi;
import com.example.manager.appbandienthoai.retrofit.ApiBanHang;
import com.example.manager.appbandienthoai.retrofit.RetrofitClient;
import com.example.manager.appbandienthoai.utils.Utils;
import com.github.dhaval2404.imagepicker.ImagePicker;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ThemSpActivity extends AppCompatActivity {
    Spinner spinner;
    int loai = 0;
    String mediaPath;
    ActivityThemSpBinding binding;
    ApiBanHang apiBanHang;
    SanPhamMoi sanPhamSua;
    boolean flag = false;
    CompositeDisposable compositeDisposable = new CompositeDisposable();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityThemSpBinding.inflate(getLayoutInflater());
        apiBanHang = RetrofitClient.getInstance(Utils.BASE_URL).create(ApiBanHang.class);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        AnhXa();
        initData();


        Intent intent = getIntent();
        sanPhamSua = (SanPhamMoi) intent.getSerializableExtra("sua");
        if(sanPhamSua == null){
            // them
            flag = false;

        }else{
            //sua
            flag = true;
            binding.btnthem.setText("Sửa sản phẩm");
            // show data
            binding.motaspThem.setText(sanPhamSua.getMota());
            binding.giaspThem.setText(sanPhamSua.getGiasp());
            binding.tenspThem.setText(sanPhamSua.getTensp());
            binding.imgspThem.setText(sanPhamSua.getHinhanh());
            binding.spinerloaiThem.setSelection(sanPhamSua.getLoai());
            binding.slThem.setText(sanPhamSua.getSltonkho()+"");


        }
    }

    private void initData() {
        List<String> string = new ArrayList<>();
        string.add("Vui lòng chọn loại");
        string.add("Loại 1");
        string.add("Loại 2");
        string.add("Loại 3");
        string.add("Loại 4");
        string.add("Loại 5");
        string.add("Loại 6");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,string);
        spinner.setAdapter(adapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loai = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        binding.btnthem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(flag == false){
                    themsanpham();
                    Toast.makeText(ThemSpActivity.this, "Thêm sản phẩm thành công", Toast.LENGTH_SHORT).show();
                    finish();
                }else{
                    suaSanPham();
                    Toast.makeText(ThemSpActivity.this, "Sửa sản phẩm thành công", Toast.LENGTH_SHORT).show();
                    finish();
                }


            }
        });
        binding.cameraThemsp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ImagePicker.with(ThemSpActivity.this)
                        .crop()	    			//Crop image(Optional), Check Customization for more option
                        .compress(1024)			//Final image size will be less than 1 MB(Optional)
                        .maxResultSize(1080, 1080)	//Final image resolution will be less than 1080 x 1080(Optional)
                        .start();

            }
        });

    }
    private void suaSanPham() {
        String str_ten = binding.tenspThem.getText().toString().trim();
        String str_gia = binding.giaspThem.getText().toString().trim();
        String str_mota = binding.motaspThem.getText().toString().trim();
        String str_hinhanh = binding.imgspThem.getText().toString().trim();
        String str_sl = binding.slThem.getText().toString();
        if(TextUtils.isEmpty(str_sl)||TextUtils.isEmpty(str_ten) || TextUtils.isEmpty(str_gia) ||TextUtils.isEmpty(str_hinhanh) ||TextUtils.isEmpty(str_mota) || loai ==0){
            Toast.makeText(getApplicationContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
        }else{
            compositeDisposable.add(apiBanHang.suaSp(str_ten,str_gia,str_hinhanh,str_mota,loai,sanPhamSua.getId(),Integer.parseInt(str_sl))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(
                            messageModel -> {
                                if(messageModel.isSuccess()){
                                    Toast.makeText(getApplicationContext(), messageModel.getMessage(), Toast.LENGTH_SHORT).show();
                                }else{
                                    Toast.makeText(getApplicationContext(), messageModel.getMessage(), Toast.LENGTH_SHORT).show();
                                }

                            },throwable -> {
                                Toast.makeText(getApplicationContext(), throwable.getMessage(), Toast.LENGTH_SHORT).show();

                            }

                    ));

        }


    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        mediaPath = data.getDataString();
        uploadMultipleFiles();
        Log.d("log","onActivityResult"+ mediaPath);
    }

    private void themsanpham() {
        String str_ten = binding.tenspThem.getText().toString().trim();
        String str_gia = binding.giaspThem.getText().toString().trim();
        String str_mota = binding.motaspThem.getText().toString().trim();
        String str_hinhanh = binding.imgspThem.getText().toString().trim();
        String str_sluong = binding.slThem.getText().toString();

        if(TextUtils.isEmpty(str_sluong)||TextUtils.isEmpty(str_ten) || TextUtils.isEmpty(str_gia) ||TextUtils.isEmpty(str_hinhanh) ||TextUtils.isEmpty(str_mota) || loai ==0){
            Toast.makeText(getApplicationContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
        }else{
            compositeDisposable.add(apiBanHang.themSp(str_ten,str_gia,str_hinhanh,str_mota,loai,Integer.parseInt(str_sluong))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(
                            messageModel -> {
                                if(messageModel.isSuccess()){
                                    Toast.makeText(getApplicationContext(), messageModel.getMessage(), Toast.LENGTH_SHORT).show();
                                }else{
                                    Toast.makeText(getApplicationContext(), messageModel.getMessage(), Toast.LENGTH_SHORT).show();
                                }

                            },throwable -> {
                                Toast.makeText(getApplicationContext(), throwable.getMessage(), Toast.LENGTH_SHORT).show();

                            }

                    ));

        }
    }
    private String getPath(Uri uri){
        String result;
        Cursor cursor = getContentResolver().query(uri,null,null,null,null);
        if(cursor == null){
            result = uri.getPath();

        }else{
            cursor.moveToFirst();
            int index = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            result = cursor.getString(index);
            cursor.close();
        }
        return  result;

    }

    // Uploading Image/Video
    private void uploadMultipleFiles() {
        Uri uri = Uri.parse(mediaPath);


        File file = new File(getPath(uri));
        // Parsing any Media type file
        RequestBody requestBody1 = RequestBody.create(MediaType.parse("*/*"), file);
        MultipartBody.Part fileToUpload1 = MultipartBody.Part.createFormData("file", file.getName(), requestBody1);

        Call<MessageModel> call = apiBanHang.uploadFile(fileToUpload1);
        call.enqueue(new Callback<MessageModel>() {
            @Override
            public void onResponse(Call <MessageModel> call, Response<MessageModel> response) {
                MessageModel serverResponse = response.body();
                if (serverResponse != null) {
                    if (serverResponse.isSuccess()) {
                        binding.imgspThem.setText(serverResponse.getName());
                    } else {
                        Toast.makeText(getApplicationContext(), serverResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.v("Response", serverResponse.toString());
                }
            }
            @Override
            public void onFailure(Call <MessageModel> call, Throwable t) {
                Log.d("log",t.getMessage());
            }
        });
    }

    private void AnhXa() {
        spinner = findViewById(R.id.spinerloai_them);
    }

    @Override
    protected void onDestroy() {
        compositeDisposable.clear();
        super.onDestroy();
    }
}