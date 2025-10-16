package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.nethp.data.extract.export.dto.DoctorSortScoreDTO;

import java.util.List;

/**
 * @Description: 医生指标查询接口
 * @Author:liuliangliang1
 * @date:2022/9/21 19:43
 */
public interface DoctorIndexQueryExportRpc {

    List<DoctorSortScoreDTO> queryCommonDoctorIndex(Long doctorId, Integer scoreType);
}
