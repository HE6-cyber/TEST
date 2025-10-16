package com.jd.newnethp.diag.front.center.service.rpc.marketing;

import com.jdh.marketing.export.client.vo.AIGiftLabelVo;
import com.jdh.marketing.export.client.vo.AIMsgVo;
import com.jdh.marketing.export.client.vo.GiftLabelParam;
import com.jdh.marketing.export.client.vo.QueryAIKeyParam;

import java.util.List;

/**
 * @Author suman6
 * @DATE 2024/1/15 2:14 PM
 */
public interface JdhAIGiftJsfServiceRpc {
    AIMsgVo queryLabelList(GiftLabelParam giftLabelParam);

    Boolean saveLabel(GiftLabelParam giftLabelParam);

    String queryAIKey(QueryAIKeyParam queryAIKeyParam);

    List<AIMsgVo> queryRedBagInfo(GiftLabelParam giftLabelParam);

}
