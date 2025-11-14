package com.example.manager.appbandienthoai.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.manager.appbandienthoai.Interface.Item_Click;
import com.example.manager.appbandienthoai.R;
import com.example.manager.appbandienthoai.activity.DetailActivity;
import com.example.manager.appbandienthoai.model.SanPhamMoi;
import com.example.manager.appbandienthoai.utils.Utils;

import java.text.DecimalFormat;
import java.util.List;

public class AppleAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    Context context;
    List<SanPhamMoi> array;
    private static final int VIEW_TYPE_DATA = 0;
    private static final int VIEW_TYPE_LOADING = 1;

    public AppleAdapter(Context context, List<SanPhamMoi> array) {
        this.context = context;
        this.array = array;
    }


    public class loadingViewHolder extends RecyclerView.ViewHolder{
        ProgressBar progressBar;

        public loadingViewHolder(@NonNull View itemView) {
            super(itemView);
            progressBar = itemView.findViewById(R.id.progressbar);
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if(viewType == VIEW_TYPE_DATA){
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_apple,parent,false);
            return new MyViewHolder(view);
        }else{
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_loading,parent,false);
            return new loadingViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if(holder instanceof MyViewHolder){
            MyViewHolder myViewHolder = (MyViewHolder) holder;
            SanPhamMoi sanPhamApple = array.get(position);
            myViewHolder.tensp.setText(sanPhamApple.getTensp());
            DecimalFormat decimalFormat = new DecimalFormat("###,###,###");
            myViewHolder.giasp.setText("Giá: "+ decimalFormat.format(Double.parseDouble(sanPhamApple.getGiasp()))+"Đ");
            myViewHolder.mota.setText(sanPhamApple.getMota());
            if(sanPhamApple.getHinhanh().contains("http")){
                Glide.with(context).load(sanPhamApple.getHinhanh()).into(myViewHolder.imghinhanh);
            }else{
                String hinh = Utils.BASE_URL+"images/"+sanPhamApple.getHinhanh();
                Glide.with(context).load(hinh).into(myViewHolder.imghinhanh);
            }
            myViewHolder.setItemClick(new Item_Click() {
                @Override
                public void onClick(View view, int pos, boolean isLongClick) {
                    if (!isLongClick) {
                        Intent intent = new Intent(context, DetailActivity.class);
                        intent.putExtra("chitiet",sanPhamApple);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                    }
                }
            });

        }else{
            loadingViewHolder loadingViewHolder = (AppleAdapter.loadingViewHolder) holder;
            loadingViewHolder.progressBar.setIndeterminate(true);
        }

    }

    @Override
    public int getItemViewType(int position) {

        return array.get(position) == null ? VIEW_TYPE_LOADING:VIEW_TYPE_DATA;
    }

    @Override
    public int getItemCount() {
        return array.size();
    }


    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView tensp,giasp,mota;
        ImageView imghinhanh;
        private Item_Click itemClick;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tensp = itemView.findViewById(R.id.iteamapple_ten);
            giasp = itemView.findViewById(R.id.itemapple_gia);
            mota = itemView.findViewById(R.id.iteamapple_mota);
            imghinhanh = itemView.findViewById(R.id.itemapple_image);
            itemView.setOnClickListener(this);
        }

        public void setItemClick(Item_Click itemClick) {

            this.itemClick = itemClick;
        }

        @Override
        public void onClick(View v) {
            itemClick.onClick(v,getAdapterPosition(),false);
        }
    }

}
