package com.jd.newnethp.diag.front.center.service.patient.submitorderscard;

import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;

/**
 * 组装卡片数据
 * @author zhangkai317
 * @date 2023年12月19日
 */
public interface AssembleCardDataService {

    /**
     *
     * @param cardConfigInfo
     * @param doctorSku
     * @param doctorDiag
     * @param submitOrdersCardParam
     * @param submitOrderCardContext
     * @return
     */
    DoctorServiceCard assemble(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext);

}
