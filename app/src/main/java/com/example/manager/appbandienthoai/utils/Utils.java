package com.example.manager.appbandienthoai.utils;

import com.example.manager.appbandienthoai.model.GioHang;
import com.example.manager.appbandienthoai.model.User;

import java.util.ArrayList;
import java.util.List;

public class Utils {
    public static final String BASE_URL="http://192.168.1.101/doanchuyennganh/";
    public static List<GioHang> mangiohang;
    public static String tokenSend;
    public static List<GioHang> mangmuahang = new ArrayList<>();

    public static User user_current = new User();
    public static String ID_Received ;
    public static final String SENDID= "idsend" ;
    public static final String RECEIVEID= "idreceive" ;
    public static final String MESS= "message" ;
    public static final String DATETIME= "datetime" ;
    public static final String PATH_CHAT = "chat" ;

}
