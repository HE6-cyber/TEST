package com.jd.newnethp.diag.front.center.service.screenTool.param;

import lombok.Data;

@Data
public class ScreenRecordSessionParam {

    private Long screenItemId;

    private Long screenRecordId;

    private String userPin;

    private String chatBotPin;

    private String robotSceneFlag;
}
