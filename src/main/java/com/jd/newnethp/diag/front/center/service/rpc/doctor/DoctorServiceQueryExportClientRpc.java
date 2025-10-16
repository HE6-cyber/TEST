package com.jd.newnethp.diag.front.center.service.rpc.doctor;


import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceBaseClientDTO;
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceQueryParam;

import java.util.List;

/**
 * 医生服务rpc接口
 *
 * @author zhangyafeng1
 * @date 2025-04-15 01:24
 */
public interface DoctorServiceQueryExportClientRpc {
    /**
     * 查询医生服务列表
     * @param param
     * @return
     */
    List<DoctorServiceBaseClientDTO> queryDoctorServiceList(DoctorServiceQueryParam param);
}
