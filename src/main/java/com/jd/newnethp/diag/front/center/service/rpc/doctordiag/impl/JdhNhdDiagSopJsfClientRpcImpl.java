package com.jd.newnethp.diag.front.center.service.rpc.doctordiag.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctordiag.JdhNhdDiagSopJsfClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.diag.client.sop.service.jsf.JdhNhdDiagSopJsfClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 医生辅诊sop流程服务
 * @author ：zhangna12
 * @date ：2024/3/20 6:48 下午
 */
@Service
public class JdhNhdDiagSopJsfClientRpcImpl implements JdhNhdDiagSopJsfClientRpc {
    private static final Logger log = LoggerFactory.getLogger(JdhNhdDiagSopJsfClientRpcImpl.class);

    /**
     * 自动辅诊服务
     */
    @Resource
    private JdhNhdDiagSopJsfClient jdhNhdDiagSopJsfClient;

    /**
     * 判断诊中问诊单是否是自动模式
     *
     * @param diagId diagId
     * @param tenantType tenantType
     * @return 接口异常返回默认值false
     */
    @Override
    @JProfiler(jKey = "rpc.doctordiag.JdhNhdDiagSopJsfClientRpcImpl.pageSupport", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isAutoMode(Long diagId, String tenantType) {
        log.info("JdhNhdDiagSopJsfClientRpcImpl -> isAutoMode start, diagId={},tenantType={}", diagId,tenantType);
        try {
            JsfResult<Boolean> jsfResult = jdhNhdDiagSopJsfClient.isAutoMode(diagId, tenantType);
            log.info("JdhNhdDiagSopJsfClientRpcImpl -> isAutoMode, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult.isSuccess()) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            log.error("JdhNhdDiagSopJsfClientRpcImpl -> isAutoMode rpc error.", e);
        }
        return false;
    }

    /**
     * 判断当前问诊单是否医生待回复
     *
     * @param diagId     diagId
     * @param tenantType tenantType
     * @return true-医生待回复状态
     */
    @Override
    @JProfiler(jKey = "rpc.doctordiag.JdhNhdDiagSopJsfClientRpcImpl.isToBeReply", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isToBeReply(Long diagId, String tenantType) {
        log.info("JdhNhdDiagSopJsfClientRpcImpl -> isToBeReply start, diagId={},tenantType={}", diagId,tenantType);
        try {
            JsfResult<Boolean> jsfResult = jdhNhdDiagSopJsfClient.isToBeReply(diagId, tenantType);
            log.info("JdhNhdDiagSopJsfClientRpcImpl -> isToBeReply, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult.isSuccess()) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            log.error("JdhNhdDiagSopJsfClientRpcImpl -> isToBeReply rpc error.", e);
        }
        return false;
    }
}
