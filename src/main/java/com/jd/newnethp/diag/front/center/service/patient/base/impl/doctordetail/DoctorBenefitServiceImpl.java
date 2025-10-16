package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.jd.fastjson.JSONObject;
import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.b2c.commoncenter.safelog.Logger;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.common.exchange.rpc.DiagMultipleQueryRpc;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeTransformationEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceButtonDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemDiagInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.url.VirtualUserCommomExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component("doctorBenefit")
public class DoctorBenefitServiceImpl implements DoctorDetailServiceUnit {
    /**
     * 查询用户权益
     */
    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Resource
    private DuccUtil duccUtil;
    /**
     * 健管侧查询问诊单
     */
    @Resource
    private RightItemDiagInfoExportServiceRpc rightItemDiagInfoExportServiceRpc;
    /**
     * 查询权益医生
     */
    @Resource
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;
    /**
     * 查询进行中问诊单
     */
    @Resource
    private DiagMultipleQueryRpc diagMultipleQueryRpc;
    @Resource
    private VirtualUserCommomExportRpc virtualUserCommomExportRpc;

    private static final Integer BOUND = 1;//医生已绑定的标识 0/1

    private static final String BENEFIT_DOCTOR = "benefit_doctor";//benefit_service中已绑定医生的key
    private static final String BENEFIT_NODOCTOR = "benefit_nodoctor";//未绑定医生的key
    private static final String IM = "im";
    private static final String PHONE = "phone";
    private static final String VIDEO = "video";
    private static final String DAIG = "diag";
    private static final String OLD = "_old";
    private static final String BENEFIT_SERVICE = "{\n" +
            "  \"im\": {\n" +
            "    \"text\": \"去咨询\",\n" +
            "    \"url\": \"https://im.healthjd.com/im/?diagId=${platformDiagId}\"\n" +
            "  },\n" +
            "  \"phone\": {\n" +
            "    \"text\": \"去咨询\",\n" +
            "    \"url\": \"https://m.healthjd.com/s/phoneInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}&beneficialId=${beneficialId}\"\n" +
            "  },\n" +
            "  \"video\": {\n" +
            "    \"text\": \"去咨询\",\n" +
            "    \"url\": \"https://m.healthjd.com/s/videoInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=${serviceTypeId}&beneficialId=${beneficialId}\"\n" +
            "  },\n" +
            "  \"diag\": {\n" +
            "    \"text\": \"去咨询\",\n" +
            "    \"url\": \"https://m.healthjd.com/s/preInquiry?id=${doctorId}&noClear=true&serviceTypeId=${serviceTypeId}&skuId=${skuId}&sourceId=1&businessScene=101&beneficialId=${beneficialId}&imageText=long\"\n" +
            "  },\n" +
            "  \"phone_old\": {\n" +
            "    \"text\": \"去咨询\",\n" +
            "    \"url\": \"https://m.healthjd.com/s/phoneInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=3\"\n" +
            "  },\n" +
            "  \"video_old\": {\n" +
            "    \"text\": \"去咨询\",\n" +
            "    \"url\": \"https://m.healthjd.com/s/videoInquiryNew?id=${doctorId}&sourceId=1&skuId=${skuId}&serviceTypeId=2\"\n" +
            "  },\n" +
            "  \"diag_old\": {\n" +
            "    \"text\": \"去咨询\",\n" +
            "    \"url\": \"https://m.healthjd.com/s/preInquiry?id=${doctorId}&noClear=true&serviceTypeId=1&skuId=${skuId}&sourceId=1\"\n" +
            "  }\n" +
            "}";
    private static final String BENEFIT_SERVICE_OLD = "{\n" +
            "  \"benefit_doctor\": {\n" +
            "    \"text\": \"问医生\",\n" +
            "    \"url\": \"https://im.healthjd.com/im/?diagId=${diagOrderId}&hy_entry=HistoryInquiries_Card\"\n" +
            "  },\n" +
            "  \"benefit_nodoctor\": {\n" +
            "    \"text\": \"去咨询\",\n" +
            "    \"url\": \"https://m.healthjd.com/s/preInquiry?id=${doctorId}&noClear=true&serviceTypeId=${serviceTypeId}&skuId=${skuId}&sourceId=1&businessScene=101&beneficialId=${beneficialId}&imageText=long\"\n" +
            "  }\n" +
            "}";
    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorBenefit", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        //查看用户是否已有该权益下的问诊单 userpin、服务包id，如果有，跳转到im页,否则，查看该服务是否为图文问诊，如果为图文问诊，跳预问诊页，电话视频问诊则跳排班选择页
        Boolean changTuWenSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.CHANG_TU_WEN_SWITCH,true);
        if(changTuWenSwitch){
            oldBuildDoctorDetailInfo(doctorDetail,doctorDetailResponse, doctorDetailConfigModule, queryDoctorDetailParam);
            return;
        }
        Long benefitId = queryDoctorDetailParam.getBenefitId();//权益id
        HashMap map = new HashMap<>();
        try {
            //根据权益id查权益详情
            UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(queryDoctorDetailParam.getPin(),benefitId);
            log.info("doctor_detail_frame_doctorBenefit->run,userBeneficialDTO={}",userBeneficialDTO);
            if(ObjectUtils.isEmpty(userBeneficialDTO)||ObjectUtils.isEmpty(userBeneficialDTO.getServicePackageRecordId())||ObjectUtils.isEmpty(UserBeneficialUtil.getDiagType(userBeneficialDTO))){
                log.error("doctor_detail_frame_doctorBenefit -> 根据权益id查询权益详情时出错!");
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("根据权益id查询权益详情时出错，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                return;
            }
            Integer diagType = UserBeneficialUtil.getDiagType(userBeneficialDTO);
            if(ObjectUtils.isEmpty(diagType)){
                log.error("doctor_detail_frame_doctorBenefit -> 权益详情中没有问诊单类型!");
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("权益详情中没有问诊单类型，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                return;
            }
            DiagTypeTransformationEnum diagTypeTransformationEnum= DiagTypeTransformationEnum.fromType(diagType);
            if(ObjectUtils.isEmpty(diagTypeTransformationEnum)){
                log.error("doctor_detail_frame_doctorBenefit -> 权益详情中的问诊单类型不在枚举类中！");
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("权益详情中的问诊单类型不在枚举类中，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                return;
            }
            Integer serviceType = diagTypeTransformationEnum.getServiceType();
            DoctorServiceButtonDTO doctorServiceButtonDTO = new DoctorServiceButtonDTO();
            //获取ducc配置
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.BENEFIT_SERVICE, BENEFIT_SERVICE);
            JSONObject configJson = JSONObject.parseObject(stringConfig);
            //查询进行中的问诊单
            DiagInfoDTO diagInfoDTO = aysnQueryMultipleOrderRpc(userBeneficialDTO,queryDoctorDetailParam);
            if(!ObjectUtils.isEmpty(diagInfoDTO)){
                //有进行中的问诊单，跳转IM页
                Boolean haveOrder = Boolean.TRUE;
                JSONObject keyObject = configJson.getJSONObject(IM);
                String text = keyObject.getString("text");
                String url = keyObject.getString("url");
                url = FrontParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONString(diagInfoDTO));;//跳转到im页
                log.info("doctorServiceButtonDTO| text={},url={}",text,url);
                if(!ObjectUtils.isEmpty(text) && !ObjectUtils.isEmpty(url)) {
                    doctorServiceButtonDTO.setText(text);
                    List<String> urlStringList = new ArrayList<>();
                    urlStringList.add(url);
                    Map<String,String> stringMap = virtualUserCommomExportRpc.urlChangeDomain(queryDoctorDetailParam.getPin(), urlStringList);
                    String newUrl = stringMap.get(url);
                    if(StringUtil.isNotBlank(newUrl)){
                        url = newUrl;
                    }
                    if(userBeneficialDTO.getBeneficialProvider() == 217){
                        url = url.replace("/im/","/chat/inquiry/");
                    }
                    doctorServiceButtonDTO.setUrl(url);
                    doctorServiceButtonDTO.setHaveOrder(haveOrder);
                    log.info("doctorServiceButtonDTO| text={},url={},haveOrder={}", text, url, haveOrder);
                    doctorDetailResponse.setDoctorServiceButtonDTO(doctorServiceButtonDTO);
                    return;
                }
            }
            //没有进行中的问诊单 跳转预问诊页或排班选择页，首先验证医生sku
            if(!verifySku(benefitId,queryDoctorDetailParam,doctorDetail,map)){
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("当前医生没有该服务包下的服务，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                return;
            }
            if(ObjectUtils.isEmpty(map)){
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("服务包支持多医生主页按钮异常，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                return;
            }
            doctorServiceButtonDTO = buttonSetWithoutOrder(userBeneficialDTO,map,serviceType,configJson,queryDoctorDetailParam);
            if(!ObjectUtils.isEmpty(doctorServiceButtonDTO)){
                doctorDetailResponse.setDoctorServiceButtonDTO(doctorServiceButtonDTO);
            }
        }catch (Exception e){
            log.error("doctor_detail_frame_doctorBenefit -> 根据权益id查询权益详情时出错!",e);
        }
    }

    //降级方案：超时100ms则按照无进行中问诊单处理
    private DiagInfoDTO aysnQueryMultipleOrderRpc(UserBeneficialDTO userBeneficialDTO,QueryDoctorDetailParam queryDoctorDetailParam){
        Future<DiagInfoDTO> future = queryMultipleOrderRpc(userBeneficialDTO,queryDoctorDetailParam,MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID));
        try {
            //超时时间
            Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.BENEFIT_DOCTOR_DETAIL_RPC_TIMEOUT_CONFIG, 100);
            DiagInfoDTO diagInfoDTO = future.get(timeout,TimeUnit.MILLISECONDS);
            log.info("DoctorBenefitServiceImpl.aysnQueryMultipleOrderRpc,diagInfoDTO={}",diagInfoDTO);
            return diagInfoDTO;
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("服务包支持多医生主页查进行中订单超时！，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
            log.error("DoctorBenefitServiceImpl.aysnQueryMultipleOrderRpc,查进行中订单超时！");
            return null;
        }

    }

    @Async("threadPoolTaskExecutor")
    private Future<DiagInfoDTO> queryMultipleOrderRpc(UserBeneficialDTO userBeneficialDTO,QueryDoctorDetailParam queryDoctorDetailParam, String logId, String traceId) {
        try{
            //设置logId traceId
            LogSDKUtil.setTraceId(logId, traceId);
            DiagInfoDTO diagInfoDTO = queryMultipleOrderRpc(userBeneficialDTO, queryDoctorDetailParam);
            return new AsyncResult<>(diagInfoDTO);
        }catch (Exception e){
            log.error("DoctorBenefitServiceImpl#queryMultipleOrderRpc -> 执行异常", e);
            return new AsyncResult<>(null);
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }

    private DiagInfoDTO queryMultipleOrderRpc(UserBeneficialDTO userBeneficialDTO,QueryDoctorDetailParam queryDoctorDetailParam){
        DiagQueryParam diagQueryParam = new DiagQueryParam();
        HashMap<String,Object> map = new HashMap<>();
        map.put("servicePackageRecordId",userBeneficialDTO.getServicePackageRecordId());
        map.put("doctorId",queryDoctorDetailParam.getDoctorId());
        diagQueryParam.setExtParams(map);
        diagQueryParam.setUserPin(queryDoctorDetailParam.getPin());
        if(ObjectUtils.isEmpty(UserBeneficialUtil.getDiagType(userBeneficialDTO))){
            log.error("doctor_detail_frame_doctorBenefit -> 权益信息中没有问诊类型！");
            return null;
        }
        diagQueryParam.setDiagTypes(new ArrayList<>(Arrays.asList(UserBeneficialUtil.getDiagType(userBeneficialDTO))));
        diagQueryParam.setTenantType(queryDoctorDetailParam.getTenantId());
        try {
            DiagInfoDTO diagInfoDTO = diagMultipleQueryRpc.getNewDiagInfo(diagQueryParam,"queryUnderwayDiagIdByBeneficialPackageId");
            log.info("DoctorBenefitServiceImpl.queryMultipleOrderRpc diagInfoDTO={}",JsonUtil.toJSONString(diagInfoDTO));
            return diagInfoDTO;
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("服务包支持多医生根据服务包查进行中的问诊单时出错！，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
            log.error("doctor_detail_frame_doctorBenefit -> 根据服务包查进行中的问诊单时出错！",e);
            return null;
        }
    }

    //无进行中订单时的按钮
    private DoctorServiceButtonDTO buttonSetWithoutOrder(UserBeneficialDTO userBeneficialDTO,HashMap map,Integer serviceType,JSONObject configJson, QueryDoctorDetailParam queryDoctorDetailParam){
        DoctorServiceButtonDTO doctorServiceButtonDTO = new DoctorServiceButtonDTO();//权益id查医生池
        //如果没有查到医生对应的服务skuId,则不露出按钮
        if(ObjectUtils.isEmpty(map)){
            return null;
        }
        //服务包、患者id查问诊单
        String text = "";
        String url = "";
        Boolean haveOrder = Boolean.FALSE;//没有进行中的问诊单
        if(ServiceTypeEnum.PHONE.getId().equals(serviceType)){
            JSONObject keyObject = configJson.getJSONObject(PHONE+getOld(userBeneficialDTO));
            text = keyObject.getString("text");
            url = keyObject.getString("url");
            url = FrontParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONString(map));
        }else if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceType)){
            JSONObject keyObject = configJson.getJSONObject(DAIG+getOld(userBeneficialDTO));
            text = keyObject.getString("text");
            url = keyObject.getString("url");
            url = FrontParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONString(map));
        }else if(ServiceTypeEnum.VIDEO.getId().equals(serviceType)){
            JSONObject keyObject = configJson.getJSONObject(VIDEO+getOld(userBeneficialDTO));
            text = keyObject.getString("text");
            url = keyObject.getString("url");
            url = FrontParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONString(map));
        }
        List<String> urlStringList = new ArrayList<>();
        urlStringList.add(url);
        Map<String,String> stringMap = virtualUserCommomExportRpc.urlChangeDomain(queryDoctorDetailParam.getPin(), urlStringList);
        String newUrl = stringMap.get(url);
        if(StringUtil.isNotBlank(newUrl)){
            url = newUrl;
        }
        if(!ObjectUtils.isEmpty(text) && !ObjectUtils.isEmpty(url)){
            doctorServiceButtonDTO.setText(text);
            doctorServiceButtonDTO.setUrl(url);
            doctorServiceButtonDTO.setHaveOrder(haveOrder);
            log.info("doctorServiceButtonDTO| text={},url={},haveOrder={}",text,url,haveOrder);
        }else {
            //如果链接或文案不存在，则不露出按钮
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("服务包支持多医生主页按钮异常，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
            return null;
        }
        return doctorServiceButtonDTO;
    }

    private String getOld(UserBeneficialDTO userBeneficialDTO) {
        String a= "";
        if (!UserBeneficialUtil.validateUserBeneficial(userBeneficialDTO)){
            a = OLD;
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("当前用户没有该权益包下权益，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
        }
        return a;
    }

    //校验医生sku是否是本权益的sku
    private Boolean verifySku(Long benefitId,QueryDoctorDetailParam queryDoctorDetailParam,DoctorInfoDetailClientDTO doctorDetail,HashMap map){
        List<EquityCategoryDoctorDTO> equityCategoryDoctorDTOS = rightItemRecordServiceRpc.getItemDoctorInfo(benefitId);
        //如果医生服务列表不为空，创建医生服务字典serviceMap {doctorId：skuId}
        Long doctorId = queryDoctorDetailParam.getDoctorId();
        //从入参得到医生服务列表
        List<DoctorServiceInfoClientDTO> serviceList = doctorDetail.getDoctorServiceInfoClientDTO();
        //如果医生服务列表不为空，创建字典serviceMap {skuId：serviceType}
        if (!ObjectUtils.isEmpty(serviceList)) {
            Map<Long, Integer> serviceMap = new HashMap<>();
            for (DoctorServiceInfoClientDTO service : serviceList) {
                serviceMap.put(service.getSkuId(), service.getServiceTypeId());
            }
            if (!ObjectUtils.isEmpty(equityCategoryDoctorDTOS)) {
                for (EquityCategoryDoctorDTO equityCategoryDoctorDTO : equityCategoryDoctorDTOS) {
                    Long skuId = equityCategoryDoctorDTO.getSkuId();//医生池中的医生的权益id
                    if (!ObjectUtils.isEmpty(serviceMap)&&!ObjectUtils.isEmpty(serviceMap.get(skuId))) {//医生权益id与医生池中的权益id做匹配
                        map.put("doctorId", doctorId);
                        map.put("skuId", skuId);
                        map.put("serviceTypeId", serviceMap.get(skuId));
                        map.put("beneficialId", benefitId);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @JProfiler(jKey = "doctor_detail_frame_doctorBenefit_oldBuildDoctorDetailInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    private void oldBuildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        if (queryDoctorDetailParam.getBenefitId() == null || StringUtil.isEmpty(queryDoctorDetailParam.getPin())){
            return;
        }
        //长图文服务设置DoctorServiceButtonDTO
        DoctorServiceButtonDTO doctorServiceButtonDTO = new DoctorServiceButtonDTO();
        Long benefitId = queryDoctorDetailParam.getBenefitId();//权益id
        //权益详情是否存在，权益是否绑医生判断是否存在
        String usrPin = queryDoctorDetailParam.getPin();
        UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(usrPin, benefitId);
        Boolean is_Benefit = Boolean.TRUE;
        if (Objects.isNull(userBeneficialDTO) || Objects.isNull(userBeneficialDTO.getRelationFlag())) {
            is_Benefit = Boolean.FALSE;
        }
        if (is_Benefit) {
            Integer relationFlag = userBeneficialDTO.getRelationFlag();
            String duccKey = "";//ducc配置键值
            String text = "";
            String url = "";
            Map<String, String> map = new HashMap<>();//替换字典
            //获取ducc配置
            String stringConfig = BENEFIT_SERVICE_OLD;
            JSONObject configJson = JSONObject.parseObject(stringConfig);
            //权益查是否绑医生
            Boolean is_Doctor = BOUND.equals(relationFlag);
            if (is_Doctor) {
                //权益绑定医生，权益id查问诊单
                duccKey = BENEFIT_DOCTOR;
                JSONObject keyObject = configJson.getJSONObject(duccKey);
                if (keyObject != null) {
                    text = keyObject.getString("text");
                    url = keyObject.getString("url");
                    //权益id与用户pin查问诊单
                    try {
                        com.jd.health.management.platform.employee.export.dto.DiagInfoDTO diagInfoDTO = rightItemDiagInfoExportServiceRpc.queryLastDiagInfoByBeneficialId(usrPin,benefitId);
                        url = FrontParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONString(diagInfoDTO));
                    }catch (Exception e){
                        log.error("doctor_detail_frame_oldDoctorBenefit -> 根据权益项ID和用户pin查询问诊单信息异常！",e);
                    }
                }
            } else {
                //权益未绑定医生
                duccKey = BENEFIT_NODOCTOR;
                JSONObject keyObject = configJson.getJSONObject(duccKey);
                if (keyObject != null) {
                    text = keyObject.getString("text");
                    url = keyObject.getString("url");
                    //从入参得到医生服务列表
                    List<DoctorServiceInfoClientDTO> serviceList = doctorDetail.getDoctorServiceInfoClientDTO();
                    //权益id查医生池
                    List<EquityCategoryDoctorDTO> equityCategoryDoctorDTOS = rightItemRecordServiceRpc.getItemDoctorInfo(benefitId);
                    //如果医生服务列表不为空，创建医生服务字典serviceMap
                    if (serviceList != null) {
                        Map<String, String> serviceMap = new HashMap<>();//医生服务字典{skuId：serviceType}
                        for (DoctorServiceInfoClientDTO service : serviceList) {
                            serviceMap.put(service.getSkuId().toString(), service.getServiceType().toString());
                        }
                        Boolean is_doctorPool = null != equityCategoryDoctorDTOS;//医生池不为空
                        if (is_doctorPool) {
                            //遍历医生池
                            for (EquityCategoryDoctorDTO equityCategoryDoctorDTO : equityCategoryDoctorDTOS) {
                                String skuId = equityCategoryDoctorDTO.getSkuId().toString();//医生池中的医生的权益id
                                if (null != serviceMap.get(skuId)) {//医生权益id与医生池中的权益id做匹配
                                    String doctorId = queryDoctorDetailParam.getDoctorId().toString();//获取医生id
                                    map.put("doctorId", doctorId);
                                    map.put("skuId", skuId);
                                    map.put("serviceTypeId", serviceMap.get(skuId));
                                    map.put("beneficialId", benefitId.toString());
                                    url = FrontParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONString(map));
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            doctorServiceButtonDTO.setText(text);
            doctorServiceButtonDTO.setUrl(url);
            doctorDetailResponse.setDoctorServiceButtonDTO(doctorServiceButtonDTO);
            log.info("doctorServiceButtonDTO| text={},url={}",text,url);
        }
    }

}