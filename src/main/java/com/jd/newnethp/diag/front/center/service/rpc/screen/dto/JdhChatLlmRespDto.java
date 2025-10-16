package com.jd.newnethp.diag.front.center.service.rpc.screen.dto;

import lombok.Data;

@Data
public class JdhChatLlmRespDto<T> {

    private Integer code;
    private String trace_id;
    private String msg;
    private T data;

    public boolean isSuccess() {
        if (this.code.equals(0)) {
            return true;
        } else {
            return false;
        }

    }
}
