package com.jd.newnethp.diag.front.center.service.patient.personalcente.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.common.util.StringUtils;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.dto.SurveyTaskDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyEnumCollection;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.personalcente.PersonalCenteService;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PersonalCenterExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.JumpUrlSelectUtil;
import com.jd.newnethp.diag.patient.center.export.core.dto.PersonalCenterDto;
import com.jd.newnethp.diag.patient.center.export.core.dto.PersonalCenterParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.UserInfoDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskGroupPageQueryParam;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/8/22 22:30
 */

@Service
public class PersonalCenteServiceImpl implements PersonalCenteService {

    /**
     * 日志
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 逗号分隔符
     */
    public static final String SEPARATOR_COMMA = ",";
    @Autowired
    private DuccUtil duccUtil;
    /**
     * Redis服务
     */
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private PersonalCenterExportRpc personalCenterExportRpc;

    @Resource
    private SurveyPlanRpcService surveyPlanRpcService;

    /**
     * taskExecutor
     */
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * 医生服务
     */
    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Autowired
    JumpUrlSelectUtil jumpUrlSelectUtil;
    /**
     * 线程超时时间
     */
    private static final Long TIME_OUT = 500L;

    @Override
    public PersonalCenterDto getMyInfoFont(PersonalCenterParam personalCenterParam,String pageSource) {

        PersonalCenterDto personalCenterDto = new PersonalCenterDto();
        personalCenterDto.setPin(personalCenterParam.getUserPin());
        //获取开关，判断是否调用并发逻辑获取信息
//        boolean concurrentSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SERVICE_GET_MY_INFO_CONCURRENT_SWITCH, false);
        //如果开关为true，则调用并发逻辑，否则走老逻辑
//        if (concurrentSwitch) {
            getMyInfoConcurrent(personalCenterParam, pageSource, personalCenterDto);
            return personalCenterDto;
//        }
        //1.获取头像信息
//        getMyHeadPictureUrl(personalCenterParam.getUserPin(), personalCenterDto);
        //3.获取处方数量
//        getRxNumByPin(personalCenterParam, personalCenterDto);
        //获取待支付数量
//        setCountNum(personalCenterDto,MyInfoDiagCountTypeEnum.WAIT_PAY_NUM.getCountType(), pageSource);
        //获取待接诊数量
//        setCountNum(personalCenterDto,MyInfoDiagCountTypeEnum.WAIT_TREATMENT_NUM.getCountType(), pageSource);
        //获取问诊中数量
//        setCountNum(personalCenterDto,MyInfoDiagCountTypeEnum.IN_CONSULTATION_NUM.getCountType(), pageSource);

//        return personalCenterDto;
    }

