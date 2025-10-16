package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.newnethp.diag.patient.center.export.core.dto.user.UserBasicInfoDTO;

/**
 * 患者中心用户rpc接口
 *
 * @author liujiangshan1
 * @date 2022-05-26 19:40
 */
public interface PatientUserExportRpc {
    /**
     * 获取用户信息
     * @param pin
     * @return
     */
    UserBasicInfoDTO getUserBaseInfoByPin(String pin);
}
