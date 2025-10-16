package com.jd.newnethp.diag.front.center.service.screenTool.param;

import lombok.Data;

@Data
public class UpdateRobotLiveConfigParam {

    private Long screenItemId;

    private Long screenRecordId;

    private String userPin;

    private String configKey;

    private Integer intValue;

}
