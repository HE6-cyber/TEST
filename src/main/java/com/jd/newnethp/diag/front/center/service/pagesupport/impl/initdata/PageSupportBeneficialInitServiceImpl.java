package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialSummaryInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Classname PageSupportBeneficialInitServiceImpl
 * @Description 初始化订单权益项
 * @Date 2022/10/31 6:46 下午
 * @Created by xuheng
 */
@Service("pageSupportBeneficialInit")
public class PageSupportBeneficialInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportBeneficialInitServiceImpl.class);

    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Long orderId = paramMap.get("orderId") != null ? Long.valueOf(paramMap.get("orderId").toString()) : null;
        if (orderId == null){
            return;
        }
        List<UserBeneficialSummaryInfoDTO> userBeneficialSummaryInfoDTOList = userAccountForAppExportServiceRpc.queryDiagBeneficialByOrderES(pageSupportContext.getUserPin(), orderId);
        if (CollectionUtil.isEmpty(userBeneficialSummaryInfoDTOList)){
            return;
        }
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_ORDER_BENEFICIALS, userBeneficialSummaryInfoDTOList);
    }
}
