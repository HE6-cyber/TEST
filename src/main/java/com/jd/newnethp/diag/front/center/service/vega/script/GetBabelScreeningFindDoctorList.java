package com.jd.newnethp.diag.front.center.service.vega.script;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.algorithm.engineering.search.export.param.NumberRangeParam;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.domain.ColorRequest;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.common.domain.search.SimpleConfig;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.CommonQueryDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.out.PeopleNewsService;
import com.jd.newnethp.diag.front.center.service.search.SimpleConfigService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 通天塔筛选找医生列表
 *
 * @author lijingyi30
 * @date 2024-08-07 13:49
 */
public class GetBabelScreeningFindDoctorList extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetBabelScreeningFindDoctorList.class);

    /**
     * configId
     */
    private static final String CONFIG_ID = "configId";

    /**
     * userPin-pin
     */
    private static final String PIN = "pin";
    /**
     * body
     */
    private static final String BODY = "body";

    /**
     * useScene
     */
    private static final String USE_SCENE = "useScene";
    /**
     * tenantId
     */
    private static final String TENANT_ID = "tenantId";
    /**
     * tenantType
     */
    private static final String TENANT_TYPE = "tenantType";
    /**
     * keyWords
     */
    private static final String KEY_WORDS = "keyWords";
    /**
     * extendInfo
     */
    private static final String EXTEND_INFO = "extendInfo";
    /**
     * topDoctorList
     */
    private static final String TOP_DOCTOR_LIST = "topDoctorList";
    /**
     * pageIndex
     */
    private static final String PAGE_INDEX = "pageIndex";
    /**
     * 接口返回值-结果
     */
    private static final String DOCTOR_LIST_RESULT_DTO = "doctorListResultDTO";
    @Resource
    private SimpleConfigService simpleConfigService;
    @Autowired
    private DoctorListService doctorListService;
    /**
     * 人民日报相关 人民日报用户pin和accessToken绑定
     */
    @Autowired
    private PeopleNewsService peopleNewsService;
    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 调用方-人民日报（主数据定义）
     */
    private static final Integer CALLER_RMRB = 2;
    @Resource
    private VegaService vegaService;
    // keyWords只有以下元素，则未筛选
    private static final Set<String> ALLOWED_KEYS = new HashSet<>(Arrays.asList(
            "querySentence", "sortItem", "isSettled",
            "advert", "doctorListScence", "uuid"
    ));

    // 判断用户是否未筛选
    public static boolean isSelectedByUser(Map<String, Object> inputMap) {
        if (MapUtils.isNotEmpty(inputMap) && StringUtil.isNotBlank((String) inputMap.get("querySentence"))) {
            return true;
        }
        // 检查 inputMap 的所有 key 是否都在允许的 key 集合中
        for (String key : inputMap.keySet()) {
            if (!ALLOWED_KEYS.contains(key)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Object run(Binding binding) {
        logger.info("GetBabelScreeningFindDoctorList -> run,脚本逻辑开始执行,binding={}", JsonUtil.toJSONString(binding));
        Map result = new HashMap();
        DoctorListResultDTO dto = new DoctorListResultDTO();
        Map map = new HashMap();
        Map param = binding.getVariables();
        Map keyWords = (Map) param.get(KEY_WORDS);
        Integer pageNo = (Integer) param.get(PAGE_INDEX);
        String userPin = (String) param.get(PIN);
        Integer pageSize = (Integer) param.get("pageSize");
        String pageType = (String) param.get("pageType");
        String pvId = (String) param.get("pvId");
        List<Long> excludeId = new ArrayList<>();
        if (StringUtil.isNotBlank(pvId) && jimRedisService.exsits(pvId)) {
            String excludeIdStr = jimRedisService.get(pvId);
            excludeId = JsonUtil.parseArray(excludeIdStr, Long.class);
        }
        // 是否查置顶医生
        Boolean isQueryIncludeDoctor = false;
        if (Objects.nonNull(keyWords)) {
            // 前端入参转化，将预约日期与价格区间转化成算法需要的格式
            paramConvert(keyWords);
        }
        param.put(EXTEND_INFO, new HashMap<>());
        List<Long> doctorIdList = new ArrayList<>();
        List<Long> interDoctorIdList = new ArrayList<>();
        DoctorListResultDTO interDoctorList = new DoctorListResultDTO();
        String configId = (String) param.get(CONFIG_ID);
        // 垂搜的configId特殊处理
        if (pageType.equals("chuisou") && StringUtil.isNotBlank(configId)) {
            param.put("useScene", "mentalHealth");
            SimpleConfig searchCriteriaConfig = simpleConfigService.queryByConfigId(Long.valueOf(configId));
            if (Objects.isNull(searchCriteriaConfig) || StringUtil.isBlank(searchCriteriaConfig.getConfigContent())) {
                configId = null;
            }else {
                // 获取置顶医生id
                String config = searchCriteriaConfig.getConfigContent();
                JSONObject jsonObject = JsonUtil.parseObject(config);
                configId = jsonObject.getString("configId");
            }
        }
        SimpleConfig config = new SimpleConfig();
        if (StringUtil.isNotBlank(configId)) {
            config = getConfig(Long.valueOf(configId), doctorIdList, interDoctorIdList);
        }
        List allTopDoctor = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(doctorIdList)) {
            allTopDoctor.addAll(doctorIdList);
        }
        if (CollectionUtil.isNotEmpty(excludeId)) {
            allTopDoctor.addAll(excludeId);
        }
        // 配置了置顶医生，才查找置顶医生,在查垂搜列表的入参中放入置顶医生
        map.put(PIN, userPin);
        // 判断isNext，不为空，且isNext为false则查第一个接口，传入过滤条件，得到置顶列表，如果第一个置顶列表数量不够，则查第二个接口补齐，翻页标识置为true
        // 如果第一个接口没查完，翻页标识置为isNext=false，继续查第一个接口
        // 第一个接口查完了，isNext=true
        // 确保页码在有效范围内
        Boolean isNext = (Boolean) param.get("isNext");
        // 用户是否做了筛选，未做筛选，不需要筛选置顶医生
        // 判断isNext，不为空，且isNext为false则查第一个接口，传入过滤条件，得到置顶列表，如果第一个置顶列表数量不够，则查第二个接口补齐，翻页标识置为true
        if (isSelectedByUser(keyWords) && Objects.nonNull(isNext) && !isNext && CollectionUtil.isNotEmpty(interDoctorIdList)) {
            List<String> stringList = interDoctorIdList.stream().map(String::valueOf).collect(Collectors.toList());
            param.put("includeDocIds", stringList);
            map.put(BODY, JsonUtil.toJSONString(param));
            Result<DoctorListResultDTO> jsfResult = queryAiDoctorList(map, "doctorFilter");
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null && CollectionUtil.isNotEmpty(jsfResult.getData().getDoctorList())) {
                interDoctorList = jsfResult.getData();
                // 还有下一页，不查下一个接口
                if (interDoctorList.getHasNextPage()) {
                    isNext = false;
                } else {
                    isNext = true;
                }
                allTopDoctor.add(interDoctorList.getDoctorList());
                // 数量查够了，放入置顶医生即可返回
                if (interDoctorList.getDoctorList().size() >= pageSize) {
                    if (pageNo == 1 && CollectionUtil.isNotEmpty(doctorIdList)) {
                        DoctorListResultDTO topDoctor = queryCommonDoctorList(param, doctorIdList);
                        interDoctorList.getDoctorList().addAll(0, topDoctor.getDoctorList());
                    }
                    Map<String, Object> extendInfo = Objects.isNull(interDoctorList.getExtendInfo()) ? new HashMap<>() : interDoctorList.getExtendInfo();
                    extendInfo.put("hospitalTabShow", false);
                    extendInfo.put("hideDaWei", true);
                    extendInfo.put("isNext", isNext);
                    interDoctorList.setExtendInfo(extendInfo);
                    interDoctorList.setHasNextPage(true);
                    jimRedisService.setEx(interDoctorList.getPvId(), JSONObject.toJSONString(allTopDoctor), 30, TimeUnit.MINUTES);
                    if (pageType.equals("chuisou")) {
                        return JsonUtil.parseObject(JSONObject.toJSONString(interDoctorList), Map.class);
                    }
                    result.put(DOCTOR_LIST_RESULT_DTO, interDoctorList);
                    return result;
                }
            }
        }
        // 有configId，查运营配置的干扰条件，聚合筛选条件；没有configId，则直接按照前端入参查垂搜医生列表
        // 聚合筛选条件，判断是否查通用医生列表
        if (Objects.nonNull(configId) && isQueryCommonDoctorList(config, param)) {
            if (CollectionUtil.isEmpty(doctorIdList)) {
                return result;
            }
            if (pageType.equals("chuisou")) {
                return JsonUtil.parseObject(JSONObject.toJSONString(queryCommonDoctorList(param, doctorIdList)), Map.class);
            }
            return queryCommonDoctorListResult(param, doctorIdList);
        }

        isQueryIncludeDoctor = CollectionUtil.isNotEmpty(interDoctorIdList) && CollectionUtil.isNotEmpty(interDoctorList.getDoctorList()) && interDoctorList.getDoctorList().size() < pageSize;
        if (isQueryIncludeDoctor) {
            param.put("pageSize", pageSize - interDoctorList.getDoctorList().size());
        }
        if (!isQueryIncludeDoctor && CollectionUtil.isNotEmpty(interDoctorList.getDoctorList())) {
            // 减去置顶页数
            Integer afterPageNo = pageNo - (int) Math.floor((double) interDoctorList.getDoctorList().size() / pageSize);
            param.put("pageIndex", afterPageNo);
        }
        // 查找垂搜医生列表
        if (CollectionUtil.isNotEmpty(doctorIdList) && pageNo == 1) {
            param.put(TOP_DOCTOR_LIST, doctorIdList);
        }
        param.put("excludeDocIds", allTopDoctor);
        param.put("includeDocIds", null);
        map.put(BODY, JsonUtil.toJSONString(param));
        map.put(PIN, userPin);
        Result<DoctorListResultDTO> jsfResult = queryAiDoctorList(map, null);
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            dto = jsfResult.getData();
            if (isQueryIncludeDoctor) {
                if (pageNo == 1 && CollectionUtil.isNotEmpty(doctorIdList)) {
                    dto.getDoctorList().addAll(doctorIdList.size(), interDoctorList.getDoctorList());
                } else {
                    dto.getDoctorList().addAll(0, interDoctorList.getDoctorList());
                }
            }
            Map<String, Object> extendInfo = Objects.isNull(dto.getExtendInfo()) ? new HashMap<>() : dto.getExtendInfo();
            extendInfo.put("hospitalTabShow", false);
            extendInfo.put("hideDaWei", true);
            extendInfo.put("isNext", true);
            extendInfo.remove("operationalPositionInfoList");
            dto.setExtendInfo(extendInfo);
        }
        jimRedisService.setEx(dto.getPvId(), JSONObject.toJSONString(allTopDoctor), 30, TimeUnit.MINUTES);
        if (pageType.equals("chuisou")) {
            return JsonUtil.parseObject(JSONObject.toJSONString(dto), Map.class);
        }
        result.put(DOCTOR_LIST_RESULT_DTO, dto);
        return result;
    }

    /**
     * 前端入参格式转化
     */
    private void paramConvert(Map keyWords) {
        // 将前端入参的List<Map>转成Set<NumberRangeParam>
        List<Map<String, Object>> mapSet = (List<Map<String, Object>>) keyWords.get("numberRangeParams");
        Set<NumberRangeParam> numberRangeParamSelect = new HashSet<>();
        if (CollectionUtil.isNotEmpty(mapSet)) {
            for (int i = 0; i < mapSet.size(); i++) {
                if (MapUtils.isNotEmpty(mapSet.get(i))) {
                    Map<String, Object> object = mapSet.get(i);
                    NumberRangeParam numberRangeParam = new NumberRangeParam();
                    numberRangeParam.setMax(new BigDecimal((Integer) object.get("max")));
                    numberRangeParam.setMin(new BigDecimal((Integer) object.get("min")));
                    numberRangeParamSelect.add(numberRangeParam);
                }
            }
            keyWords.put("numberRangeParams", numberRangeParamSelect);
        }
        // 将 bookingDateList 和 bookingTimeRangeList 拼接成算法需要的时间参数：bookingSchedulingTimeList
        //"bookingSchedulingTimeList":[{"stime":"2024-08-15 09:00", "etime":"2024-08-15 11:00"},{}]
        //"bookingDateList":["2024-08-27","2024-08-28","2024-08-29"],
        //"bookingTimeRangeList":["08:00-12:00","13:00-18:00"]
        Set<Integer> serviceSeclect = (Set<Integer>) keyWords.get("doctorServiceTypeIds");

        List<Map<String, String>> bookingSchedulingTimeList = new ArrayList<>();
        List<String> bookingDateList = (List<String>) keyWords.get("bookingDateList");
        List<String> bookingTimeRangeList = (List<String>) keyWords.get("bookingTimeRangeList");
        if (CollectionUtil.isNotEmpty(bookingTimeRangeList) && CollectionUtil.isNotEmpty(bookingDateList)) {
            for (String bookingDate : bookingDateList) {
                for (String bookingTimeRange : bookingTimeRangeList) {
                    if (StringUtil.isNotBlank(bookingDate) && StringUtil.isNotBlank(bookingTimeRange)) {
                        String[] parts = bookingTimeRange.split("-");
                        if (StringUtil.isBlank(parts[0]) || StringUtil.isBlank(parts[1])) {
                            continue;
                        }
                        String stime = bookingDate + " " + parts[0].trim();
                        String etime = bookingDate + " " + parts[1].trim();
                        Map<String, String> bookingSchedulingTime = new HashMap<>();
                        bookingSchedulingTime.put("stime", stime);
                        bookingSchedulingTime.put("etime", etime);
                        bookingSchedulingTimeList.add(bookingSchedulingTime);
                    }
                }
            }
            // 通天塔设计时，预约时间与预约日期互斥,预约日期对应加号服务，预约时间对应音视频服务。同时选了服务及日期/时间，以日期或时间选择为准。
            if (CollectionUtil.isEmpty(serviceSeclect) || (!serviceSeclect.contains(2) && !serviceSeclect.contains(3)) || (serviceSeclect.contains(2) && serviceSeclect.contains(3))) {
                keyWords.put("doctorVideoSchedulingTimes", new ArrayList<>(bookingSchedulingTimeList));
                keyWords.put("doctorAudioSchedulingTimes", new ArrayList<>(bookingSchedulingTimeList));
                serviceSeclect = new HashSet<>();
                serviceSeclect.add(2);
                serviceSeclect.add(3);
                keyWords.put("doctorServiceTypeIds", serviceSeclect);
            } else if (serviceSeclect.contains(2)) {
                keyWords.put("doctorVideoSchedulingTimes", bookingSchedulingTimeList);
                serviceSeclect.clear();
                serviceSeclect.add(2);
            } else if (serviceSeclect.contains(3)) {
                keyWords.put("doctorAudioSchedulingTimes", bookingSchedulingTimeList);
                serviceSeclect.clear();
                serviceSeclect.add(3);
            }
        }
        List<Map<String, String>> numberPlusBookingSchedulingTimeList = new ArrayList<>();
        List<String> numberPlusBookingDateList = (List<String>) keyWords.get("numberPlusBookingDateList");
        List<String> numberPlusTimeRangeList = (List<String>) keyWords.get("numberPlusTimeRangeList");

        if (CollectionUtil.isNotEmpty(numberPlusBookingDateList) && CollectionUtil.isNotEmpty(numberPlusTimeRangeList)) {
            for (String bookingDate : numberPlusBookingDateList) {
                for (String bookingTimeRange : numberPlusTimeRangeList) {
                    if (StringUtil.isNotBlank(bookingDate) && StringUtil.isNotBlank(bookingTimeRange)) {
                        String[] parts = bookingTimeRange.split("-");
                        if (StringUtil.isBlank(parts[0]) || StringUtil.isBlank(parts[1])) {
                            continue;
                        }
                        String stime = bookingDate + " " + parts[0].trim();
                        String etime = bookingDate + " " + parts[1].trim();
                        Map<String, String> bookingSchedulingTime = new HashMap<>();
                        bookingSchedulingTime.put("stime", stime);
                        bookingSchedulingTime.put("etime", etime);
                        numberPlusBookingSchedulingTimeList.add(bookingSchedulingTime);
                    }
                }
            }
            if (CollectionUtil.isNotEmpty(numberPlusBookingSchedulingTimeList)) {
                keyWords.put("doctorOutpatientPlusSchedulingTimes", numberPlusBookingSchedulingTimeList);
                serviceSeclect = new HashSet<>();
                serviceSeclect.add(19);
                keyWords.put("doctorServiceTypeIds", serviceSeclect);
            }
        }
    }

    // 获取配置
    private SimpleConfig getConfig(Long configId, List<Long> doctorIdList, List<Long> interDoctorIdList) {
        // 获取ducc中的楼层配置
        SimpleConfig searchCriteriaConfig = simpleConfigService.queryByConfigId(configId);
        logger.info("GetBabelScreeningFindDoctorList->getDoctorIdListFromConfig,searchCriteriaConfig={}", JsonUtil.toJSONString(searchCriteriaConfig));
        if (Objects.isNull(searchCriteriaConfig) || StringUtil.isBlank(searchCriteriaConfig.getConfigContent())) {
            return searchCriteriaConfig;
        }
        // 获取置顶医生id
        String config = searchCriteriaConfig.getConfigContent();
        JSONObject jsonObject = JsonUtil.parseObject(config);
        JSONArray topDoctorList = jsonObject.getJSONArray(TOP_DOCTOR_LIST);
        String selectDoctorList = jsonObject.getString("selectDoctorList");
        if (StringUtil.isNotBlank(selectDoctorList)) {
            // 按逗号分割字符串
            String[] parts = selectDoctorList.split(",");

            // 遍历每个部分并转为 Long
            for (String part : parts) {
                interDoctorIdList.add(Long.parseLong(part));
            }
        }
        if (Objects.nonNull(topDoctorList)) {
            for (Object obj : topDoctorList) {
                Map<String, String> doc = (Map<String, String>) obj;
                if (MapUtils.isNotEmpty(doc) && StringUtil.isNotBlank(doc.get("doctorId"))) {
                    String doctorId = doc.get("doctorId");
                    doctorIdList.add(Long.parseLong(doctorId));
                }
            }
        }
        return searchCriteriaConfig;
    }

    /**
     * 获取配置医生列表、筛选条件聚合
     */
    private Boolean isQueryCommonDoctorList(SimpleConfig searchCriteriaConfig, Map param) {
        // 获取ducc中的楼层配置
        logger.info("GetBabelScreeningFindDoctorList->getDoctorIdListFromConfig,searchCriteriaConfig={}", JsonUtil.toJSONString(searchCriteriaConfig));
        if (Objects.isNull(searchCriteriaConfig) || StringUtil.isBlank(searchCriteriaConfig.getConfigContent())) {
            return false;
        }
        // 获取置顶医生id
        String config = searchCriteriaConfig.getConfigContent();
        JSONObject jsonObject = JsonUtil.parseObject(config);
        Map keyWords = (Map) param.get(KEY_WORDS);
        // 获取运营配置筛选条件
        JSONObject condition = jsonObject.getJSONObject("condition");
        List<Integer> provinceList = (List<Integer>) condition.get("provinceList");
        List<List<Integer>> department = (List<List<Integer>>) condition.get("department");
        // 科室特殊处理，只取二级科室
        List<Integer> secondDepartmentIdList = new ArrayList();
        if (CollectionUtil.isNotEmpty(department)) {
            for (List<Integer> d : department) {
                if (d.size() >= 2 && Objects.nonNull(d.get(1))) {
                    secondDepartmentIdList.add(d.get(1));
                }
            }
        }
        Set<Integer> serviceTypeList = (Set<Integer>) condition.get("serviceTypeList");
        Set<Integer> doctorTitleList = (Set<Integer>) condition.get("doctorTitleList");
        List<String> doctorTypeList = (List<String>) condition.get("doctorTypeList");

        // 价格特殊处理，将配置格式转化成算法需要的入参格式
        List<String> numberRangeParamsConfig = (List<String>) condition.get("numberRangeParams");
        Set<NumberRangeParam> numberRangeParams = new HashSet<>();
        for (String numberRangeParam : numberRangeParamsConfig) {
            numberRangeParams.add(JsonUtil.parseObject(numberRangeParam, NumberRangeParam.class));
        }

        // 如果入参没有省id，则取运营配置的条件；如果入参有省id，且运营配置id不为空，如果省id不包含在配置的省id列表中，则不去查ai垂搜接口
        if (CollectionUtil.isNotEmpty(provinceList)) {
            if (!keyWords.containsKey("provinceId")) {
                keyWords.put("provinceIdList", provinceList);
            } else if (!provinceList.contains((Integer) keyWords.get("provinceId"))) {
                return true;
            }
        }

        // 二级科室同省
        if (CollectionUtil.isNotEmpty(secondDepartmentIdList)) {
            if (!keyWords.containsKey("secondDepartmentId")) {
                keyWords.put("secondDepartmentIdList", secondDepartmentIdList);
            } else if (!secondDepartmentIdList.contains((Integer) keyWords.get("secondDepartmentId"))) {
                return true;
            }
        }

        // 医生服务类型处理
        if (CollectionUtil.isNotEmpty(serviceTypeList)) {
            Set<Integer> serviceSeclect = (Set<Integer>) keyWords.get("doctorServiceTypeIds");
            // 如果运营配置了前置条件，取交集；如果没有配前置条件，不做处理
            if (CollectionUtil.isNotEmpty(serviceSeclect)) {
                serviceTypeList.retainAll(serviceSeclect);
                if (CollectionUtil.isEmpty(serviceTypeList)) {
                    return true;
                }
            }
            keyWords.put("doctorServiceTypeIds", serviceTypeList);
        }

        // 医生职称处理
        if (CollectionUtil.isNotEmpty(doctorTitleList)) {
            Set<Integer> doctorTitleIds = (Set<Integer>) keyWords.get("doctorTitleIds");
            if (CollectionUtil.isNotEmpty(doctorTitleIds)) {
                doctorTitleList.retainAll(doctorTitleIds);
                if (CollectionUtil.isEmpty(doctorTitleList)) {
                    return true;
                }
            }
            keyWords.put("doctorTitleIds", doctorTitleList);
        }

        // 如果运营配置了isExpert，无论用户是否选择，在isExpert中筛选
        // 如果运营配置了selfEmployedDoc，无论用户是否选择，在selfEmployedDoc中筛选
        if (CollectionUtil.isNotEmpty(doctorTypeList)) {
            if (doctorTypeList.contains("isExpert")) {
                keyWords.put("isExpert", true);
            }
            if (doctorTypeList.contains("selfEmployedDoc")) {
                keyWords.put("selfEmployedDoc", true);
            }
        }

        // 价格处理
        // 获取前端入参的价格
        Set<NumberRangeParam> numberRangeParamSelect = new HashSet<>();
        if (Objects.nonNull(keyWords.get("numberRangeParams"))) {
            numberRangeParamSelect = (Set<NumberRangeParam>) keyWords.get("numberRangeParams");
        }
        // 如果运营配置不为空，与前端入参取价格交集
        if (CollectionUtil.isNotEmpty(numberRangeParams)) {
            if (CollectionUtil.isNotEmpty(numberRangeParamSelect)) {
                // 给运营配置价格与用户选择的价格取交集
                numberRangeParams = getIntersection(numberRangeParams, numberRangeParamSelect);
                if (CollectionUtil.isEmpty(numberRangeParams)) {
                    return true;
                }
            }
            // 前端入参为空，取运营配置的价格区间
            keyWords.put("numberRangeParams", numberRangeParams);
        }
        String hospitalId = jsonObject.getString("hospitalId");
        // 医院处理
        if (StringUtil.isNotBlank(hospitalId)) {
            keyWords.put("hospitalId", Long.valueOf(hospitalId));
        }
        return false;
    }

    /**
     * 给两个集合取交集
     *
     * @param list1
     * @param list2
     * @return
     */
    private static Set<NumberRangeParam> getIntersection(Set<NumberRangeParam> list1, Set<NumberRangeParam> list2) {
        Set<NumberRangeParam> resultList = new HashSet<>();
        for (NumberRangeParam numberRangeParam1 : list1) {
            for (NumberRangeParam numberRangeParam2 : list2) {
                if (Objects.nonNull(numberRangeParam1) && Objects.nonNull(numberRangeParam2) && isOverlapping(numberRangeParam1, numberRangeParam2)) {
                    resultList.add(numberRangeParam1);
                }
            }
        }
        return resultList;
    }

    /**
     * 判断两个NumberRangeParam的值是否相等
     *
     * @param param1
     * @param param2
     * @return
     */
    private static boolean isOverlapping(NumberRangeParam param1, NumberRangeParam param2) {
        BigDecimal min1 = param1.getMin();
        BigDecimal max1 = param1.getMax();
        BigDecimal min2 = param2.getMin();
        BigDecimal max2 = param2.getMax();
        boolean minEqual = (min1 == null && min2 == null) || (min1 != null && min1.equals(min2));
        boolean maxEqual = (max1 == null && max2 == null) || (max1 != null && max1.equals(max2));
        return minEqual && maxEqual;
    }

    /**
     * 查通用医生列表
     *
     * @param param
     * @param doctorIdList
     * @return
     */
    private Map queryCommonDoctorListResult(Map param, List<Long> doctorIdList) {
        CommonQueryDoctorListParam commonQueryDoctorListParam = new CommonQueryDoctorListParam();
        commonQueryDoctorListParam.setPin((String) param.get(PIN));
        commonQueryDoctorListParam.setChannel(DiagChannelEnum.MP.getChannel());
        commonQueryDoctorListParam.setPageIndex(1);
        commonQueryDoctorListParam.setPageSize(doctorIdList.size());
        commonQueryDoctorListParam.setDoctorIds(doctorIdList);
        commonQueryDoctorListParam.setUseScene((String) param.get(USE_SCENE));
        commonQueryDoctorListParam.setChannel((Integer) param.get("channel"));
        Map<String, Object> extendInfo = new HashMap<>();
        extendInfo.put(TENANT_TYPE, param.get(TENANT_ID));
        commonQueryDoctorListParam.setExtendInfo(extendInfo);
        DoctorListResultDTO doctorListResultDTO = doctorListService.commonQueryDoctorList(commonQueryDoctorListParam);
        Map result = new HashMap();
        result.put(DOCTOR_LIST_RESULT_DTO, doctorListResultDTO);
        return result;
    }

    /**
     * 查通用医生列表
     *
     * @param param
     * @param doctorIdList
     * @return
     */
    private DoctorListResultDTO queryCommonDoctorList(Map param, List<Long> doctorIdList) {
        CommonQueryDoctorListParam commonQueryDoctorListParam = new CommonQueryDoctorListParam();
        commonQueryDoctorListParam.setPin((String) param.get(PIN));
        commonQueryDoctorListParam.setChannel(DiagChannelEnum.MP.getChannel());
        commonQueryDoctorListParam.setPageIndex(1);
        commonQueryDoctorListParam.setPageSize(doctorIdList.size());
        commonQueryDoctorListParam.setDoctorIds(doctorIdList);
        commonQueryDoctorListParam.setUseScene((String) param.get(USE_SCENE));
        commonQueryDoctorListParam.setChannel((Integer) param.get("channel"));
        Map<String, Object> extendInfo = new HashMap<>();
        extendInfo.put(TENANT_TYPE, param.get(TENANT_ID));
        commonQueryDoctorListParam.setExtendInfo(extendInfo);
        DoctorListResultDTO doctorListResultDTO = doctorListService.commonQueryDoctorList(commonQueryDoctorListParam);
        doctorListResultDTO.setHasNextPage(false);
        return doctorListResultDTO;
    }

    /**
     * 查垂搜医生列表
     *
     * @param map
     * @return
     */

    private Result<DoctorListResultDTO> queryAiDoctorList(Map map, String scene) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.DOCTOR_LIST_SERVICE_COMMON_QUERY_LIST_UMP);
        CallerInfo usageScenarioCallerInfo = null;
        try {
            logger.info("GetBabelScreeningFindDoctorList-->queryDoctorList,param:{}", JsonUtil.toJSONString(map));
            ColorRequest gwRequest = new ColorRequest(map);
            String userPin = gwRequest.getPin();
            QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam();
            JSONObject jsonObject = JsonUtil.parseObject(gwRequest.getBody());
            if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get(KEY_WORDS))) {
                queryDoctorListParam = jsonObject.getObject(KEY_WORDS, QueryDoctorListParam.class);
            }
            queryDoctorListParam.setPageIndex(Objects.isNull(jsonObject.getInteger("pageIndex")) ? 0 : jsonObject.getInteger("pageIndex"));
            queryDoctorListParam.setPageSize(Objects.isNull(jsonObject.getInteger("pageSize")) ? 10 : jsonObject.getInteger("pageSize"));
            queryDoctorListParam.setChannel(jsonObject.getInteger("channel"));
            queryDoctorListParam.setLng(jsonObject.getDouble("lon"));
            queryDoctorListParam.setLat(jsonObject.getDouble("lat"));
            queryDoctorListParam.setSceneCode(jsonObject.getString("sceneCode"));
            queryDoctorListParam.setLocal(jsonObject.getBoolean("local"));
            queryDoctorListParam.setStrongRec(jsonObject.getBoolean("strongRec"));
            queryDoctorListParam.setSelfEmployedDoc(jsonObject.getBoolean("selfEmployedDoc"));
            queryDoctorListParam.setTenantId(jsonObject.getString("tenantId"));
            queryDoctorListParam.setHyEntry(jsonObject.getString("hyEntry"));
            if (Objects.nonNull(jsonObject.get("excludeDocIds"))) {
                queryDoctorListParam.setExcludeDocIds((List<Long>) jsonObject.get("excludeDocIds"));
            }
            if (Objects.nonNull(jsonObject.get("includeDocIds"))) {
                queryDoctorListParam.setIncludeDocIds((List<String>) jsonObject.get("includeDocIds"));
            }
            // 首次请求pvId为空，后端生成pvId与logId（值相同），翻页时前端携带后端返回的pvId，后端重新生成logId
            String pvId = StringUtil.isBlank(jsonObject.getString("pvId")) ? UUID.randomUUID().toString() : jsonObject.getString("pvId");
            String logId = StringUtil.isBlank(jsonObject.getString("pvId")) ? pvId : UUID.randomUUID().toString();
            queryDoctorListParam.setPvId(pvId);
            queryDoctorListParam.setLogId(logId);
            queryDoctorListParam.setUserPin(userPin);
            if (Objects.nonNull(jsonObject.get(TOP_DOCTOR_LIST))) {
                queryDoctorListParam.setTopDoctorList((List<Long>) jsonObject.get(TOP_DOCTOR_LIST));
            }
            if (StringUtil.isNotBlank(scene)) {
                queryDoctorListParam.setScene(scene);
            }
            queryDoctorListParam.setSceneCode("babelTowerDoctorList");
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.DOCTOR_LIST_EXPORT_QUERY_DOCTOR_LIST_UMP + "_" + queryDoctorListParam.getSceneCode() + "_" + queryDoctorListParam.getDoctorListScence());
            // 如果是人民日报调用，写入用户pin和accessToken绑定关系
            if (StringUtil.isNotBlank(userPin) && CALLER_RMRB.equals(queryDoctorListParam.getCaller())) {
                jsonObject.put("tenantType", TenantTypeEnum.JD_RMRB.getCode());
                map.put("body", jsonObject.toJSONString());
                CompletableFuture.runAsync(() -> peopleNewsService.saveUserPinOnAccessToken(map));
            }
            DoctorListResultDTO doctorListResult = new DoctorListResultDTO();
            // 有置顶医生，查置顶医生+垂搜列表；没有置顶医生，只查垂搜列表
            if (Objects.nonNull(jsonObject.get(TOP_DOCTOR_LIST)) && StringUtil.isBlank(scene)) {
                doctorListResult = doctorListService.queryBabelDoctorList(queryDoctorListParam);
            } else {
                doctorListResult = doctorListService.queryDoctorList(queryDoctorListParam);
            }
            // 医生列表能力扩展点
            this.executeScriptExtend(queryDoctorListParam, doctorListResult);
            logger.info("GetBabelScreeningFindDoctorList-->queryDoctorList,result:{}", JsonUtil.toJSONString(doctorListResult));
            if (Objects.nonNull(doctorListResult)) {
                return JsfResultUtil.buildSuccessJsfResult(doctorListResult);
            } else {
                return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.HAVE_NO_DATA);
            }
        } catch (BusinessException e) {
            UmpUtil.getInstance().error(callerInfo);
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            logger.warn("GetBabelScreeningFindDoctorList-->queryDoctorList,业务处理异常:{}", e.getMessage());
            return JsfResultUtil.buildJsfResult(e.getErrorCode());
        } catch (Throwable e) {
            logger.error("GetBabelScreeningFindDoctorList-->queryDoctorList,系统异常", e);
            UmpUtil.getInstance().error(callerInfo);
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            return JsfResultUtil.buildJsfFaultResult();
        } finally {
            UmpUtil.getInstance().end(callerInfo);
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
    }

    private void executeScriptExtend(QueryDoctorListParam queryDoctorListParam, DoctorListResultDTO doctorListResult) {
        Map<String, Object> param = new HashMap<>();
        param.put("queryDoctorListParam", queryDoctorListParam);
        param.put("doctorListResult", doctorListResult);
        vegaService.executeScript("DoctorListExtendScript", param);
    }


}
