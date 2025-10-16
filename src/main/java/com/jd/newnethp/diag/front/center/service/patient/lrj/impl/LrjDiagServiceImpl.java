package com.jd.newnethp.diag.front.center.service.patient.lrj.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.export.triage.service.TriageAssignExport;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.QuickVideoDiagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.DiagOrderListDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.DongDongHistoryMessageDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.GetDiagDetailByIdDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.QuickVideoDiagResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.param.DiagOrderListExportParam;
import com.jd.newnethp.diag.front.center.service.patient.lrj.LrjAuthService;
import com.jd.newnethp.diag.front.center.service.patient.lrj.LrjDiagService;
import com.jd.newnethp.diag.front.center.service.patient.lrj.domain.QuickVideoDiag;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjBindRpc;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjDiagRpc;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjMsgRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.QuickVideoDiagExportParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DiagOrderSubmitResult;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagSubmitSceneEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.QuickVideoDiagExport;
import com.jd.newnethp.in.diag.export.media.PhoneExport;
import com.jd.newnethp.in.diag.export.media.VideoExport;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.pop.patient.client.domain.JsfResult;
import com.jd.pop.patient.client.service.IntHosPatientInfoManageService;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 老人机权限服务
 *
 * @author liudehui1
 * @date 2019-11-19 17:16
 */
@Service
public class LrjDiagServiceImpl implements LrjDiagService {
    /***/
    private Logger logger = LogUtil.getLogger(LrjDiagServiceImpl.class);

    /**
     * lrjAuthService
     */
    @Autowired
    private LrjAuthService lrjAuthService;

    /**
     * lrjBindRpc
     */
    @Autowired
    private LrjBindRpc lrjBindRpc;

    /**
     * lrjDiagRpc
     */
    @Autowired
    private LrjDiagRpc lrjDiagRpc;

    /**
     * lrjMsgRpc
     */
    @Autowired
    private LrjMsgRpc lrjMsgRpc;
    /**
     * quickVideoDiagExport 急速视频提单
     */
    @Autowired
    private QuickVideoDiagExport quickVideoDiagExport;
    /**
     * 空闲医生pin
     */
    @Autowired
    private TriageAssignExport triageAssignExport;
    /**
     * 空闲医生pin
     */
    @Autowired
    private VideoExport videoExport;

    /**
     * 极速电话
     */
    @Autowired
    private PhoneExport phoneExport;
    /**
     * 订单详情
     */
    @Autowired
    private NethpDiagInfoExportService nethpDiagInfoExportService;
    /**
     * 生成患者信息
     */
    @Autowired
    private IntHosPatientInfoManageService intHosPatientInfoManageService;

    @Autowired
    private DuccUtil duccUtil;


    /**
     * 老人机，子女端获取老人问诊列表
     *
     * @param map
     * @param diagOrderListExportParam
     * @return
     */
    @Override
    public List<DiagOrderListDTO> listDiagByLrId(Map map, DiagOrderListExportParam diagOrderListExportParam) {
        //获取老人pin
        String oldPeoplePin = lrjAuthService.getPatientPin(map);
        if (StringUtil.isEmpty(oldPeoplePin)) {
            logger.error("LrjDiagServiceImpl->listDiagByLrId,无法构造查询条件,返回空!");
            throw new BusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
        }
        diagOrderListExportParam.setUserPin(oldPeoplePin);
        return lrjDiagRpc.showDiagListByParam(diagOrderListExportParam);
    }



    /**
     * 老人机，子女进入老人问诊
     *
     * @param map
     * @param diagId
     * @return
     */
    @Override
    public GetDiagDetailByIdDTO enterDiagByDiagId(Map map, Long diagId) {
        //获取老人pin
        String oldPeoplePin = lrjAuthService.getPatientPin(map);
        if (StringUtil.isEmpty(oldPeoplePin)) {
            logger.error("LrjDiagServiceImpl->listDiagByLrId,无法构造查询条件,返回空!");
            throw new BusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
        }
        GetDiagDetailByIdDTO getDiagDetailByIdDTO = lrjDiagRpc.enterDiagHaveDiagIdPin(oldPeoplePin, diagId);
        if (getDiagDetailByIdDTO != null) {
            List<DongDongHistoryMessageDTO> messageDTOList = lrjMsgRpc.queryWholeDongDongHistoryMessageList(diagId, oldPeoplePin);
            getDiagDetailByIdDTO.setHistoryMessageDTOList(messageDTOList);
        }
        return getDiagDetailByIdDTO;
    }