    /**
     * 并发调用获取头像信息、处方数量、待支付数量、待接诊数量、问诊中数量
     * @param personalCenterParam
     * @param pageSource
     * @param personalCenterDto
     */
    private void getMyInfoConcurrent(PersonalCenterParam personalCenterParam,String pageSource, PersonalCenterDto personalCenterDto) {
        List<Future> futureList = new ArrayList<>();
        try {
            //获取头像信息
            FrontCallable headPicCallable = FrontCallable.get(() -> getMyHeadPictureUrlBool(personalCenterParam.getUserPin(), personalCenterDto));
            futureList.add(threadPoolTaskExecutor.submit(headPicCallable));
            //获取处方数量
            FrontCallable rxCallable = FrontCallable.get(() -> getRxNumByPinBool(personalCenterParam, personalCenterDto));
            futureList.add(threadPoolTaskExecutor.submit(rxCallable));
            //获取待支付、待接诊、问诊中数量
            for (MyInfoDiagCountTypeEnum diagCountTypeEnum : MyInfoDiagCountTypeEnum.values()) {
                FrontCallable callables = FrontCallable.get(() -> setDiagCountNum(personalCenterDto, diagCountTypeEnum.getCountType(), pageSource));
                futureList.add(threadPoolTaskExecutor.submit(callables));
            }
        } catch (RejectedExecutionException e) {
            logger.error("PersonalCenteServiceImpl -> getMyInfoConcurrent --> threadPoolRejected", e);
            //捕获线程池拒绝异常，触发报警
            Profiler.businessAlarm(UmpKeyConstant.PERSONAL_CENTER_TREAD_POOL_REJECT, System.currentTimeMillis(), "个人中心-通用线程池拒绝");
        }
        for (Future future: futureList) {
            try {
                future.get(TIME_OUT, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                logger.error("PersonalCenteServiceImpl -> getMyInfoConcurrent --> future.get", e);
            }
        }
    }

    /**
     * 获取头像信息
     * @param userPin
     * @param personalCenterDto
     */
    private void getMyHeadPictureUrl(String userPin, PersonalCenterDto personalCenterDto) {
        try {
            UserInfoDTO userInfo = personalCenterExportRpc.getUserInfo(userPin);
            if(userInfo != null){
                personalCenterDto.setHeadPictureUrl(userInfo.getHeadUrl());
            }
        } catch (Throwable e) {
            logger.error("PersonalCenteServiceImpl-->getMyHeadPictureUrl,系统异常.", e);
        }
    }

    /**
     * 获取头像信息
     * @param userPin
     * @param personalCenterDto
     * @return
     */
    private boolean getMyHeadPictureUrlBool(String userPin, PersonalCenterDto personalCenterDto) {
        try {
            UserInfoDTO userInfo = personalCenterExportRpc.getUserInfo(userPin);
            if(userInfo != null){
                personalCenterDto.setHeadPictureUrl(userInfo.getHeadUrl());
            }
            return true;
        } catch (Throwable e) {
            logger.error("PersonalCenteServiceImpl-->getMyHeadPictureUrlBool,系统异常.", e);
            return false;
        }
    }

    /**
     * 获取处方数量
     * @param personalCenterParam
     * @param personalCenterDto
     */
    private void getRxNumByPin(PersonalCenterParam personalCenterParam, PersonalCenterDto personalCenterDto) {
        Integer rxNumByPin = rxCenterPatientExportServiceRpc.getRxNumByPin(personalCenterParam);
        personalCenterDto.setRxNum(rxNumByPin);
    }

    /**
     * 获取处方数量
     * @param personalCenterParam
     * @param personalCenterDto
     * @return
     */
    private boolean getRxNumByPinBool(PersonalCenterParam personalCenterParam, PersonalCenterDto personalCenterDto) {
        Integer rxNumByPin = rxCenterPatientExportServiceRpc.getRxNumByPin(personalCenterParam);
        if (rxNumByPin == null) {
            return false;
        }
        personalCenterDto.setRxNum(rxNumByPin);
        return true;
    }

    /**
     * 获取订单状态维度统计数量
     * @param personalCenterDto
     * @param type
     * @param pageSource
     * @return
     */
    private boolean setDiagCountNum(PersonalCenterDto personalCenterDto,String type,String pageSource) {
        try {
            setCountNum(personalCenterDto, type, pageSource);
            return true;
        } catch (Exception e) {
            logger.error("PersonalCenteServiceImpl-->setDiagCountNum,系统异常.", e);
            return false;
        }
    }


    /**
     * 获取次数
     * @param personalCenterDto
     * @param type
     */
    private void setCountNum(PersonalCenterDto personalCenterDto,String type,String pageSource){

        QueryEsListParam queryEsListParam = new QueryEsListParam();
        queryEsListParam.setPageIndex(1);
        queryEsListParam.setPageSize(100);
        queryEsListParam.setUserPin(personalCenterDto.getPin());
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.MY_PAGE_STATUS_CONFIG, "");
        int totalCount =0;
        if(StringUtil.isBlank(config)){
            if("waitPayNum".equals(type)){
                personalCenterDto.setWaitPayNum(totalCount);
            }
            if("waitTreatmentNum".equals(type)){
                personalCenterDto.setWaitTreatmentNum(totalCount);
            }
            if("inConsultationNum".equals(type)){
                personalCenterDto.setInConsultationNum(totalCount);
            }
            return;
        }
        JSONObject configObjet = JSONObject.parseObject(config);
        String typeConf = configObjet.getString(type);
        JSONObject typeObject = JSONObject.parseObject(typeConf);

        //问诊状态
        String diagnoseStatusConf = typeObject.getString("diagnoseStatus");
        String[] diagnoseStatusSplit = diagnoseStatusConf.split(",");
        //1,2,11,15,17
        List<Integer> diagnoseStatusList = new ArrayList<>();
        for(String diagnoseStatus:diagnoseStatusSplit){
            diagnoseStatusList.add(Integer.parseInt(diagnoseStatus));
        }
        queryEsListParam.setDiagnoseStatus(diagnoseStatusList);

        //支付状态
        String payStatusConf = typeObject.getString("payStatus");
        String[] payStatusSplit = payStatusConf.split(",");
        //
        List<Integer> payStatusList = new ArrayList<>();
        for(String payStatus:payStatusSplit){
            payStatusList.add(Integer.parseInt(payStatus));
        }
        queryEsListParam.setPayStatus(payStatusList);


        //取消状态
        String cancelStatusConf = typeObject.getString("cancelStatus");
        String[] cancelStatusSplit = cancelStatusConf.split(",");
        List<Integer> cancelStatusList = new ArrayList<>();
        for(String cancelStatus:cancelStatusSplit){
            cancelStatusList.add(Integer.parseInt(cancelStatus));
        }
        queryEsListParam.setCancelStatus(cancelStatusList);

        //设置表配置信息
        setDiagListAcceptConfig(queryEsListParam,pageSource);
        String withoutBusinessSceneString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_LIST_WITHOUT_BUSINESS_SCENNE_LIST, "");
        if(StringUtil.isNotBlank(withoutBusinessSceneString)) {
            List<Integer> withoutBusinessScene = JsonUtil.parseArray(withoutBusinessSceneString, Integer.class);
            queryEsListParam.setWithoutBusinessScene(withoutBusinessScene);
        }

