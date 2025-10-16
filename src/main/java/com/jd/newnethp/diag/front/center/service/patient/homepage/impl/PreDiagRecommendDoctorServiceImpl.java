package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchPostUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DoctorQuickRecommend;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DoctorQuickRecommendDoctorInfo;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DoctorQuickRecommendResult;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.IMRecommendDoctorListItem;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * 预问诊优选医生逻辑
 *
 * @author pengdeman
 */
@Slf4j
@Service("preDiagRecommendDoctor")
public class PreDiagRecommendDoctorServiceImpl implements FloorElementService {

    /**
     * 预问诊推荐医生泛化调用ID
     */
    private static final String PREDIAG_DOCTOR_RECOMMEND_GENERIC_ID = "24";

    /**
     * 推荐医生可开方状态
     */
    private static final Integer OPERATIONAL_OPEN_RX = 1;

    /**
     * 泛化服务
     */
    @Autowired
    private GenericService genericService;

    /**
     * 搜索医生服务
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * bean静态对象帮助类
     */
    @Autowired
    private ApplicationContextHelper applicationContextHelper;

    /**
     * ducc
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 灰度接口
     */
    @Autowired
    private GrayscaleService grayscaleService;

    @Resource
    private IntentIdentificationExportRpc intentIdentificationExportRpc;

    @Autowired
    private DoctorListService doctorListService;

    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;


