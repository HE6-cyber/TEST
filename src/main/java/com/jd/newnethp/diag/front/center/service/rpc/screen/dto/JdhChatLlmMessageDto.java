package com.jd.newnethp.diag.front.center.service.rpc.screen.dto;

import lombok.Data;

@Data
public class JdhChatLlmMessageDto {

    public enum RoleEnum {
        user, assistant
    }

    private String role;
    private String content;

    public JdhChatLlmMessageDto(RoleEnum role, String content) {
        switch (role) {
            case user:
                this.role = "user";
                break;
            case assistant:
                this.role = "assistant";
                break;
        }
        this.content = content;
    }
}
