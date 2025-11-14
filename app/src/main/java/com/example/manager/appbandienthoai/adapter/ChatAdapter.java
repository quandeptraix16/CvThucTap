package com.example.manager.appbandienthoai.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.manager.appbandienthoai.R;
import com.example.manager.appbandienthoai.model.ChatMessage;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    Context context;
    List<ChatMessage> chatMessages ;
    private  String senId;

    private static final  int TYPE_SEND = 1;
    private static final  int TYPE_RECEIVE = 2;

    public ChatAdapter(Context context, List<ChatMessage> chatMessages, String senId) {
        this.context = context;
        this.chatMessages = chatMessages;
        this.senId = senId;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if(viewType == TYPE_SEND){
            view = LayoutInflater.from(context).inflate(R.layout.item_sendmessage,parent,false);
            return  new SendMessViewHolder(view);
        }else {
            view = LayoutInflater.from(context).inflate(R.layout.item_received,parent,false);
            return  new ReceiveViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if(getItemViewType(position) == TYPE_SEND){
            ((SendMessViewHolder) holder).txtmess.setText(chatMessages.get(position).mess);
            ((SendMessViewHolder) holder).txttime.setText(chatMessages.get(position).datetime);
        }else{
            ((ReceiveViewHolder) holder).txtmess.setText(chatMessages.get(position).mess);
            ((ReceiveViewHolder) holder).txttime.setText(chatMessages.get(position).datetime);
        }

    }

    @Override
    public int getItemCount() {
        return chatMessages.size();
    }

    @Override
    public int getItemViewType(int position) {
        if(chatMessages.get(position).sendid.equals(senId)){
            return  TYPE_SEND;
        }else {
            return TYPE_RECEIVE;
        }
    }

    class SendMessViewHolder extends RecyclerView.ViewHolder{
        TextView txtmess,txttime;

        public SendMessViewHolder(@NonNull View itemView) {
            super(itemView);
            txtmess = itemView.findViewById(R.id.txtmessage);
            txttime = itemView.findViewById(R.id.txt_timechat);
        }
    }
    class ReceiveViewHolder extends RecyclerView.ViewHolder{
        TextView txtmess,txttime;

        public ReceiveViewHolder(@NonNull View itemView) {
            super(itemView);
            txtmess = itemView.findViewById(R.id.txtmessagereceived);
            txttime = itemView.findViewById(R.id.txt_timereceive);
        }
    }

}
