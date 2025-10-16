package com.jd.newnethp.diag.front.center.service.rpc.marketing;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertInfoResult;
import com.jd.material.jsf.data.advert.AdvertParam;
import com.jd.material.jsf.data.common.SubCodeConstant;
import com.jd.material.jsf.data.common.SysParam;
import com.jdh.marketing.base.client.domain.RpcResult;
import com.jdh.marketing.base.client.domain.material.req.AdvertReqParam;
import com.jdh.marketing.base.client.domain.material.req.ClientInfo;
import com.jdh.marketing.base.client.domain.material.req.SysReqParam;
import com.jdh.marketing.base.client.service.MaterialsJsfService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class MaterialConfigRpcService {

    @Autowired(required = false)
    private MaterialsJsfService materialsJsfService;

    /**
     * 默认pin
     */
    private final static String DEFAULT_PIN = "jd_63d213b1f49d0";

    /**
     * 默认来源
     */
    private final static String DEFAULT_SOURCE_CODE = "ace_1024416";

    /**
     * 根据广告组ID查询广告
     *
     * @param advGroupIds
     * @return
     */
    public List<AdvertGroupResult> queryMaterialAdverts(List<String> advGroupIds) {
        AdvertParam ap = new AdvertParam();
        ap.setPageId("11");
        ap.setIds(advGroupIds);
        ap.setPin(DEFAULT_PIN);
        SysParam sysParam = pacMcSysParam();
        SysReqParam sysReqParam = new SysReqParam();
        AdvertReqParam advertReqParam = new AdvertReqParam();
        log.info("MaterialConfigRpcService.queryMaterialAdverts.sysParam={},AdvertParam={},advGroupIds={}", JSON.toJSONString(sysParam), JSON.toJSONString(ap), JSONObject.toJSONString(advGroupIds));
        AdvertInfoResult result = queryMaterialAdvertList(sysReqParam, advertReqParam, advGroupIds);
        log.info("MaterialConfigRpcService.queryMaterialAdverts.result={}", JSON.toJSONString(result));
        if (SubCodeConstant.SUBCODE_SUCCESS.equals(result.getSubCode())) {
            List<AdvertGroupResult> advertGroupList = result.getAdvertGroupList();
            log.info("MaterialConfigRpcService.queryMaterialAdverts.advGroupIds={},result={}", JSON.toJSONString(advGroupIds), JSON.toJSONString(advertGroupList));
            return advertGroupList;
        }
        return null;
    }

    private AdvertInfoResult queryMaterialAdvertList(SysReqParam sysReqParam, AdvertReqParam advertParam, List<String> advGroupIds) {
        ClientInfo cf = new ClientInfo();
        cf.setSource(0);
        cf.setClientVersion("1.0.0");
        cf.setClient("wh5");

        sysReqParam.setClientInfo(cf);
        sysReqParam.setForceBot(0);
        sysReqParam.setMcChannel(2);
        sysReqParam.setSourceCode("jdHealthMkt");
        sysReqParam.setSysCode("");

        advertParam.setIds(advGroupIds);
        advertParam.setStage(0);
        advertParam.setPageId("11");
        if (StringUtils.isBlank(advertParam.getPin())) {
            advertParam.setPin(DEFAULT_PIN);
        }
        advertParam.setPageId("11");
        log.info("MaterialConfigRpcService.queryMaterialAdvertList.sysReqParam={},advertParam={}", JSON.toJSONString(sysReqParam), JSON.toJSONString(advertParam));
        RpcResult<Object> rpcResult = materialsJsfService.queryMaterialAdvertsPassThrough(sysReqParam, advertParam);
        log.info("MaterialConfigRpcService.queryMaterialAdvertList.rpcResult={}", JSON.toJSONString(rpcResult));
        if (rpcResult.getResultCode() == 0) {
            AdvertInfoResult result = JSON.parseObject(JSON.toJSONString(rpcResult.getData()), AdvertInfoResult.class);
            return result;
        }
        return null;
    }

    /**
     * 系统参数映射
     *
     * @return
     */
    private SysParam pacMcSysParam() {
        SysParam sysParam = new SysParam();
        com.jd.material.jsf.domain.ClientInfo cf = new com.jd.material.jsf.domain.ClientInfo();
        cf.setClientVersion("1.0.0");
        cf.setClient("wh5");
        sysParam.setSourceCode(DEFAULT_SOURCE_CODE);
        cf.setSource(0);
        cf.setUuid(UUID.randomUUID().toString());
        sysParam.setClientInfo(cf);
        sysParam.setMcChannel(2);
        sysParam.setForceBot(0);
        return sysParam;
    }
}
