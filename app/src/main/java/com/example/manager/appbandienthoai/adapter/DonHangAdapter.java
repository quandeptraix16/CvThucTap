package com.example.manager.appbandienthoai.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.manager.appbandienthoai.Interface.Item_Click;
import com.example.manager.appbandienthoai.R;
import com.example.manager.appbandienthoai.model.DonHang;
import com.example.manager.appbandienthoai.model.EventBus.DonHangEvent;

import org.greenrobot.eventbus.EventBus;

import java.lang.reflect.Method;
import java.util.List;

public class DonHangAdapter extends RecyclerView.Adapter<DonHangAdapter.MyViewHolder> {
    private RecyclerView.RecycledViewPool viewPool = new RecyclerView.RecycledViewPool();
    Context context;
    List<DonHang> listdonhang;

    public DonHangAdapter(Context context, List<DonHang> listdonhang) {
        this.context = context;
        this.listdonhang = listdonhang;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_donhang,parent,false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        DonHang donHang = listdonhang.get(position);
        holder.txtdonhang.setText("Đơn hàng: "+donHang.getId());
        holder.trangthai.setText(trangthaiDon(donHang.getTrangthai()));
        holder.username.setText("Người đặt :"+donHang.getUsername());
        holder.diachi.setText("Địa chỉ :"+donHang.getDiachi());
        LinearLayoutManager layoutManager = new LinearLayoutManager(
                holder.rechitiet.getContext(),
                LinearLayoutManager.VERTICAL,
                false
        );
        layoutManager.setInitialPrefetchItemCount(donHang.getItem().size());
        // adapter chitiet
        ChitietAdapter chitietAdapter = new ChitietAdapter(context,donHang.getItem());
        holder.rechitiet.setLayoutManager(layoutManager);
        holder.rechitiet.setAdapter(chitietAdapter);
        holder.rechitiet.setRecycledViewPool(viewPool);

        holder.setListener(new Item_Click() {
            @Override
            public void onClick(View view, int pos, boolean isLongClick) {
                if(isLongClick){
                    EventBus.getDefault().postSticky(new DonHangEvent(donHang));

                }
            }
        });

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

    @Override
    public int getItemCount() {
        return listdonhang.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnLongClickListener {
        TextView txtdonhang,trangthai,diachi,username;
        RecyclerView rechitiet;
        Item_Click listener;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            username    = itemView.findViewById(R.id.txtten_dathang);
            diachi      = itemView.findViewById(R.id.txtdiachi);
            trangthai   = itemView.findViewById(R.id.tinhtrang);
            txtdonhang  = itemView.findViewById(R.id.iddonhang);
            rechitiet   = itemView.findViewById(R.id.recyclerview_chitiet);
            itemView.setOnLongClickListener(this);
        }

        public void setListener(Item_Click listener) {
            this.listener = listener;
        }

        @Override
        public boolean onLongClick(View v) {
            listener.onClick(v,getAdapterPosition(),true);
            return false;
        }
    }
}
