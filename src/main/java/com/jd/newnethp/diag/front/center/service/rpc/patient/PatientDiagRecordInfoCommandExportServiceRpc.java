package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartTagDTO;
import com.jdh.nethp.doctor.base.client.param.depart.DepartTagQueryParam;

import java.util.List;

/**
 * 患者复诊资料操作
 *
 * @author pengdeman
 */
public interface PatientDiagRecordInfoCommandExportServiceRpc {

    /**
     * 新增或修改患者复诊资料
     *
     * @param param 复诊资料记录
     * @return 成功结果
     */
    List<PatientDiagRecordInfoDTO> addOrUpdatePatientDiagRecord(List<PatientDiagRecordInfoDTO> param);

    /**
     * 根据租户+标签查询科室列表
     *
     * @param departTagQueryParam
     * @return
     */
    List<TenantLineDepartTagDTO> queryTenantLineDepartTagList(DepartTagQueryParam departTagQueryParam);

}