    @Override
    @SentinelResource(value = "preDiagRecommendDoctor", defaultFallback = "defaultFallback", exceptionsToIgnore = {Throwable.class})
    @JProfiler(jKey = "newnethp-diag-front-center.PreDiagRecommendDoctorServiceImpl.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        //预问诊优选医生参数校验
        if (!this.requestParamCheck(map)) {
            return null;
        }

        // 泛化调用推荐接口
        List<DoctorQuickRecommend> recommendDoctors = this.genericCallRecommendDoctor(map);
        log.info("PreDiagRecommendDoctorServiceImpl--> getGenericResult:[{}]", JsonUtil.toJSONString(recommendDoctors));
        //[null, null, null, null] ai可能会返回这种结果
        recommendDoctors=Optional.ofNullable(recommendDoctors).orElse(Collections.emptyList()).stream().filter(Objects::nonNull).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(recommendDoctors)) {
            return null;
        }
        //增加测试医生,方便测试
        String testDocId=duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.DOCTOR_TEST_ID_LIST);
        if(StringUtil.isNotEmpty(testDocId)){
            List<DoctorQuickRecommendDoctorInfo> commonList=recommendDoctors.get(0).getResult();
            if(CollectionUtil.isNotEmpty(commonList)){
                DoctorQuickRecommendDoctorInfo firstDoc= commonList.get(0);
                commonList.addAll(0, Arrays.stream(testDocId.split(FrontConstant.SYMBAL_COMMA)).map(item->{
                    DoctorQuickRecommendDoctorInfo docDto=new DoctorQuickRecommendDoctorInfo();
                    docDto.setDoctorId(Long.valueOf(item));
                    docDto.setTraceId(firstDoc.getTraceId());
                    return docDto;
                }).collect(Collectors.toList()));
            }
        }
        //结果返回对象
        List<DoctorQuickRecommendResult> doctorQuickRecommendResultList = new ArrayList<>();
        //获取返回结果里的去重后的dockerId
        Set<Long> doctorIdSet = Sets.newHashSet();
        List<DoctorListItemDTO> doctorListItemList = Lists.newLinkedList();
        String traceId = null;
        for (DoctorQuickRecommend doctorQuickRecommend: recommendDoctors) {
            if (Objects.isNull(doctorQuickRecommend)) {
                continue;
            }
            List<DoctorQuickRecommendDoctorInfo> doctorQuickList = doctorQuickRecommend.getResult();
            if (CollectionUtils.isEmpty(doctorQuickList)) {
                continue;
            }
            Set<Long> longSet = doctorQuickList.stream().map(DoctorQuickRecommendDoctorInfo::getDoctorId).collect(Collectors.toSet());
            doctorIdSet.addAll(longSet);
            if (StringUtil.isNotBlank(doctorQuickRecommend.getTraceId()) && StringUtil.isBlank(traceId)) {
                traceId = doctorQuickRecommend.getTraceId();
            }
        }
        //调用批量查询医生接口
        List<DoctorInfoClientDTO> doctorInfoList = doctorSearchRpc.queryDoctorInfoByIdList(Lists.newArrayList(doctorIdSet), TenantTypeEnum.JD_JD.getCode());
        log.info("PreDiagRecommendDoctorServiceImpl-->getElement doctorInfoList:{}", JsonUtil.toJSONString(doctorInfoList));
        if (CollectionUtil.isEmpty(doctorInfoList)) {
            return null;
        }

        String userPin = Objects.isNull(map.get(FrontConstant.GW_PARAM_PIN)) ? null : map.get(FrontConstant.GW_PARAM_PIN).toString();
        DoctorListSearchSupportDTO doctorListSearchSupport = new DoctorListSearchSupportDTO();
        doctorListSearchSupport.setPin(userPin);
        doctorListSearchSupport.putParamContextObject(DoctorCompConstants.PARAM_USER_LAT,map.get("lat"));
        doctorListSearchSupport.putParamContextObject(DoctorCompConstants.PARAM_USER_LNG,map.get("lon"));
        //医生属性实体map转换,这个地方有问题,因为 doctorInfoList 里面有 scenCode 但是  DoctorInfoDTO 这个没有sceneCode,最坑的是这个包竟然没人维护了
        Map<Long, DoctorInfoDTO> doctorInfoDTOMap = this.covertDoctorInfoDtoToMap(doctorInfoList, doctorListItemList);
        //调用组件，构建医生信息
        this.buildDoctorList(doctorInfoDTOMap, doctorListItemList, doctorListSearchSupport, doctorInfoList);

        if (CollectionUtil.isEmpty(doctorListItemList)) {
            return null;
        }

        for (DoctorQuickRecommend doctorQuickRecommend: recommendDoctors) {
            if (Objects.isNull(doctorQuickRecommend)) {
                continue;
            }
            //单个标签返回对象
            DoctorQuickRecommendResult doctorQuickRecommendResult = new DoctorQuickRecommendResult();
            //单个标签推荐医生列表-不改变列表顺序
            List<IMRecommendDoctorListItem> imRecommendDoctorListItemList = Lists.newLinkedList();
            doctorQuickRecommendResult.setCode(doctorQuickRecommend.getCode());
            doctorQuickRecommendResult.setTraceId(doctorQuickRecommend.getTraceId());
            doctorQuickRecommendResult.setName(doctorQuickRecommend.getName());
            doctorQuickRecommendResult.setAbRule(doctorQuickRecommend.getAbRule());
            List<DoctorQuickRecommendDoctorInfo> itemDoctorInfoList = doctorQuickRecommend.getResult();
            List<Long> itemDoctorIds = itemDoctorInfoList.stream().map(DoctorQuickRecommendDoctorInfo::getDoctorId).collect(Collectors.toList());

            Map<Long, IMRecommendDoctorListItem> mapRecommendDoctor = new HashMap();
            for (DoctorListItemDTO doctorListItemDTO : doctorListItemList) {
                if (CollectionUtil.isEmpty(doctorListItemDTO.getServiceList())) {
                    continue;
                }
                hospitalBaseInfoService.replaceHospital(Arrays.asList(doctorListItemDTO.getHospitalInfo()),Arrays.asList("hospitalName"),
                        String.valueOf(doctorListItemDTO.getHospitalInfo().getHospitalId()),doctorListItemDTO.getHospitalInfo().getClass());
                IMRecommendDoctorListItem imRecommendDoctorListItem = new IMRecommendDoctorListItem();
                BeanUtil.copyProperties(doctorListItemDTO, imRecommendDoctorListItem);
                imRecommendDoctorListItem.setTraceId(traceId);
                mapRecommendDoctor.put(doctorListItemDTO.getDoctorId(),imRecommendDoctorListItem);
            }
            for (Long doctorId : itemDoctorIds) {
                if (mapRecommendDoctor.containsKey(doctorId)) {
                    imRecommendDoctorListItemList.add(mapRecommendDoctor.get(doctorId));
                }
            }

            doctorQuickRecommendResult.setImRecommendDoctorListItemList(imRecommendDoctorListItemList);
            doctorQuickRecommendResultList.add(doctorQuickRecommendResult);
        }
        if (log.isInfoEnabled()) {
            log.info("PreDiagRecommendDoctorServiceImpl->getElement->doctorQuickRecommendResultList={}", JsonUtil.toJSONString(doctorQuickRecommendResultList));
        }
        return doctorQuickRecommendResultList;

    }

    /**
     * 泛化调用推荐医生接口
     *
     * @param map 入参
     * @return 推荐医生信息
     */
    private List<DoctorQuickRecommend> genericCallRecommendDoctor(Map map) {
        GenericDTO generic = new GenericDTO();
        generic.setGenericId(PREDIAG_DOCTOR_RECOMMEND_GENERIC_ID);
        JSONObject paramsJson = new JSONObject();
        List<Object> params = new ArrayList<>();
        params.add(map.get("sceneCode").toString());
        //京医服务-预问诊(prepareInquiryRecommendDoctor)和 首页预问诊(preDiagQuickRecommendDoctor)都走了 这个方法，但是首页预问诊 需要 优先推荐门诊大厅的，使用了prepareInquiryRecommendDoctor，但是useScene 使用 preInquiryPage
        if ("prepareInquiryRecommendDoctor".equals(map.get("sceneCode").toString())) {
            if(Objects.equals("preInquiryPage", map.get("useScene").toString())){
                List<Long> deptIds = duccUtil.getListConfig(DuccResource.CORE_SYSTEM,DuccConstant.SPECIAL_PREINQUIRY_RECOMMEND_DOCTOR_DEPT_CONFIG, Long.class);
                log.info("PreDiagRecommendDoctorServiceImpl.genericCallRecommendDoctor -> 配置科室:{}, 入参科室：{}",JsonUtil.toJSONString(deptIds), JsonUtil.toJSONString(map.get("secondDepartmentId")));
                Long deptId = null;
                if (Objects.nonNull(map.get("secondDepartmentId"))) {
                    deptId = Long.parseLong(map.get("secondDepartmentId").toString());
                }
                //先看是否命中科室
                if(CollectionUtil.isNotEmpty(deptIds) && deptIds.contains(deptId)){
                    // 查询算法是否有心里诉求
                    Map<String,Object> aiParamMap = getAiParamMap(map);
                    log.info("PreDiagRecommendDoctorServiceImpl.genericCallRecommendDoctor -> aiParamMap={}",JsonUtil.toJSONString(aiParamMap));
                    Map<String,Object> resultMap = intentIdentificationExportRpc.intentIdentification(aiParamMap);
                    if(resultMap == null){
                        log.error("推荐医生调用AI算法接口识别主诉异常");
                        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PSYCHOLOGY_INTENT_IDENTIFICATION_RPC_ERROR,
                                String.format("推荐医生调用AI算法接口识别主诉异常，logid=[%s],sceneCode=%s,illnessDescription=%s", MDC.get(SystemConstant.RX_LOGID), aiParamMap.get("sceneCode"), aiParamMap.get("illnessDescription")));
                    } else if(Objects.equals("1", resultMap.get("result"))){
                        PageABTestDTO pageABTestDTO = new PageABTestDTO();
                        pageABTestDTO.setExperimenter(map.get("pin").toString());
                        pageABTestDTO.setPageName("psychologyPreInquiry");
                        PageTouchstoneResult touchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
                        if(touchstoneResult.getGrayscaleResultBool()){
                            //灰度结果为true时才更改useScene
                            map.put("useScene","psychology");
                        }
                    }
                }
            }
            //没有,默认是京医服务
           if(Objects.isNull(map.get("useScene"))){
               map.put("useScene", "jdDoctor");
           }
        }
        params.add(map);
        paramsJson.put("queryParam", params);
        generic.setGenericParam(paramsJson.toJSONString());
        log.info("PreDiagRecommendDoctorServiceImpl -> getElement generic={}", JsonUtil.toJSONString(generic));
        Map<String, Object> resMap = genericService.getGenericResult(generic);
        log.info("PreDiagRecommendDoctorServiceImpl -> getElement resMap={}", JsonUtil.toJSONString(resMap));
        if (resMap == null || resMap.get("resKey") == null) {
            return null;
        }
        return JSONArray.parseArray(resMap.get("resKey").toString(), DoctorQuickRecommend.class);
    }

    /**
     * 构建AI识别入参
     * @param map
     * @return
     */
    private Map<String, Object> getAiParamMap(Map map) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("sceneCode","psychology");
        paramMap.put("illnessDescription",map.get("diseaseDesc"));
        return paramMap;
    }

    /**
     * 请求入参校验
     * @param map
     * @return
     */
    private Boolean requestParamCheck(Map map) {
        // 场景值code校验 preDiagQuickRecommendDoctor
        if (Objects.isNull(map.get("sceneCode"))) {
            log.error("PreDiagRecommendDoctorServiceImpl -> getElement sceneCode is null");
            return false;
        }
        if (Objects.isNull(map.get("pin"))) {
            log.error("PreDiagRecommendDoctorServiceImpl -> getElement pin is null");
            return false;
        }
        if (Objects.isNull(map.get("patientId")) && "preDiagQuickRecommendDoctor".equals(map.get("sceneCode"))) {
            log.error("PreDiagRecommendDoctorServiceImpl -> getElement patientId is null");
            return false;
        }
        if (Objects.isNull(map.get("firstDepartmentId")) && Objects.isNull(map.get("secondDepartmentId"))) {
            log.error("PreDiagRecommendDoctorServiceImpl -> getElement firstDepartmentId and secondDepartmentId  is null");
            return false;
        }
        if (Objects.isNull(map.get("filterFlag"))) {
            log.warn("PreDiagRecommendDoctorServiceImpl -> getElement filterFlag is null");
            map.put("filterFlag", 0);
        }
        //医生数量必传 后端兜底数量为3
        if (Objects.isNull(map.get("doctorNum"))) {
            log.warn("PreDiagRecommendDoctorServiceImpl -> getElement doctorNum is null");
            map.put("doctorNum", 3);
        }

        return true;
    }

    /**
     * 医生数据转化
     * @param doctorInfoClientList
     * @param doctorItemList
     * @return
     */
    private Map<Long, DoctorInfoDTO> covertDoctorInfoDtoToMap(List<DoctorInfoClientDTO> doctorInfoClientList, List<DoctorListItemDTO> doctorItemList) {
        Map<Long, DoctorInfoDTO> doctorInfoMap = new HashMap<>();
        doctorInfoClientList.forEach(doctorInfoClientDTO -> {
            DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
            doctorListItemDTO.setDoctorId(doctorInfoClientDTO.getDocId());
            if (CollectionUtil.isNotEmpty(doctorInfoClientDTO.getDoctorServiceInfoList())) {
                //医生问诊信息列表
                List<Services> servicesList = new ArrayList<>();
                doctorInfoClientDTO.getDoctorServiceInfoList().forEach(doctorService -> {
                    Services serviceInfo = new Services();
                    BeanUtil.copyProperties(doctorService, serviceInfo);
                    serviceInfo.setJdPrice(doctorService.getJdPrice().toString());
                    serviceInfo.setCurrentPrice(doctorService.getCurrentPrice().toString());
                    servicesList.add(serviceInfo);
                });
                doctorListItemDTO.setServiceList(servicesList);
            }
            doctorItemList.add(doctorListItemDTO);

            DoctorInfoDTO doctorInfo = new DoctorInfoDTO();
            BeanUtil.copyProperties(doctorInfoClientDTO, doctorInfo);
            doctorInfo.setDoctorId(doctorInfoClientDTO.getDocId());
            doctorInfo.setDoctorName(doctorInfoClientDTO.getDocName());
            doctorInfo.setDoctorGoodAt(doctorInfoClientDTO.getDocGoodAt());
            doctorInfo.setDoctorHeadPic(doctorInfoClientDTO.getDocHeadPic());
            doctorInfo.setDoctorTitleId(doctorInfoClientDTO.getDocTitle());
            doctorInfo.setFullRecommend(doctorInfoClientDTO.getIsFullRecommend() == 1);
            doctorInfo.setFamous(doctorInfoClientDTO.getIsFamous() == 1);
            doctorInfo.setHospitalGradeId(doctorInfoClientDTO.getHospitalGrade());
            doctorInfo.setDoctorTitleName(doctorInfoClientDTO.getDocTitleName());
            doctorInfo.setOpenRx(OPERATIONAL_OPEN_RX.equals(doctorInfoClientDTO.getOperationalOpenRxStatus()));
            // 医生打标信息bean转换
            if (Objects.nonNull(doctorInfoClientDTO.getDoctorTagDTOMap())) {
                Map<Integer, List<DoctorTagSearchDTO>> doctorTagSearchDTOMap = new HashMap<>(8);
                doctorInfoClientDTO.getDoctorTagDTOMap().forEach((k, v) -> {
                    List<DoctorTagSearchDTO> doctorTagSearchList = new ArrayList<>();
                    v.forEach(doctorTagClientDTO -> {
                        DoctorTagSearchDTO doctorTagSearch = new DoctorTagSearchDTO();
                        BeanUtil.copyProperties(doctorTagClientDTO, doctorTagSearch);
                        doctorTagSearchList.add(doctorTagSearch);
                    });
                    doctorTagSearchDTOMap.put(k, doctorTagSearchList);
                });
                doctorInfo.setDoctorTagSearchDTOMap(doctorTagSearchDTOMap);
            }

            doctorInfoMap.put(doctorInfoClientDTO.getDocId(), doctorInfo);
        });
        return doctorInfoMap;
    }

    /**
     * 构建医生数据
     * @param doctorInfoDTOMap 医生本身数据
     * @param doctorItemList 医生问诊等信息数据
     * @param doctorSearchSupport  医生补充信息 必须
     */
    private void buildDoctorList(Map<Long, DoctorInfoDTO> doctorInfoDTOMap, List<DoctorListItemDTO> doctorItemList, DoctorListSearchSupportDTO doctorSearchSupport, List<DoctorInfoClientDTO> doctorInfoList) {
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRE_DIAG_RECOMMEND_DOCTOR_LIST, "");
        //如果DUCC配置中心异常，未获得配置，则显示所有信息
        List<String> doctorModuleList = applicationContextHelper.getDoctorModules();
        Map<String, Object> configMap = null;
        if (StringUtil.isNotEmpty(stringConfig)) {
            configMap = JsonUtil.parseObject(stringConfig, Map.class);
            doctorSearchSupport.setDoctorListConfig(configMap);
            if (MapUtils.isNotEmpty(configMap)) {
                List<String> floorConfig = (List<String>) configMap.get(DuccConstant.FLOOR_SHOW);
                if (CollectionUtils.isNotEmpty(floorConfig)) {
                    doctorModuleList = floorConfig;
                }
            }
        }
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            doctorSearchSupport.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        doctorSearchSupport.setDoctorModuleList(doctorModuleList);
        //在处理前,增加前置组件，尽量不要rpc调用方法
        postBefore(doctorInfoDTOMap,doctorItemList,doctorSearchSupport);
        Collection<Future<Boolean>> futures = new ArrayList<>();

        doctorListService.multithreadExecuteComponent(doctorModuleList, doctorInfoList, doctorSearchSupport, doctorItemList);

        //组件处理完程后，可能有些后置处理(服务展示组件 依赖 另一个组件 也可以通过该方式解决)，需要修改，尽量不要走rpc接口，在这个接口
        postAfter(doctorInfoDTOMap,doctorItemList,doctorSearchSupport);

    }

    private void postAfter( Map<Long, DoctorInfoDTO> doctorInfoDTOMap, List<DoctorListItemDTO> doctorItemList, DoctorListSearchSupportDTO doctorSearchSupport) {
        if(doctorSearchSupport.getDoctorListConfig() == null || doctorSearchSupport.getDoctorListConfig().get(DoctorListSearchPostUnit.POST_AFTER_KEY) == null){
            return ;
        }
        if(!(doctorSearchSupport.getDoctorListConfig().get(DoctorListSearchPostUnit.POST_AFTER_KEY) instanceof List)){
            return ;
        }
        List<String> afterCompList= (List<String>) doctorSearchSupport.getDoctorListConfig().get(DoctorListSearchPostUnit.POST_AFTER_KEY);
        for(String afterCopm:afterCompList){
            try{
                DoctorListSearchPostUnit afterUnit=SpringContextHolder.getBean(afterCopm);
                if(afterUnit == null){
                    continue;
                }
                afterUnit.buildDoctorListInfoAfter(doctorInfoDTOMap,doctorItemList,doctorSearchSupport);
            }catch (Exception e){
                log.error("buildDoctorList error,组件名:{},error:{}",afterCopm,e.getMessage());
            }
        }
    }

    private void postBefore( Map<Long, DoctorInfoDTO> doctorInfoDTOMap, List<DoctorListItemDTO> doctorItemList, DoctorListSearchSupportDTO doctorSearchSupport) {
        if(doctorSearchSupport.getDoctorListConfig() == null || doctorSearchSupport.getDoctorListConfig().get(DoctorListSearchPostUnit.POST_AFTER_KEY) == null){
            return ;
        }
        if(!(doctorSearchSupport.getDoctorListConfig().get(DoctorListSearchPostUnit.POST_AFTER_KEY) instanceof List)){
            return ;
        }
        List<String> afterCompList= (List<String>) doctorSearchSupport.getDoctorListConfig().get(DoctorListSearchPostUnit.POST_AFTER_KEY);
        for(String afterCopm:afterCompList){
            try{
                DoctorListSearchPostUnit afterUnit=SpringContextHolder.getBean(afterCopm);
                if(afterUnit == null){
                    continue;
                }
                afterUnit.buildDoctorListInfoBefore(doctorInfoDTOMap,doctorItemList,doctorSearchSupport);
            }catch (Exception e){
                log.error("buildDoctorList error,组件名:{},error:{}",afterCopm,e.getMessage());
            }
        }
    }

    public Object defaultFallback() {
        log.error("PreDiagRecommendDoctor trigger current limiting");
        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PREDIAG_RECOMMEND_DOCTOR_KEY, System.currentTimeMillis(), "PreDiagRecommendDoctor trigger current limiting");
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVICE_LIMIT);
    }
}