    /**
     * 急速视频提单
     *
     * @param quickVideoDiagExportParam
     * @return
     */
    @Override
    public Result quickVideoDiag(QuickVideoDiagExportParam quickVideoDiagExportParam) {
        QuickVideoDiagResultDTO resultDTO = new QuickVideoDiagResultDTO();
        String userPin = quickVideoDiagExportParam.getUserPin();
        //查询急速视频是否有进行中的问诊单  返回问诊单号
        QuickVideoDiag quickVideoDiag = lrjDiagRpc.getQuickVideoDiagId(userPin);
        Long ingDiagId = quickVideoDiag.getIngDiagId();
        Long waritDiagId = quickVideoDiag.getWaritDiagId();
        Long waritorderId = quickVideoDiag.getWaitOrderId();
        if (ingDiagId != null) {
            //
            resultDTO.setIngDiagId(ingDiagId.toString());
            return JsfResultUtil.buildSuccessJsfResult(resultDTO);
        }
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        if (waritDiagId == null) {
            // 无进行中的问诊单 并且无待接诊问诊单  需要下问诊单
            logger.info("LrjDiagServiceImpl->quickVideoDiag,submitOrder,quickVideoDiagExportParam={}", JsonUtil.toJSONStringWithDateFormat(quickVideoDiagExportParam));
            Result<DiagOrderSubmitResult> result = quickVideoDiagExport.submitOrder(rxClientDTO, quickVideoDiagExportParam);
            logger.info("LrjDiagServiceImpl->quickVideoDiag,submitOrder,result={}", JsonUtil.toJSONStringWithDateFormat(result));
            if (result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                //下单失败 直接返回
                return result;
            }
            // 下单成功 获取空闲医生
            DiagOrderSubmitResult data = result.getData();
            waritDiagId = data.getDiagId();
            waritorderId = data.getOrderId();
        }
        //金融类型的不进行自动呼叫
        if(DiagSubmitSceneEnum.FINANCIAL_QUICK_VIDEO.getType().equals(quickVideoDiagExportParam.getScene())){
            resultDTO.setDiagId(waritDiagId);
            resultDTO.setOrderId(waritorderId);
            return JsfResultUtil.buildSuccessJsfResult(resultDTO);
        }
        String doctorPin = getFastVideoAssignPin(rxClientDTO, waritorderId);
        //没空闲医生 等待空闲医生
        if (StringUtil.isEmpty(doctorPin)) {
                //弹等待页面
                resultDTO.setShowPageWaiting(true);
                resultDTO.setDiagId(waritDiagId);
                resultDTO.setOrderId(waritorderId);
                //徦呼 启动轮询
                Result<Boolean> result1 = videoExport.patientPrepareStartVideo(RxClientUtil.getRxClientDTO(""), userPin, waritDiagId);
                logger.info("LrjDiagServiceImpl-->quickVideoDiag {} {} result={}", userPin, waritDiagId, JsonUtil.toJSONStringWithDateFormat(result1));
                return JsfResultUtil.buildSuccessJsfResult(resultDTO);
        }
        //有空闲医生  直接呼叫
        Result<Boolean> video = videoExport.patientStartVideo(rxClientDTO, userPin, doctorPin, waritDiagId);
        logger.info("LrjDiagServiceImpl->quickVideoDiag,patientStartVideo,video={}", JsonUtil.toJSONStringWithDateFormat(video));
        resultDTO.setDiagId(waritDiagId);
        resultDTO.setOrderId(waritorderId);
        return JsfResultUtil.buildSuccessJsfResult(resultDTO);

    }

