package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.NethpHotSearchGwService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HotSearchRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 热搜词
 *
 * @author jinxin25
 * @date 2018-12-11 19:53:38
 */
@Service
public class HotSearchRpcImpl implements HotSearchRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * rpc服务
     */
    @Resource
    private NethpHotSearchGwService nethpHotSearchGwService;

    /**
     * rpc获取热搜词
     *
     * @param channelId
     * @return String
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-rpc-NethpHotSearchGwService.getNethpHotSearchByChannelId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getHotSearchWord(Integer channelId) {
        logger.info("HotSearchRpcImpl-->getHotSearchWord|rpc call com.jd.medicine.basedata.search.gw.export.nethp.NethpHotSearchGwService.getNethpHotSearchByChannelId");
        JsfResult<String> jsfResult = nethpHotSearchGwService.getNethpHotSearchByChannelId(channelId);
        logger.info("HotSearchRpcImpl-->getHotSearchWord|rpc call com.jd.medicine.basedata.search.gw.export.nethp.NethpHotSearchGwService.getNethpHotSearchByChannelId, result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess() && !StringUtil.isBlank(jsfResult.getData())) {
            return jsfResult.getData();
        }
        return null;
    }
}





























