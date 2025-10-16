package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;


import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorServiceQueryExportClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceBaseClientDTO;
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceQueryParam;
import com.jdh.nethp.doctor.base.client.service.doctorservice.DoctorServiceQueryExportClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 医生服务rpc接口实现
 *
 * @author zhangyafeng1
 * @date 2025-04-15 01:25
 */
@Service
public class DoctorServiceQueryExportClientRpcImpl implements DoctorServiceQueryExportClientRpc {
    @Autowired
    private DoctorServiceQueryExportClient doctorServiceQueryExportClient;
    /**
     * 查询医生服务列表
     *
     * @param param
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServiceQueryExportClientRpcImpl.queryDoctorServiceList", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public List<DoctorServiceBaseClientDTO> queryDoctorServiceList(DoctorServiceQueryParam param) {
        JsfResult<List<DoctorServiceBaseClientDTO>> jsfResult = doctorServiceQueryExportClient.queryDoctorServiceList(param, ClientUtil.buildClientInfo());
        return jsfResult.getData();
    }
}