    /**
     * 提单流程
     * 1，当前用户有正在进行的极速电话问诊单，直接返回问诊单id
     * 2，如果没有正在进行的极速电话问诊单，下单
     * <p>
     * 呼叫流程：
     * 1、
     *
     * @param quickVideoDiagExportParam
     * @return
     */
    @Override
    public Result quickPhoneDiag(QuickVideoDiagExportParam quickVideoDiagExportParam) {
        QuickVideoDiagResultDTO resultDTO = new QuickVideoDiagResultDTO();
        String userPin = quickVideoDiagExportParam.getUserPin();
        //查询急速视频是否有进行中的问诊单  返回问诊单号
        QuickVideoDiag quickVideoDiag = lrjDiagRpc.getQuickPhoneDiagId(userPin);
        Long ingDiagId = quickVideoDiag.getIngDiagId();
        Long waritDiagId = quickVideoDiag.getWaritDiagId();
        Long waritorderId = quickVideoDiag.getWaitOrderId();
        if (ingDiagId != null) {
            resultDTO.setIngDiagId(ingDiagId.toString());
            //有问诊中的订单，直接返回订单
            return JsfResultUtil.buildSuccessJsfResult(resultDTO);
        }
        RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
        if (waritDiagId == null) {
            // 无进行中的问诊单 并且无待接诊问诊单  需要下问诊单
            logger.info("LrjDiagServiceImpl->quickPhoneDiag,submitOrder,quickVideoDiagExportParam={}", JsonUtil.toJSONStringWithDateFormat(quickVideoDiagExportParam));
            Result<DiagOrderSubmitResult> result = quickVideoDiagExport.submitOrder(rxClientDTO, quickVideoDiagExportParam);
            logger.info("LrjDiagServiceImpl->quickPhoneDiag,submitOrder,result={}", JsonUtil.toJSONStringWithDateFormat(result));
            if (result == null || !DefaultErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                //下单失败 直接返回
                return result;
            }
            // 下单成功 获取空闲医生
            DiagOrderSubmitResult data = result.getData();
            waritDiagId = data.getDiagId();
            waritorderId = data.getOrderId();
        }
        String doctorPin = getFastVideoAssignPin(rxClientDTO, waritorderId);
        //没空闲医生 等待空闲医生
        if (StringUtil.isEmpty(doctorPin)) {
            //弹等待页面
            resultDTO.setShowPageWaiting(true);
            resultDTO.setDiagId(waritDiagId);
            resultDTO.setOrderId(waritorderId);
            //徦呼 启动轮询
            Result<Boolean> result1 = phoneExport.patientPrepareStartPhone(RxClientUtil.getRxClientDTO(""), userPin, waritDiagId);
            logger.info("LrjDiagServiceImpl-->quickPhoneDiag {} {} result={}", userPin, waritDiagId, JsonUtil.toJSONStringWithDateFormat(result1));
            return JsfResultUtil.buildSuccessJsfResult(resultDTO);
        }
        //有空闲医生  直接呼叫
        Result<Boolean> video = phoneExport.patientStartPhone(rxClientDTO, userPin, doctorPin, waritDiagId);
        logger.info("LrjDiagServiceImpl->quickPhoneDiag,patientStartVideo,video={}", JsonUtil.toJSONStringWithDateFormat(video));
        resultDTO.setDiagId(waritDiagId);
        resultDTO.setOrderId(waritorderId);
        return JsfResultUtil.buildSuccessJsfResult(resultDTO);
    }


