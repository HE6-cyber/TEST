package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Lists;
import com.jd.common.util.StringUtils;
import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.ttl.LogIdTtlRunable;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.SubmitOrderBusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfoDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto.DiagRelationDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 诊后扫码关注医生 医生服务
 * 诊后服务中心【去开药】【问医生】医生列表专用组件
 *
 * @author yangqijie
 */
@Slf4j
@Component("diagAfterScanFollowDoctorsServiceInfo")
public class DiagAfterScanFollowDoctorsServiceInfoUnitImpl implements DoctorListSearchServiceUnit {

    private Logger logger = LogUtil.getLogger(DiagAfterScanFollowDoctorsServiceInfoUnitImpl.class);

    /**
     * 患者export
     */
    @Setter
    @Autowired
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;

    /**
     * 医患订单rpc
     */
    @Setter
    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;

    /**
     * ducc控制
     */
    @Resource
    private DuccUtil duccUtil;

    /**
     * 线程池服务
     */
    @Resource(name = "afterDiagPoolTaskExecutor")
    private ExecutorService executorService;

    /**
     * sku上架状态
     */
    private static final Integer SKU_ON_SELL_STATUS = 8;


    @Override
    @JProfiler(jKey = "doctor_list_frame_diagAfterScanFollowDoctorsServiceInfo_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDTOList, DoctorListSearchSupportDTO doctorListSearchSuppor) {
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl -> buildDoctorListInfo 开始组装扫码医生服务组件信息 start,doctorListSearchSuppor={}", JsonUtil.toJSONString(doctorListSearchSuppor));
        boolean downgrade = this.downgrade();
        if (downgrade) {
            return;
        }
        //如果已经登录,则不为空
        String userPin = doctorListSearchSuppor.getPin();
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl -> buildDoctorListInfo,userPin={}", userPin);
        String tenantType = (String) doctorListSearchSuppor.getParamContext().get("tenantType");
        if(StringUtils.isBlank(tenantType)){
            logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->buildDoctorListInfo,tenantType为空,不进行后续操作");
            return;
        }

        List<DoctorInfoClientDTO> doctorInfoClientDTOS = (List<DoctorInfoClientDTO>)doctorListSearchSuppor.getParamContext().get(DoctorListService.ContextKey.FRAME_DOCTOR_INFO_CLIENTS);
        if(CollectionUtils.isEmpty(doctorInfoClientDTOS)){
            logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->buildDoctorListInfo|获取doctorInfoClientDTOS失败.不进行后续处理");
            return;
        }
        //构建map<DoctorId,DoctorInfoClientDTO>
        Map<Long, DoctorInfoClientDTO> doctorInfoClientDTOMap = doctorInfoClientDTOS.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity()));

        Map<Long, DiagRelationDTO> doctorDiagRelationMap = (Map<Long, DiagRelationDTO>) doctorListSearchSuppor.getParamContext().get("doctorDiagRelationMap");
        if (doctorDiagRelationMap == null || doctorDiagRelationMap.size() <= 0) {
            logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->buildDoctorListInfo,doctorDiagRelationMap数据为空");
            return;
        }

        //获得医生对应的标签,map<DoctorId,标签集合>
        Map<Long, List<String>> doctorServiceInfoListMap = this.getDoctorServiceInfoListMap(userPin, doctorInfoClientDTOMap, doctorDiagRelationMap);
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl -> buildDoctorListInfo start, doctorServiceInfoListMap={}", JsonUtil.toJSONString(doctorServiceInfoListMap));

        //遍历赋值医生按钮信息
        doctorListItemDTOList.forEach(doctorListItemDTO -> {
            Long doctorId = doctorListItemDTO.getDoctorId();
            List<String> doctorServiceInfoList = doctorServiceInfoListMap.getOrDefault(doctorId, new ArrayList<>());
            DoctorServiceInfoDTO serviceInfoDTO = new DoctorServiceInfoDTO();
            serviceInfoDTO.setDoctorServiceInfoList(doctorServiceInfoList);
            doctorListItemDTO.setDoctorServiceInfo(serviceInfoDTO);
        });
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_diagAfterScanFollowDoctorsServiceInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl componentExecute->doctorInfoDtoMap={}", JsonUtil.toJSONString(doctorInfoDtoMap));
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl componentExecute->doctorListSearchSuppor={}", JsonUtil.toJSONString(doctorListSearchSuppor));
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl componentExecute->doctorItemList={}", JsonUtil.toJSONString(doctorItemList));
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl -> componentExecute 开始组装扫码医生服务组件信息 start,doctorListSearchSuppor={}", JsonUtil.toJSONString(doctorListSearchSuppor));
        boolean downgrade = this.downgrade();
        if (downgrade) {
            return;
        }
        //如果已经登录,则不为空
        String userPin = doctorListSearchSuppor.getPin();
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl -> componentExecute,userPin={}", userPin);
        String tenantType = (String) doctorListSearchSuppor.getParamContext().get("tenantType");
        if(StringUtils.isBlank(tenantType)){
            logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->componentExecute,tenantType为空,不进行后续操作");
            return;
        }

        List<DoctorInfoClientDTO> doctorInfoClientDTOS = (List<DoctorInfoClientDTO>)doctorListSearchSuppor.getParamContext().get(DoctorListService.ContextKey.FRAME_DOCTOR_INFO_CLIENTS);
        if(CollectionUtils.isEmpty(doctorInfoClientDTOS)){
            logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->componentExecute|获取doctorInfoClientDTOS失败.不进行后续处理");
            return;
        }
        //构建map<DoctorId,DoctorInfoClientDTO>
        Map<Long, DoctorInfoClientDTO> doctorInfoClientDTOMap = doctorInfoClientDTOS.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity()));

        Map<Long, DiagRelationDTO> doctorDiagRelationMap = (Map<Long, DiagRelationDTO>) doctorListSearchSuppor.getParamContext().get("doctorDiagRelationMap");
        if (doctorDiagRelationMap == null || doctorDiagRelationMap.size() <= 0) {
            logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->componentExecute,doctorDiagRelationMap数据为空");
            return;
        }

        //获得医生对应的标签,map<DoctorId,标签集合>
        Map<Long, List<String>> doctorServiceInfoListMap = this.getDoctorServiceInfoListMap(userPin, doctorInfoClientDTOMap, doctorDiagRelationMap);
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl -> componentExecute start, doctorServiceInfoListMap={}", JsonUtil.toJSONString(doctorServiceInfoListMap));

        //遍历赋值医生按钮信息
        doctorItemList.forEach(doctorListItemDTO -> {
            Long doctorId = doctorListItemDTO.getDoctorId();
            List<String> doctorServiceInfoList = doctorServiceInfoListMap.getOrDefault(doctorId, new ArrayList<>());
            DoctorServiceInfoDTO serviceInfoDTO = new DoctorServiceInfoDTO();
            serviceInfoDTO.setDoctorServiceInfoList(doctorServiceInfoList);
            doctorListItemDTO.setDoctorServiceInfo(serviceInfoDTO);
        });
    }

    /**
     * 是否降级
     *
     * @return
     */
    private boolean downgrade() {
        boolean config = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DEGRADATION_UNIT_SCAN_FOLLOW_DOCTORS_SERVICE_INFO_KEY, false);
        logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->downgrade|获得降级策略:{}", config);
        return config;
    }

    /**
     * 1.未登录的情况
     * 1.1 没有1001订单 则为 未报道
     * 直接展示已经有没有服务
     * 1.2 有1001订单 则为 已报道
     * 1.2.1获得医生pin 和 关系数据中的患者pin，查询相关服务
     * <p>
     * 2.已经登录的情况
     * 2.1 没有1001订单 则为 未报道
     * 直接展示已经有没有服务
     * 2.2 有1001订单 则为 已报道
     * 2.2.1 获得关系中的医生pin 和 当前登录的pin,查询相关服务
     *
     * @return
     */
    private Map<Long, List<String>> getDoctorServiceInfoListMap(String loggedUserPin, Map<Long, DoctorInfoClientDTO> doctorInfoClientDTOMap, Map<Long, DiagRelationDTO> doctorDiagRelationMap) {
        ConcurrentHashMap<Long, List<String>> doctorServiceInfoMap = new ConcurrentHashMap<>();
        List<Future<Void>> futures = new ArrayList<>();

        for (Map.Entry<Long, DiagRelationDTO> entry : doctorDiagRelationMap.entrySet()) {
            Long doctorId = entry.getKey();
            DiagRelationDTO diagRelationDTO = entry.getValue();
            DoctorInfoClientDTO doctorInfoDTO = doctorInfoClientDTOMap.get(doctorId);
            if (doctorInfoDTO == null) {
                logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->getDoctorServiceInfoListMap|异常情况,医生信息不存在:doctorId:{}", doctorId);
                continue;
            }
            //默认使用订单上的userPin
            String userPin = diagRelationDTO.getUserPin();
            if (org.apache.commons.lang3.StringUtils.isNotBlank(loggedUserPin)) {
                //如果已经登录了,就使用登录后的pin
                userPin = loggedUserPin;
            }

            String finalUserPin = userPin;
            CompletableFuture<Void> future = CompletableFuture.runAsync(LogIdTtlRunable.get(() -> {
                List<String> doctorServiceInfo = this.getDoctorServiceInfo(finalUserPin, doctorInfoDTO, diagRelationDTO);
                doctorServiceInfoMap.put(doctorId, doctorServiceInfo);
            }), executorService);
            futures.add(future);
        }

        futures.forEach(o -> {
            try {
                o.get(2, TimeUnit.SECONDS);
            } catch (Exception e) {
                logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->getDoctorServiceInfoListMap,error", e);
            }
        });
        logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->getDoctorServiceInfoListMap, 获得标签结果:{}", JsonUtil.toJSONString(doctorServiceInfoMap));
        return doctorServiceInfoMap;
    }

    /**
     * 获得医生服务信息
     *
     * @param userPin
     * @param doctorInfoDTO
     * @param diagRelationDTO
     * @return
     */
    private List<String> getDoctorServiceInfo(String userPin, DoctorInfoClientDTO doctorInfoDTO, DiagRelationDTO diagRelationDTO) {
        List<String> doctorServiceInfoList = new ArrayList<>();
        if (this.showDiagOnlineServiceInfo(doctorInfoDTO)) {
            log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl -> getDoctorServiceInfo 线上问诊");
            doctorServiceInfoList.add("线上问诊");
        }
        if (this.showApplyPrescribeServiceInfo(doctorInfoDTO)) {
            log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl -> getDoctorServiceInfo 开药门诊");
            doctorServiceInfoList.add("开药门诊");
        }
        if (this.showRehabilitationGuidanceServiceInfo(doctorInfoDTO)) {
            log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl -> getDoctorServiceInfo 康复指导");
            doctorServiceInfoList.add("康复指导");
        }
        return doctorServiceInfoList;
    }

    /**
     * 判断开药门诊服务展示-医生开通开药门诊
     *
     * @param doctorInfoDTO 医生信息
     * @return 判断结果
     */
    private boolean showApplyPrescribeServiceInfo(DoctorInfoClientDTO doctorInfoDTO) {
        List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDTO.getDoctorServiceInfoList().stream()
                .filter(doctorServiceInfo -> (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorServiceInfo.getSceneCode())
                        && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfo.getOnSellStatus()))).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(filterResult)) {
            return true;
        }
        log.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->showApplyPrescribeServiceInfo->result is false");
        return false;
    }


    /**
     * 线上问诊 需要的sku服务
     */
    private static final Set<String> DIAG_ONLINE_SKU = new HashSet<>();

    static {
        DIAG_ONLINE_SKU.add("1_0_diagFurtherConsult");
        DIAG_ONLINE_SKU.add("1_0_basic");
        DIAG_ONLINE_SKU.add("3_3_basic");
        DIAG_ONLINE_SKU.add("1_8_privateDoctor");
        DIAG_ONLINE_SKU.add("2_3_basic");
        DIAG_ONLINE_SKU.add("4_19_basic");
        DIAG_ONLINE_SKU.add("1_3_healthAdvice");
        DIAG_ONLINE_SKU.add("1_13_basic");
    }

    /**
     * 【线上问诊】医生开通【便捷复诊、图文问诊、电话问诊、私人医生、视频问诊、门诊加号、健康管理(健康咨询)、专家团队】任意服务，则展示此入口
     * <p>
     * https://cf.jd.com/pages/viewpage.action?pageId=1064906728
     * <p>
     * 便捷复诊诊中:1_0_diagFurtherConsult
     * 图文问诊:1_0_basic
     * 电话问诊:3_3_basic
     * 私人医生:1_8_privateDoctor
     * 视频问诊:2_3_basic
     * 门诊加号:4_19_basic
     * 健康管理:1_3_healthAdvice
     * 专家团队:1_13_basic
     *
     * @param doctorInfoDTO
     * @return
     */
    private boolean showDiagOnlineServiceInfo(DoctorInfoClientDTO doctorInfoDTO) {
        List<DoctorServiceInfoClientDTO> doctorServiceInfoList = doctorInfoDTO.getDoctorServiceInfoList();
        Set<String> serviceInfoSet = doctorServiceInfoList.stream()
                .filter(o -> SKU_ON_SELL_STATUS.equals(o.getOnSellStatus()))
                .map(o -> o.getServiceTypeId() + "_" + o.getBusinessTypeId() + "_" + o.getSceneCode())
                .collect(Collectors.toSet());
        //取交集,如果有保留说明有服务
        Collection<String> intersection = CollectionUtils.intersection(serviceInfoSet, DIAG_ONLINE_SKU);
        if (intersection.size() > 0) {
            logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->showDiagOnlineServiceInfo|intersection:{}", JsonUtil.toJSONString(intersection));
            return true;
        }

        return false;
    }


    /**
     * 【康复指导】医生开通"付费"【随访服务】，则展示此入口
     *
     * @param doctorInfoDTO
     * @return
     */
    private boolean showRehabilitationGuidanceServiceInfo(DoctorInfoClientDTO doctorInfoDTO) {
        List<DoctorServiceInfoClientDTO> doctorServiceInfoList = doctorInfoDTO.getDoctorServiceInfoList();
        //"4_23": "随访服务"
        // commonZero 免费服务,其他都是付费的
        Set<DoctorServiceInfoClientDTO> serviceInfoClientDTOS = doctorServiceInfoList.stream()
                .filter(o -> SKU_ON_SELL_STATUS.equals(o.getOnSellStatus()))
                .filter(o -> Integer.valueOf(4).equals(o.getServiceTypeId()))
                .filter(o -> Integer.valueOf(23).equals(o.getBusinessTypeId()))
                .filter(o -> !"commonZero".equals(o.getSceneCode()))
                .collect(Collectors.toSet());
        if (serviceInfoClientDTOS.size() > 0) {
            logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->showRehabilitationGuidanceServiceInfo|医生具备付费随访服务:{}", JsonUtil.toJSONString(serviceInfoClientDTOS));
            return true;
        }
        return false;
    }

    /**
     * (未报到)【开药门诊】医生开通【开药门诊/0元开药-有处方权】服务，则展示此入口
     * (已报到)【开药门诊】医生开通【开药门诊/0元开药(有开放权)且患者首单】服务且报到的pid未删除，则展示此入口
     * <p>
     * 0元开药-有处方权,通过医生有处方权来判断
     *
     * @param userPin
     * @param doctorInfoDTO
     * @param diagRelationDTO
     * @return
     */
    private boolean showDrugServiceInfo(String userPin, DoctorInfoClientDTO doctorInfoDTO, DiagRelationDTO diagRelationDTO) {
        if (DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(diagRelationDTO.getDiagType())) {

            //0元开药-有处方权
            Integer operationalOpenRxStatus = doctorInfoDTO.getOperationalOpenRxStatus();
            if (operationalOpenRxStatus == null || operationalOpenRxStatus != 1) {
                //如果没有开方权限,不展示
                return false;
            }

            //已经报道的
            //有开药门诊
            boolean hasKymzOrhaveNotDrugOrder = false;

            //是否开药门诊
            boolean hasKymz = doctorInfoDTO.getDoctorServiceInfoList().stream()
                    .filter(o -> SKU_ON_SELL_STATUS.equals(o.getOnSellStatus()))
                    .filter(o -> Integer.valueOf(1).equals(o.getServiceTypeId()))
                    .filter(o -> Integer.valueOf(0).equals(o.getBusinessTypeId()))
                    .filter(o -> "applyPrescribe".equals(o.getSceneCode()))
                    .collect(Collectors.toSet())
                    .size() == 1;

            if (hasKymz) {
                hasKymzOrhaveNotDrugOrder = true;
            } else {
                //只有当没有开药门诊的时候再次查询,减少接口查询
                boolean existDrugOrder = this.existDrugOrder(userPin, doctorInfoDTO.getDocId());
                //不存在开药订单
                if (!existDrugOrder) {
                    hasKymzOrhaveNotDrugOrder = true;
                }
            }

            Long patientId = diagRelationDTO.getPatientId();
            String tenantType = diagRelationDTO.getTenantType();

            //有开门诊或者是患者和医生的首单
            if (hasKymzOrhaveNotDrugOrder) {
                PatientInfoParam patientInfoParam = new PatientInfoParam();
                patientInfoParam.setPatientId(patientId);
                patientInfoParam.setTenantId(Objects.equals(tenantType, "JD8888") ? "8888" : tenantType);
                patientInfoParam.setUserPin(userPin);
                PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
                if (patientInfo != null) {
                    logger.info("DiagAfterScanFollowDoctorsServiceInfoUnitImpl->showDrugServiceInfo|患者信息存在.patientInfoParam:{}", JsonUtil.toJSONString(patientInfoParam));
                    return true;
                }
            }

            return false;
        } else {
            //有开药门诊
            boolean hasKymz = doctorInfoDTO.getDoctorServiceInfoList().stream()
                    .filter(o -> SKU_ON_SELL_STATUS.equals(o.getOnSellStatus()))
                    .filter(o -> o.getServiceTypeId() == 1)
                    .filter(o -> o.getBusinessTypeId() == 0)
                    .filter(o -> "applyPrescribe".equals(o.getSceneCode()))
                    .collect(Collectors.toSet())
                    .size() == 1;
            if (hasKymz) {
                return true;
            }
            //0元开药-有处方权
            Integer operationalOpenRxStatus = doctorInfoDTO.getOperationalOpenRxStatus();
            if (operationalOpenRxStatus != null && operationalOpenRxStatus == 1) {
                return true;
            }
            return false;
        }
    }

    /**
     * 患者是否存在 没有0元开药订单
     *
     * @param userPin
     * @return
     */
    private boolean existDrugOrder(String userPin, Long doctorId) {
        //付费开药门诊：294
        //0元开药门诊：388
        Map<String, Object> extra = new HashMap<>();
        extra.put("businessSceneList", Lists.newArrayList(294, 388));
        QueryDoctorPatientDiagParam queryDoctorPatientDiagParam = new QueryDoctorPatientDiagParam();
        //2 下过的问诊单
        queryDoctorPatientDiagParam.setType(4);
        queryDoctorPatientDiagParam.setUserPin(userPin);
        queryDoctorPatientDiagParam.setDoctorId(doctorId);
        queryDoctorPatientDiagParam.setExtraParams(extra);
        List<Map<String, Object>> maps = doctorPatientExportRpc.queryDiagInfoList(queryDoctorPatientDiagParam);
        if (CollectionUtils.isNotEmpty(maps)) {
            return true;
        }
        return false;
    }

}
