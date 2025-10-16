package com.jd.newnethp.diag.front.center.service.rpc.wechat.impl;

import com.google.common.collect.Lists;
import com.jd.hub.export.dto.WechatUserInfoDTO;
import com.jd.hub.export.wechat.WechatExport;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.WechatForNoticeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.wechat.WechatExportRpc;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 *
 * @author yangqijie
 * @date 2022/9/15 3:50 下午
 **/
@Service
public class WechatExportRpcImpl implements WechatExportRpc {

    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(WechatExportRpcImpl.class);

    /**
     * wechat export
     */
    @Autowired
    private WechatExport wechatExport;


    @Override
    @JProfiler(jKey = "rpc.wechat.WechatExportRpc.getUserPinByAppIdOpenId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getUserPinByAppIdOpenId(String appId, String openId) {
        logger.info("WechatExportRpcImpl->getUserPinByAppIdOpenId|appId:{},openId:{}", appId, openId);
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        JsfResult<String> listJsfResult = wechatExport.getUserPinByAppIdOpenId(rxClientDTO, appId, openId);
        if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())) {
            logger.info("WechatExportRpcImpl->getUserPinByAppIdOpenId| data={}", JsonUtil.toJSONString(listJsfResult.getData()));
            return listJsfResult.getData();
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "WechatExportRpcImpl.getUserPinByAppIdOpenId");

    }

    @Override
    @JProfiler(jKey = "rpc.wechat.WechatExportRpc.getWXUserInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<WechatUserInfoDTO> getWXUserInfoList(String appId, String openId) {
        logger.info("WechatExportRpcImpl->getWXUserInfoList|appid:{}, openid:{}", appId, openId);
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        JsfResult<List<WechatUserInfoDTO>> listJsfResult = wechatExport.getWXUserInfoList(rxClientDTO, appId, openId);
        if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())) {
            logger.info("WechatExportRpcImpl->getWXUserInfoList| data={}", JsonUtil.toJSONString(listJsfResult.getData()));
            return listJsfResult.getData();
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "WechatExportRpcImpl.getWXUserInfoList");
    }
    @Override
    @JProfiler(jKey = "rpc.wechat.WechatExportRpc.getWXUserInfoList",mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<String> getWXUserInfoListByPin(String userPin) {
        logger.info("WechatExportRpc-->getWXUserInfoListByPin,userPin:{}",userPin);
        RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO("");
        ArrayList<String> appIds = Lists.newArrayList(DuccConstant.NEWNETHP_WX_MINI_APPID, WechatForNoticeEnum.JD_HEALTH.getAppId(),WechatForNoticeEnum.JD_AFTER_DIAG.getAppId());
        JsfResult<List<WechatUserInfoDTO>> result = wechatExport.getSUBWXUserInfoListByPin(rxClientDTO,userPin,appIds);
        logger.info("WechatExportRpc-->getWXUserInfoListByPin,result={}",JsonUtil.toJSONString(result));
        if (result == null || !result.isSuccess()){
            logger.error("WechatExportRpc-->getWXUserInfoListByPin| error");
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if (CollectionUtil.isNotEmpty(result.getData())) {
            List<String> idList = result.getData().stream().map(WechatUserInfoDTO::getAppId).filter(StringUtil::isNotBlank).collect(Collectors.toList());
            logger.info("WechatExportRpc-->getWXUserInfoListByPin,idList={}",JsonUtil.toJSONString(idList));
            return idList;
        }
        logger.info("WechatExportRpc-->getWXUserInfoListByPin,idList为空");
        return Lists.newArrayList();
    }

}