    @Override
    public Result quickVideoAllInOne(JSONObject jsonObject, String userPin, String jdv) {
        QuickVideoDiagExportParam quickVideoDiagExportParam = new QuickVideoDiagExportParam();
        quickVideoDiagExportParam.setJdv(jdv);
        quickVideoDiagExportParam.setUserPin(userPin);
        quickVideoDiagExportParam.setSource(jsonObject.getInteger("source"));
        quickVideoDiagExportParam.setChannel(jsonObject.getInteger("channel"));
        quickVideoDiagExportParam.setPayType(jsonObject.getInteger("payType"));
        quickVideoDiagExportParam.setScene(jsonObject.getInteger("scene"));
        quickVideoDiagExportParam.setTriageDepCode(jsonObject.getString("triageDepCode"));

        if(jsonObject.containsKey("extendData")){
            JSONObject extendData = JsonUtil.parseObject(jsonObject.getString("extendData"));
            String beneficialId = extendData.getString("beneficialId");
            quickVideoDiagExportParam.setBeneficialId(beneficialId);
            quickVideoDiagExportParam.setExtendData(extendData.toJSONString());
            IntHosPatientInfoDTO patientInfoListItemDTO = convertToIntHosPatientInfoDTO(extendData,userPin);
            //获取患者id：先根据提供的名称、电话匹配是否已经存在；有的话直接取id，没有的话创建一个
            List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = getPatientInfoList(userPin);
            logger.info("LrjDiagServiceImpl-->quickVideoAllInOne,userPin={},intHosPatientInfoDTOS={}", userPin, JsonUtil.toJSONString(intHosPatientInfoDTOS));
            boolean flag = false;
            if (CollectionUtil.isNotEmpty(intHosPatientInfoDTOS)) {
                for (IntHosPatientInfoDTO intHosPatientInfoDTO : intHosPatientInfoDTOS) {
                    if (intHosPatientInfoDTO.getPatientName().equals(patientInfoListItemDTO.getPatientName()) &&
                            intHosPatientInfoDTO.getPhone().equals(patientInfoListItemDTO.getPhone())) {
//                        if (intHosPatientInfoDTO.getVerifyStatus() == 3) {
//                            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
//                        }
                        flag = true;
                        patientInfoListItemDTO.setPatientId(intHosPatientInfoDTO.getPatientId());
                        quickVideoDiagExportParam.setPatientId(intHosPatientInfoDTO.getPatientId());
                        break;
                    }
                }
            }

            //如果没匹配到，则新增患者
            if (!flag) {
                JsfResult<IntHosPatientInfoDTO> jsfResult = intHosPatientInfoManageService.savePatientInfo(patientInfoListItemDTO);
                logger.info("LrjDiagServiceImpl-->quickVideoAllInOne,userPin={},intHosPatientInfoDTOResult={}", userPin, JsonUtil.toJSONString(jsfResult));
                if(jsfResult == null || !"0".equals(jsfResult.getCode())){
                    return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
                }
                quickVideoDiagExportParam.setPatientId(jsfResult.getData().getPatientId());
            }

        }else{
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }

        Result<QuickVideoDiagResultDTO> resultDTOResult = quickVideoDiag(quickVideoDiagExportParam);

        return resultDTOResult;

    }

