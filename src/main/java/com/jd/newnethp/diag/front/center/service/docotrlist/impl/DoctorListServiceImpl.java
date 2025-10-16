package com.jd.newnethp.diag.front.center.service.docotrlist.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.docotrlist.GetDoctorListInfoService;
import com.jd.newnethp.diag.front.center.service.docotrlist.dto.DoctorListInfoDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.base.*;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.CustomDoctorListInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jd.pop.nethp.base.export.enums.DoctorEsSortItemEnum;
import com.jd.pop.nethp.base.export.enums.SortEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.SortParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.user.front.jsf.export.dto.coupon.CouponDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 医生列表实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DoctorListServiceImpl implements DoctorListService {

    /**
     * 推荐医生可开方状态
     */
    private static final Integer OPERATIONAL_OPEN_RX = 1;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private DoctorSearchAsyncService doctorSearchAsyncService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private Map<String, GetDoctorListInfoService> getDoctorListInfoServiceMap;
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;
    @Autowired
    private VegaService vegaService;
    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Autowired
    private BusinessSourceService businessSourceService;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Resource
    private ActivityService activityService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;
    @Autowired
    private ThreadPoolExecutor threadPoolTaskExecutor;

    @Override
    @JProfiler(jKey = "newnethpfront.service.DoctorListServiceImpl.queryDoctorList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListResultDTO queryDoctorList(QueryDoctorListParam param) {
        if (log.isInfoEnabled()) {
            log.info("DoctorListServiceImpl->queryDoctorList->param={}", JsonUtil.toJSONString(param));
        }
        DoctorListResultDTO doctorListResultDTO = new DoctorListResultDTO();
        //查询算法垂搜接口
        Map<String, Object> searchResult = searchDoctorListByAi(param,doctorListResultDTO);
        if (Objects.isNull(searchResult)) {
            return doctorListResultDTO;
        }
        // 计算分页信息
        this.computingPagingInfo(searchResult, doctorListResultDTO);
        if (Objects.isNull(searchResult.get("doctorInfoList")) && Objects.isNull(searchResult.get("recommendDoctorInfoList"))) {
            return doctorListResultDTO;
        }
        List<Long> doctorIds = Lists.newArrayListWithCapacity(16);
        // 搜索医生列表
        List<Map<String, Object>> doctorInfoList = Lists.newArrayListWithCapacity(16);
        if (Objects.nonNull(searchResult.get("doctorInfoList"))) {
            doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");
            doctorIds = doctorInfoList.stream().map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
            // 支持增加白名单验证
            String testDoctorId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctorListTestDoctorId");
            if (StringUtil.isNotEmpty(testDoctorId)) {
                String[] doctorIdsArray = testDoctorId.split(FrontConstant.SYMBAL_COMMA);
                for (String id : doctorIdsArray) {
                    doctorIds.add(0, Long.parseLong(id));
                    Map<String, Object> mm = new HashMap<>();
                    mm.put("doctorId", Long.parseLong(id));
                    doctorInfoList.add(0, mm);
                }
            }
        }
        // 推荐医生列表(搜索结果为0或小于3则推荐)
        List<Map<String, Object>> recommendDoctorInfoList = (List<Map<String, Object>>) searchResult.get("recommendDoctorInfoList");
        // 构建医生列表上下文
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        Map<Long, DoctorListItemDTO> doctorMap = doctorInfoBuild(param,doctorIds,doctorListSearchSuppor,recommendDoctorInfoList,searchResult);
        // 按搜索顺序重排序
        if (CollectionUtils.isNotEmpty(doctorInfoList)) {
            List<DoctorListItemDTO> doctorList = new LinkedList<>();
            doctorInfoList.forEach(doctorInfo -> {
                if (Objects.nonNull(doctorInfo.get("doctorId")) && doctorMap.containsKey(Long.parseLong(doctorInfo.get("doctorId").toString()))) {
                    doctorList.add(doctorMap.get(Long.parseLong(doctorInfo.get("doctorId").toString())));
                }
            });
            doctorListResultDTO.setDoctorList(doctorList);
        }
        //推荐医生列表构造
        recommendDoctorListBuild(recommendDoctorInfoList,doctorMap,doctorListResultDTO,searchResult,doctorListSearchSuppor);
        // 处理到手价
        dealFinalPrice(param.getUserPin(), param.getChannel(), doctorListResultDTO, doctorListResultDTO.getDoctorList());
        return doctorListResultDTO;
    }
    @Override
    @JProfiler(jKey = "newnethpfront.service.DoctorListServiceImpl.queryBabelDoctorList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListResultDTO queryBabelDoctorList(QueryDoctorListParam param) {
        if (log.isInfoEnabled()) {
            log.info("DoctorListServiceImpl->queryBabelDoctorList->param={}", JsonUtil.toJSONString(param));
        }
        DoctorListResultDTO doctorListResultDTO = new DoctorListResultDTO();
        //查询算法垂搜接口
        Map<String, Object> searchResult = searchDoctorListByAi(param,doctorListResultDTO);
        if (Objects.isNull(searchResult)) {
            return doctorListResultDTO;
        }
        // 计算分页信息
        this.computingPagingInfo(searchResult, doctorListResultDTO);
        if (Objects.isNull(searchResult.get("doctorInfoList")) && Objects.isNull(searchResult.get("recommendDoctorInfoList"))) {
            return doctorListResultDTO;
        }
        List<Long> doctorIds = Lists.newArrayListWithCapacity(16);
        //置顶医生逻辑：如果有配置置顶医生，则只出现在第一页最上面，垂搜医生列表每一页都要对置顶医生去重
        if(param.getPageIndex() == 1){
            doctorIds = new ArrayList<>(param.getTopDoctorList());
        }
        // 搜索医生列表
        if (Objects.nonNull(searchResult.get("doctorInfoList"))) {
            Set<Long> doctorIdSet = Sets.newHashSet(param.getTopDoctorList());
            List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");
            for(int i = 0; i < doctorInfoList.size(); i++){
                Map<String, Object> doctorInfo = doctorInfoList.get(i);
                if(Objects.nonNull(doctorInfo) && Objects.nonNull(doctorInfo.get("doctorId"))){
                    Long doctorId = Long.parseLong((String) doctorInfo.get("doctorId"));
                    if(!doctorIdSet.contains(doctorId)){
                        doctorIds.add(doctorId);
                        doctorIdSet.add(doctorId);
                    }
                }
            }
        }
        //按照doctorIdBySort排序：置顶 + 垂搜医生列表id
        List<Long> doctorIdBySort = Lists.newArrayList(doctorIds);
        // 推荐医生列表
        List<Map<String, Object>> recommendDoctorInfoList = (List<Map<String, Object>>) searchResult.get("recommendDoctorInfoList");
        // 构建医生列表上下文
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        Map<Long, DoctorListItemDTO> doctorMap = doctorInfoBuild(param,doctorIds,doctorListSearchSuppor,recommendDoctorInfoList,searchResult);
        //医生列表排序
        List<DoctorListItemDTO> doctorList = new LinkedList<>();
        for (Long doctorId : doctorIdBySort){
            if(doctorId != null && Objects.nonNull(doctorMap.get(doctorId))){
                doctorList.add(doctorMap.get(doctorId));
            }
        }
        doctorListResultDTO.setDoctorList(doctorList);
        //推荐医生列表构造
        recommendDoctorListBuild(recommendDoctorInfoList,doctorMap,doctorListResultDTO,searchResult,doctorListSearchSuppor);
        log.info("DoctorListServiceImpl->queryBabelDoctorList,result={}",JsonUtil.toJSONString(doctorListResultDTO));
        return doctorListResultDTO;
    }

    /**
     * 从算法search接口查询医生列表
     * @param param
     * @param doctorListResultDTO
     * @return
     */
    private Map<String, Object> searchDoctorListByAi(QueryDoctorListParam param,DoctorListResultDTO doctorListResultDTO){
        doctorListResultDTO.setPvId(param.getPvId());
        doctorListResultDTO.setLogId(param.getLogId());
        Map<String, Object> faasParam = new HashMap<>();
        faasParam.put("queryDoctorListParam", param);
        Object scriptResult = vegaService.executeScript("FrontFassGetHumanDoctorSearchParamScript", faasParam);
        Map<String, Object> searchParamMap = new HashMap<>();
        if (Objects.nonNull(scriptResult)) {
            searchParamMap = (Map<String, Object>) scriptResult;
        }
        String sceneCode = StringUtil.isBlank(param.getSceneCode()) ? "masterStation" : param.getSceneCode();
        //sceneCode=specialistOnlineDoctorSearchV2 && pageIndex=1时，多线程调用masterStation
        CompletableFuture<Map<String, Object>> future = null;
        if (sceneCode.equals("specialistOnlineDoctorSearchV2") && param.getPageIndex() == 1) {
            Map<String, Object> searchParamMap2 = new HashMap<>();
            searchParamMap2.putAll(searchParamMap);
            searchParamMap2.put("sceneCode", "masterStation");
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            future = CompletableFuture.supplyAsync(() -> {
                try{
                    MDC.put(SystemConstant.RX_LOGID, logId);
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceId);
                    return unifiedSearchPortalExportRpc.search("masterStation", searchParamMap2);
                }catch (BusinessException e) {
                    return null;
                }
            }, threadPoolTaskExecutor);
        }
        //设置搜索场景
        doctorListResultDTO.getExtendInfo().put("sceneCode", sceneCode);
        Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search(sceneCode, searchParamMap);
        //专家在线场景 && 第一页 && 搜索结果为空，则使用masterStation结果
        if (future != null && "specialistOnlineDoctorSearchV2".equals(sceneCode) && param.getPageIndex() == 1) {
            if (Objects.isNull(searchResult) || !searchResult.containsKey("doctorInfoList") || CollectionUtil.isEmpty((List<Map<String, Object>>) searchResult.get("doctorInfoList"))){
                try {
                    searchResult = future.get(1, TimeUnit.SECONDS);
                } catch (Throwable e) {
                }
                //重置搜索场景
                doctorListResultDTO.getExtendInfo().put("sceneCode", "masterStation");
                doctorListResultDTO.getExtendInfo().put("specialistOnlineDoctorSearchV2Demotion", true);
            }
        }

        if (Objects.isNull(searchResult)){
            return null;
        }
        if (Objects.nonNull(searchResult.get("logId"))) {
            doctorListResultDTO.getExtendInfo().put("traceId", searchResult.get("logId"));
        }
        if (Objects.nonNull(searchResult.get("reportSetAB"))) {
            doctorListResultDTO.getExtendInfo().put("reportSetAB", searchResult.get("reportSetAB"));
        }
        if (Objects.nonNull(searchResult.get("reportABSet"))) {
            doctorListResultDTO.getExtendInfo().put("reportABSet", searchResult.get("reportABSet"));
        }
        if (Objects.nonNull(searchResult.get("attribute"))) {
            doctorListResultDTO.getExtendInfo().put("attribute", searchResult.get("attribute"));
        }
        return searchResult;
    }
    private void recommendDoctorListBuild(List<Map<String, Object>> recommendDoctorInfoList,Map<Long, DoctorListItemDTO> doctorMap,DoctorListResultDTO doctorListResultDTO,Map<String, Object> searchResult,DoctorListSearchSupportDTO doctorListSearchSuppor){
        if (CollectionUtils.isNotEmpty(recommendDoctorInfoList)) {
            List<DoctorListItemDTO> recommendDoctorList = new LinkedList<>();
            recommendDoctorInfoList.forEach(doctorInfo -> {
                if (Objects.nonNull(doctorInfo.get("doctorId")) && doctorMap.containsKey(Long.parseLong(doctorInfo.get("doctorId").toString()))) {
                    recommendDoctorList.add(doctorMap.get(Long.parseLong(doctorInfo.get("doctorId").toString())));
                }
            });
            doctorListResultDTO.getExtendInfo().put("recommendDoctorList", recommendDoctorList);
            doctorListResultDTO.getExtendInfo().put("searchResult", searchResult);
        }
        if (MapUtils.isNotEmpty(doctorListSearchSuppor.getExtendInfo())) {
            doctorListResultDTO.getExtendInfo().putAll(doctorListSearchSuppor.getExtendInfo());
        }
    }

    /**
     * 计算分页信息
     *
     * @param searchResult 搜索接口结果信息
     * @param doctorListResultDTO 接口返回医生列表信息
     */
    private void computingPagingInfo(Map<String, Object> searchResult, DoctorListResultDTO doctorListResultDTO) {
        try {
            Integer pageIndex = Objects.isNull(searchResult.get("pageIndex")) ? 1 : (Integer) searchResult.get("pageIndex");
            doctorListResultDTO.setPageIndex(pageIndex);
            doctorListResultDTO.setPageSize(Objects.isNull(searchResult.get("pageSize")) ? 10 : (Integer) searchResult.get("pageSize"));
            doctorListResultDTO.setTotalCount(Objects.isNull(searchResult.get("resultCount")) ? 0L : Long.parseLong(searchResult.get("resultCount").toString()));
            doctorListResultDTO.setHasNextPage(pageIndex < (Objects.isNull(searchResult.get("pageCount")) ? 0 : (Integer) searchResult.get("pageCount")));
        } catch (Exception e) {
            log.error("DoctorListServiceImpl->computingPagingInfo->error=", e);
        }
    }
    private Map<Long, DoctorListItemDTO> doctorInfoBuild(QueryDoctorListParam param,List<Long> doctorIds, DoctorListSearchSupportDTO doctorListSearchSuppor,List<Map<String, Object>> recommendDoctorInfoList,Map<String, Object> searchResult){
        // 推荐医生列表(搜索结果为0或小于3则推荐)
        if (Objects.nonNull(searchResult.get("recommendDoctorInfoList"))) {
            List<Long> recommendDoctorIds = recommendDoctorInfoList.stream().map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(recommendDoctorIds)) {
                doctorIds.addAll(recommendDoctorIds);
            }
        }
        String configString = this.getDoctorListDuccConfigStr(param);
        // 构建医生列表上下文
        doctorListSearchSuppor.setQueryDoctorListParam(param);
        doctorListSearchSuppor.setChannel(param.getChannel());
        doctorListSearchSuppor.setPin(param.getUserPin());
        doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LAT, param.getLat());
        doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.PARAM_USER_LNG, param.getLng());
        doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.QUERY_SENTENCE,param.getQuerySentence());
        doctorListSearchSuppor.setLogId(MDC.get(SystemConstant.RX_LOGID));
        doctorListSearchSuppor.setNhpTraceLogid(MDC.get(SystemConstant.NHP_TRACE_LOGID));
        doctorListSearchSuppor.putParamContextObject("searchResult",searchResult);
        if (Objects.nonNull(param.getTenantId()) && !param.getTenantId().contains(TenantTypeEnum.JD_JD.getCode())) {
            doctorListSearchSuppor.putParamContextObject("tenantType", param.getTenantId());
        }
        List<DoctorListItemDTO> queryResult = this.queryDoctorListFrame(configString, doctorIds, null, doctorListSearchSuppor, null);
        Map<Long, DoctorListItemDTO> doctorMap = queryResult.stream().collect(Collectors.toMap(DoctorListItemDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
        return doctorMap;
    }

    /**
     * 获取医生列表核心配置
     *
     * @param param 入参
     * @return 配置信息
     */
    private String getDoctorListDuccConfigStr(QueryDoctorListParam param) {
        String duccKey = DoctorListConfigConstants.DOCTOR_LIST_SEARCH_DOCTOR_LIST;
        // 依赖业务来源映射配置
        if (StringUtil.isNotBlank(param.getBusinessSource())) {
            QueryBusinessSourceMappingInfoParam queryBusinessSourceMappingInfoParam = new QueryBusinessSourceMappingInfoParam();
            queryBusinessSourceMappingInfoParam.setBusinessSource(param.getBusinessSource());
            Map<String, Object> mappingInfo = businessSourceService.queryBusinessSourceMappingInfo(queryBusinessSourceMappingInfoParam);
            if (MapUtils.isNotEmpty(mappingInfo) && Objects.nonNull(mappingInfo.get("doctorListScence"))) {
                duccKey = duccKey + "_" + mappingInfo.get("doctorListScence");
            } else {
                duccKey = duccKey + "_external_h5";
            }
        } else if (StringUtil.isNotBlank(param.getDoctorListScence()) && Objects.isNull(param.getBusinessSource())) {
            duccKey = duccKey + "_" + param.getDoctorListScence();
        }
        // 特殊租户处理-目前只有卫材
        List<String> tenantIds = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.SPECIAL_TENANT_ID, String.class);
        if (StringUtils.isNotBlank(param.getTenantId()) && tenantIds.contains(param.getTenantId())) {
            duccKey = duccKey + "_" + param.getTenantId();
        }
        String stringConfig = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, duccKey, "");
        if (StringUtil.isBlank(stringConfig)) {
            return null;
        }
        if (log.isInfoEnabled()) {
            log.info("DoctorListServiceImpl->getDoctorListDuccConfigStr->duccKey={}, doctorListDuccConfigMap={}", duccKey, stringConfig);
        }
        return stringConfig;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_LIST_SERVICE_COMMON_QUERY_LIST_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListResultDTO commonQueryDoctorList(CommonQueryDoctorListParam param) {

        log.info("DoctorListServiceImpl->commonQueryDoctorList->param={}", JsonUtil.toJSONString(param));
        if (Objects.isNull(param) || Objects.isNull(param.getUseScene())) {
            log.error("DoctorListServiceImpl->commonQueryDoctorList->param error, useScene cannot be empty");
            return new DoctorListResultDTO();
        }
        String umpKey = DoctorListConfigConstants.COMMON_QUERY_DOCTOR_LIST_UMP_PREFIX+param.getUseScene();
        if (Objects.nonNull(param.getCallSource())) {
            umpKey = umpKey +"_"+ param.getCallSource();
        }
        CallerInfo callerInfo = UmpUtil.getInstance().start(umpKey);

        // 获取医生列表配置
        String config = this.getDuccConfigByScene(param);

        // 获取医生列表数据集合
        List<Long> doctorIds = param.getDoctorIds();
        List<DoctorInfoClientDTO> doctorInfos = new ArrayList<>();
        DoctorListInfoDTO doctorListInfo = new DoctorListInfoDTO();
        if (CollectionUtil.isEmpty(param.getDoctorIds())) {
            GetDoctorListInfoService getDoctorListInfoService = getDoctorListInfoServiceMap.get(param.getUseScene());
            if (Objects.nonNull(getDoctorListInfoService)) {
                doctorListInfo = getDoctorListInfoService.getDoctorListInfo(param);
            } else {
                log.info("DoctorListServiceImpl->commonQueryDoctorList->没有找到要执行的bean，执行faas脚本={}！", DuccConstant.FRONT_FASS_PREFIX + param.getUseScene());
                Map<String, Object> faasParam = new HashMap<>();
                faasParam.put("faasParam", param);
                Object excuteScriptResultObject = vegaService.executeScript(DuccConstant.FRONT_FASS_PREFIX + param.getUseScene(), faasParam);
                if (Objects.isNull(excuteScriptResultObject)) {
                    log.error("DoctorListServiceImpl->commonQueryDoctorList-> faas script scriptName={} execute return null", DuccConstant.FRONT_FASS_PREFIX + param.getUseScene());
                    return new DoctorListResultDTO();
                }
                doctorListInfo = (DoctorListInfoDTO) excuteScriptResultObject;
            }
            doctorIds = doctorListInfo.getDoctorIds();
            doctorInfos = doctorListInfo.getDoctorInfos();
        }

        // 校验查询入参
        if (CollectionUtil.isEmpty(doctorIds) && CollectionUtil.isEmpty(doctorInfos)) {
            log.error("DoctorListServiceImpl->commonQueryDoctorList->query param is null");
            return new DoctorListResultDTO();
        }
        Boolean hasNextPage = null;
        Integer totalCount = null;
        if (doctorListInfo.getNeedLocalPage()){
            //对医生进行分页查询
            totalCount = CollectionUtil.isEmpty(doctorIds) ? doctorInfos.size() : doctorIds.size();
            int pageIndex = Objects.isNull(param.getPageIndex()) ? 1 : param.getPageIndex();
            int pageSize = Objects.isNull(param.getPageSize()) ? 10 : param.getPageSize();
            pageIndex = pageIndex - 1;
            pageIndex = Math.min(pageIndex,totalCount / pageSize);
             hasNextPage = (pageIndex < totalCount / pageSize);
            int min = Math.min(totalCount,(pageIndex+1) * pageSize);
            if (CollectionUtil.isNotEmpty(doctorIds)) {
                doctorIds = doctorIds.subList(pageIndex * pageSize, min);
            }
            if (CollectionUtil.isNotEmpty(doctorInfos)) {
                doctorInfos = doctorInfos.subList(pageIndex * pageSize, min);
            }
        }

        // 设置是否按医生id排序
        Map<String, Object> configMap = JsonUtil.parseObject(config, Map.class);
        List<SortParam> sortParamList = null;
        if (Objects.nonNull(configMap.get(DoctorListConfigConstants.SORT_BY_DOCTOR_ID))
                && Integer.parseInt(configMap.get(DoctorListConfigConstants.SORT_BY_DOCTOR_ID).toString()) == 1) {
            SortParam sortParam = new SortParam();
            sortParam.setSortColumName(DoctorEsSortItemEnum.BASE_DOCTOR_ID.getColum());
            sortParam.setSortEnum(SortEnum.ASC.getId());
            sortParamList = Collections.singletonList(sortParam);
        }
        // 使用医生列表框架获取医生列表信息
        DoctorListSearchSupportDTO support = new DoctorListSearchSupportDTO();
        support.setPin(param.getPin());
        support.setChannel(param.getChannel());
        //获取医生对应的活动信息
        Map<String, ActivitySkuDTO> activityMap = new HashMap<>();
        try{
            //获取医生对应的活动信息
            activityMap = activityService.getDoctorActivityInfo(doctorIds);
            log.info("DoctorListServiceImpl-->commonQueryDoctorList,获取医生活动信息|activityMap={}", JsonUtil.toJSONString(activityMap));
            Map<String, Object>  stringObjectMap = Objects.isNull(param.getExtendInfo()) ? new HashMap<>() : param.getExtendInfo();
            stringObjectMap.put("activityMap",activityMap);
            param.setExtendInfo(stringObjectMap);
        } catch (Exception e) {
            log.error("DoctorListServiceImpl-->commonQueryDoctorList error=", e);
        }
        support.setParamContext(Objects.isNull(param.getExtendInfo()) ? new HashMap<>() : param.getExtendInfo());
        List<DoctorListItemDTO> doctorListItem = this.queryDoctorListFrame(config, doctorIds, doctorInfos, support, sortParamList);

        // 构建返回对象
        DoctorListResultDTO doctorListResult = new DoctorListResultDTO();
        doctorListResult.setPageIndex(param.getPageIndex());
        doctorListResult.setPageSize(param.getPageSize());
        doctorListResult.setHasNextPage(hasNextPage==null?doctorListInfo.getHasNextPage():hasNextPage);
        doctorListResult.setTotalCount(totalCount==null?doctorListInfo.getTotalCount():totalCount);
        //去除医院排名标签--测评场景  20250401增加--测评如果运营端配置的定向医生开了义诊服务且有剩余名额，则图文价格展示义诊sku价格
        if (Objects.equals(param.getUseScene(),"scale")){
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(doctorListItem)) {
                Map<String, ActivitySkuDTO> finalActivityMap = activityMap;
                doctorListItem.forEach(doctorListItemDTO -> {
                    DoctorLabelDTO doctorLabel = doctorListItemDTO.getDoctorLabel();
                    if (Objects.nonNull(doctorLabel)) {
                        List<DoctorTagDTO> generalLabels = doctorLabel.getGeneralLabel();
                        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(generalLabels)) {
                            List<DoctorTagDTO> doctorTagDTOList = generalLabels.stream().filter(generalLabel -> Objects.equals(generalLabel.getTagField(), "100034")).collect(Collectors.toList());
                            generalLabels.removeAll(doctorTagDTOList);
                        }
                        // 如果有义诊服务且有剩余名额，则图文价格展示义诊sku价格
                        if(null != doctorListItemDTO.getPriceDiscountsVolunteerDiag()){

                            if(Objects.nonNull(doctorListItemDTO.getPriceDiscountsVolunteerDiag().getVolunteerDiag()) && doctorListItemDTO.getPriceDiscountsVolunteerDiag().getVolunteerDiag() && Objects.nonNull(doctorListItemDTO.getPriceDiscountsVolunteerDiag().getActivityRemainingNum()) && doctorListItemDTO.getPriceDiscountsVolunteerDiag().getActivityRemainingNum()>0){
                                Map<String, Object> extendInfo = doctorListItemDTO.getExtendInfo();
                                if(extendInfo != null && extendInfo.get("showServiceInfo") != null){
                                    Object showServiceInfo = extendInfo.get("showServiceInfo");
                                    List<DoctorServiceInfo> showServiceInfoJson = JsonUtil.parseArray(JsonUtil.toJSONString(showServiceInfo), DoctorServiceInfo.class);
                                    Iterator<DoctorServiceInfo> iterator = showServiceInfoJson.iterator();
                                    while (iterator.hasNext()){
                                        DoctorServiceInfo doctorServiceInfo = iterator.next();
                                        String key = doctorServiceInfo.getServiceTypeId() + "-" + doctorServiceInfo.getBusinessType();
                                        // 图文服务都展示义诊价格
                                        if("1-0".equals(key)){
                                            // 通过医生id和skuId获取义诊活动信息
                                            ActivitySkuDTO activitySku = finalActivityMap.get(doctorListItemDTO.getDoctorId() + "-" + doctorServiceInfo.getSkuId());
                                            if (Objects.nonNull(activitySku) && Objects.nonNull(activitySku.getActivityPrice())) {
                                                doctorServiceInfo.setJdPriceDesc("￥"+activitySku.getActivityPrice().stripTrailingZeros().toPlainString()+"起");
                                            }
                                        }
                                    }
                                    extendInfo.put("showServiceInfo", showServiceInfoJson);
                                    doctorListItemDTO.setExtendInfo(extendInfo);
                                }
                            }
                        }
                    }
                });
            }
        }
        Boolean finalPriceSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "final_price_switch", false);
        log.info("DoctorListServiceImpl->commonQueryDoctorList->finalPriceSwitch={}", finalPriceSwitch);
        if (finalPriceSwitch) {
            dealFinalPrice(param.getPin(), param.getChannel(), doctorListResult, doctorListItem);
        }

        doctorListResult.setDoctorList(doctorListItem);
        UmpUtil.getInstance().end(callerInfo);

        log.info("DoctorListServiceImpl->commonQueryDoctorList->doctorListResult={}", JsonUtil.toJSONString(doctorListResult));
        return doctorListResult;
    }


    /**
     * 处理到手价
     * @param userPin
     * @param channel
     * @param doctorListResult
     * @param doctorListItem
     */
    private void dealFinalPrice(String userPin, Integer channel, DoctorListResultDTO doctorListResult, List<DoctorListItemDTO> doctorListItem) {
        PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(userPin);
        if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
            doctorListResult.getExtendInfo().put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
        }
        if (!Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) && !Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
            return;
        }
        if (CollectionUtil.isEmpty(doctorListItem)) {
            return;
        }

        // 到手价有时候会被重复调用，如果已经调用了，就不必再次处理到手价了，计算过到手价会放finalPriceFlag属性，值是jdhFinalPrice，目前只有到手价会放这个字段
        for (DoctorListItemDTO itemDTO : doctorListItem) {
            List<DoctorServiceInfo> serviceList = (List<DoctorServiceInfo>) itemDTO.getExtendInfo().get("showServiceInfo");
            if (CollectionUtils.isNotEmpty(serviceList)) {
                for (DoctorServiceInfo doctorServiceInfo : serviceList) {
                    if (Objects.nonNull(doctorServiceInfo.getFinalPriceFlag())) {
                        return;
                    }
                }
            }
        }
        Object jdhFinalPrice = doctorListResult.getExtendInfo().get("finalPriceFlag");
        if (Objects.nonNull(jdhFinalPrice)) {
            return;
        }

        // 调用到手价接口
        JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
        jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
        jdhFinalPriceParam.setChannel(channel);
        jdhFinalPriceParam.setUserPin(userPin);
        jdhFinalPriceParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        jdhFinalPriceParam.setCalculateType("show");
        List<JdhFinalPriceSkuParam> skuParamList = new ArrayList<>();
        for (DoctorListItemDTO itemDTO : doctorListItem) {
            List<DoctorServiceInfo> serviceList = (List<DoctorServiceInfo>) itemDTO.getExtendInfo().get("showServiceInfo");
            if (CollectionUtil.isEmpty(serviceList)) {
                // 若医生无服务，则跳过
                continue;
            }
            for (DoctorServiceInfo services : serviceList) {
                if (Objects.isNull(services.getSkuId())) {
                    continue;
                }
                JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                skuParam.setSkuId(String.valueOf(services.getSkuId()));
                Integer businessScene = getBusinessScene(services.getServiceTypeId(), services.getBusinessType(), services.getSceneCode(), TenantTypeEnum.JD_JD.getCode(), null, services.getJdVolunteer());
                skuParam.setBusinessScene(businessScene);
//                if (Objects.isNull(businessScene)) {
//                    skuParam.setBusinessScene(businessScene);
//                    services.setBusinessScene(businessScene);
//                } else if (!Objects.equals(services.getBusinessScene(), businessScene)) {
//                    log.error("DoctorListServiceImpl->dealFinalPrice-businessScene不一致,businessScene={}, services:{}", businessScene, JsonUtil.toJSONString(services));
//                    String msg = "问诊单场景和通过SkuAndBusinessSceneScript脚本获取到的问诊单场景不一致，请检查！,traceId=" + MDC.get(SystemConstant.NHP_TRACE_LOGID);
//                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_BUSINESS_SCENE_NOT_EQUAL_ERROR, msg);
//                }
                skuParam.setPlatformDiscountChainName("predictBatch_00");
                skuParamList.add(skuParam);
            }
        }
        if (CollectionUtil.isEmpty(skuParamList)) {
            log.info("准备调用到手价接口，无sku，不再调用,DoctorListServiceImpl.dealFinalPrice.595");
            return;
        }
        jdhFinalPriceParam.setSkuParamList(skuParamList);
        log.info("调用到手价接口,DoctorListServiceImpl.dealFinalPrice.587");
        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = new HashMap<>();
        if (Objects.nonNull(userPin)) {
            try {
                // rpc查询到手价
                JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
                feeMap = finalPriceResultDTO.getFeeMap();
            } catch (Exception e) {
                log.error("DoctorListServiceImpl->dealFinalPrice->error=", e);
            }
        }
        // 结果中放入接到手价的标识
        doctorListResult.getExtendInfo().put("finalPriceFlag", "jdhFinalPrice");

        // 有没有减10优惠券
        boolean discount10 = false;
        // 有没有减20优惠券
        boolean discount20 = false;

        // 循环设定价格、优惠券
        for (DoctorListItemDTO itemDTO : doctorListItem) {
            List<DoctorServiceInfo> serviceList = (List<DoctorServiceInfo>) itemDTO.getExtendInfo().get("showServiceInfo");
//            List<Services> serviceList = (List<Services>) itemDTO.getExtendInfo().get("showServiceInfo");
//            for (Services services : serviceList) {
            if (CollectionUtil.isEmpty(serviceList)) {
                continue;
            }
            for (DoctorServiceInfo services : serviceList) {
                JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(services.getSkuId()));
                if (Objects.isNull(feeDetailDTO)) {
                    continue;
                }
                services.setCurrentPrice(feeDetailDTO.getFinalPrice());
                services.setJdPrice(feeDetailDTO.getSkuPrice());
                services.setJdPriceDesc(feeDetailDTO.getSkuPrice().stripTrailingZeros().toPlainString() + "起");
                services.setOriginPrice(services.getJdPrice());
                services.setPlatformDiscountChainName("predictBatch_00");
                services.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
                services.setFinalPriceFlag("jdhFinalPrice");

                // 若有优惠券 且 还没找到减20优惠券，就继续循环找找，如果已经找到了减20的优惠券，就找全了券，就不用再循环找了
                if (CollectionUtil.isNotEmpty(feeDetailDTO.getCanUseCouponList()) && !discount20) {
                    for (CouponDTO couponDTO : feeDetailDTO.getCanUseCouponList()) {
                        if (Objects.equals(couponDTO.getCouponType(), 31)) {
                            if (Objects.equals("10", couponDTO.getDiscount())) {
                                discount10 = true;
                            }
                            if (Objects.equals("20", couponDTO.getDiscount())) {
                                discount20 = true;
                            }
                        }
                    }
                }
            }
        }
        // 处理文案
        List<Map> labelTextList = new ArrayList<>();
        if (discount10) {
            labelTextList.add(new HashMap() {{
                put("text", "满25减10");
                put("color", "red");
            }});
        }
        if (discount20) {
            // labelTextList.size() > 0 说明已经有 满25减10了，这里要先加一个顿号
            if (labelTextList.size() > 0) {
                labelTextList.add(new HashMap() {{
                    put("text", "、");
                    put("color", "black");
                }});
            }
            labelTextList.add(new HashMap() {{
                put("text", "满50减20");
                put("color", "red");
            }});
        }
        if (labelTextList.size() > 0) {
            labelTextList.add(0, new HashMap() {{
                put("text", "专享");
                put("color", "black");
            }});
        }
        Map<String, Object> plusCouponLabelInfo = new HashMap<>();
        plusCouponLabelInfo.put("plusCouponLabel", labelTextList);
        plusCouponLabelInfo.put("plusCouponDetailUrl", "https://pro.m.jd.com/mall/active/33AxdSgVg3dKayL5nzPABeoHU3NW/index.html");

        doctorListResult.getExtendInfo().put("plusCouponLabelInfo", plusCouponLabelInfo);
    }

    /**
     * 通过场景值获取医生列表配置
     *
     * @param param 入参
     * @return 配置
     */
    private String getDuccConfigByScene(CommonQueryDoctorListParam param) {
        String configName;
        if (Objects.nonNull(param.getExtendInfo()) && Objects.nonNull(param.getExtendInfo().get("sceneCode"))) {
            // 推荐医生列表区分推荐场景
            configName = DoctorListConfigConstants.DOCTOR_LIST_CONFIG_PREFIX+param.getUseScene()+"_"+param.getExtendInfo().get("sceneCode");
        } else {
            configName = DoctorListConfigConstants.DOCTOR_LIST_CONFIG_PREFIX+param.getUseScene();
        }
        log.info("DoctorListServiceImpl->getDuccConfigByScene->configName={}", configName);
        return duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, configName, "");
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_LIST_SERVICE_QUERY_DOCTOR_LIST_FRAME_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorListItemDTO> queryDoctorListFrame(String config, List<Long> doctorIds, List<DoctorInfoClientDTO> doctorInfos,
                                                          DoctorListSearchSupportDTO doctorListSearchSuppor, List<SortParam> sortParamList) {
        long startTime = System.currentTimeMillis();
        if (log.isInfoEnabled()) {
            log.info("DoctorListServiceImpl->new queryDoctorListFrame->config={}, doctorIds={}", config, JsonUtil.toJSONString(doctorIds));
        }
        List<DoctorListItemDTO> result = new LinkedList<>();
        if (StringUtil.isBlank(config) || (CollectionUtil.isEmpty(doctorIds) && CollectionUtil.isEmpty(doctorInfos))) {
            return result;
        }
        if (Objects.isNull(doctorListSearchSuppor.getParamContext())) {
            doctorListSearchSuppor.setParamContext(new HashMap<>());
        }
        List<DoctorInfoClientDTO> doctorInfoClients;
        if (CollectionUtil.isNotEmpty(doctorInfos)) {
            doctorInfoClients = doctorInfos;
        } else {
            String tenantType = Objects.isNull(doctorListSearchSuppor.getParamContext().get("tenantType")) ? TenantTypeEnum.JD_JD.getCode() : doctorListSearchSuppor.getParamContext().get("tenantType").toString();
            // 调用主数据查询医生信息服务
            doctorInfoClients = this.queryBaseInfoByIds(doctorIds, tenantType, sortParamList);
            if (CollectionUtil.isNotEmpty(doctorIds) && CollectionUtil.isEmpty(sortParamList)){
                Map<Long, DoctorInfoClientDTO> map = doctorInfoClients.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, v -> v, (v1, v2) -> v1));
                doctorInfoClients = new ArrayList<>();
                for (Long doctorId : doctorIds) {
                    if (doctorId != null && map.containsKey(doctorId)){
                        DoctorInfoClientDTO doctorInfoClientDTO = map.get(doctorId);
                        //医院名称屏蔽
                        hospitalBaseInfoService.replaceHospital(Arrays.asList(doctorInfoClients),Arrays.asList("hospitalName"),String.valueOf(doctorInfoClientDTO.getHospitalId()), DoctorInfoClientDTO.class);
                        doctorInfoClients.add(doctorInfoClientDTO);
                    }
                }
            }
        }
        if (CollectionUtil.isEmpty(doctorInfoClients)) {
            return result;
        }
        Set<Long> hospitalIdSet = new HashSet<>();
        doctorInfoClients.forEach(doctorInfo -> {
            hospitalIdSet.add(doctorInfo.getHospitalId());
            DoctorListItemDTO doctorListItem = new DoctorListItemDTO();
            doctorListItem.setDoctorId(doctorInfo.getDocId());
            doctorListItem.setDoctorPin(doctorInfo.getPin());
            doctorListItem.setExtendInfo(new ConcurrentHashMap<>());
            doctorListItem.setOperationalOpenRxStatus(doctorInfo.getOperationalOpenRxStatus());
            if (CollectionUtil.isNotEmpty(doctorInfo.getDoctorServiceInfoList())) {
                List<Services> servicesList = new ArrayList<>();
                doctorInfo.getDoctorServiceInfoList().forEach(doctorService -> {
                    if (Objects.nonNull(doctorService.getOnSellStatus()) && doctorService.getOnSellStatus() == 8) {
                        Services serviceInfo = new Services();
                        BeanUtil.copyProperties(doctorService, serviceInfo);
                        serviceInfo.setJdPrice(doctorService.getJdPrice().toString());
                        serviceInfo.setCurrentPrice(doctorService.getCurrentPrice().toString());
                        servicesList.add(serviceInfo);
                    }
                });
                doctorListItem.setServiceList(servicesList);
            }
            result.add(doctorListItem);
        });
        List<String> doctorListComponentList = new ArrayList<>();
        Map<String, Object> configMap = JsonUtil.parseObject(config, Map.class);
        if (MapUtils.isNotEmpty(configMap)) {
            List<String> floorConfig = (List<String>) configMap.get(DuccConstant.FLOOR_SHOW);
            if (CollectionUtils.isNotEmpty(floorConfig)) {
                doctorListComponentList = floorConfig;
            }
        }

        Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hospitalIdSet);

        doctorListSearchSuppor.setDoctorListConfig(configMap);
        doctorListSearchSuppor.setDoctorModuleList(doctorListComponentList);
        doctorListSearchSuppor.getParamContext().put(ContextKey.FRAME_DOCTOR_INFO_CLIENTS, doctorInfoClients);
        doctorListSearchSuppor.getParamContext().put(ContextKey.HOSPITAL_DESC_ONE_MAP, hospitalDescOneMap);
        this.multithreadExecuteComponent(doctorListComponentList, doctorInfoClients, doctorListSearchSuppor, result);
        if (log.isInfoEnabled()) {
            log.info("DoctorListServiceImpl->new queryDoctorListFrame->cost=【{}】 result={}", System.currentTimeMillis() - startTime, JsonUtil.toJSONString(result));
        }
        return result;
    }


    @Override
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_LIST_SERVICE_MULTI_THREAD_EXECUTE_COMPONENT_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public void multithreadExecuteComponent(List<String> doctorListComponentList, List<DoctorInfoClientDTO> doctorInfoList, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        long startTime = System.currentTimeMillis();
        if (log.isInfoEnabled()) {
            log.info("DoctorListServiceImpl->multithreadExecuteComponent->doctorListComponentList={}", JsonUtil.toJSONString(doctorListComponentList));
        }
        doctorListSearchSuppor.setLogId(MDC.get(SystemConstant.RX_LOGID));
        doctorListSearchSuppor.setNhpTraceLogid(MDC.get(SystemConstant.NHP_TRACE_LOGID));

        Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap = this.buildDoctorDetailInfoForDoctorList(doctorInfoList);

        Collection<Future<Boolean>> futures = new ArrayList<>();
        doctorListComponentList.forEach(componentName -> futures.add(doctorSearchAsyncService.doctorListComponentScheduling(componentName, doctorInfoDtoMap, doctorListSearchSuppor, doctorItemList)));

        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_COMPONENT_TIMEOUT,1000);
        futures.forEach(future -> {
            try {
                future.get(timeout, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                log.error("DoctorListServiceImpl->multithreadExecuteComponent->future.get error=", e);
            }
        });
        // 多线程执行医生列表组件扩展脚本
        try {
            if (!duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "MultithreadExecuteComponentExtendScriptDegradation", true)) {
                Map<String, Object> scriptParam = new HashMap<>();
                scriptParam.put("doctorInfoDtoMap", doctorInfoDtoMap);
                scriptParam.put("doctorListSearchSuppor", doctorListSearchSuppor);
                scriptParam.put("doctorItemList", doctorItemList);
                vegaService.executeScript("MultithreadExecuteComponentExtendScript", scriptParam);
            } else {
                log.info("MultithreadExecuteComponentExtendScript脚本降级中！");
            }
        } catch (Exception e) {
            log.error("MultithreadExecuteComponentExtendScript error=", e);
        }
        if (log.isInfoEnabled()) {
            log.info("DoctorListServiceImpl->multithreadExecuteComponent->cost=【{}】 doctorItemList={}", System.currentTimeMillis() - startTime, JsonUtil.toJSONString(doctorItemList));
        }

    }

    @Override
    public Map<Long, DoctorDetailInfoDTO> buildDoctorDetailInfoForDoctorList(List<DoctorInfoClientDTO> doctorInfoList) {
        if (log.isInfoEnabled()) {
            log.info("DoctorListServiceImpl->buildDoctorDetailInfoForDoctorList->doctorInfoList={}", JsonUtil.toJSONString(doctorInfoList));
        }
        List<DoctorDetailInfoDTO> doctorDetailInfoList = new ArrayList<>();
        for (DoctorInfoClientDTO doctorInfoClient : doctorInfoList) {
            DoctorDetailInfoDTO doctorDetailInfo = new DoctorDetailInfoDTO();
            BeanUtil.copyProperties(doctorInfoClient, doctorDetailInfo);
            // 特殊属性处理
            doctorDetailInfo.setDoctorId(doctorInfoClient.getDocId());
            doctorDetailInfo.setDoctorName(doctorInfoClient.getDocName());
            doctorDetailInfo.setDoctorGoodAt(doctorInfoClient.getDocGoodAt());
            doctorDetailInfo.setDoctorIntro(doctorInfoClient.getDocIntro());
            doctorDetailInfo.setDoctorHeadPic(doctorInfoClient.getDocHeadPic());
            doctorDetailInfo.setDoctorPin(doctorInfoClient.getPin());
            doctorDetailInfo.setDoctorTitleId(doctorInfoClient.getDocTitle());
            doctorDetailInfo.setDoctorTitleName(doctorInfoClient.getDocTitleName());
            doctorDetailInfo.setHospitalGradeId(doctorInfoClient.getHospitalGrade());
            doctorDetailInfo.setOpenRx(OPERATIONAL_OPEN_RX.equals(doctorInfoClient.getOperationalOpenRxStatus()));
            doctorDetailInfo.setFullRecommend(doctorInfoClient.getIsFullRecommend() == 1);
            doctorDetailInfo.setFamous(doctorInfoClient.getIsFamous() == 1);
            doctorDetailInfo.setCreatedTime(doctorInfoClient.getCreateTime());
            List<DoctorServiceInfoClientDTO> doctorServiceInfoList = doctorInfoClient.getDoctorServiceInfoList();
            if(CollectionUtil.isNotEmpty(doctorServiceInfoList)){
                for(DoctorServiceInfoClientDTO dto : doctorServiceInfoList){
                    if(Objects.nonNull(dto) && dto.getOpenDiscount() != null && dto.getOpenDiscount() == 1){
                        doctorDetailInfo.setHaveDiscount(true);
                        break;
                    }
                }
            }
            if (Objects.nonNull(doctorInfoClient.getDoctorTagDTOMap())) {
                Map<Integer, List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO>> doctorTagSearchDTOMap = new HashMap<>(8);
                doctorInfoClient.getDoctorTagDTOMap().forEach((k, v) -> {
                    List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO> doctorTagSearchs = new ArrayList<>();
                    v.forEach(doctorTagClientDTO -> {
                        com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO doctorTagSearch = new com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO();
                        BeanUtil.copyProperties(doctorTagClientDTO, doctorTagSearch);
                        doctorTagSearchs.add(doctorTagSearch);
                    });
                    doctorTagSearchDTOMap.put(k, doctorTagSearchs);
                });
                doctorDetailInfo.setDoctorTagSearchDTOMap(doctorTagSearchDTOMap);
            }
            if (CollectionUtil.isNotEmpty(doctorInfoClient.getDoctorServiceInfoList())) {
                List<DoctorServiceInfo> serviceList = doctorInfoClient.getDoctorServiceInfoList().stream().map(s -> {
                    DoctorServiceInfo doctorServiceInfo = new DoctorServiceInfo();
                    BeanUtil.copyProperties(s, doctorServiceInfo);
                    doctorServiceInfo.setBusinessType(s.getBusinessTypeId());
                    return doctorServiceInfo;
                }).collect(Collectors.toList());
                doctorDetailInfo.setDoctorServiceInfoList(serviceList);
            }
            doctorDetailInfoList.add(doctorDetailInfo);
        }
        Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap = doctorDetailInfoList.stream().collect(Collectors.toMap(DoctorDetailInfoDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
        if (log.isInfoEnabled()) {
            log.info("DoctorListServiceImpl->buildDoctorDetailInfoForDoctorList->doctorInfoDtoMap={}", JsonUtil.toJSONString(doctorInfoDtoMap));
        }
        return doctorInfoDtoMap;
    }

    /**
     * 分批查询 医生数据
     *
     * @param doctorIds
     * @param tenantType
     * @return
     */
    @JProfiler(jKey = UmpEndPointConstant.DOCTOR_LIST_SERVICE_QUERY_BASE_INFO_BY_ID_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorInfoClientDTO> queryBaseInfoByIds(List<Long> doctorIds, String tenantType, List<SortParam> sortParamList) {
        int queryCount = 200;
        if(doctorIds.size() < queryCount){
            DoctorListClientParam param = new DoctorListClientParam();
            param.setDoctorIdSet(Sets.newHashSet(doctorIds));
            //不限制测试医生
            param.setBaseTestDoctor(-1);
            param.setTenantId(tenantType);
            param.setPageIndex(1);
            param.setPageSize(queryCount);
            param.setStatus(-1);
            if (CollectionUtil.isNotEmpty(sortParamList)) {
                param.setSortParamList(sortParamList);
            }
            return doctorSearchRpc.queryDoctorInfoByEsParam(param);
        }

        List<List<Long>> partitions = Lists.partition(doctorIds, queryCount);
        List<DoctorInfoClientDTO> allDoctorInfoClientDTOS = new ArrayList<>();
        for(List<Long> partition : partitions){
            DoctorListClientParam param = new DoctorListClientParam();
            param.setDoctorIdSet(Sets.newHashSet(partition));
            //不限制测试医生
            param.setBaseTestDoctor(-1);
            param.setTenantId(tenantType);
            param.setPageIndex(1);
            param.setPageSize(queryCount);
            param.setStatus(-1);
            List<DoctorInfoClientDTO> doctorInfoClients = doctorSearchRpc.queryDoctorInfoByEsParam(param);

            if(CollectionUtils.isNotEmpty(doctorInfoClients)){
                allDoctorInfoClientDTOS.addAll(doctorInfoClients);
            }
        }
        return allDoctorInfoClientDTOS;
    }

    /**
     * 根据医生pin集合获取医生基本信息
     *
     * @param doctorPinList 医生列表配置
     * @return 医生基本信息
     */
    @Override
    public List<DoctorBaseDTO> queryBaseInfoByPins(List<String> doctorPinList) {
        if (CollectionUtil.isEmpty(doctorPinList)) {
            return null;
        }
        log.info("DoctorListServiceImpl -> queryBaseInfoByPins start, doctorPinList.size={}", doctorPinList.size());
        List<DoctorBaseDTO> doctorBaseDTOList = doctorSearchRpc.queryBaseInfoByPins(doctorPinList);
        return doctorBaseDTOList;
    }

    /**
     * 自定义查询医生列表
     * @param pin
     * @param pageIndex 页码,从1开始
     * @return
     */
    @Override
    public DoctorListResultDTO queryCustomDoctorList(String pin, Integer pageIndex, Integer pageSize,Integer channel, Map paramMap) {
        log.info("DoctorListServiceImpl.queryCustomDoctorList|入参pin:{},pageIndex:{},pageSize:{},paramMap:{}",pin,pageIndex,pageSize,JsonUtil.toJSONString(paramMap));
        String queryMark = String.valueOf(paramMap.get("queryMark"));
        String beneficialId = String.valueOf(paramMap.get("beneficialId"));
        if(StringUtil.isNotBlank(beneficialId)){
            queryMark = "rightItem";
        }
        //获取查询组件服务
        DoctorListSearchCustomService searchCustomService = (DoctorListSearchCustomService) ApplicationContextHelper.getBean(queryMark);
        if (Objects.isNull(searchCustomService)) {
            throw new BusinessException(BusinessErrorCode.UNSUPPORT_OPERATION);
        }
        //组件执行返回结果
        CustomDoctorListInfoDTO customRes = searchCustomService.buildCustomDoctorListInfo(pin, paramMap, Maps.newHashMap());
        List<DoctorListItemDTO> doctorListItemDTOS = new ArrayList<>();
        if (Objects.isNull(customRes)  || CollectionUtil.isEmpty(customRes.getDoctorIds())) {
            log.info("DoctorListServiceImpl.queryCustomDoctorList|queryMark:{}构建得到的医生id不存在",queryMark);
            //如果查不到医生，则返回默认空数据
            DoctorListResultDTO resultDTO = new DoctorListResultDTO();
            resultDTO.setPageSize(pageSize);
            resultDTO.setPageSize(pageSize);
            resultDTO.setHasNextPage(Boolean.FALSE);
            resultDTO.setTotalCount(0L);
            resultDTO.setDoctorList(Lists.newArrayList());
            return resultDTO;
        }
        //医生列表展示配置
        String config = customRes.getConfig();
        //医生列表查询补充DTO
        DoctorListSearchSupportDTO support = customRes.getDoctorListSearchSupport();
        if (Objects.isNull(support)) {
            support = new DoctorListSearchSupportDTO();
        }
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            support.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        support.setPin(pin);
        support.setChannel(channel);
        support.putParamContextObject("beneficialId", beneficialId);

        //医生IDs
        List<Long> doctorIds = customRes.getDoctorIds();
        //对医生进行分页查询
        int totalCount = doctorIds.size();
        pageIndex = pageIndex - 1;
        pageIndex = Math.min(pageIndex,totalCount / pageSize);
        Boolean hasNextPage = (pageIndex < totalCount / pageSize);
        doctorIds = doctorIds.subList(pageIndex * pageSize, Math.min(totalCount,(pageIndex+1) * pageSize));

        doctorListItemDTOS = this.queryDoctorListFrame(config, doctorIds, null, support, null);

        //医生列表排序(目前只针对服务包权益支持多医生、糖尿病用药问诊)
        if(StringUtil.isNotBlank(beneficialId)){
            doctorListItemDTOS = this.sortDoctorList(paramMap,doctorIds,pin,doctorListItemDTOS);
        }
        // doctorIds查询医生信息的时候，医生可能没有排班，所以返回的数量会少，这块打个补丁
        if (doctorListItemDTOS.size() < doctorIds.size()) {
            totalCount = totalCount - (doctorIds.size() - doctorListItemDTOS.size());
        }
        //构建要返回的数据
        DoctorListResultDTO doctorListResultDTO = new DoctorListResultDTO();
        doctorListResultDTO.setPageIndex(pageIndex);
        doctorListResultDTO.setPageSize(pageSize);
        doctorListResultDTO.setHasNextPage(hasNextPage);
        doctorListResultDTO.setTotalCount(Long.valueOf(totalCount));
        doctorListResultDTO.setDoctorList(doctorListItemDTOS);

        return doctorListResultDTO;

    }

    //医生列表排序
    @JProfiler(jKey = "DoctorListServiceImpl_sortDoctorList_sortDoctorList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorListItemDTO> sortDoctorList(Map paramMap,List<Long> doctorIds,String pin,List<DoctorListItemDTO> doctorListItemDTOS){
        Long beneficialId = Long.valueOf((String)paramMap.get("beneficialId"));
        try {
            UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(pin,beneficialId);
            if(ObjectUtils.isEmpty(userBeneficialDTO)){
                log.error("DoctorListServiceImpl.sortDoctorList -> 查询权益详情异常.");
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("服务包支持多医生列表查询权益详情异常！，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                return doctorListItemDTOS;
            }
            String sortConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_SORT_RULE, "");
            log.info("DoctorListServiceImpl.sortDoctorList -> sortConfig={}",sortConfig);
            if(ObjectUtils.isEmpty(sortConfig)){
                Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("服务包支持多医生列表排序规则ducc配置异常！，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
                log.error("DoctorListServiceImpl.sortDoctorList -> 权益医生列表排序规则ducc配置异常");
                return doctorListItemDTOS;
            }
            Map<String, Object> configMap = JsonUtil.parseObject(sortConfig, Map.class);
            if(ObjectUtils.isEmpty(userBeneficialDTO.getBeneficialAttribute())||ObjectUtils.isEmpty(configMap.get(userBeneficialDTO.getBeneficialAttribute().toString()))){
                return doctorListItemDTOS;
            }
            Map<String, String> ruleConfig = (Map<String, String>) configMap.get(userBeneficialDTO.getBeneficialAttribute().toString());
            log.info("DoctorListServiceImpl.sortDoctorList -> ruleConfig={}",ruleConfig);
            if(ObjectUtils.isEmpty(ruleConfig)){
                return doctorListItemDTOS;
            }
            String sortRule = ruleConfig.get("sortRule");
            String topRule = ruleConfig.get("topRule");
            DoctorListSortRuleUnit doctorListSortRuleUnit = (DoctorListSortRuleUnit) ApplicationContextHelper.getBean(sortRule);
            DoctorListTopRuleUnit doctorListTopRuleUnit = (DoctorListTopRuleUnit) ApplicationContextHelper.getBean(topRule);
            if(!ObjectUtils.isEmpty(doctorListSortRuleUnit)){
                doctorIds = doctorListSortRuleUnit.doctorSort(beneficialId,doctorIds,userBeneficialDTO,doctorListItemDTOS);
            }
            if(!ObjectUtils.isEmpty(doctorListTopRuleUnit)){
                doctorIds = doctorListTopRuleUnit.topDoctor(doctorIds,pin,userBeneficialDTO);
            }
            HashMap<Long,DoctorListItemDTO> doctorInfoMap = new HashMap<>();
            for(DoctorListItemDTO dto:doctorListItemDTOS){
                doctorInfoMap.put(dto.getDoctorId(),dto);
            }
            List<DoctorListItemDTO> dtos = new LinkedList<>();
            for(Long docId:doctorIds){
                if(Objects.nonNull(doctorInfoMap.get(docId))){
                    dtos.add(doctorInfoMap.get(docId));
                }
            }
            return dtos;
        }catch (Exception e){
            log.error("DoctorListServiceImpl.sortDoctorList -> 查询权益详情异常。",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.MUTI_DOCTOR_LIST_AND_PAGE, String.format("服务包支持多医生列表查询权益详情异常！，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));
        }
        return doctorListItemDTOS;
    }

    /**
     * plus v2.0实验
     * @param userPin
     * @return
     */
    private PageTouchstoneResult grayOfPlusV2(String userPin){
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName("plusv2");
        dto.setPin(userPin==null? GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        log.info("DoctorListServiceImpl.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }

    /**
     * 获取问诊单场景值
     * @param serviceType
     * @param businessType
     * @param sceneCode
     * @param tenantId
     * @param businessSource
     * @param isYiZhen
     * @return
     */
    private Integer getBusinessScene(Integer serviceType, Integer businessType, String sceneCode, String tenantId, String businessSource, Boolean isYiZhen) {
        Map<String, Object> param = new HashMap<>();
        param.put("serviceType", serviceType);
        param.put("businessType", businessType);
        param.put("sceneCode", sceneCode);
        param.put("tenantId", tenantId);
        param.put("businessSource", businessSource);
        param.put("isYiZhen", isYiZhen);
        Integer businessScene = (Integer) vegaService.executeScript("SkuAndBusinessSceneScript", param);
        return businessScene;
    }
}
