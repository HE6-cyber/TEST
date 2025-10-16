package com.jd.newnethp.diag.front.center.service.doublecall;

import java.util.Map;

/**
* @ClassName : DoubleMobileCallService
* @Description :  电话双呼service
* @Author : ext.guoshuai5
* @Date: 2022/7/4 18:02
*/
public interface DoubleMobileCallService {

    /**
     * 电话双呼接口
     * @param param
     * @return
     */
    Boolean doubleMobileCall(Map param, String userPin);

}