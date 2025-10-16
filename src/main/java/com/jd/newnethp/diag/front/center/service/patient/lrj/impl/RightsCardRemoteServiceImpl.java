package com.jd.newnethp.diag.front.center.service.patient.lrj.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.PageIndexUserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.LrjSyncDataParam;
import com.jd.newnethp.diag.front.center.service.patient.coupon.enums.OpTypeEnum;
import com.jd.newnethp.diag.front.center.service.patient.lrj.LrjBindService;
import com.jd.newnethp.diag.front.center.service.patient.lrj.RightsCardRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjAuthRpc;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjDiagRpc;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.RightsCardRemoteRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2019-11-20 17:33
 */
@Service
public class RightsCardRemoteServiceImpl implements RightsCardRemoteService {


    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());


    /**
     * RightsCardRemoteRpc
     */
    @Autowired
    private RightsCardRemoteRpc rightsCardRemoteRpc;

    /**
     * lrjAuthRpc
     */
    @Autowired
    private LrjAuthRpc lrjAuthRpc;

    /**
     * lrjDiagRpc
     */
    @Autowired
    private LrjDiagRpc lrjDiagRpc;

    @Autowired
    private LrjBindService lrjBindService;

    @Override
    public PageIndexUserBeneficialDTO queryUsableOldPeopleBeneficial(String userPin) {
        logger.info("RightsCardRemoteServiceImpl-->queryUsableOldPeopleBeneficial,userPin={}", userPin);
        List<UserBeneficialDTO> userBeneficialDTOS = rightsCardRemoteRpc.queryUsableOldPeopleBeneficial(userPin);
        if(CollectionUtil.isEmpty(userBeneficialDTOS)){
            return null;
        }
        PageIndexUserBeneficialDTO pageIndexUserBeneficialDTO = new PageIndexUserBeneficialDTO();
        BeanUtil.copyProperties(userBeneficialDTOS.get(0), pageIndexUserBeneficialDTO);
        List<Integer> diagTypes = new ArrayList<>();
        diagTypes.add(DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId());
        List<DiagInfoDTO> diagInfoUnFinishedByUserPin = lrjDiagRpc.getDiagInfoUnFinishedByUserPin(userPin, diagTypes);
        pageIndexUserBeneficialDTO.setHasUnfinalDiag(false);
        if(CollectionUtil.isNotEmpty(diagInfoUnFinishedByUserPin)){
            for(DiagInfoDTO diagInfoDTO : diagInfoUnFinishedByUserPin){
                if(DiagChannelEnum.LRJ.getChannel().equals(diagInfoDTO.getChannel())){
                    pageIndexUserBeneficialDTO.setHasUnfinalDiag(true);
                    pageIndexUserBeneficialDTO.setUnfinalDiagId(diagInfoDTO.getPlatformDiagId());
                    pageIndexUserBeneficialDTO.setJoinImType(1);
                    if(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())){
                        pageIndexUserBeneficialDTO.setUnfinalDiagId(diagInfoDTO.getPlatformDiagId());
                        pageIndexUserBeneficialDTO.setJoinImType(2);
                        break;
                    }
                }
            }
        }
        logger.info("RightsCardRemoteServiceImpl-->queryUsableOldPeopleBeneficial,userPin={},pageIndexUserBeneficialDTO={}", userPin, JsonUtil.toJSONString(pageIndexUserBeneficialDTO));
        return pageIndexUserBeneficialDTO;
    }

    @Override
    public Boolean shouhubaoAppSyncData(LrjSyncDataParam lrjSyncDataParam) {
        if(lrjSyncDataParam == null || lrjSyncDataParam.getOpType() == null || OpTypeEnum.fromId(lrjSyncDataParam.getOpType()) == null){
            logger.info("RightsCardRemoteServiceImpl-->shouhubaoAppSyncData,参数错误");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        OpTypeEnum opTypeEnum = OpTypeEnum.fromId(lrjSyncDataParam.getOpType());
        switch (opTypeEnum){
            case ACTIVATE:
                return exchangeBeneficial(lrjSyncDataParam.getRightsNo(), lrjSyncDataParam.getPhoneNo());
            case BIND:
                return lrjBindService.bind(lrjSyncDataParam.getOldManPhoneNo(), lrjSyncDataParam.getChildrenPhoneNo(), lrjSyncDataParam.getChildrenOpenId());
            case UNBIND:
                return lrjBindService.unbind(lrjSyncDataParam.getOldManPhoneNo(), lrjSyncDataParam.getChildrenPhoneNo(), lrjSyncDataParam.getChildrenOpenId());
                default:
                    return false;
        }
    }


    private boolean exchangeBeneficial(String rightsNo, String phoneNo){
        if(rightsNo == null || phoneNo == null){
            logger.info("RightsCardRemoteServiceImpl-->exchangeBeneficial,参数错误");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        String pin = lrjAuthRpc.getPinByMobile(phoneNo);
        if(StringUtil.isBlank(pin)){
            throw new BusinessException(AppBusinessErrorCode.GET_PIN_FOR_MOBILE_ERROR);
        }
        logger.info("RightsCardRemoteServiceImpl-->exchangeBeneficial,pin={}", pin);
        Long beneficialId = rightsCardRemoteRpc.exchangeBeneficial(pin, rightsNo);
        logger.info("RightsCardRemoteServiceImpl-->exchangeBeneficial,beneficialId={}", beneficialId);
        return true;
    }
}
