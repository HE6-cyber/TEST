package com.jd.newnethp.diag.front.center.service.rpc.marketing.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.marketing.JdhAIGiftJsfServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.media.impl.RecordExportRpcImpl;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.marketing.export.client.JdhAIGiftJsfService;
import com.jdh.marketing.export.client.vo.AIMsgVo;
import com.jdh.marketing.export.client.vo.GiftLabelParam;
import com.jdh.marketing.export.client.vo.QueryAIKeyParam;
import com.jdh.trade.basis.base.ResultBuilder;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author suman6
 * @DATE 2024/1/15 2:15 PM
 */
@Service
public class JdhAIGiftJsfServiceRpcImpl implements JdhAIGiftJsfServiceRpc {
    private static final Logger log = LogUtil.getLogger(RecordExportRpcImpl.class);

    @Autowired
    private JdhAIGiftJsfService jdhAIGiftJsfService;

    private static final Integer successCode = 0;
    @Override
    @JProfiler(jKey = "front.center.rpc.JdhAIGiftJsfServiceRpcImpl.queryLabelList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AIMsgVo queryLabelList(GiftLabelParam giftLabelParam) {
        log.info("JdhAIGiftJsfServiceRpcImpl#queryLabelList -> giftLabelParam={}", giftLabelParam);
        try {
            ResultBuilder<AIMsgVo> result = jdhAIGiftJsfService.queryLabelList(giftLabelParam);
            log.info("JdhAIGiftJsfServiceRpcImpl#queryLabelList -> result={}", JsonUtil.toJSONString(result));
            if (result != null &&successCode.equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("JdhAIGiftJsfServiceRpcImpl#queryLabelList -> has error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    public Boolean saveLabel(GiftLabelParam giftLabelParam) {
        log.info("JdhAIGiftJsfServiceRpcImpl#saveLabel -> giftLabelParam={}", giftLabelParam);
        try {
            ResultBuilder<Boolean> result = jdhAIGiftJsfService.saveLabel(giftLabelParam);
            log.info("JdhAIGiftJsfServiceRpcImpl#saveLabel -> result={}", JsonUtil.toJSONString(result));
            if (result != null && successCode.equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("JdhAIGiftJsfServiceRpcImpl#saveLabel -> has error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "front.center.rpc.JdhAIGiftJsfServiceRpcImpl.queryAIKey", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String queryAIKey(QueryAIKeyParam queryAIKeyParam) {
        log.info("JdhAIGiftJsfServiceRpcImpl#queryAIKey -> queryAIKeyParam={}", queryAIKeyParam);
        try {
            ResultBuilder<String> result = jdhAIGiftJsfService.queryAIKey(queryAIKeyParam);
            log.info("JdhAIGiftJsfServiceRpcImpl#queryAIKey -> result={}", JsonUtil.toJSONString(result));
            if (result != null && successCode.equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("JdhAIGiftJsfServiceRpcImpl#queryAIKey -> has error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "front.center.rpc.JdhAIGiftJsfServiceRpcImpl.queryRedBagInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AIMsgVo> queryRedBagInfo(GiftLabelParam giftLabelParam) {
        log.info("JdhAIGiftJsfServiceRpcImpl#queryRedBagInfo -> giftLabelParam={}", giftLabelParam);
        try {
            ResultBuilder<List<AIMsgVo>> result = jdhAIGiftJsfService.queryRedBagInfo(giftLabelParam);
            log.info("JdhAIGiftJsfServiceRpcImpl#queryRedBagInfo -> result={}", JsonUtil.toJSONString(result));
            if (result != null && successCode.equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("JdhAIGiftJsfServiceRpcImpl#queryRedBagInfo -> has error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
