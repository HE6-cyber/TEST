package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.base.HotSearchService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HotSearchRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;


/**
 * 患者端首页service接口
 *
 * @author jinxin25
 * @date 2018-11-13 2018-11-13 10:48:58
 */
@Service
public class HotSearchServiceImpl implements HotSearchService {

    /**
     * logger
     */
    private final static Logger logger = LoggerFactory.getLogger(HotSearchServiceImpl.class);

    @Resource
    private HotSearchRpc hotSearchRpc;

    /**
     * 获取患者端搜索热搜词
     *
     * @param map
     * @return String
     */
    @Override
    public String getHotSearchWord(Map map) {

        Integer channelId = null;
        try {
            JsfGwRequest jsfGwRequest = new JsfGwRequest(map);
            JSONObject jsonObject = JSON.parseObject(jsfGwRequest.getBody());
            channelId = jsonObject.getInteger("channelId");
        } catch (Exception e) {
            logger.error("HotSearchServiceImpl-->getHotSearchWord|param convert error", e);
        }
        if (channelId == null) {
            logger.warn("HotSearchServiceImpl-->getHotSearchWord|channelId is null");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        String rpcResult = hotSearchRpc.getHotSearchWord(channelId);
        return rpcResult;
    }

}