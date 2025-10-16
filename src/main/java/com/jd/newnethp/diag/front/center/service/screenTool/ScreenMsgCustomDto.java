package com.jd.newnethp.diag.front.center.service.screenTool;

import lombok.Data;

/**
 * 对应对话机器人的咚咚message中的customJsonData属性
 */

@Data
public class ScreenMsgCustomDto {

    //业务编码
    private String bizCode;
    //对话轮次
    private Integer bizRound;
    //上一条消息的mid
    private Long mid;
}
