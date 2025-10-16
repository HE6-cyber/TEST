package com.jd.newnethp.diag.front.center.service.patient.buttonlist.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.jmq.client.producer.MessageProducer;
import com.jd.jmq.common.exception.JMQException;
import com.jd.jmq.common.message.Message;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.constants.ButtonConstant;
import com.jd.medicine.inventory.export.dto.ActivityJumpUrlDTO;
import com.jd.medicine.inventory.export.dto.CouponActivityInfoDTO;
import com.jd.medicine.inventory.export.param.CouponActivityParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.MqConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.ButtonInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.SelectSubsequentVisitDataParam;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.mq.ReceiveMqService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DiagEnhanceParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.buttonlist.ButtonListService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoForDiagExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientAuthorizeInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.SubmitOrderPageServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBody;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBodyChatInfo;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import com.jd.pop.nethp.base.export.dto.DoctorDetailInfoDTO;
import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.dto.ProfessionInfoDTO;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.pop.patient.client.domain.authorize.PatientAuthorizeInfoClientDTO;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/27 19:56
 */
@Service
public class ButtonListServiceImpl implements ButtonListService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    /**
     *  患者
     */
    public static final String PATIENT = "jd.dyf";
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private ImMessageExportRpc imMessageExportRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private ImDiagQueryExportRpc imDiagQueryExportRpc;
    @Autowired
    private DoctorInfoForAppExportServiceRpc doctorInfoForAppExportServiceRpc;
    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;
    @Autowired
    private DoctorInfoForDiagExportServiceRpc doctorInfoForDiagExportServiceRpc;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private SubmitOrderPageServiceExportRpc submitOrderPageServiceExportRpc;
    @Resource
    private RightsPackageExportRpc rightsPackageExportRpc;
    @Autowired
    private MessageFrameUtil messageFrameUtil;
    @Autowired
    private DeductionInfoRpc deductionInfoRpc;
    @Autowired
    private ReceiveMqService receiveMqService;
    @Autowired
    private PatientAuthorizeInfoQueryExportServiceRpc patientAuthorizeInfoQueryExportServiceRpc;

    @Resource
    private MessageProducer messageProducerFrontCore;


    @Override
    public Map<String,List<ButtonInfoDTO>> getButtonListByDiagId(Long diagId, String userPin, String page, String channel){

        DiagInfoDTO nethpDiagInfo = buildNethpDiagInfo(diagId, userPin);
        logger.info("ButtonListServiceImpl-->getButtonList nethpDiagInfo={}", JsonUtil.toJSONString(nethpDiagInfo));
        if (nethpDiagInfo == null || (nethpDiagInfo.getReceptionDoctorPin() == null && nethpDiagInfo.getDoctorPin() == null)) {
            logger.info("ButtonListServiceImpl-->getButtonList,数据有误, diagId={}", diagId);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        //获取该用户所有的sid
        List<String> sidList = getSidListUser(nethpDiagInfo);
        if(OrderSourceEnum.BAIDU_DIAGNOSE.getId().equals(nethpDiagInfo.getSubsystemDiagSource()) && nethpDiagInfo.getPatientId() == null
                || DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId().equals(nethpDiagInfo.getDiagType())){
        }else{
            nethpDiagInfo=getNewNethpDiagInfo(nethpDiagInfo,sidList);
        }
        logger.info("ButtonListServiceImpl nethpDiagInfo={}", JsonUtil.toJSONString(nethpDiagInfo));
        Map<String,List<ButtonInfoDTO>> map=new HashMap<>();
        try {
            //组件按钮
            List<ButtonInfoDTO> buttonList = buildButtonList(nethpDiagInfo,page,channel);
            //拆分按钮集合
            map=splitButtonList(buttonList);
        }catch (Exception e){
            logger.info("ButtonListServiceImpl-->getButtonList,组件按钮异常", e);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        return map;
    }

    @Override
    public Map<String,List<ButtonInfoDTO>> getButtonListByRelationId(Long relationId, String userPin, String page, String channel) {
        DiagInfoDTO nethpDiagInfo = getNewNethpDiagInfoByRelationId(relationId, userPin);
        if(nethpDiagInfo == null){
            logger.info("ButtonListServiceImpl-->getButtonListByRelationId,数据有误, userPin={}", userPin);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        Map<String,List<ButtonInfoDTO>> map=new HashMap<>();
        try {
            //组件按钮
            List<ButtonInfoDTO> buttonList = buildButtonList(nethpDiagInfo,page,channel);
            //拆分按钮集合
            map=splitButtonList(buttonList);

        }catch (Exception e){
            logger.info("ButtonListServiceImpl-->getButtonListByRelationId,组件按钮异常", e);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        return map;
    }

    @Override
    public Boolean buttonSynOperate(JSONObject bodyJson) {
        logger.info("ButtonListServiceImpl->buttonSynOperate,bodyJson={}", JsonUtil.toJSONString(bodyJson));
        if(bodyJson.get("businessId") == null){
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        Message message = new Message();
        message.setTopic(MqConstant.BUTTON_SYN_OPERATE);
        message.setBusinessId(generateBusinessId(bodyJson.getString("pin")));
        message.setText(JsonUtil.toJSONString(bodyJson));
        try {
            messageProducerFrontCore.send(message);
        } catch (JMQException e) {
            logger.error("ButtonListServiceImpl->buttonSynOperate,error", e);
            return false;
        }
        return true;
    }

    @Override
    public Boolean selectSubsequentVisitData(SelectSubsequentVisitDataParam param) {
        try {
            // 授权
            PatientAuthorizeInfoClientDTO patientAuthorizeInfo = new PatientAuthorizeInfoClientDTO();
            patientAuthorizeInfo.setAuthorizeType(1);
            patientAuthorizeInfo.setPatientId(param.getPatientId());
            patientAuthorizeInfo.setPatientPin(param.getUserPin());
            patientAuthorizeInfo.setDoctorId(param.getDoctorId());
            Boolean addAuthorResult = patientAuthorizeInfoQueryExportServiceRpc.addAuthorizeRelationInfo(patientAuthorizeInfo);
            if (Objects.nonNull(addAuthorResult) && !addAuthorResult) {
                logger.error("ButtonListServiceImpl->selectSubsequentVisitData->addAuthorizeRelationInfo error");
                return false;
            }
            // 推卡片
            Boolean msgPushResult = receiveMqService.selectSubsequentVisitData(param);
            if (Objects.nonNull(msgPushResult) && !msgPushResult) {
                logger.error("ButtonListServiceImpl->selectSubsequentVisitData->msgPushResult error");
                return false;
            }
            return true;
        } catch (Exception e) {
            logger.error("ButtonListServiceImpl->selectSubsequentVisitData-> error=", e);
        }
        return false;
    }

    private String generateBusinessId(String pin) {
        String businessId = pin + DateUtil.getDate("HHmmss");
        return businessId.length() > 15 ? businessId.substring(0, 15) : businessId;
    }

    /**
     * 获取问诊单信息
     *
     * @param diagId
     * @param userPin
     * @return
     */
    private DiagInfoDTO buildNethpDiagInfo(Long diagId, String userPin) {

        //调交易系统接口获取订单信息
        DiagInfoDTO nethpDiagInfo = this.diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, userPin);
        if (null == nethpDiagInfo) {
            logger.info("ButtonListServiceImpl-->buildNethpDiagInfo,nethpDiagInfo is null, diagId={}", diagId);
            return null;
        }

        return nethpDiagInfo;
    }
    /**
     * 获取该用户所有的sid
     *
     * @param diagInfoDTO
     * @return
     */
    private List<String> getSidListUser(DiagInfoDTO diagInfoDTO){
        List<String> sidList = new ArrayList<>();
        //因为单聊和群里要使用GID所有直接使用这个值去查询医患关系
        if(DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagInfoDTO.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagInfoDTO.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagInfoDTO.getDiagType())
                || DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfoDTO.getDiagType())){

            sidList.add(diagInfoDTO.getGid() != null ? diagInfoDTO.getGid() : diagInfoDTO.getSid());
            return sidList;
        }
        //有GID的直接用gid
        if(diagInfoDTO.getGid() != null){
            logger.info("ButtonListServiceImpl-->getSidListUser,gid -->{}",diagInfoDTO.getGid());
            sidList.add(diagInfoDTO.getGid());
            return sidList;
        }

        sidList.add(diagInfoDTO.getSid());
        return sidList;

    }

    /**
     * 获取最新问诊单并替换就的问诊单
     * @param nethpDiagInfo
     * @param sidList
     * @return
     */
    private DiagInfoDTO getNewNethpDiagInfo(DiagInfoDTO nethpDiagInfo,List<String> sidList){
        PatientRelationBaseDTO patientRelationBaseDTO = getNethpPatientRelation(sidList);
        logger.info("ButtonListServiceImpl-->getNewNethpDiagInfo diagId={},patientRelationBaseDTO={}", nethpDiagInfo.getPlatformDiagId(), JsonUtil.toJSONString(patientRelationBaseDTO));
        //如果医患关系为空就按照当前单进入问诊
        if(patientRelationBaseDTO!=null){
            Long raletionshipNewDiag = getRaletionshipNewDiag(patientRelationBaseDTO);
            logger.info("ButtonListServiceImpl->getNewNethpDiagInfo,raletionshipNewDiag={}", raletionshipNewDiag);
            //获取最新问诊单信息
            DiagInfoDTO newNethpDiagInfo = buildNethpDiagInfo(raletionshipNewDiag, nethpDiagInfo.getUserPin());
            if(newNethpDiagInfo!=null){
                //最新单和当前单时间进行比对如果最新单时间比当前单时间新才用最新单
                if(!newNethpDiagInfo.getPlatformDiagId().equals(nethpDiagInfo.getPlatformDiagId())){
                    logger.info("ButtonListServiceImpl->getNewNethpDiagInfo,最新单和当前单不一致，newdiagId={},diagId={}", newNethpDiagInfo.getPlatformDiagId(),nethpDiagInfo.getPlatformDiagId());
                    if(nethpDiagInfo.getOrderTime()!=null && newNethpDiagInfo.getOrderTime()!=null
                            && nethpDiagInfo.getOrderTime().getTime()<newNethpDiagInfo.getOrderTime().getTime()
                    ){
                        nethpDiagInfo = newNethpDiagInfo;
                    }
                }
            }
        }
        return nethpDiagInfo;
    }

    /**
     * 获取最新问诊单
     * @param relationId
     * @param userPin
     * @return
     */
    private DiagInfoDTO getNewNethpDiagInfoByRelationId(Long relationId, String userPin){
        PatientRelationBaseDTO patientRelationBaseDTO = getNethpPatientRelationByRelationId(relationId);
        logger.info("ButtonListServiceImpl-->getNewNethpDiagInfoByRelationId userPin={},relationId={}",userPin,relationId);
        //如果医患关系为空就按照当前单进入问诊
        if(patientRelationBaseDTO!=null){
            Long raletionshipNewDiag = getRaletionshipNewDiag(patientRelationBaseDTO);
            logger.info("ButtonListServiceImpl->getNewNethpDiagInfoByRelationId,raletionshipNewDiag={}", raletionshipNewDiag);
            //获取最新问诊单信息
            DiagInfoDTO newNethpDiagInfo = buildNethpDiagInfo(raletionshipNewDiag, userPin);
            return newNethpDiagInfo;
        }
        return null;
    }


    /**
     * 根据sid获取医患关系
     * //问题：当用户点击历史单时，有可能这单为旧的会话ID，所以无法通过现有数据（医患关系表仅仅支持sid查询，此时无法确定到该医患的最新sid）查询医患关系表，
     * //解决方案：查询该医患所有的sid集合，利用sid集合遍历查询医患关系，理论为集合最后一个为最新sid，所有正常情况下第一个即可匹配到。
     *
     * @param sids
     * @return
     */
    private PatientRelationBaseDTO getNethpPatientRelation(List<String> sids) {
        PatientRelationBaseDTO patientRelationBaseDTO = null;
        if (CollectionUtil.isEmpty(sids)) {
            return null;
        }
        Collections.reverse(sids);
        for (String sid : sids) {
            // 调诊中接口查医患关系
            patientRelationBaseDTO = imMessageExportRpc.getPatientRelationBysid(sid);
            logger.info("ButtonListServiceImpl-->getNethpPatientRelation,sid={},patientRelationBaseDTO={}", sid, JsonUtil.toJSONString(patientRelationBaseDTO));
            if (patientRelationBaseDTO != null) {
                break;
            }
        }
        return patientRelationBaseDTO;
    }

    /**
     * 根据relationId获取医患关系
     * @param relationId
     * @return
     */
    private PatientRelationBaseDTO getNethpPatientRelationByRelationId(Long relationId) {
        PatientRelationBaseDTO patientRelationBaseDTO = imMessageExportRpc.getNethpPatientRelationId(relationId);

        return patientRelationBaseDTO;
    }
    /**
     * 获取医患最新单
     *
     * @return
     */
    private Long getRaletionshipNewDiag(PatientRelationBaseDTO patientRelationBaseDTO) {

        //调交易系统接口获取订单信息
        DiagInfoDTO nethpDiagInfoPhone = this.diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(patientRelationBaseDTO.getPhoneDiagId(), patientRelationBaseDTO.getUserPin());
        logger.info("ButtonListServiceImpl-->getRaletionshipNewDiag,nethpDiagInfoPhone={}", JsonUtil.toJSONString(nethpDiagInfoPhone));
        if (nethpDiagInfoPhone != null && DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(nethpDiagInfoPhone.getDiagnoseStatus()) &&
                (CancelStatusEnum.DEFAULT.getCancelStatus().equals(nethpDiagInfoPhone.getCancelStatus()) || CancelStatusEnum.APPLY_CANCEL_FAILED.getCancelStatus().equals(nethpDiagInfoPhone.getCancelStatus()))) {
            //电话优先1
            return patientRelationBaseDTO.getPhoneDiagId();
        }

        //调交易系统接口获取订单信息
        DiagInfoDTO nethpDiagInfoVideo = this.diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(patientRelationBaseDTO.getVideoDiagId(), patientRelationBaseDTO.getUserPin());
        logger.info("ButtonListServiceImpl-->getRaletionshipNewDiag,nethpDiagInfoVideo={}", JsonUtil.toJSONString(nethpDiagInfoVideo));
        if (nethpDiagInfoVideo != null && DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(nethpDiagInfoVideo.getDiagnoseStatus()) &&
                (CancelStatusEnum.DEFAULT.getCancelStatus().equals(nethpDiagInfoVideo.getCancelStatus()) || CancelStatusEnum.APPLY_CANCEL_FAILED.getCancelStatus().equals(nethpDiagInfoVideo.getCancelStatus()))) {
            //视频优先2
            return patientRelationBaseDTO.getVideoDiagId();
        }

        //调交易系统接口获取订单信息
        DiagInfoDTO nethpDiagInfoText = this.diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(patientRelationBaseDTO.getTextDiagId(), patientRelationBaseDTO.getUserPin());
        logger.info("ButtonListServiceImpl-->getRaletionshipNewDiag,nethpDiagInfoText={}", JsonUtil.toJSONString(nethpDiagInfoText));
        return nethpDiagInfoText != null ? patientRelationBaseDTO.getTextDiagId() : patientRelationBaseDTO.getDiagId();

    }

    /**
     * 组件按钮
     * @param nethpDiagInfo
     * @return
     */
    private List<ButtonInfoDTO> buildButtonList(DiagInfoDTO nethpDiagInfo, String page, String channel) throws Exception{
        logger.info("ButtonListServiceImpl-->buildButtonList nethpDiagInfo:{}", JsonUtil.toJSONString(nethpDiagInfo));
        List<ButtonInfoDTO> buttonList = new ArrayList<>();

        //是否是支持问诊提效的问诊单类型
        boolean isShowEnhace = isShowDiagEnhance(nethpDiagInfo);

        //按钮信息配置
        String buttonConfig= duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BUTTONCONFIG, "");

        //页面上的按钮集合配置
        String pageButtons= duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGEBUTTON, "");
        logger.info("ButtonListServiceImpl-->buildEnterDiagDetailDTO--> pageButtons:{}", pageButtons);
        JSONObject pageButtonsJsonObject = JsonUtil.parseObject(pageButtons);
        if (!pageButtonsJsonObject.containsKey(channel + page)){
            return buttonList;
        }
        JSONArray jsonArray = pageButtonsJsonObject.getJSONArray(channel + page);

        for(int i=0;i<jsonArray.size();i++){
            Integer integer = jsonArray.getInteger(i);

            if(ButtonEnum.RECEIVE_DIAG.getButtonType()==integer && isShowEnhace){
                //组装问诊提效用的参数
                DiagEnhanceParam param = buildDiagEnhanceParam(nethpDiagInfo);
                Boolean showReplay = isShowReplay(nethpDiagInfo,param,integer);
                creatButton(nethpDiagInfo.getPayTime(),nethpDiagInfo,buttonList,param.getAverageResponseTime(),buttonConfig,showReplay,"receiveDiag",ButtonEnum.RECEIVE_DIAG);
            }
            if(ButtonEnum.WITHDRAWAL.getButtonType()==integer && isShowEnhace){
                //组装问诊提效用的参数
                DiagEnhanceParam param = buildDiagEnhanceParam(nethpDiagInfo);
                Boolean showReplay = isShoWithDrawal(nethpDiagInfo);
                creatButton(nethpDiagInfo.getPayTime(),nethpDiagInfo,buttonList,param.getWithdrawalTimeLong(),buttonConfig,showReplay,"withDrawal",ButtonEnum.WITHDRAWAL);
            }
            if(ButtonEnum.ANSWER.getButtonType()==integer && isShowEnhace){
                Long startTimingTime=0l;
                //组装问诊提效用的参数
                DiagEnhanceParam param = buildDiagEnhanceParam(nethpDiagInfo);
                Boolean showReplay = isShowAnswerButton(nethpDiagInfo,param,startTimingTime,integer);
                logger.info("ButtonListServiceImpl-->answer startTimingTime:{}",startTimingTime);
                Date startTimingDate = new Date(startTimingTime);
                creatButton(startTimingDate,nethpDiagInfo,buttonList,param.getAnswerTimeoutDay(),buttonConfig,showReplay,"answer",ButtonEnum.ANSWER);
            }

            if(ButtonEnum.UPLOADPICTURE.getButtonType()==integer){
                logger.info("ButtonListServiceImpl-->uploadpicture");
                Date startTimingDate=new Date();
                creatButton(startTimingDate,nethpDiagInfo,buttonList,0L,buttonConfig,true,"uploadPicture",ButtonEnum.UPLOADPICTURE);
                logger.info("ButtonListServiceImpl-->uploadpicture--> buttonList:{}", JsonUtil.toJSONString(buttonList));
            }
            if(ButtonEnum.INSPECTION.getButtonType()==integer){
                logger.info("ButtonListServiceImpl-->inspection");
                Boolean showInspection = isShowInspection(nethpDiagInfo,integer);
                Date startTimingDate=new Date();
                creatButton(startTimingDate,nethpDiagInfo,buttonList,0L,buttonConfig,showInspection,"inspection",ButtonEnum.INSPECTION);
                logger.info("ButtonListServiceImpl-->inspection--> buttonList:{}", JsonUtil.toJSONString(buttonList));
            }
            if(ButtonEnum.APPLYPRESCRIPTION.getButtonType()==integer){
                logger.info("ButtonListServiceImpl-->applyprescription");
                Boolean aBoolean = isShowMedicationAdvice(nethpDiagInfo,integer);
                Date startTimingDate=new Date();
                creatButton(startTimingDate,nethpDiagInfo,buttonList,0L,buttonConfig,aBoolean,"applyPrescription",ButtonEnum.APPLYPRESCRIPTION);
                logger.info("ButtonListServiceImpl-->applyprescription--> buttonList:{}", JsonUtil.toJSONString(buttonList));
            }
            if(ButtonEnum.TOUCHFOLLOWUPPACKAGE.getButtonType()==integer){
                logger.info("ButtonListServiceImpl-->touchfolluppackage");
                Boolean aBoolean = isShowTouchFollowUpPackage(nethpDiagInfo,integer);
                Date startTimingDate=new Date();
                creatButton(startTimingDate,nethpDiagInfo,buttonList,0L,buttonConfig,aBoolean,"touchFollowUpPackage",ButtonEnum.TOUCHFOLLOWUPPACKAGE);
                logger.info("ButtonListServiceImpl-->touchfolluppackage--> buttonList:{}", JsonUtil.toJSONString(buttonList));
            }
            if(ButtonEnum.COMPENSATION_INTERESTS.getButtonType()==integer){
                logger.info("ButtonListServiceImpl-->compensationInterests");
                DiagEnhanceParam param = buildDiagEnhanceParam(nethpDiagInfo);
                Map<String,Object> map= isShowCompensationInterests(nethpDiagInfo,param,integer);
                Boolean isShow = (Boolean)map.get("isShow");
                Date startTimingDate = null;
                if(isShow){
                    Long timestamp = (Long)map.get("timestamp");
                    startTimingDate =new Date(timestamp);
                }else{
                    startTimingDate=new Date();
                }

                creatButton(startTimingDate,nethpDiagInfo,buttonList,param.getIsAskTime(),buttonConfig,isShow,"compensationInterests",ButtonEnum.COMPENSATION_INTERESTS);
                logger.info("ButtonListServiceImpl-->compensationInterests--> buttonList:{}", JsonUtil.toJSONString(buttonList));
            }
            if(ButtonEnum.ASK_MESSAGE.getButtonType()==integer){
                logger.info("ButtonListServiceImpl-->askMessage");
                //因为要判断是否发过追问包，所以传ButtonEnum.TOUCHFOLLOWUPPACKAGE
                Boolean isShow= isAskMessage(nethpDiagInfo,integer,ButtonEnum.TOUCHFOLLOWUPPACKAGE);

                Date startTimingDate=new Date();
                creatButton(startTimingDate,nethpDiagInfo,buttonList,0L,buttonConfig,isShow,"askMessage",ButtonEnum.ASK_MESSAGE);
                logger.info("ButtonListServiceImpl-->askMessage--> buttonList:{}", JsonUtil.toJSONString(buttonList));
            }
            if(ButtonEnum.RECOMMEND_DOCTOR_FUNCTION.getButtonType()==integer && isShowEnhace){
                //组装推荐医生的参数
                DiagEnhanceParam param = buildDiagEnhanceParam(nethpDiagInfo);
                Boolean showReplay = isShoWithDrawal(nethpDiagInfo);
                creatButton(nethpDiagInfo.getPayTime(),nethpDiagInfo,buttonList,param.getWithdrawalTimeLong(),buttonConfig,showReplay,"recommendDoctorFunction",ButtonEnum.RECOMMEND_DOCTOR_FUNCTION);
            }
            if(ButtonEnum.GET_WELFARE.getButtonType()==integer){
                logger.info("ButtonListServiceImpl-->GET_WELFARE->start");
                CouponActivityParam param = new CouponActivityParam();
                param.setBusinessId(nethpDiagInfo.getPlatformDiagId());
                param.setUserPin(nethpDiagInfo.getUserPin());
                CouponActivityInfoDTO couponActivity = deductionInfoRpc.getCouponActivity(param);
                // 诊后报道-领取福利 素材、跳转链接从主数据获取后，覆盖配置信息
                //channel:1-h5,7-小程序，13-互医小程序
                if (couponActivity != null && CollectionUtil.isNotEmpty(couponActivity.getActivityJumpUrlDTOList())){
                    List<ActivityJumpUrlDTO> activityJumpUrlDTOList = couponActivity.getActivityJumpUrlDTOList();
                    Map<String,ActivityJumpUrlDTO> map = new HashMap();
                    for (ActivityJumpUrlDTO activityJumpUrlDTO : activityJumpUrlDTOList) {
                        map.put(activityJumpUrlDTO.getAppType(),activityJumpUrlDTO);
                    }

                    ActivityJumpUrlDTO activityJumpUrlDTO = null;
                    if (DiagChannelEnum.HETHP_SCX.getChannel().toString().equals(channel)){
                        //小程序
                        activityJumpUrlDTO = map.get("wxmp");
                    }else if (DiagChannelEnum.PC.getChannel().toString().equals(channel)){
                        //h5
                        activityJumpUrlDTO = map.get("h5");
                    }else if (DiagChannelEnum.JD_HEALTH_APP.getChannel().toString().equals(channel)){
                        //app
                        activityJumpUrlDTO = map.get("app");
                    }
                    logger.info("ButtonListServiceImpl-->GET_WELFARE--> map:{},channel:{},activityJumpUrlDTO:{}", JsonUtil.toJSONString(map),channel,JsonUtil.toJSONString(activityJumpUrlDTO));
                    if (activityJumpUrlDTO != null && "h5,app,wxmp".contains(activityJumpUrlDTO.getJumpUrlType())){
                        JSONObject jsonObject = JsonUtil.parseObject(buttonConfig);
                        JSONObject get_welfare = jsonObject.getJSONObject("get_welfare");
                        get_welfare.put("iconUrl",activityJumpUrlDTO.getImageUrl());
                        // 根据channel获取不同路径、链接类型
                        get_welfare.put("jumpUrl",activityJumpUrlDTO.getJumpUrl());
                        String jumpUrlType = activityJumpUrlDTO.getJumpUrlType();
                        get_welfare.put("jumpType","h5".equals(jumpUrlType) ? 1 : "app".equals(jumpUrlType) ? 4 : "wxmp".equals(jumpUrlType) ? 2 : null);
                        //覆盖配置信息
                        jsonObject.put("get_welfare",get_welfare);
                        buttonConfig = JsonUtil.toJSONString(jsonObject);
                        Date payTime=new Date();
                        creatButton(payTime,nethpDiagInfo,buttonList,0L,buttonConfig,true,"get_welfare",ButtonEnum.GET_WELFARE);
                        logger.info("ButtonListServiceImpl-->GET_WELFARE--> buttonList:{}", JsonUtil.toJSONString(buttonList));
                    }
                }
            }
        }
        return buttonList;
    }

    /**
     * 是否展示问诊提效按钮
     * @param nethpDiagInfo
     * @return
     */
    private boolean isShowDiagEnhance(DiagInfoDTO nethpDiagInfo){

        //支持问诊提效的问诊单类型
        Boolean isShowEnhace = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.ENHANCINGDIAGTYPE, nethpDiagInfo.getDiagType()+"");
        logger.info("ButtonListServiceImpl-->isShowDiagEnhance isShowEnhace:{}", isShowEnhace);
        return isShowEnhace;
    }

    /**
     * 组装问诊提效用的参数
     * @param diagInfo
     * @return
     * @throws Exception
     */
    private DiagEnhanceParam buildDiagEnhanceParam(DiagInfoDTO diagInfo)  throws Exception{
        Long doctorId = diagInfo.getDoctorId();

        String enhancingConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENHANCINGCONFIG, "");
        logger.info("ButtonListServiceImpl-->setDiagEnhance--> enhancingConfig:{}", enhancingConfig);

        //平均接诊时间
        Long averageResponseTime = 14400L;
        //退诊时间
        Long withdrawalTimeLong = 14400L;
        //接诊后回复患者 默认超时时长 30分钟(白天)
        Long answerTimeoutDay = 1800L;
        //接诊后回复患者 默认超时时长 40分钟(夜晚)
        Long answerTimeoutNight = 2400L;
        //计时开始时间
        String startTime = "7:00:00";
        //计时结束时间
        String endTime = "23:00:00";

        Long isAskTime=14400L;


        if (StringUtil.isNotEmpty(enhancingConfig)) {

            JSONObject jsonObjectEnhancingConfig = JsonUtil.parseObject(enhancingConfig);


            //查医生详情，获取平均接诊时长
            DoctorDetailParam doctorDetailParam = new DoctorDetailParam();
            doctorDetailParam.setDoctorId(doctorId);
            doctorDetailParam.setPin(diagInfo.getUserPin());

            DoctorInfoDetailDTO doctorInfoDetailDTO = doctorInfoForAppExportServiceRpc.queryDoctorDetail(doctorDetailParam);
            logger.info("ButtonListServiceImpl-->setDiagEnhance doctorInfoDetailDTO={}",JsonUtil.toJSONString(doctorInfoDetailDTO));
            if (doctorInfoDetailDTO == null || doctorInfoDetailDTO.getAverageResponseTime() == null || doctorInfoDetailDTO.getAverageResponseTime() == 0) {
                logger.info("ButtonListServiceImpl-->setDiagEnhance averageResponseTime is null or zero");
                //取默认值4小时
                averageResponseTime = jsonObjectEnhancingConfig.getLong(ButtonConstant.DEFAULTAVERAGERESPONSETIME);
            } else {
                //医生平均接诊时间
                averageResponseTime = doctorInfoDetailDTO.getAverageResponseTime().longValue();
                //默认平均接诊时间:4小时
                Long averageDefault = jsonObjectEnhancingConfig.getLong(ButtonConstant.DEFAULTAVERAGERESPONSETIME);
                //若医生平均接诊时间大于4小时  按4小时算
                if (averageResponseTime > averageDefault) {
                    averageResponseTime = averageDefault;
                }
            }

            //为了便于测试和线上验证，添加了白名单，白名单里的医生平均接诊时间 退诊时间可以随意设置
            String userPinValue = jsonObjectEnhancingConfig.getString(diagInfo.getUserPin() + "");
            logger.info("ButtonListServiceImpl-->setDiagEnhance--> userPinValue:{}", userPinValue);
            if (StringUtil.isNotEmpty(userPinValue)) {
                logger.info("ButtonListServiceImpl-->test pin");
                averageResponseTime = jsonObjectEnhancingConfig.getLong(ButtonConstant.DEFAULTAVERAGERESPONSETIMETEST);
                withdrawalTimeLong = jsonObjectEnhancingConfig.getLong(ButtonConstant.WITHDRAWALTEST);
                answerTimeoutDay = jsonObjectEnhancingConfig.getLong(ButtonConstant.ANSWERTIMEOUTDAYTEST);
                answerTimeoutNight = jsonObjectEnhancingConfig.getLong(ButtonConstant.ANSWERTIMEOUTNIGHTTEST);
                startTime = jsonObjectEnhancingConfig.getString(ButtonConstant.STARTTIMETEST);
                endTime = jsonObjectEnhancingConfig.getString(ButtonConstant.ENDTIMETEST);
                isAskTime = jsonObjectEnhancingConfig.getLong(ButtonConstant.ISASKTIMETEST);
            } else {
                //取默认退诊时间 4小时
                withdrawalTimeLong = jsonObjectEnhancingConfig.getLong(ButtonConstant.WITHDRAWAL);
                answerTimeoutDay = jsonObjectEnhancingConfig.getLong(ButtonConstant.ANSWERTIMEOUTDAY);
                answerTimeoutNight = jsonObjectEnhancingConfig.getLong(ButtonConstant.ANSWERTIMEOUTNIGHT);
                startTime = jsonObjectEnhancingConfig.getString(ButtonConstant.STARTTIME);
                endTime = jsonObjectEnhancingConfig.getString(ButtonConstant.ENDTIME);
                isAskTime = jsonObjectEnhancingConfig.getLong(ButtonConstant.ISASKTIME);
            }
        }
        DiagEnhanceParam param=new DiagEnhanceParam();
        param.setAverageResponseTime(averageResponseTime);
        param.setWithdrawalTimeLong(withdrawalTimeLong);
        param.setAnswerTimeoutDay(answerTimeoutDay);
        param.setAnswerTimeoutNight(answerTimeoutNight);
        param.setStartTime(startTime);
        param.setEndTime(endTime);
        param.setIsAskTime(isAskTime);
        return param;
    }

    /**
     * 组装按钮
     * @param startTime
     * @param compareTime
     * @return
     * @throws Exception
     */
    private ButtonInfoDTO creatButtonInfo(Date startTime, Long compareTime, ButtonEnum buttonEnum, DiagInfoDTO diagInfo) throws Exception {
        logger.info("ButtonListServiceImpl-->creatButtonInfo-->compareTime:{},buttonEnum:{}", compareTime, buttonEnum);
        ButtonInfoDTO buttonInfo = new ButtonInfoDTO();
        buttonInfo.setId(buttonEnum.getButtonType());
        //查复诊判断是否已标记过  我要退诊的按钮不用查
        if (!ButtonEnum.WITHDRAWAL.getOperateType().equals(buttonEnum.getOperateType())) {
            Boolean ismark = ismark(buttonEnum.getOperateType(), diagInfo);
            if (ismark) {
                //按钮状态，0：不展示，1：展示，2：已展示过
                buttonInfo.setStatus(2);
                buttonInfo.setCountdown(0);
                buttonInfo.setTimeoutThreshold(compareTime);
                return buttonInfo;
            }
        }
        Long betweenDate = TimeUtil.timeDifferce(startTime);
        logger.info("ButtonListServiceImpl-->creatButtonInfo-->betweenDate:{}",betweenDate);
        if (compareTime > betweenDate) {
            logger.info("ButtonListServiceImpl-->creatButtonInfo-->buttonName={},time:{}",buttonEnum.getDesc(), compareTime - betweenDate);
            //按钮状态，0：不展示，1：展示，2：已展示过
            buttonInfo.setStatus(1);
            buttonInfo.setCountdown(compareTime - betweenDate);
        } else {
            //按钮状态，0：不展示，1：展示，2：已展示过
            buttonInfo.setStatus(1);
            buttonInfo.setCountdown(0);
        }
        buttonInfo.setTimeoutThreshold(compareTime);
        return buttonInfo;
    }

    private ButtonInfoDTO creatDefaultButton(ButtonEnum buttonEnum, long compareTime, DiagInfoDTO diagInfo){
        logger.info("ButtonListServiceImpl-->creatDefaultButton {}",buttonEnum.getDesc());
        ButtonInfoDTO buttonInfo = new ButtonInfoDTO();
        buttonInfo.setId(buttonEnum.getButtonType());
        Boolean ismark=false;
        if (!ButtonEnum.WITHDRAWAL.getOperateType().equals(buttonEnum.getOperateType())) {
            //判断是否已标记过
            ismark = ismark(buttonEnum.getOperateType(), diagInfo);
        }

        if (ismark) {
            //按钮状态，0：不展示，1：展示，2：已展示过
            buttonInfo.setStatus(2);
        }else{
            //按钮状态，0：不展示，1：展示，2：已展示过
            buttonInfo.setStatus(0);
        }

        buttonInfo.setCountdown(0);
        buttonInfo.setTimeoutThreshold(compareTime);
        return buttonInfo;
    }
    /**
     * 查复诊判断是否已标记
     * @param operateType
     * @param diagInfo
     * @return
     */
    private Boolean ismark(Long operateType,DiagInfoDTO diagInfo){
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setPin(String.format("%s_%s", diagInfo.getUserPin(), diagInfo.getPlatformDiagId()));
        logger.info("ButtonListServiceImpl-->ismark--> userOperateMarkDTO:{}", JsonUtil.toJSONString(userOperateMarkDTO));
        Boolean ismark = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
        logger.info("ButtonListServiceImpl-->ismark--> ismark:{}", ismark);
        return ismark;
    }



    /**
     * 创建按钮
     * @param diagInfo
     * @param buttonList
     * @throws Exception
     */
    private void creatButton(Date startTimingDate, DiagInfoDTO diagInfo, List<ButtonInfoDTO> buttonList, Long compareTime, String buttonConfig, Boolean isTrue, String buttonName, ButtonEnum buttonEnum) throws Exception{

        ButtonInfoDTO buttonInfo = new ButtonInfoDTO();
        if(isTrue){
            buttonInfo = creatButtonInfo(startTimingDate, compareTime, buttonEnum, diagInfo);
        }else{
            buttonInfo = creatDefaultButton(buttonEnum, compareTime, diagInfo);
        }

        JSONObject jsonObject = JsonUtil.parseObject(buttonConfig);
        JSONObject button=jsonObject.getJSONObject(buttonName);
        logger.info("ButtonListServiceImpl-->creatButton--> button:{}", JsonUtil.toJSONString(button));
        if(button !=null){
            if(StringUtil.isNotBlank(button.getString("name"))){
                buttonInfo.setName(button.getString("name"));
            }
            if(StringUtil.isNotBlank(button.getString("buttonPosition"))){
                buttonInfo.setButtonPosition(button.getString("buttonPosition"));
            }
            if(StringUtil.isNotBlank(button.getString("type"))){
                buttonInfo.setType(button.getInteger("type"));
            }
            if(StringUtil.isNotBlank(button.getString("iconUrl"))){
                buttonInfo.setIconUrl(button.getString("iconUrl"));
            }
            if(StringUtil.isNotBlank(button.getString("jumpUrl"))){
                buttonInfo.setJumpUrl(button.getString("jumpUrl"));
            }

            if("compensationInterests".equals(buttonName)){
                ShowSkuInfoDTO submitOrderCardInfo = submitOrderPageServiceExportRpc.getSubmitOrderCardInfo(diagInfo.getUserPin(), 27);
                buttonInfo.setButtonDetail(submitOrderCardInfo);
            }
            if(StringUtil.isNotBlank(button.getString("jumpType"))){
                buttonInfo.setJumpType(button.getInteger("jumpType"));
            }

        }

        buttonList.add(buttonInfo);
    }


    /**
     * 是否展示待接诊按钮
     * @param diagInfo
     * @param param
     * @param integer
     * @return
     * @throws Exception
     */
    public Boolean isShowReplay(DiagInfoDTO diagInfo,DiagEnhanceParam param,Integer integer) throws Exception{

        String startTime = param.getStartTime();
        String endTime = param.getEndTime();

        Boolean showByBusinessScene = isShowByBusinessScene(diagInfo, integer);
        if(!showByBusinessScene){
            logger.info("ButtonListServiceImpl-->isShowReplay-->not show");
            return false;
        }

        //是否为日间
        boolean isDay = TimeUtil.whetherInDefineTime(DateUtil.getTime(), startTime, endTime);
        logger.info("ButtonListServiceImpl-->setDiagEnhance startTime={}, endTime={}, isDay={}", startTime, endTime, isDay);

        //待接诊
        if (isDay && VenderIdEnum.JINGDONG.getTenantType().equals(diagInfo.getTenantType()) &&
                DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus()) &&
                !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus()) &&
                !CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())) {
            return true;
        } else {
            logger.info("ButtonListServiceImpl-->setDiagEnhance--> receive");
          return false;
        }
    }

    /**
     * 根据场景值判断按钮是否展示
     * @param diagInfo
     * @param i
     * @return
     * @throws Exception
     */
    public Boolean isShowByBusinessScene(DiagInfoDTO diagInfo,Integer i){

        if (null == diagInfo) {
            logger.info("ImServiceImpl-->isShowByBusinessScene diagInfo is null");
            return false;
        }
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfo.getInnerBusinessData(), InnerBusinessData.class);
        Integer businessScene = 0;
        if(innerBusinessData !=null && innerBusinessData.getBusinessScene() !=null){
            businessScene = innerBusinessData.getBusinessScene();
        }
        logger.info("ImServiceImpl-->isShowByBusinessScene-->businessScene:{}", businessScene);

        //配置信息
        Boolean isShowByBusinessScene=true;
        if(ButtonEnum.RECEIVE_DIAG.getButtonType() == i){
            if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.REPLAY_BUTTON_NOT_ALLOWED_BUSSINESS_SCENCE, businessScene+"")){
                isShowByBusinessScene=false;
            }
        }
        if(ButtonEnum.ANSWER.getButtonType() == i){
            if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.ANSWER_BUTTON_NOT_ALLOWED_BUSSINESS_SCENCE, businessScene+"")){
                isShowByBusinessScene=false;
            }
        }
        if(ButtonEnum.INSPECTION.getButtonType() == i){
            if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.INSPECTION_BUTTON_NOT_ALLOWED_BUSSINESS_SCENCE, businessScene+"")){
                isShowByBusinessScene=false;
            }
        }

        if(ButtonEnum.APPLYPRESCRIPTION.getButtonType() == i){
            if(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.APPLYPRESCRIPTION_BUTTON_NOT_ALLOWED_BUSSINESS_SCENCE, businessScene+"")){
                isShowByBusinessScene=false;
            }
        }
        if(ButtonEnum.TOUCHFOLLOWUPPACKAGE.getButtonType() == i){
            if(!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.TOUCH_FOLLOW_UP_PACKAGE_BUTTON_ALLOWED_BUSINESS_SCENE, businessScene+"")){
                isShowByBusinessScene=false;
            }
        }
        if(ButtonEnum.COMPENSATION_INTERESTS.getButtonType() == i){
            if(!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.COMPENSATION_INTERESTS_ALLOWED_BUSINESS_SCENE, businessScene+"")){
                isShowByBusinessScene=false;
            }
        }
        if(ButtonEnum.ASK_MESSAGE.getButtonType() == i){
            if(!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.ASK_MESSAGE_BUTTON_ALLOWED_BUSINESS_SCENE, businessScene+"")){
                isShowByBusinessScene=false;
            }
        }
        logger.info("ImServiceImpl-->isShowByBusinessScene-->isShowByBusinessScene:{}", isShowByBusinessScene);
        return isShowByBusinessScene;
    }

    /**
     * 是否展示退诊按钮
     * @param diagInfo
     * @return
     */
    public Boolean isShoWithDrawal(DiagInfoDTO diagInfo){

        if (!(diagInfo.getOrderSum().compareTo(BigDecimal.ZERO) == 0) &&
                VenderIdEnum.JINGDONG.getTenantType().equals(diagInfo.getTenantType()) &&
                DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus()) &&
                !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus()) &&
                !CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())) {
            logger.info("ButtonListServiceImpl-->setDiagEnhance--> withdrawal true");
            return true;
        } else {
            logger.info("ButtonListServiceImpl-->setDiagEnhance--> withdrawal false");
            return false;
        }
    }

    /**
     * 是否展示提醒回复按钮
     * @param diagInfo
     * @param param
     * @param startTimingTime
     * @param integer
     * @return
     * @throws Exception
     */
    public Boolean isShowAnswerButton(DiagInfoDTO diagInfo,DiagEnhanceParam param,Long startTimingTime,Integer integer) throws Exception{

        String startTime = param.getStartTime();
        String endTime = param.getEndTime();

        Boolean showByBusinessScene = isShowByBusinessScene(diagInfo, integer);
        if (!showByBusinessScene) {
            logger.info("ButtonListServiceImpl-->isShowReplay-->not show");
            return false;
        }

        //是否为日间
        boolean isDay = TimeUtil.whetherInDefineTime(DateUtil.getTime(), startTime, endTime);
        //已接诊时判断是否展示回复按钮
        if (isDay && DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus()) &&
                VenderIdEnum.JINGDONG.getTenantType().equals(diagInfo.getTenantType()) &&
                !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus()) &&
                !CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())) {

            List<CurrentContentDTO> currentContentDTOS = getCurrentContentDTO(diagInfo);
            logger.info("ButtonListServiceImpl-->isShowAnswerButton-->call result currentContentDTOS:{}", JsonUtil.toJSONString(currentContentDTOS));

            if (CollectionUtil.isNotEmpty(currentContentDTOS)) {
                //只会返回最新的一条 所以取第一条就行
                CurrentContentDTO currentContentDTO = currentContentDTOS.get(0);
                String prefix = currentContentDTO.getPrefix();
                logger.info("ButtonListServiceImpl-->isShowAnswerButton--> prefix:{}", prefix);
                startTimingTime = currentContentDTO.getCurrentTime();
                logger.info("ButtonListServiceImpl-->isShowAnswerButton--> startTimingTime:{}", startTimingTime);
                if (!StringUtil.hasBlank(prefix) && RoleEnum.patient.getDesc().equals(prefix)) {
                    return true;
                } else {
                    logger.info("ButtonListServiceImpl-->isShowAnswerButton-->not show answerButton");
                    return false;
                }
            } else {
                logger.info("ButtonListServiceImpl-->isShowAnswerButton-->call error");
                return false;
            }
        } else {
            logger.info("ButtonListServiceImpl-->isShowAnswerButton-->not show answerButton");
            return false;
        }
    }

    /**
     * 获取会话信息
     * @param diagInfo
     * @return
     */
    List<CurrentContentDTO> getCurrentContentDTO(DiagInfoDTO diagInfo){
        List<String> sidList = new ArrayList<String>();

        String sid=StringUtil.isNotBlank(diagInfo.getGid())?diagInfo.getGid():diagInfo.getSid();

        sidList.add(sid);
        logger.info("ButtonListServiceImpl-->getCurrentContentDTO-->call param userPin:{},sidList:{}", diagInfo.getUserPin(), sidList);

        List<CurrentContentDTO> currentContentDTOS = imDiagQueryExportRpc.queryPatientNewMessage(diagInfo.getUserPin(), sidList);
        return currentContentDTOS;
    }

    /**
     * 是否展示检验单服务
     * @param diagInfo
     * @return
     */
    public Boolean isShowInspection(DiagInfoDTO diagInfo,Integer integer) {

        //是否是开检验单按钮支持的场景值
        Boolean showByBusinessScene = isShowByBusinessScene(diagInfo, integer);
        //是否是职业医生
        Boolean isProfessionDoctor = isProfessionDoctor(diagInfo);
        //查患者健康档案
        List<IntHosPatientInfoDTO> patientInfoList = patientHealthRecordRpc.getPatientInfoList(diagInfo.getUserPin());

        if(showByBusinessScene && isProfessionDoctor && CollectionUtil.isNotEmpty(patientInfoList)){
            logger.info("ButtonListServiceImpl-->isShowInspection-->showInspection:{}", true);
            return true;
        }else{
            logger.info("ButtonListServiceImpl-->isShowInspection-->showInspection:{}", false);
            return false;
        }
    }

    /**
     * 是否是职业医生
     * @param diagInfo
     * @return
     */
    public Boolean isProfessionDoctor(DiagInfoDTO diagInfo){
        Boolean isProfessionDoctor = false;
        if (null == diagInfo) {
            logger.info("ButtonListServiceImpl-->isProfessionDoctor diagInfo is null isProfessionDoctor=false");
            return false;
        }

        String doctorPin = StringUtil.hasBlank(diagInfo.getReceptionDoctorPin())?diagInfo.getDoctorPin():diagInfo.getReceptionDoctorPin();
        logger.info("ButtonListServiceImpl-->isProfessionDoctor doctorPin={}",doctorPin);
        DoctorDetailInfoDTO doctorDetailInfoForPin = doctorInfoForDiagExportServiceRpc.getDoctorDetailInfoForPin(doctorPin);
        if(doctorDetailInfoForPin == null || CollectionUtil.isEmpty(doctorDetailInfoForPin.getProfessionInfoList())){
            logger.info("ButtonListServiceImpl-->isProfessionDoctor doctorDetailInfoForPin is null isProfessionDoctor=false");
            return false;
        }

        for(ProfessionInfoDTO professionInfo : doctorDetailInfoForPin.getProfessionInfoList()) {
            if (professionInfo != null && professionInfo.getProfessionType() != null && professionInfo.getProfessionType() == 1) {
                isProfessionDoctor = true;
                break;
            }
        }
        logger.info("ButtonListServiceImpl-->isProfessionDoctor doctorPin={},isProfessionDoctor={}",diagInfo.getDoctorPin(),isProfessionDoctor);
        return isProfessionDoctor;
    }

    /**
     * 是否展示触发追问包弹窗按钮
     * @param diagInfo
     * @return
     */
    public Boolean isShowTouchFollowUpPackage(DiagInfoDTO diagInfo,Integer integer){
        logger.info("ButtonListServiceImpl-->isShowTouchFollUpPackage diagInfo={}",JsonUtil.toJSONString(diagInfo));
        if (null == diagInfo) {
            logger.info("ButtonListServiceImpl-->isShowTouchFollUpPackage,diagInfo is null");
            return false;
        }

        if(!DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())){
            logger.info("ButtonListServiceImpl-->isShowTouchFollUpPackage,diagnoseStatus={},return false",diagInfo.getDiagnoseStatus());
            return false;
        }

        Boolean showByBusinessScene = isShowByBusinessScene(diagInfo, integer);
        //根据场景值判断是否展示按钮
        if (!showByBusinessScene) {
            logger.info("ButtonListServiceImpl-->isShowTouchFollowUpPackage,false");
            return false;
        }

        //有追问次数时不能弹窗
        String sid = StringUtil.hasBlank(diagInfo.getSid())?diagInfo.getGid():diagInfo.getSid();
        String tenantType = diagInfo.getTenantType();
        if(StringUtil.hasBlank(sid) || StringUtil.hasBlank(tenantType)){
            logger.info("ButtonListServiceImpl-->isShowTouchFollowUpPackage -> request param error");
            return false;
        }
        //组装发包参数
        RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
        rightsPackageDTO.setSid(sid);
        rightsPackageDTO.setTenantType(tenantType);
        //查追问包信息 判断是否有追问次数  有的话不能发包
        FollowUpPackageDTO followUpPackageRestInfo = rightsPackageExportRpc.getFollowUpPackageRestInfo(rightsPackageDTO);
        if(followUpPackageRestInfo != null){
            if(followUpPackageRestInfo.getFollowUpPackageType() == 1 || (followUpPackageRestInfo.getFollowUpPackageType() == 2 && followUpPackageRestInfo.getFollowUpPackageNum() > 0)){
                logger.info("ButtonListServiceImpl-->isShowTouchFollowUpPackage -> have rightsPage return false");
                return false;
            }
        }

        List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryHistoryMessageList(diagInfo.getUserPin(), sid, diagInfo.getTenantType());
        if (CollectionUtil.isEmpty(chatMessages)) {
            return false;
        }

        String content="";
       for(int i=chatMessages.size();i>0;i--){
           ChatMessage chatMessage=chatMessages.get(i-1);
           logger.info("ButtonListServiceImpl-->isShowTouchFollowUpPackage -> chatMessage={}",JsonUtil.toJSONString(chatMessage));
           //如果消息的时间在下单时间前  说明这条消息是前一单的消息，不用展示追问包弹窗
           Long timestamp = chatMessage.getTimestamp();
           logger.info("ButtonListServiceImpl-->isShowTouchFollowUpPackage -> timestamp={}",timestamp);
           if(isBeforeOrderDate(timestamp,diagInfo)){
               logger.info("ButtonListServiceImpl-->isShowTouchFollowUpPackage -> messageDate before orderDate");
               return false;
           }

           String sendFrom = chatMessage.getBody().getChatinfo().getSendFrom();
           if("server".equals(sendFrom)){
                continue;
           }
           if("jd.doctor".equals(chatMessage.getFrom().getApp())){
               return false;
           }
           content = chatMessage.getBody().getContent();
           break;
       }
        return isContain(content);
    }

    /**
     * 是否展示申请开药服务
     * @param diagInfo
     * @return
     */
    public Boolean isShowMedicationAdvice(DiagInfoDTO diagInfo,Integer integer){
        logger.info("ButtonListServiceImpl-->isShowMedicationAdvice diagInfo={}",JsonUtil.toJSONString(diagInfo));
        if (null == diagInfo) {
            logger.info("ButtonListServiceImpl-->isShowMedicationAdvice,diagInfo is null");
            return false;
        }

        Boolean showByBusinessScene = isShowByBusinessScene(diagInfo, integer);
        //根据场景值判断是否展示按钮
        if (!showByBusinessScene) {
            logger.info("ButtonListServiceImpl-->isShowMedicationAdvice,false");
            return false;
        }

        //无患者下单，不展示“申请开药按钮”
        if (!NumberUtil.isGreaterThanZero(diagInfo.getPatientId())) {
            return false;
        }
        if(StringUtils.isBlank(diagInfo.getReceptionDoctorPin())){
            logger.info("ButtonListServiceImpl-->isShowMedicationAdvice,业务校验异常，doctorPin为空");
            return false;
        }
        //判断是否展示“申请开药”服务
        Boolean aBoolean = rxCenterDoctorExportServiceRpc.applyOpenRxEnable(diagInfo.getReceptionDoctorPin(), diagInfo.getPatientId());
        logger.info("ButtonListServiceImpl-->isShowMedicationAdvice,aBoolean={}",aBoolean);
        return aBoolean;
    }

    /**
     * 是否展示补偿权益按钮
     * @param diagInfo
     * @return
     */
    public Map<String,Object> isShowCompensationInterests(DiagInfoDTO diagInfo,DiagEnhanceParam param,Integer integer) throws Exception{
        logger.info("ButtonListServiceImpl-->isShowCompensationInterests diagInfo={}",JsonUtil.toJSONString(diagInfo));
        Map<String,Object> map =new HashMap();

        if (null == diagInfo) {
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests,diagInfo is null");
            map.put("isShow",false);
            return map;
        }

        if(!DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())){
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests,diagnoseStatus={},return false",diagInfo.getDiagnoseStatus());
            map.put("isShow",false);
            return map;
        }

        Boolean showByBusinessScene = isShowByBusinessScene(diagInfo, integer);
        //根据场景值判断是否展示按钮
        if (!showByBusinessScene) {
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests,false");
            map.put("isShow",false);
            return map;
        }

        Boolean isMark = ismark(ButtonEnum.COMPENSATION_INTERESTS.getOperateType(), diagInfo);
        if(isMark){
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests,isMark is true");
            map.put("isShow",false);
            return map;
        }


        String sid = StringUtil.hasBlank(diagInfo.getSid()) ? diagInfo.getGid():diagInfo.getSid();
        List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryHistoryMessageList(diagInfo.getUserPin(), sid, diagInfo.getTenantType());
        if(CollectionUtil.isEmpty(chatMessages)){
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests,false");
            map.put("isShow",false);
            return map;
        }

        ChatMessage chatMessage = null;
        for(int i=chatMessages.size();i>0;i--){
            chatMessage=chatMessages.get(i-1);
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests,chatMessage={}",JsonUtil.toJSONString(chatMessage));
            if(chatMessage == null){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,no message");
                continue;
            }

            //如果消息的时间在下单时间前  说明这条消息是前一单的消息，不用展示追问包弹窗
            Long timestamp = chatMessage.getTimestamp();
            logger.info("ButtonListServiceImpl-->isShowCompensationInterests -> timestamp={}",timestamp);
            if(isBeforeOrderDate(timestamp,diagInfo)){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests -> messageDate before orderDate,false");
                map.put("isShow",false);
                return map;
            }

            String sendFrom = chatMessage.getBody().getChatinfo().getSendFrom();
            if("server".equals(sendFrom)){
                continue;
            }
            if("jd.doctor".equals(chatMessage.getFrom().getApp())){
                map.put("isShow",false);
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,last message is doctor");
                return map;
            }

            ChatMessageBody body = chatMessage.getBody();
            if(body == null){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,body is null");
                continue;
            }

            ChatMessageBodyChatInfo chatinfo = body.getChatinfo();
            if(chatinfo == null){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,chatinfo is null");
                continue;
            }

            String customJsonData = chatinfo.getCustomJsonData();
            if(StringUtil.hasBlank(customJsonData)){
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,chatinfo is null");
                continue;
            }

            JSONObject customJsonDataObject = JsonUtil.parseObject(customJsonData);
            Boolean isAsk = customJsonDataObject.getBoolean("isAsk");

            if(isAsk != null && isAsk){
                if(chatMessage.getTimestamp() == null){
                    logger.info("ButtonListServiceImpl-->isShowCompensationInterests,ask time is null");
                    map.put("isShow",false);
                    return map;
                }

                //是否为日间追问的
                Date askDate=new Date(chatMessage.getTimestamp());
                String format = "HH:mm:ss";
                String nowTime = DateUtil.formatDate(askDate, format);
                boolean isDay = TimeUtil.whetherInDefineTime(nowTime, param.getStartTime(), param.getEndTime());
                if(!isDay){
                    //夜间追问的消息  超过11点不回才弹窗，所以需要计算到11点的剩余秒数
                    if(TimeUtil.isAfter(nowTime,param.getEndTime())){
                        //因为是23:00:00~23:59:59  随意需要计算到第二天11点的剩余秒数
                        Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(1, 11);
                        param.setIsAskTime(secondsLeftToSometimeInADay);
                    }else{
                        //因为是00:00:00~11:00:00  随意需要计算到当天11点的剩余秒数
                        Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(0, 11);
                        param.setIsAskTime(secondsLeftToSometimeInADay);
                    }
                }

                //测试用
                String enhancingConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENHANCINGCONFIG, "");
                logger.info("NPSAskSmsDelyRuleImpl#executeRule--> enhancingConfig:{}", enhancingConfig);
                if (StringUtil.isNotEmpty(enhancingConfig)) {
                    JSONObject jsonObjectEnhancingConfig = JsonUtil.parseObject(enhancingConfig);
                    //为了便于测试和线上验证，添加了白名单，白名单里的医生平均接诊时间 退诊时间可以随意设置
                    String userPinValue = jsonObjectEnhancingConfig.getString(diagInfo.getUserPin() + "");
                    if (StringUtil.isNotEmpty(userPinValue)) {
                        logger.info("NPSAskSmsDelyRuleImpl#executeRule-->test pin");
                        Long isAskTimeTest = jsonObjectEnhancingConfig.getLong("isAskTimeTest");
                        param.setIsAskTime(isAskTimeTest);
                    }
                }

                //发消息
                sendMsg(diagInfo);
                map.put("isShow",true);
                map.put("timestamp",chatMessage.getTimestamp());
                logger.info("ButtonListServiceImpl-->isShowCompensationInterests,show compensation interests");
                return map;
            }else{
                continue;
            }
        }

        map.put("isShow",false);
        logger.info("ButtonListServiceImpl-->isShowCompensationInterests,not show compensation interests");
        return map;
    }
    public Boolean isAskMessage(DiagInfoDTO diagInfo,Integer integer,ButtonEnum buttonEnum) throws Exception{
        logger.info("ButtonListServiceImpl-->isAskMessage diagInfo={}",JsonUtil.toJSONString(diagInfo));

        Map<String,Object> map =new HashMap();
        if (null == diagInfo) {
            logger.info("ButtonListServiceImpl-->isAskMessage,diagInfo is null");
            return false;
        }

        if(!DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfo.getDiagnoseStatus())){
            logger.info("ButtonListServiceImpl-->isAskMessage,diagnoseStatus={},return false",diagInfo.getDiagnoseStatus());
            return false;
        }

        Boolean showByBusinessScene = isShowByBusinessScene(diagInfo, integer);
        //根据场景值判断是否展示按钮
        if (!showByBusinessScene) {
            logger.info("ButtonListServiceImpl-->isAskMessage,false");
            return false;
        }


        Boolean ismark = ismark(buttonEnum.getOperateType(), diagInfo);
        if(!ismark){
            logger.info("ButtonListServiceImpl-->isAskMessage,no touch followup package return false");
            return false;
        }

        String sid = StringUtil.hasBlank(diagInfo.getSid()) ? diagInfo.getGid():diagInfo.getSid();
        List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryHistoryMessageList(diagInfo.getUserPin(), sid, diagInfo.getTenantType());
        if(CollectionUtil.isEmpty(chatMessages)){
            logger.info("ButtonListServiceImpl-->isAskMessage,false");
            return false;
        }

        ChatMessage chatMessage = null;
        for(int i=chatMessages.size();i>0;i--){
            chatMessage=chatMessages.get(i-1);

            String sendFrom = chatMessage.getBody().getChatinfo().getSendFrom();
            if("server".equals(sendFrom)){
                continue;
            }
            if("jd.doctor".equals(chatMessage.getFrom().getApp())){
                logger.info("ButtonListServiceImpl-->isAskMessage,last message is doctor");
                return false;
            }
            break;
        }

        if(chatMessage == null){
            logger.info("ButtonListServiceImpl-->isAskMessage,no message");
            return false;
        }

        logger.info("ButtonListServiceImpl-->isAskMessage,chatMessage={}",JsonUtil.toJSONString(chatMessage));
        String fromApp = chatMessage.getFrom().getApp();
        if(!PATIENT.equals(fromApp)){
            logger.info("ButtonListServiceImpl-->isAskMessage,message not from patient");
            return false;
        }
        ChatMessageBody body = chatMessage.getBody();
        if(body == null){
            logger.info("ButtonListServiceImpl-->isAskMessage,body is null");
            return false;
        }
        ChatMessageBodyChatInfo chatinfo = body.getChatinfo();
        if(chatinfo == null){
            logger.info("ButtonListServiceImpl-->isAskMessage,chatinfo is null");
            return false;
        }

        String customJsonData = chatinfo.getCustomJsonData();
        if(StringUtil.hasBlank(customJsonData)){
            logger.info("ButtonListServiceImpl-->isAskMessage,chatinfo is null");
            return true;
        }

        JSONObject customJsonDataObject = JsonUtil.parseObject(customJsonData);
        Boolean isAsk = customJsonDataObject.getBoolean("isAsk");
        logger.info("ButtonListServiceImpl-->isAskMessage,isAsk={}",isAsk);
        if(isAsk != null && isAsk){
            return false;
        }

        return true;
    }
    /**
     * 发消息
     * @param diagInfo
     */
    private void sendMsg(DiagInfoDTO diagInfo) {
        try {
            logger.info("ButtonListServiceImp#sendMsg -> 准备发送消息, diagId={}", diagInfo.getPlatformDiagId());
            Map<String, Object> param = new HashMap<>();
            NethpDiagEventParam nethpDiagEventParam = new NethpDiagEventParam();
            nethpDiagEventParam.setDiagId(diagInfo.getPlatformDiagId());
            nethpDiagEventParam.setUserPin(diagInfo.getUserPin());

            param.put("diagEventParam", nethpDiagEventParam);
            param.put("diagId", diagInfo.getPlatformDiagId());
            param.put("userPin", diagInfo.getUserPin());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("diag");
            sendMessageData.setEventType("ASK_SMS");
            sendMessageData.setParam(param);
            logger.info("ButtonListServiceImp#sendMs -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            Map<String, MessageSendResultData> result = messageFrameUtil.sendMessageByEvent(sendMessageData);
            logger.info("ButtonListServiceImp#sendMs -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(result));
        } catch (Throwable t) {
            logger.error("ButtonListServiceImp#sendMs -> 消息发送失败",t);
        }
    }

    /**
     * 拆分按钮集合
     * @param buttonList
     * @returnB
     */
    public Map<String,List<ButtonInfoDTO>> splitButtonList(List<ButtonInfoDTO> buttonList){

        Map<String,List<ButtonInfoDTO>> map=new HashMap<>();
        List<ButtonInfoDTO> headButtonList=new ArrayList<>();
        List<ButtonInfoDTO> middleButtonList=new ArrayList<>();
        List<ButtonInfoDTO> bottomButtonList=new ArrayList<>();
        List<ButtonInfoDTO> operationFuncList=new ArrayList<>();
        if(CollectionUtil.isNotEmpty(buttonList)){
            for(ButtonInfoDTO buttonInfoDTO:buttonList){
                if(ButtonPositionEnum.BOTTOM.getId().equals(buttonInfoDTO.getButtonPosition())){
                    bottomButtonList.add(buttonInfoDTO);
                }
                if(ButtonPositionEnum.MIDDLE.getId().equals(buttonInfoDTO.getButtonPosition())){
                    middleButtonList.add(buttonInfoDTO);
                }
                if(ButtonPositionEnum.HEAD.getId().equals(buttonInfoDTO.getButtonPosition())){
                    headButtonList.add(buttonInfoDTO);
                }
                if(ButtonPositionEnum.OPERATION_FUNCTION.getId().equals(buttonInfoDTO.getButtonPosition())){
                    operationFuncList.add(buttonInfoDTO);
                }
            }
        }

        map.put("headButtonList",headButtonList);
        map.put("middleButtonList",middleButtonList);
        map.put("bottomButtonList",bottomButtonList);
        map.put("operationFuncList", operationFuncList);
        return map;
    }

    /**
     * 是否包含 谢，再见，拜等字眼
     * @param text
     * @return
     */
    public Boolean isContain(String text){
        if (StringUtil.isBlank(text)) {
            return true;
        }
        //不需触发追问弹窗的话
        String needNotTouchFollowUpPackageContent= duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.NEED_NOT_TOUCH_FOLLOW_UP_PACKAGE_CONTENT, "");

        if(StringUtil.hasBlank(needNotTouchFollowUpPackageContent)){
            return  false;
        }
        String[] uccValues = needNotTouchFollowUpPackageContent.split(",");
        for(String content:uccValues){
            if(text.contains(content)){
                return  false;
            }
        }
        return  true;
    }

    /**
     * 消息时间是否在下单前
     * @param timestamp
     * @param diagInfo
     * @return
     */
    public Boolean isBeforeOrderDate(Long timestamp,DiagInfoDTO diagInfo){
        Boolean isBeforeOrderDate = false;
        Date messageDate = new Date(timestamp);
        Date orderDate = diagInfo.getOrderTime();
        if(TimeUtil.isBefore(messageDate,orderDate)){
            isBeforeOrderDate = true;
        }
        logger.info("ButtonListServiceImpl-->isBeforeOrderDate={}",isBeforeOrderDate);
        return  isBeforeOrderDate;
    }

}
