package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.export.triage.param.QueryJdDoctorParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.TopThreeParam;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageDiagLimitExportRpc;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**  根据某个科室下开通京医服务的医生的数量来展示不同卡片
 * 京医速诊	115	校验分诊科室有3个以上京医打开派单开关时展示
 * 普通极速	114	校验该分诊科室少于3京医打开派单开关时展示
 * @Description:
 * @Author liliting1
 * @Date 2022/8/24 2:41
 * zhangkai317 迁移 2022年11月17日
 */
@Service("checkRuleJdDoctor")
public class CheckRuleJdDoctorImpl implements CheckCardShowRuleService {

    private static Logger logger = LogUtil.getLogger(CheckRuleJdDoctorImpl.class);

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private TriageDiagLimitExportRpc triageDiagLimitExportRpc;

    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        try{
            //京医服务3期配置参数
            String paramConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JDDOCTOR_CONFIG_PARAM, "{\"doctorCount\":1}");
            TopThreeParam topThreeParam = JsonUtil.parseObject(paramConfig, TopThreeParam.class);
            QueryJdDoctorParam doctorCapabilityParam = new QueryJdDoctorParam();
            //科室
            doctorCapabilityParam.setSecondDepartmentCode(submitOrdersCardParam.getDepartmentCode());
            //租户
            doctorCapabilityParam.setTenantType(StringUtil.isNotBlank(submitOrdersCardParam.getTenantType()) ? submitOrdersCardParam.getTenantType() : "JD8888");
            Integer doctorCount = triageDiagLimitExportRpc.checkJdDoctorCapability(doctorCapabilityParam);
            //开通sku和并且开诊的医生大于等于3(产品提供，该值可调整)时漏出 京医服务（115）
            return doctorCount >= topThreeParam.getDoctorCount();
        }catch (Exception e){
            logger.error("CheckRuleJdDoctorImpl->runCheck->checkDoctorCapability error",e);
        }
        return false;
    }
}
