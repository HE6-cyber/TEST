package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import org.springframework.stereotype.Service;

/**
 * 默认 -有配置配了这个类
 * @author zhangkai317
 *
 */
@Service("defaultSkuGetService")
public class DefaultSkuGetService implements GetCardInfoService {
    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {

    }
}
