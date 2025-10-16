package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.export.triage.param.QueryJdDoctorParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.TopThreeParam;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageDiagLimitExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * 提单卡查询京医服务是否有空闲医生
 * @author zhangkai317
 * @data 2024年06月15日
 */
public class SubmitOrderCardQueryJdDoctorHavaCapabilityScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryJdDoctorHavaCapabilityScript.class);
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private TriageDiagLimitExportRpc triageDiagLimitExportRpc;
    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Map<String,Object> result = Maps.newConcurrentMap();
        result.put("havaIdleDoctor",Boolean.FALSE);
        try{
            //京医服务3期配置参数
            String paramConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JDDOCTOR_CONFIG_PARAM, "{\"doctorCount\":1}");
            TopThreeParam topThreeParam = JsonUtil.parseObject(paramConfig, TopThreeParam.class);
            QueryJdDoctorParam doctorCapabilityParam = new QueryJdDoctorParam();
            //科室
            doctorCapabilityParam.setSecondDepartmentCode(paramVal.getDepartmentCode());
            //租户
            doctorCapabilityParam.setTenantType(StringUtil.isNotBlank(paramVal.getTenantType()) ? paramVal.getTenantType() : "JD8888");
            Integer doctorCount = triageDiagLimitExportRpc.checkJdDoctorCapability(doctorCapabilityParam);
            //开通sku和并且开诊的医生大于等于3(产品提供，该值可调整)时漏出 京医服务（115）
            result.put("havaIdleDoctor",doctorCount >= topThreeParam.getDoctorCount());
            return result;
        }catch (Exception e){
            logger.error("SubmitOrderCardQueryJdDoctorHavaCapabilityScript->runCheck->checkDoctorCapability error",e);
        }
        return result;
    }
}
