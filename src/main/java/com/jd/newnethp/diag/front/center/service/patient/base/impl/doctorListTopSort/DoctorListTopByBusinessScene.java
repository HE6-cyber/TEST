package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorListTopSort;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.commoncenter.safelog.Logger;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.common.exchange.rpc.DiagMultipleQueryRpc;
import com.jd.newnethp.diag.common.exchange.rpc.impl.DiagMultipleQueryRpcImpl;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListTopRuleUnit;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.util.logging.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-05-09 20:19
 */
@Slf4j
@Service("doctorListTopByBusinessScene")
public class DoctorListTopByBusinessScene implements DoctorListTopRuleUnit {
    /**
     * 问诊单查询
     */
    @Autowired
    private DiagMultipleQueryRpc diagMultipleQueryRpc;
    private org.slf4j.Logger logger = LogUtil.getLogger(getClass());
    @Override
    @JProfiler(jKey = "doctorListTopSort_DoctorListTopByBusinessScene_topDoctor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<Long> topDoctor(List<Long> doctorIds, String userPin, UserBeneficialDTO userBeneficialDTO){
        try {
            DiagQueryParam diagQueryParam = paramBuild(userBeneficialDTO,userPin);
            if(ObjectUtils.isEmpty(diagQueryParam)){
                Logger.error("DoctorListTopByBusinessScene.TopDoctor->权益项中没有问诊单场景值！");
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("权益项中没有问诊单场景值！，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                return doctorIds;
            }
            DiagInfoDTO diagInfoDTO = diagMultipleQueryRpc.getNewDiagInfo(diagQueryParam,"queryLatelyDiagIdByBusinessScene");
            if(!ObjectUtils.isEmpty(diagInfoDTO)){
                Long doctorId = diagInfoDTO.getDoctorId();
                //该患者通过该服务包最近一次问诊的一位医生（问诊状态为进行中、已完成），将该医生放在首位
                if (doctorIds.remove(doctorId)) {
                    doctorIds.add(0, doctorId);
                }
            }
            logger.info("DoctorListTopByBusinessScene.TopDoctor->doctorIds={}",doctorIds);
        }catch (Exception e){
            logger.error("DoctorListTopByBusinessScene.TopDoctor->问诊单查找异常",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("问诊单查找异常！，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
        }
        return doctorIds;
    }
    private  DiagQueryParam paramBuild(UserBeneficialDTO userBeneficialDTO,String userPin){
        DiagQueryParam diagQueryParam = new DiagQueryParam();
        Integer diagScene = UserBeneficialUtil.getDiagScene(userBeneficialDTO);
        if(ObjectUtils.isEmpty(diagScene)){
            return null;
        }
        diagQueryParam.setBusinessScene(new ArrayList<>(Arrays.asList(diagScene)));
        diagQueryParam.setUserPin(userPin);
        diagQueryParam.setTenantType("JD8888");
        return diagQueryParam;
    }
}
