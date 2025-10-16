package com.jd.newnethp.diag.front.center.service.patient.rights.param;

import lombok.Data;

/**
 * @author zhangshibo13
 * @description: 权益领取入参
 * @date 2022-03-28
 */
@Data
public class ReceiveUserRightsParam {
    
    /**
     * 用户pin
     */
    private String userPin;
    
    /**
     * 用户IP
     */
    private String ip;
    
}
