package com.jd.newnethp.diag.front.center.service.rpc.diagin;

import com.jd.newnethp.in.diag.export.diaglist.dto.DoctorDiagNumDto;
import com.jd.newnethp.in.diag.export.diaglist.param.DoctorDiagNumParam;

/**
 * 查询医生的待接诊数rpc
 * <p>
 * author liuxiaoye9
 *
 * @date 2025/01/5 17:31
 */
public interface ImQueryDoctorDiagNumExportRpc {

    /**
     * 查询医生的待接诊数
     * @param doctorDiagNumParam
     * @return
     */
    DoctorDiagNumDto queryTabelCount(DoctorDiagNumParam doctorDiagNumParam);

}