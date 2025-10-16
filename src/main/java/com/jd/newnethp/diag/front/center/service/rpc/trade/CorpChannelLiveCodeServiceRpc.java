package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jdh.medical.famdoc.man.atomic.sdk.crmcorp.dto.CorpChannelLiveCodeResDto;
import com.jdh.medical.famdoc.man.atomic.sdk.crmcorp.dto.QueryCorpChannelLiveCodeReqDTO;

/**
 * 家医-活码原子接口RPC
 * author wangtaijiang
 *
 * @date 2023/11/01 18:31
 */
public interface CorpChannelLiveCodeServiceRpc {


    /**
     * 根据条件查询活码信息
     * @param reqDto businessSceneId
     * @return 活码短链
     */
    CorpChannelLiveCodeResDto queryCorpChannelLiveCodeByCondition(QueryCorpChannelLiveCodeReqDTO reqDto);
}
