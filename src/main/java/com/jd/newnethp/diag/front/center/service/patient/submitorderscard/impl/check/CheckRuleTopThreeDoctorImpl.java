package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.export.triage.param.DoctorCapabilityDTO;
import com.jd.newnethp.diag.export.triage.param.DoctorCapabilityParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.TopThreeParam;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageDiagLimitExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * 校验三甲医生数量（弹出三甲卡片使用）
 *
 * @author pengdeman
 * zhangkai317 迁移 2022年11月17日
 */
@Service("checkRuleTopThreeDoctor")
public class CheckRuleTopThreeDoctorImpl implements CheckCardShowRuleService {

    /**
     * logger
     */
    private static final Logger logger = LoggerFactory.getLogger(CheckRuleTopThreeDoctorImpl.class);

    /**
     * triageDiagLimitExport
     */
    @Autowired
    private TriageDiagLimitExportRpc triageDiagLimitExportRpc;
    /**
     * triageDiagLimitExport
     */
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        try{
            //三甲配置参数
            String paramConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.TOPTHREE_CONFIG_PARAM, "{\"doctorCount\":5,\"doctorTitleIdSet\":[1,2,3]}");
            TopThreeParam topThreeParam = JsonUtil.parseObject(paramConfig,TopThreeParam.class);

            DoctorCapabilityParam doctorCapabilityParam = new DoctorCapabilityParam();
            doctorCapabilityParam.setUserPin(submitOrdersCardParam.getUserPin());
            doctorCapabilityParam.setDepartmentCode(submitOrdersCardParam.getDepartmentCode());
            doctorCapabilityParam.setDiagType(DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId());
            doctorCapabilityParam.setDoctorTenantType(StringUtil.isNotBlank(submitOrdersCardParam.getTenantType()) ? submitOrdersCardParam.getTenantType() : "JD8888");
            Set<Integer> hospitalGradeIdSet = new HashSet<>();
            hospitalGradeIdSet.add(3);
            doctorCapabilityParam.setHospitalGradeIdSet(hospitalGradeIdSet);
            doctorCapabilityParam.setCheckLoad(Boolean.FALSE);
            Set<Integer> doctorTitleIdSet = topThreeParam.getDoctorTitleIdSet();
            doctorCapabilityParam.setDoctorTitleIdSet(doctorTitleIdSet);
            DoctorCapabilityDTO doctorCapabilityDTO = triageDiagLimitExportRpc.checkDoctorCapability(doctorCapabilityParam);
            //三甲主治以上有大于等于5个医生在线时漏出
            return doctorCapabilityDTO.getDoctorCount()>=topThreeParam.getDoctorCount();
        }catch (Exception e){
            logger.error("CheckRuleTopThreeDoctorImpl->runCheck->checkDoctorCapability error",e);
        }
        return false;
    }
}