    @Override
    public Result callVideoByDiag(String userPin, Long diagId, QuickVideoDiagDTO quickVideoDiagDTO) {
        Result<DiagInfoDTO> info = nethpDiagInfoExportService.getNethpDiagInfoByDiagId(diagId, userPin);
        String receptionDoctorPin = null;
        DiagInfoDTO diagInfoDTO = null;
        if (info == null || info.getData() == null) {
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.HAVE_NO_DATA);
        }
        diagInfoDTO = info.getData();
        //判断是否是106单子,如果是106单子走腾讯视频
        String innerBusinessData = diagInfoDTO.getInnerBusinessData();
        if(StringUtil.isNotBlank(innerBusinessData)){
            InnerBusinessData innerBusinessDataInfo = JsonUtil.parseObject(innerBusinessData,InnerBusinessData.class);
            String sceneStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.TX_CALL_VIDEO_SCENE);
            if(StringUtil.isNotBlank(sceneStr)){
                String[] sceneStrArray = sceneStr.split(",");
                if(ArrayUtils.contains(sceneStrArray, innerBusinessDataInfo.getBusinessScene()+"")){
                    // 调用腾讯视频
                    logger.info("LrjDiagServiceImpl->quickVideoDiag TX video start param tenant:{},diagId:{}",TenantTypeEnum.JD_JD.getCode(),diagId);
                    Result<Boolean> video = videoExport.startVideoTent(new RxClientDTO(), TenantTypeEnum.JD_JD.getCode(),diagId,null);
                    logger.info("LrjDiagServiceImpl->quickVideoDiag TX video start result tenant:{},diagId:{},result:{}",TenantTypeEnum.JD_JD.getCode(),diagId,JsonUtil.toJSONString(video));
                    return video;
                }
            }
        }
        //获取接诊人，兼容管家接诊
        receptionDoctorPin = getReceptionPin(diagInfoDTO);
        Result<Boolean> video;
        if (StringUtil.isNotEmpty(receptionDoctorPin)) {
            logger.info("LrjDiagServiceImpl->quickVideoDiag,patientStartVideo start,userPin={},receptionDoctorPin={},diagId={}", userPin, receptionDoctorPin, diagId);
            //有接诊医生  直接呼叫
            if (DiagTypeEnum.PHONE_FAST_DIAG.getId().equals(diagInfoDTO.getDiagType())){
                video = phoneExport.patientStartPhone(RxClientUtil.getRxClientDTO(""), userPin, receptionDoctorPin, diagId);
            }else {
                video = videoExport.patientStartVideo(RxClientUtil.getRxClientDTO(""), userPin, receptionDoctorPin, diagId);
            }
            logger.info("LrjDiagServiceImpl->quickVideoDiag,patientStartVideo end,video={}", JsonUtil.toJSONStringWithDateFormat(video));
        } else {
            String fastVideoAssignPin = getFastVideoAssignPin(RxClientUtil.getRxClientDTO(""), diagInfoDTO.getOrderId());
            logger.info("LrjDiagServiceImpl->quickVideoDiag,patientStartVideo fastVideoAssignPin={}", fastVideoAssignPin);
            boolean notEmpty = StringUtil.isNotEmpty(fastVideoAssignPin);

            if (quickVideoDiagDTO != null) {
                quickVideoDiagDTO.setHaveFreeDoctor(notEmpty);
            }
            if (notEmpty) {
                //存在 空闲医生
                if (DiagTypeEnum.PHONE_FAST_DIAG.getId().equals(diagInfoDTO.getDiagType())){
                    video = phoneExport.patientStartPhone(RxClientUtil.getRxClientDTO(""), userPin, fastVideoAssignPin, diagId);
                }else {
                    video = videoExport.patientStartVideo(RxClientUtil.getRxClientDTO(""), userPin, fastVideoAssignPin, diagId);
                }
                logger.info("LrjDiagServiceImpl->quickVideoDiag,patientStartVideo fastVideoAssignPin={},video={}", fastVideoAssignPin, JsonUtil.toJSONStringWithDateFormat(video));
            } else {
                //不存在  空闲医生
                if (DiagTypeEnum.PHONE_FAST_DIAG.getId().equals(diagInfoDTO.getDiagType())){
                    video = phoneExport.patientPrepareStartPhone(RxClientUtil.getRxClientDTO(""), userPin, diagId);
                }else {
                    video = videoExport.patientPrepareStartVideo(RxClientUtil.getRxClientDTO(""), userPin, diagId);
                }
                logger.info("LrjDiagServiceImpl->quickVideoDiag,patientPrepareStartVideo video={}", fastVideoAssignPin, JsonUtil.toJSONStringWithDateFormat(video));
            }
        }
        return video;
    }

    @Override
    public Result patientHangUp(String pin, Long diagId) {
        logger.info("LrjDiagServiceImpl->patientHangUp,videoExport start,userPin={},receptionDoctorPin={},diagId={}", pin, diagId);
        Result result = videoExport.patientHangUp(RxClientUtil.getRxClientDTO(""), pin, diagId);
        logger.info("LrjDiagServiceImpl->patientHangUp,videoExport end,result={}", JsonUtil.toJSONStringWithDateFormat(result));
        return result;
    }

    @Override
    public Result hasProcessingConference(String userPin) {
        logger.info("LrjDiagServiceImpl->patientHangUp,videoExport start,userPin={}", userPin);
        Result<Boolean> booleanResult = videoExport.hasProcessingConference(RxClientUtil.getRxClientDTO(""), userPin);
        logger.info("LrjDiagServiceImpl->patientHangUp,videoExport end,booleanResult={}", JsonUtil.toJSONStringWithDateFormat(booleanResult));
        return booleanResult;
    }

    /**
     * 获取空闲医生pin
     */
    private String getFastVideoAssignPin(RxClientDTO rxClientDTO, long dataDiagId) {

        logger.info("LrjDiagServiceImpl->getFastVideoAssignPin,getFastVideoAssignPinByOrderId={}", dataDiagId);
        Result<String> pinByOrderId = triageAssignExport.getFastVideoAssignPinByOrderId(rxClientDTO, dataDiagId);
        logger.info("LrjDiagServiceImpl->getFastVideoAssignPin,getFastVideoAssignPinByOrderId result={}", JsonUtil.toJSONStringWithDateFormat(pinByOrderId));
        if (pinByOrderId != null && DefaultErrorCode.SUCCESS.getCode().equals(pinByOrderId.getCode())) {
            //下单失败 直接返回
            return pinByOrderId.getData();
        }
        return null;
    }


    /**
     * 构造患者信息
     * @param extendData
     * @param userPin
     * @return
     */
    private IntHosPatientInfoDTO convertToIntHosPatientInfoDTO(JSONObject extendData, String userPin) {

        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        String name = extendData.getString("name") ;
        String birthday = extendData.getString("birthday") ;
        String sex = extendData.getString("sex") ;
        String phone = extendData.getString("phone") ;
        if(StringUtil.isBlank(name)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if(StringUtil.isBlank(birthday)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if(StringUtil.isBlank(sex) || !StringUtil.isNumeric(sex)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if(StringUtil.isBlank(phone)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        intHosPatientInfoDTO.setPatientName(name);
        intHosPatientInfoDTO.setBirthday(birthday);
        intHosPatientInfoDTO.setSex(Integer.parseInt(sex));
        intHosPatientInfoDTO.setPhone(phone);
        intHosPatientInfoDTO.setUserPin(userPin);
        // 填充患者来源，1:自建 4:好大夫，默认 1
        intHosPatientInfoDTO.setSource(1);

        return intHosPatientInfoDTO;
    }



    /**
     * 获取健康档案列表
     *
     * @param userPin
     * @return List<IntHosPatientInfoDTO>
     */
    private List<IntHosPatientInfoDTO> getPatientInfoList(String userPin) {

        logger.info("PatientHealthRecordRpcImpl-->getPatientInfoList|userPin:{}", userPin);
        JsfResult<List<IntHosPatientInfoDTO>> jsfResult = intHosPatientInfoManageService.getPatientInfoList(userPin);
        logger.info("PatientHealthRecordRpcImpl-->getPatientInfoList|rpc call com.jd.pop.patient.client.service.IntHosPatientInfoManageService.getPatientInfoList,result:{}", JsonUtil.toJSONString(jsfResult));

        List<IntHosPatientInfoDTO> jsfData;
        if (jsfResult != null && "0".equals(jsfResult.getCode()) && !CollectionUtil.isEmpty(jsfData = jsfResult.getData())) {
            logger.info("PatientHealthRecordRpcImpl-->getPatientInfoList|return:{}", JsonUtil.toJSONString(jsfData));
            return jsfData;
        }
        logger.info("PatientHealthRecordRpcImpl-->getPatientInfoList|return:null");
        return null;
    }

    /**
     * 获取真实接诊人，兼容管家接诊
     * @param diagInfoDTO
     * @return
     */
    private String getReceptionPin(DiagInfoDTO diagInfoDTO){
        String dpin = diagInfoDTO.getReceptionDoctorPin();
        String innerBusinessData = diagInfoDTO.getInnerBusinessData();
        InnerBusinessData businessData = JsonUtil.parseObject(innerBusinessData, InnerBusinessData.class);
        if (businessData != null) {
            String receptionPin = businessData.getReceptionPin();
            logger.info("PatientHealthRecordRpcImpl-->getReceptionPin receptionPin:{}", receptionPin);
            if (StringUtil.isNotEmpty(receptionPin)) {
                dpin = receptionPin;
            }
        }
        logger.info("PatientHealthRecordRpcImpl-->getReceptionPin dpin:{}", dpin);
        return dpin;
    }
}
