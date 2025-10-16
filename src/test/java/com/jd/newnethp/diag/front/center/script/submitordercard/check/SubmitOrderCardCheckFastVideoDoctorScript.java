package com.jd.newnethp.diag.front.center.script.submitordercard.check;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.export.triage.dto.DoctorResourceUsageDTO;
import com.jd.newnethp.diag.export.triage.param.DoctorResourceUsageParam;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageDiagLimitExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 查询极速视频是否有空闲医生
 *
 * @author wangfugang11
 * @date 2024-10-31 15:23
 */
public class SubmitOrderCardCheckFastVideoDoctorScript extends SingletonScript {

    /**
     * triageDiagLimitExportRpc
     */
    @Autowired
    private TriageDiagLimitExportRpc triageDiagLimitExportRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        try{
            DoctorResourceUsageParam doctorResourceUsageParam = new DoctorResourceUsageParam();
            if (paramVal.getDepartmentCode() == null) {
                return false;
            }
            //科室
            doctorResourceUsageParam.setDepartmentCodeList(Lists.newArrayList(paramVal.getDepartmentCode().toString()));
            //租户
            doctorResourceUsageParam.setTenantType(StringUtil.isNotBlank(paramVal.getTenantType()) ? paramVal.getTenantType() : "JD8888");
            // 场景
            doctorResourceUsageParam.setBusinessScene(paramVal.getBusinessScene() != null ? paramVal.getBusinessScene().toString() : "675");
            // userPin
            doctorResourceUsageParam.setUserPin(paramVal.getUserPin());
            List<DoctorResourceUsageDTO> doctorResourceUsageDTOList = triageDiagLimitExportRpc.getDoctorResourceUsage(doctorResourceUsageParam);
            if (CollectionUtils.isNotEmpty(doctorResourceUsageDTOList)) {
                DoctorResourceUsageDTO dto = doctorResourceUsageDTOList.get(0);
                // free:表示有医生在线  hot:表示无医生在线
                if (Objects.equals(dto.getResourceUsage(),"free")) {
                    logger.info("SubmitOrderCardCheckFastVideoDoctorScript->runCheck->getDoctorResourceUsage true");
                    return true;
                }
            }
            logger.info("SubmitOrderCardCheckFastVideoDoctorScript->runCheck->getDoctorResourceUsage false");
            return false;
        }catch (Exception e){
            logger.error("SubmitOrderCardCheckFastVideoDoctorScript->runCheck->getDoctorResourceUsage error",e);
        }
        return false;
    }
}
