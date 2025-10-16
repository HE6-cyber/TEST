package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.rpc.trade.SubmitDiagLimitManagerExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitDiagLimit;
import com.jd.newnethp.trade.center.export.core.param.limit.SubmitDiagLimitParam;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @Author liliting1
 * @Date 2023/10/11
 * @Description: 查询交易限制的可下单数量
 * @Version 1.0
 */
@Slf4j
@Service("submitDiagLimitImpl")
public class SubmitDiagLimitImpl implements GetCardInfoService {
    private final Logger logger = LogUtil.getLogger(SubmitDiagLimitImpl.class);

    @Resource
    private SubmitDiagLimitManagerExportRpc submitDiagLimitManagerExportRpc;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {
        logger.info("SubmitDiagLimitImpl->buildCardInfo|submitOrderCardContext:{}, submitOrdersCardParam:{}, cardConfigInfo:{}",
                JsonUtil.toJSONString(submitOrderCardContext), JsonUtil.toJSONString(submitOrdersCardParam), JsonUtil.toJSONString(cardConfigInfo));
        String userPin = submitOrdersCardParam.getUserPin();
        if (StringUtil.isEmpty(userPin)){
            return ;
        }
        SubmitDiagLimitParam param = new SubmitDiagLimitParam();
        param.setUserPin(userPin);
        param.setBusinessScene(cardConfigInfo.getLimitScene());
        param.setDiagSubmitLimitType(cardConfigInfo.getDiagSubmitLimitType());
        SubmitDiagLimit submitDiagLimit = submitDiagLimitManagerExportRpc.querySubmitDiagLimit(param);
        logger.info("SubmitDiagLimitImpl->buildCardInfo|userPin:{}, submitDiagLimit:{}",
                userPin, JsonUtil.toJSONString(submitDiagLimit));
        if (Objects.nonNull(submitDiagLimit)){
            submitOrderCardContext.getContextParam().put(SubmitOrderCardConstant.REMAINING_NUM,submitDiagLimit.getRemainingNum());
        }
    }
}
