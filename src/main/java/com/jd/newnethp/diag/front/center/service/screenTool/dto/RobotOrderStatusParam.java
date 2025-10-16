package com.jd.newnethp.diag.front.center.service.screenTool.dto;

import lombok.Data;

@Data
public class RobotOrderStatusParam {

    private String pin;
    private Long skuId;
    private int cidFirst;
    private int cidSecond;
    private int cidThird;
}
