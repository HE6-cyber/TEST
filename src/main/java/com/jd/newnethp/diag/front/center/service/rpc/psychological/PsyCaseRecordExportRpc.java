package com.jd.newnethp.diag.front.center.service.rpc.psychological;

import com.jdh.nethp.doctor.diag.client.psycaserecord.dto.DoctorWorkInfo;
import com.jdh.nethp.doctor.diag.client.psycaserecord.param.PsyCaseRecordParam;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author anyongcong
 * @date 2023-07-21 21:28
 */
public interface PsyCaseRecordExportRpc {

    /**
     * 查询问诊单的推荐咨询师集合
     * @param psyCaseRecordParam
     * @return
     */
    List<DoctorWorkInfo> getRecommendDoctorInfo(PsyCaseRecordParam psyCaseRecordParam);
}
