package com.jd.newnethp.diag.front.center.service.rpc.detectuser;

import com.jd.medicine.b2c.trade.center.export.detect.param.DetectUserHuYiParam;
import com.jd.medicine.b2c.trade.center.export.domain.detect.DetectUserInfoDTO;

/**
 * 受检人rpc
 *
 * @author pengdeman
 */
public interface DetectUserExportRpc {

    /**
     * 查询受检人信息
     *
     * @param param 入参
     * @return 受检人信息
     */
    DetectUserInfoDTO getDetectUserByHuYi(DetectUserHuYiParam param);
}
