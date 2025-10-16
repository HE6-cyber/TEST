package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/28 15:47
 */
public interface DoctorInfoForAppExportServiceRpc {

    DoctorInfoDetailDTO queryDoctorDetail(DoctorDetailParam doctorDetailParam);

}
