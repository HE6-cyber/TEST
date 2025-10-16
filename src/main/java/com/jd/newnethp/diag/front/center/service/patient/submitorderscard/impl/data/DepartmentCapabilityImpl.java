package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.newnethp.diag.export.triage.param.DepartLimitParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageDiagLimitExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 查看科室是否有派单能力
 *
 * @author pengdeman
 */
@Slf4j
@Service("departmentCapability")
public class DepartmentCapabilityImpl implements GetCardInfoService {

    @Resource
    private TriageDiagLimitExportRpc triageDiagLimitExportRpc;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {
        DepartLimitParam departLimitParam = new DepartLimitParam();
        BeanUtil.copyProperties(submitOrdersCardParam, departLimitParam);
        departLimitParam.setDiagType(DiagTypeEnum.IMAGE_TEXT_FULL_TIME.getId());
        boolean result = false;
        try{
            result = triageDiagLimitExportRpc.checkDepartmentCapability(departLimitParam);
        }catch (Exception e){
            log.error("CheckDepartmentCapabilityImpl -> buildCardInfo -> triageDiagLimitExportRpc.checkDepartmentCapability error",e);
        }
        submitOrderCardContext.setDepartmentCapability(result);
    }
}
