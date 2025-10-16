package com.jd.newnethp.diag.front.center.service.rpc.triage;

import com.jd.newnethp.diag.export.triage.dto.DoctorResourceUsageDTO;
import com.jd.newnethp.diag.export.triage.param.*;

import java.util.List;

/**
 * 分诊RPC
 *
 * @author pengdeman
 */
public interface TriageDiagLimitExportRpc {

    /**
     * 查看科室是否有接单能力,接口出异常时没有
     *
     * @param departLimitParam needRx 开处方 1-开方， 其它-不开方
     * @return 若接口异常时，返回false
     */
    boolean checkDepartmentCapability(DepartLimitParam departLimitParam);

    /**
     * 查询医生服务能力
     *
     * @param doctorCapabilityParam
     * @return 查询结果
     */
    DoctorCapabilityDTO checkDoctorCapability(DoctorCapabilityParam doctorCapabilityParam);


    /**
     * 检查京医服务能力
     * 开通京医速诊+开诊的医生（兼职+全职）
     * @param queryJdDoctorParam
     * @return
     */
    Integer checkJdDoctorCapability(QueryJdDoctorParam queryJdDoctorParam);

    /**
     * 查询医生是否在线
     * @param doctorResourceUsageParam
     * @return
     */
    List<DoctorResourceUsageDTO> getDoctorResourceUsage(DoctorResourceUsageParam doctorResourceUsageParam);
}