        Pagination<QueryDiagListDTO> queryDiagListDTOPagination = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);

        if(queryDiagListDTOPagination !=null){
            totalCount = queryDiagListDTOPagination.getTotalCount();
        }

        if(MyInfoDiagCountTypeEnum.WAIT_PAY_NUM.getCountType().equals(type)){
            personalCenterDto.setWaitPayNum(totalCount);
        }
        if(MyInfoDiagCountTypeEnum.WAIT_TREATMENT_NUM.getCountType().equals(type)){
            personalCenterDto.setWaitTreatmentNum(totalCount);
        }
        if(MyInfoDiagCountTypeEnum.IN_CONSULTATION_NUM.getCountType().equals(type)){
            personalCenterDto.setInConsultationNum(totalCount);
        }
    }

    /**
     * 设置表配置信息
     * @param queryEsListParam
     */
    private void setDiagListAcceptConfig(QueryEsListParam queryEsListParam,String pageSource) {
        try{

            if (StringUtil.isBlank(pageSource)) {
                logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,pageSource is null set it is default");
                pageSource="default";
            }
            //查询配置信息
            String diagListAcceptConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_LIST_ACCEPT_CONFIG, "");
            if (StringUtil.isBlank(diagListAcceptConfig)) {
                logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,diagListAcceptConfig is null");
                return;
            }
            JSONObject configJson = JSONObject.parseObject(diagListAcceptConfig);
            JSONObject pageSourceObject = configJson.getJSONObject(pageSource);

            //设置租户信息
            String tenantTypeConf = pageSourceObject.getString("tenantType");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,tenantTypeConf:{}",tenantTypeConf);
            if(!StringUtil.isBlank(tenantTypeConf)){
                String[] tenantTypetArr = tenantTypeConf.split(SEPARATOR_COMMA);
                List<String> tenantTypeList=new ArrayList();
                for(String tenantType:tenantTypetArr){
                    tenantTypeList.add(tenantType);
                }
                queryEsListParam.setTenantType(tenantTypeList);
            }

            //设置source信息
            String businessSceneConf = pageSourceObject.getString("businessScene");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,businessSceneConf:{}",businessSceneConf);
            if(!StringUtil.isBlank(businessSceneConf)){
                String[] businessSceneArr = businessSceneConf.split(SEPARATOR_COMMA);
                List<Integer> businessSceneList=new ArrayList();
                for(String businessScene:businessSceneArr){
                    businessSceneList.add(Integer.parseInt(businessScene));
                }
                queryEsListParam.setBusinessScene(businessSceneList);
            }

            //设置问诊单类型信息
            String diagTypeConf = pageSourceObject.getString("diagType");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,diagTypeConf:{}",diagTypeConf);
            if(!StringUtil.isBlank(diagTypeConf)){
                String[] diagTypeArr = diagTypeConf.split(SEPARATOR_COMMA);
                List<Integer> diagTypeList=new ArrayList();
                for (String diagType : diagTypeArr) {
                    diagTypeList.add(Integer.valueOf(diagType));
                }
                queryEsListParam.setDiagTypeList(diagTypeList);
            }

            //设置场景值信息
            String sourceConf = pageSourceObject.getString("source");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,sourceConf:{}",sourceConf);
            if(!StringUtil.isBlank(sourceConf)){
                String[] sourceArr = sourceConf.split(SEPARATOR_COMMA);
                List<Integer> sourceList=new ArrayList();
                for(String source:sourceArr){
                    sourceList.add(Integer.parseInt(source));
                }
                queryEsListParam.setSource(sourceList);
            }

            //通道信息
            String channelConf = pageSourceObject.getString("channel");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,channelConf:{}",channelConf);
            if(!StringUtil.isBlank(channelConf)){
                String[] channelArr = channelConf.split(SEPARATOR_COMMA);
                List<Integer> channelList=new ArrayList();
                for (String channel : channelArr) {
                    channelList.add(Integer.valueOf(channel));
                }
                queryEsListParam.setChannel(channelList);
            }

            //服务类型
            String serviceTypeConf = pageSourceObject.getString("serviceType");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,serviceTypeConf:{}",serviceTypeConf);
            if(!StringUtil.isBlank(serviceTypeConf)){
                String[] serviceTypeArr = serviceTypeConf.split(SEPARATOR_COMMA);
                List<Integer> serviceTypeList=new ArrayList();
                for (String serviceType : serviceTypeArr) {
                    serviceTypeList.add(Integer.valueOf(serviceType));
                }
                queryEsListParam.setServiceType(serviceTypeList);
            }

            //业务类型
            String businessTypeConf = pageSourceObject.getString("businessType");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,businessTypeConf:{}",businessTypeConf);
            if(!StringUtil.isBlank(businessTypeConf)){
                String[] businessTypeArr = businessTypeConf.split(SEPARATOR_COMMA);
                List<Integer> businessTypeList=new ArrayList();
                for (String businessType : businessTypeArr) {
                    businessTypeList.add(Integer.valueOf(businessType));
                }
                queryEsListParam.setBusinessType(businessTypeList);
            }

            //问诊状态
            String diagnoseStatusConf = pageSourceObject.getString("diagnoseStatus");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,diagnoseStatusConf:{}",diagnoseStatusConf);
            if(!StringUtil.isBlank(diagnoseStatusConf)){
                String[] diagnoseStatusArr = diagnoseStatusConf.split(SEPARATOR_COMMA);
                List<Integer> diagnoseStatusList=new ArrayList();
                for (String diagnoseStatus : diagnoseStatusArr) {
                    diagnoseStatusList.add(Integer.valueOf(diagnoseStatus));
                }
                queryEsListParam.setDiagnoseStatus(diagnoseStatusList);
            }

            //取消状态
            String cancelStatusConf = pageSourceObject.getString("cancelStatus");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,cancelStatusConf:{}",cancelStatusConf);
            if(!StringUtil.isBlank(cancelStatusConf)){
                String[] cancelStatusArr = cancelStatusConf.split(SEPARATOR_COMMA);
                List<Integer> cancelStatusList=new ArrayList();
                for (String cancelStatus : cancelStatusArr) {
                    cancelStatusList.add(Integer.valueOf(cancelStatus));
                }
                queryEsListParam.setCancelStatus(cancelStatusList);
            }

            //支付状态
            String payStatusConf = pageSourceObject.getString("payStatus");
            logger.info("PersonalCenteServiceImpl->setDiagListAcceptConfig,payStatusConf:{}",payStatusConf);
            if(!StringUtil.isBlank(payStatusConf)){
                String[] payStatusArr = payStatusConf.split(SEPARATOR_COMMA);
                List<Integer> payStatusList=new ArrayList();
                for (String payStatus : payStatusArr) {
                    payStatusList.add(Integer.valueOf(payStatus));
                }
                queryEsListParam.setPayStatus(payStatusList);
            }
        }catch (Throwable e){
            logger.error("PersonalCenteServiceImpl->setDiagListAcceptConfig,cause error", e);
        }
    }

    @Override
    @JProfiler(jKey = "FC-rpc-PersonalCenteServiceImpl.getSurveyPlanList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SurveyTaskDTO> getSurveyPlanList(SurveyTaskGroupPageQueryParam param) {
        try {
            Pagination<SurveyTaskGroupDTO> pagination = surveyPlanRpcService.queryTaskGroupByPage(param);
            return dealData(pagination, param.getUserPin());
        } catch (Throwable e) {
            logger.error("PersonalCenteServiceImpl#getSurveyPlanList -> has error param:{}", JsonUtil.toJSONString(param), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    private List<SurveyTaskDTO> dealData(Pagination<SurveyTaskGroupDTO> pagination, String userPin) {
        List<SurveyTaskDTO> list = new ArrayList<>();
        if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
            for (SurveyTaskGroupDTO item : pagination.getData()) {
                SurveyTaskDTO surveyTaskDTO = new SurveyTaskDTO();
                BeanUtil.copyProperties(item, surveyTaskDTO);
                // 获取患者脱敏状态
                Boolean res = userPrivacyExportRpc.getUserPrivacy(userPin);
                if (!res) {
                    String maskPatientName = MaskUtil.maskPrivacyName(item.getPatientName());
                    surveyTaskDTO.setPatientName(maskPatientName);
                }
                // 补充医生信息
                DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                doctorDetailClientParam.setDoctorId(item.getDoctorId());
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
                if (doctorBaseInfoClientDTO == null) {
                    logger.warn("PersonalCenteServiceImpl#dealData -> 医生数据查询异常, param={}", JsonUtil.toJSONString(doctorDetailClientParam));
                    String errorMsg = String.format("用户随访列表中存在查不到医生信息的数据, doctorId=%d, logId=%s", doctorDetailClientParam.getDoctorId(), MDC.get(SystemConstant.RX_LOGID));
                    UmpUtil.getInstance().businessAlarm(UmpKeyConstant.QUERYT_DOCTOR_ERROR, System.currentTimeMillis(), errorMsg);
                    continue;
                }
                surveyTaskDTO.setDoctorName(doctorBaseInfoClientDTO.getDocName());
                surveyTaskDTO.setDoctorTitleName(doctorBaseInfoClientDTO.getDoctorTitleName());
                surveyTaskDTO.setDepartmentName(doctorBaseInfoClientDTO.getSecondDepartName());
                // 设置前端展示随访状态、按钮、跳转链接
                buildOtherInfo(item, surveyTaskDTO,userPin);
                // 添加至结果集
                list.add(surveyTaskDTO);
            }
        }
        logger.info("PersonalCenteServiceImpl#dealData -> dealData-result:{}", JsonUtil.toJSONString(list));
        return list;
    }

    private void buildOtherInfo(SurveyTaskGroupDTO originData, SurveyTaskDTO returnData,String userPin) {
        List<String> buttonList = new ArrayList<>(5);
        Map<String, String> extendInfo = new HashMap<>();
        // 进行中
        if (TaskPhaseStatusForPatientEnum.IN_STATUS.getCode().equals(originData.getTaskPhaseStatusForPatient())) {
            buttonList.add(DiagOrderListButtonEnum.ENTER_SERVICE.getCode());
            extendInfo.put("enterServiceUrl", String.format("https://m.healthjd.com/s/followup/taskDetail?&taskGroupId=%s&channel=", originData.getTaskGroupId()));
            returnData.setTaskStatus(SurveyEnumCollection.TaskShowStatus.DOING.getStatus());
        }else if (TaskPhaseStatusForPatientEnum.WAIT_START.getCode().equals(originData.getTaskPhaseStatusForPatient())) {
            buttonList.add(DiagOrderListButtonEnum.ENTER_SERVICE.getCode());
            extendInfo.put("enterServiceUrl", String.format("https://m.healthjd.com/s/followup/taskDetail?&taskGroupId=%s&channel=", originData.getTaskGroupId()));
            returnData.setTaskStatus(SurveyEnumCollection.TaskShowStatus.WAIT_START.getStatus());
        }
        // 已完成
        else {
            // 付费
            if (originData.getSkuId() != null || SurveyEnumCollection.FreeType.NOT_FREE.getStatus().equals(originData.getFreeType())) {
                // 非手动终止
                if (!SurveyEnumCollection.TaskStopStatus.isHandStop(originData.getSurveyStopStatus())) {
                    buttonList.add(DiagOrderListButtonEnum.SERVICE_FEEDBACK.getCode());
                    extendInfo.put("feedBackServiceUrl", "https://pro.m.jd.com/mall/active/3PowYUJwLkBhLhg6WvNpyXWh6iTQ/index.html?babelChannel=ttt1&showhead=no");
                }
                // 诊后报到的0元随访，不允许再次购买
                if (!Objects.equals(originData.getSkuType(), 2)) {
                    buttonList.add(DiagOrderListButtonEnum.ADD_AGAIN.getCode());
                    String url = jumpUrlSelectUtil.selectJumpUrl("survey_spu_detail", "addServiceAgainUrl",userPin);
                    if (StringUtils.isEmpty(url)){
                        extendInfo.put("addServiceAgainUrl", String.format("https://m.healthjd.com/s/followup/mainpage?doctorId=%d&templateId=%d&skuId=%d", originData.getDoctorId(), originData.getTemplatePlanId(), originData.getSkuId()));
                    }else{
                        extendInfo.put("addServiceAgainUrl", String.format(url, originData.getDoctorId(), originData.getTemplatePlanId(), originData.getSkuId()));
                    }
                }
            }
            // 免费
            else {
                buttonList.add(DiagOrderListButtonEnum.ENTER_SERVICE.getCode());
                extendInfo.put("enterServiceUrl", String.format("https://m.healthjd.com/s/followup/taskDetail?&taskGroupId=%s&channel=", originData.getTaskGroupId()));
            }
            // 手动终止
            if (SurveyEnumCollection.TaskStopStatus.isHandStop(originData.getSurveyStopStatus())) {
                returnData.setTaskStatus(SurveyEnumCollection.TaskShowStatus.END_HAND_STOP.getStatus());
            }
            // 非手动终止
            else {
                returnData.setTaskStatus(SurveyEnumCollection.TaskShowStatus.END_SERVICE_DUE.getStatus());
            }
        }
        returnData.setButtonList(buttonList);
        returnData.setExtendInfo(extendInfo);
    }

    private void buildJumpUrl(SurveyTaskGroupDTO o, SurveyTaskDTO surveyTaskDTO) {
        Map<String,String> map=new HashMap<>();
        if (TaskGroupStatusEnum.isEnterService(o.getTaskGroupStatus())){
           String jumpUrl = String.format("https://m.healthjd.com/s/followup/taskDetail?&taskGroupId=%s&channel=", o.getTaskGroupId());
           map.put("enterServiceUrl",jumpUrl);
           surveyTaskDTO.setTaskStatus(SurveyEnumCollection.TaskShowStatus.DOING.getStatus());
        }else{
            //判断是否免费
            if (!Objects.isNull(o.getSkuId()) || SurveyEnumCollection.FreeType.NOT_FREE.getStatus().equals(o.getFreeType())){
                //服务反馈
                if (!SurveyEnumCollection.TaskStopStatus.isHandStop(surveyTaskDTO.getSurveyStopStatus())) {
                     map.put("feedBackServiceUrl", "https://pro.m.jd.com/mall/active/3PowYUJwLkBhLhg6WvNpyXWh6iTQ/index.html?babelChannel=ttt1&showhead=no");
                }
                //进入服务
                String   jumpUrl = String.format("https://m.healthjd.com/s/followup/mainpage?doctorId=%d&templateId=%d&skuId=%d", o.getDoctorId(), o.getTemplatePlanId(), o.getSkuId());
                map.put("addServiceAgainUrl", jumpUrl);

            }else{
                String jumpUrl = String.format("https://m.healthjd.com/s/followup/taskDetail?&taskGroupId=%s&channel=", o.getTaskGroupId());
                map.put("enterServiceUrl",jumpUrl);
            }
            //判断 是否是手动终止
            if (SurveyEnumCollection.TaskStopStatus.isHandStop(o.getSurveyStopStatus())){
                surveyTaskDTO.setTaskStatus(SurveyEnumCollection.TaskShowStatus.END_HAND_STOP.getStatus());
            }else{
                //判断服务是否到期
                if(DateUtil.compareDate(o.getTaskExpectedEndTime(),new Date()) >= 0){//如果服务没到期
                    surveyTaskDTO.setTaskStatus(SurveyEnumCollection.TaskShowStatus.DOING.getStatus());
                }else{
                    surveyTaskDTO.setTaskStatus(SurveyEnumCollection.TaskShowStatus.END_SERVICE_DUE.getStatus());
                }
            }
        }
        surveyTaskDTO.setExtendInfo(map);
    }

    private void buildButtonListInfo(SurveyTaskDTO surveyTaskDTO) {
        List<String> buttonList = new ArrayList<>(10);
        // 如果是随访计划  显示进入服务
        if(TaskGroupStatusEnum.isEnterService(surveyTaskDTO.getTaskGroupStatus())){
            buttonList.add(DiagOrderListButtonEnum.ENTER_SERVICE.getCode());
        }else{
            if (!Objects.isNull(surveyTaskDTO.getSkuId()) || SurveyEnumCollection.FreeType.NOT_FREE.getStatus().equals(surveyTaskDTO.getFreeType())){
                if (!SurveyEnumCollection.TaskStopStatus.isHandStop(surveyTaskDTO.getSurveyStopStatus())) {
                    buttonList.add(DiagOrderListButtonEnum.SERVICE_FEEDBACK.getCode());
                }
                buttonList.add(DiagOrderListButtonEnum.ADD_AGAIN.getCode());
            }else{
                buttonList.add(DiagOrderListButtonEnum.ENTER_SERVICE.getCode());
            }
        }
        surveyTaskDTO.setButtonList(buttonList);
    }

}
