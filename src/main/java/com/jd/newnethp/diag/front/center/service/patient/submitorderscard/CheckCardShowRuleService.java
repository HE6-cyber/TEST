package com.jd.newnethp.diag.front.center.service.patient.submitorderscard;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;

/**
 * 校验卡片显示规则
 *
 * @author pengdeman
 */
public interface CheckCardShowRuleService {

    /**
     * 执行校验逻辑
     *
     * @param cardConfigInfo 服务卡片配置
     * @param doctorSku 医生sku信息
     * @param doctorDiag 医生信息
     * @param submitOrdersCardParam 提单卡片入参
     * @return 执行结果
     */
    boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext);
}
