package com.jd.newnethp.diag.front.center.service.rpc.Advert.impl;

import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertInfoResult;
import com.jd.material.jsf.data.advert.AdvertParam;
import com.jd.material.jsf.data.common.SysParam;
import com.jd.material.jsf.service.AdvertInfoService;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.Advert.AdvertInfoServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdvertInfoServiceRpcImpl implements AdvertInfoServiceRpc {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private AdvertInfoService advertInfoService;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.AdvertInfoServiceRpcImpl.queryMaterialAdvertById", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AdvertGroupResult queryMaterialAdvertById(String id) {
        try {
            logger.info("AdvertInfoServiceRpcImpl->queryMaterialAdvertById,id={}", JsonUtil.toJSONString(id));
            if(id == null){
                return null;
            }
            AdvertParam advertParam = new AdvertParam();
            List<String> ids = new ArrayList<>();
            ids.add(id);
            advertParam.setIds(ids);
            advertParam.setPageId(FrontConstant.APP_ID);
            SysParam sysParam = new SysParam();
            sysParam.setSourceCode("ace1021590");
            sysParam.setMcChannel(16);
            AdvertInfoResult advertInfoResult = advertInfoService.queryMaterialAdverts(sysParam, advertParam);
            logger.info("AdvertInfoServiceRpcImpl->queryMaterialAdvertById,advertInfoResult={}", JsonUtil.toJSONString(advertInfoResult));
            if(advertInfoResult != null && advertInfoResult.getSubCode() != null
                    && advertInfoResult.getSubCode().equals("0")
                    && CollectionUtil.isNotEmpty(advertInfoResult.getAdvertGroupList())){
                return advertInfoResult.getAdvertGroupList().get(0);
            }
        } catch (Throwable e) {
            logger.error("AdvertInfoServiceRpcImpl->queryMaterialAdvertById,error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.AdvertInfoServiceRpcImpl.queryMaterialAdverts", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AdvertGroupResult> queryMaterialAdverts(List<String> ids) {
        try {
            logger.info("AdvertInfoServiceRpcImpl->queryMaterialAdverts,id={}", JsonUtil.toJSONString(ids));
            if(CollectionUtil.isEmpty(ids)){
                return null;
            }
            AdvertParam advertParam = new AdvertParam();
            advertParam.setIds(ids);
            advertParam.setPageId(FrontConstant.APP_ID);
            SysParam sysParam = new SysParam();
            sysParam.setSourceCode("ace1021590");
            sysParam.setMcChannel(16);
            AdvertInfoResult advertInfoResult = advertInfoService.queryMaterialAdverts(sysParam, advertParam);
            logger.info("AdvertInfoServiceRpcImpl->queryMaterialAdverts,advertInfoResult={}", JsonUtil.toJSONString(advertInfoResult));
            if(advertInfoResult != null && advertInfoResult.getSubCode() != null
                    && advertInfoResult.getSubCode().equals("0")
                    && CollectionUtil.isNotEmpty(advertInfoResult.getAdvertGroupList())){
                return advertInfoResult.getAdvertGroupList();
            }
        } catch (Throwable e) {
            logger.error("AdvertInfoServiceRpcImpl->queryMaterialAdverts,error", e);
        }
        return null;
    }
}
