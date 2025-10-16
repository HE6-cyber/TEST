package com.jd.newnethp.diag.front.center.service.rpc.doctordiag;

/**
 * 医生辅诊sop流程服务
 * @author ：zhangna12
 * @date ：2024/3/20 6:46 下午
 */
public interface JdhNhdDiagSopJsfClientRpc {

    /**
     * 判断诊中问诊单是否是自动模式
     * @param diagId diagId
     * @param tenantType tenantType
     * @return 接口异常返回默认值false
     */
    Boolean isAutoMode(Long diagId, String tenantType);

    /**
     * 判断当前问诊单是否医生待回复
     * @param diagId diagId
     * @param tenantType tenantType
     * @return true-医生待回复状态
     */
    Boolean isToBeReply(Long diagId, String tenantType);
}