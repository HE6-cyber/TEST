package com.jd.newnethp.diag.front.center.service.screenTool.holder;

import com.alibaba.ttl.TransmittableThreadLocal;

public class UserLoginPinContextHolder {


    private static final TransmittableThreadLocal<String> userHolder = new TransmittableThreadLocal<>();


    public static void setUserPin(String userPin) {
        userHolder.set(userPin);
    }



    public static String getUserPin() {
        return userHolder.get();
    }

    public static void clear() {
        userHolder.remove();
    }


}
