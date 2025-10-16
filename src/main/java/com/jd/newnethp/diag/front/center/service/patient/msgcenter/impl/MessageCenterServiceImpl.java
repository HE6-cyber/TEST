package com.jd.newnethp.diag.front.center.service.patient.msgcenter.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.message.center.export.MessageCenterExport;
import com.jd.newnethp.diag.message.center.export.MsgChannelExport;
import com.jd.newnethp.diag.message.center.export.dto.msgcenter.CenterMsgInfoDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgcenter.MsgCategoryResultDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongRetDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * Class MessageCenterServiceImpl
 *
 * @author jinxin25
 * @date 2019-08-08
 */
@Service
public class MessageCenterServiceImpl implements MessageCenterService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * Field messageCenterExport
     */
    @Resource
    private MessageCenterExport messageCenterExport;
    /**
     * Field msgChannelExport
     */
    @Resource
    private MsgChannelExport msgChannelExport;

    /**
     * Method getTotalUnreadNum
     *
     * @param centerMsgInfoDTO of type CenterMsgInfoDTO
     *
     * @return Integer
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-MessageCenterServiceImpl.getTotalUnreadNum", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Integer getTotalUnreadNum(CenterMsgInfoDTO centerMsgInfoDTO) {

        logger.info("MessageCenterServiceImpl->getTotalUnreadNum,centerMsgInfoDTO:{}", centerMsgInfoDTO);
        try {
            Result<Integer> totalUnreadNum = messageCenterExport.getTotalUnreadNumEnhanced(RxClientUtil.getRxClientDTO(null), centerMsgInfoDTO);
            logger.info("MessageCenterServiceImpl->getTotalUnreadNum,rpc result:{}", JsonUtil.toJSONString(totalUnreadNum));
            if (totalUnreadNum != null &&
                    BusinessErrorCode.SUCCESS.getCode().equals(totalUnreadNum.getCode())) {
                return totalUnreadNum.getData();
            }
        } catch (Throwable e) {
            logger.error("MessageCenterServiceImpl->getTotalUnreadNum,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * Method getMsgCategoryResultList
     *
     * @param centerMsgInfoDTO of type CenterMsgInfoDTO
     *
     * @return List<MsgCategoryResultDTO>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-MessageCenterServiceImpl.getMsgCategoryResultList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<MsgCategoryResultDTO> getMsgCategoryResultList(CenterMsgInfoDTO centerMsgInfoDTO) {

        logger.info("MessageCenterServiceImpl->getMsgCategoryResultList,centerMsgInfoDTO:{}", centerMsgInfoDTO);
        try {
            Result<List<MsgCategoryResultDTO>> categoryResultList = messageCenterExport.getMsgCategoryResultListEnhanced(RxClientUtil.getRxClientDTO(null), centerMsgInfoDTO);
            logger.info("MessageCenterServiceImpl->getMsgCategoryResultList,rpc result:{}", JsonUtil.toJSONString(categoryResultList));
            if (categoryResultList != null &&
                    BusinessErrorCode.SUCCESS.getCode().equals(categoryResultList.getCode())) {
                return categoryResultList.getData();
            }
        } catch (Throwable e) {
            logger.error("MessageCenterServiceImpl->getMsgCategoryResultList,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * Method getMsgListByCategory
     *
     * @param centerMsgInfoDTO of type CenterMsgInfoDTO
     *
     * @return List<CenterMsgInfoDTO>
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-MessageCenterServiceImpl.getMsgListByCategory", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CenterMsgInfoDTO> getMsgListByCategory(CenterMsgInfoDTO centerMsgInfoDTO) {

        logger.info("MessageCenterServiceImpl->getMsgListByCategory,centerMsgInfoDTO:{}", centerMsgInfoDTO);
        try {
            Result<List<CenterMsgInfoDTO>> msgListByCategory = messageCenterExport.getMsgListByCategoryEnhanced(RxClientUtil.getRxClientDTO(null), centerMsgInfoDTO);
            logger.info("MessageCenterServiceImpl->getMsgListByCategory,rpc result:{}", JsonUtil.toJSONString(msgListByCategory));
            if (msgListByCategory != null &&
                    BusinessErrorCode.SUCCESS.getCode().equals(msgListByCategory.getCode())) {
                return msgListByCategory.getData();
            }
        } catch (Throwable e) {
            logger.error("MessageCenterServiceImpl->getMsgListByCategory,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * Method getCenterMsgInfoByMsgId
     *
     * @param centerMsgInfoDTO of type CenterMsgInfoDTO
     *
     * @return CenterMsgInfoDTO
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-MessageCenterServiceImpl.getCenterMsgInfoByMsgId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CenterMsgInfoDTO getCenterMsgInfoByMsgId(CenterMsgInfoDTO centerMsgInfoDTO) {

        logger.info("MessageCenterServiceImpl->getCenterMsgInfoByMsgId,centerMsgInfoDTO:{}", centerMsgInfoDTO);
        try {
            Result<CenterMsgInfoDTO> centerMsgInfoByMsgId = messageCenterExport.getCenterMsgInfoByMsgId(RxClientUtil.getRxClientDTO(null), centerMsgInfoDTO);
            logger.info("MessageCenterServiceImpl->getCenterMsgInfoByMsgId,rpc result:{}", JsonUtil.toJSONString(centerMsgInfoByMsgId));
            if (centerMsgInfoByMsgId != null &&
                    BusinessErrorCode.SUCCESS.getCode().equals(centerMsgInfoByMsgId.getCode())) {
                return centerMsgInfoByMsgId.getData();
            }
        } catch (Throwable e) {
            logger.error("MessageCenterServiceImpl->getCenterMsgInfoByMsgId,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-MessageCenterServiceImpl.sendDongDongMsg", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendDongDongMsg(DongDongMsgChannelDTO dongDongMsgChannelDTO) {

        logger.info("MessageCenterServiceImpl->sendDongDongMsg,dongDongMsgChannelDTO:{}", JsonUtil.toJSONString(dongDongMsgChannelDTO));
        try {
            if (dongDongMsgChannelDTO == null){
                return true;
            }
            Result<Boolean> result = msgChannelExport.sendDongDongMsg(RxClientUtil.getRxClientDTO(null), dongDongMsgChannelDTO);
            logger.info("MessageCenterServiceImpl->sendDongDongMsg,rpc result:{}", JsonUtil.toJSONString(result));
            if (result != null &&
                    BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("MessageCenterServiceImpl->sendDongDongMsg,cause error", e);
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-patient-center-MessageCenterServiceImpl.sendDongDongMsgExt", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long sendDongDongMsgExt(DongDongMsgChannelDTO dongDongMsgChannelDTO) {
        logger.info("MessageCenterServiceImpl->sendDongDongMsgExt,dongDongMsgChannelDTO:{}", JsonUtil.toJSONString(dongDongMsgChannelDTO));
        try {
            if (dongDongMsgChannelDTO == null){
                return null;
            }
            Result<DongDongRetDTO> result = msgChannelExport.sendDongDongMsgExt(RxClientUtil.getRxClientDTO(null), dongDongMsgChannelDTO);
            logger.info("MessageCenterServiceImpl->sendDongDongMsgExt,rpc result:{}", JsonUtil.toJSONString(result));
            if (result != null &&
                    BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                DongDongRetDTO data = result.getData();
                if (data != null && data.getMid() != null){
                    return data.getMid();
                }
            }
        } catch (Throwable e) {
            logger.error("MessageCenterServiceImpl->sendDongDongMsgExt,cause error", e);
        }
        return null;
    }
}