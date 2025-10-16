package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.MarketingBubblePictureExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.MarketingBubblePictureDTO;
import com.jd.newnethp.diag.review.center.export.dto.MarketingBubblePictureParamDTO;
import com.jd.newnethp.diag.review.center.export.service.MarketingBubblePictureExport;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 营销气泡配置RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class MarketingBubblePictureExportRpcImpl implements MarketingBubblePictureExportRpc {

    @Autowired
    private MarketingBubblePictureExport marketingBubblePictureExport;

    @Override
    @JProfiler(jKey = "front.rpc.MarketingBubblePictureExportRpcImpl.getMarketingBubblePictureInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MarketingBubblePictureDTO getMarketingBubblePictureInfo(MarketingBubblePictureParamDTO param) {
        try {
            log.info("MarketingBubblePictureExportRpcImpl->getMarketingBubblePictureInfo->param={}", JsonUtil.toJSONString(param));
            Result<MarketingBubblePictureDTO> result = marketingBubblePictureExport.getMarketingBubblePictureInfo(param);
            log.info("MarketingBubblePictureExportRpcImpl->getMarketingBubblePictureInfo->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("MarketingBubblePictureExportRpcImpl->getMarketingBubblePictureInfo->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_GET_MARKETING_BUBBLE_PICTURE_INFO_ERROR, String.format("查询营销标签配置异常!!，logId=%s，param=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(param)));
        }
        return null;
    }

    @Override
    public Boolean isNewUserByBubble(String userPin) {
        try {
            RxClientDTO clientInfo = new RxClientDTO();
            clientInfo.setClient("newnethpfront");
            clientInfo.setServerIp(IpUtil.getInet4AddressNoException());
            log.info("MarketingBubblePictureExportRpcImpl->isNewUserByBubble,before,userPin:{}", userPin);
            Result<Boolean> result = marketingBubblePictureExport.isNewUserByBubble(clientInfo, userPin);
            log.info("MarketingBubblePictureExportRpcImpl->isNewUserByBubble,result:{}", JsonUtil.toJSONString(result));
            if (java.util.Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("MarketingBubblePictureExportRpcImpl->isNewUserByBubble->error=", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, e.getMessage());
        }
        return false;
    }
}
