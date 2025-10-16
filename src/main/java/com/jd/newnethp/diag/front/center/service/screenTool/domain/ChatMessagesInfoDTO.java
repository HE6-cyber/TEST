package com.jd.newnethp.diag.front.center.service.screenTool.domain;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ChatMessagesInfoDTO
 * @Author gaoyanguo3
 * @Description
 * @Date 22:07 2025/6/23
 **/
@Data
public class ChatMessagesInfoDTO implements Serializable {


    private String id;

    private String role;

    private Object content;


}
