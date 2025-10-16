package com.jd.newnethp.diag.front.center.service.patient.lrj.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.lrj.LrjAuthService;
import com.jd.newnethp.diag.front.center.service.patient.lrj.LrjBindService;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjAuthRpc;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjBindRpc;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.RightsCardRemoteRpc;
import com.jd.newnethp.diag.patient.center.export.core.param.RelativeBindParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 亲属绑定service
 *
 * @author madekai
 * @date 2019-11-21 10:20
 */
@Service
public class LrjBindServiceImpl implements LrjBindService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private LrjAuthService lrjAuthService;

    @Autowired
    private LrjAuthRpc lrjAuthRpc;

    @Autowired
    private RightsCardRemoteRpc rightsCardRemoteRpc;

    @Autowired
    private LrjBindRpc lrjBindRpc;

    /**
     * 子女绑定老人数量限制
     */
    private static final int RELATIVE_BIND_LIMIT = 20;

    @Override
    public Boolean bind(String oldManPhoneNo, String childrenPhoneNo, String childrenOpenId) {
        logger.info("LrjBindServiceImpl-->bind,oldManPhoneNo={},childrenPhoneNo={},childrenOpenId={}", oldManPhoneNo, childrenPhoneNo, childrenOpenId);
        //参数校验
        if (StringUtil.hasBlank(oldManPhoneNo, childrenPhoneNo, childrenOpenId)) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        //根据openId查询子女pin
        String childrenPin = lrjAuthService.getPinByOpenId(childrenOpenId);
        logger.info("LrjBindServiceImpl-->bind,childrenPin={}", childrenPin);
        if (StringUtil.isBlank(childrenPin)) {
            logger.info("LrjBindServiceImpl-->bind 根据openId查询pin失败");
            throw new BusinessException(AppBusinessErrorCode.GET_PIN_BY_OPENID_ERROR);
        }
        //根据老人手机号查询老人pin
        String oldManPin = lrjAuthRpc.getPinByMobile(oldManPhoneNo);
        logger.info("LrjBindServiceImpl-->bind,oldManPin={}", oldManPin);
        if (StringUtil.isBlank(oldManPin)) {
            logger.info("LrjBindServiceImpl-->bind 根据老人手机号查询pin失败");
            throw new BusinessException(AppBusinessErrorCode.GET_PIN_FOR_MOBILE_ERROR);
        }
        //校验老人是否有权益
        List<UserBeneficialDTO> beneficialList = rightsCardRemoteRpc.queryUsableOldPeopleBeneficial(oldManPin);
        logger.info("LrjBindServiceImpl-->bind,beneficialList={}", JsonUtil.toJSONString(beneficialList));
        if (beneficialList == null || beneficialList.size() == 0) {
            logger.info("LrjBindServiceImpl-->bind 根据老人pin查询权益失败");
            throw new BusinessException(AppBusinessErrorCode.GET_OLD_BENEFICIAL_ERROR);
        }
        //校验子女绑定老人数量
        Integer count = lrjBindRpc.countRelationByChildrenPin(childrenPin);
        logger.info("LrjBindServiceImpl-->bind,count={}", count);
        if(count > RELATIVE_BIND_LIMIT){
            logger.info("LrjBindServiceImpl-->bind 子女绑定老人数量超过限制");
            throw new BusinessException(AppBusinessErrorCode.RELATIVE_BIND_OVER_LIMIT);
        }
        //绑定
        RelativeBindParam relativeBindParam = new RelativeBindParam();
        relativeBindParam.setAgedPin(oldManPin);
        relativeBindParam.setAgedPhone(oldManPhoneNo);
        relativeBindParam.setRelativePin(childrenPin);
        relativeBindParam.setRelativePhone(childrenPhoneNo);
        return lrjBindRpc.bind(relativeBindParam);
    }

    @Override
    public Boolean unbind(String oldManPhoneNo, String childrenPhoneNo, String childrenOpenId) {
        //参数校验
        if (StringUtil.hasBlank(oldManPhoneNo, childrenPhoneNo, childrenOpenId)) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        //根据openId查询子女pin
        String childrenPin = lrjAuthService.getPinByOpenId(childrenOpenId);
        if (StringUtil.isBlank(childrenPin)) {
            logger.info("LrjBindServiceImpl-->unbind 根据openId查询pin失败");
            throw new BusinessException(AppBusinessErrorCode.GET_PIN_BY_OPENID_ERROR);
        }
        //根据老人手机号查询老人pin
        String oldManPin = lrjAuthRpc.getPinByMobile(oldManPhoneNo);
        if (StringUtil.isBlank(oldManPin)) {
            logger.info("LrjBindServiceImpl-->unbind 根据老人手机号查询pin失败");
            throw new BusinessException(AppBusinessErrorCode.GET_PIN_FOR_MOBILE_ERROR);
        }
        return lrjBindRpc.unbind(oldManPin, childrenPin);
    }
}
