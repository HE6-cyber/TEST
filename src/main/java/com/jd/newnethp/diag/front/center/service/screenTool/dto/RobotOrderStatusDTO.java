package com.jd.newnethp.diag.front.center.service.screenTool.dto;

import lombok.Data;

@Data
public class RobotOrderStatusDTO {

    /**
     * 1: 没有命中购前试金石切量-真人-对应之前的购前
     *      *       2: 购后-智能
     *      *       3：命中购前试金石切量-智能
     */
    private Integer code;



}
