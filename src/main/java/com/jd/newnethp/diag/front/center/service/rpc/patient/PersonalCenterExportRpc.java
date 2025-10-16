package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.newnethp.diag.patient.center.export.core.dto.UserInfoDTO;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/8/24 18:34
 */
public interface PersonalCenterExportRpc {

    UserInfoDTO getUserInfo(String userPin);
}
