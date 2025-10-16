package com.jd.newnethp.diag.front.center.service.diag;

import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;

/**
 * @Classname ImInitDiagInfoService
 * @Description IM页初始化问诊单
 * @Date 2022/10/31 10:27 上午
 * @Created by xuheng
 */
public interface ImInitDiagInfoService {

    /**
     * 获取问诊单信息
     * @param userPin
     * @param body
     * @return
     */
    NethpDiagInfo getDiag(String userPin, String body);
}
