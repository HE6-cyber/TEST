package com.jd.newnethp.diag.front.center.service.rpc.screen.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class JdhChatLlmBaseReqDto {
    private String app_key;
    private String pin;
    private String scene_code;
    private String chat_code;
    private Boolean keep_first_round = false;

    private List<JdhChatLlmMessageDto> message_list = new ArrayList<>();

}
