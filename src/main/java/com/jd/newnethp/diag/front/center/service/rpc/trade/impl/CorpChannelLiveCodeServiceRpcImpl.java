package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.CorpChannelLiveCodeServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.medical.famdoc.man.atomic.sdk.crmcorp.CorpChannelLiveCodeService;
import com.jdh.medical.famdoc.man.atomic.sdk.crmcorp.dto.CorpChannelLiveCodeResDto;
import com.jdh.medical.famdoc.man.atomic.sdk.crmcorp.dto.QueryCorpChannelLiveCodeReqDTO;
import com.jdh.trade.basis.base.ResultBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 家医-活码原子接口RPC
 * author wangtaijiang
 *
 * @date 2023/11/01 18:31
 */
@Service
@Slf4j
public class CorpChannelLiveCodeServiceRpcImpl implements CorpChannelLiveCodeServiceRpc {

    @Autowired
    private CorpChannelLiveCodeService corpChannelLiveCodeService;

    /**
     * 根据条件查询活码信息
     *
     * @param reqDto businessSceneId
     * @return 活码短链
     */
    @Override
    @JProfiler(jKey = "front.center.rpc.CorpChannelLiveCodeServiceRpcImpl.queryCorpChannelLiveCodeByCondition")
    public CorpChannelLiveCodeResDto queryCorpChannelLiveCodeByCondition(QueryCorpChannelLiveCodeReqDTO reqDto) {
        if(Objects.isNull(reqDto)){
            return null;
        }
        reqDto.setBusinessSceneCode("healthPlan");
        log.info("CorpChannelLiveCodeServiceRpcImpl-->queryCorpChannelLiveCodeByCondition,param:{}",JsonUtil.toJSONString(reqDto));
        ResultBuilder<CorpChannelLiveCodeResDto> result = corpChannelLiveCodeService.queryCorpChannelLiveCodeByCondition(reqDto);
        log.info("CorpChannelLiveCodeServiceRpcImpl-->queryCorpChannelLiveCodeByCondition,result:{}",JsonUtil.toJSONString(result));
        if(result !=null && Integer.valueOf(0).equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return null;
    }

}
