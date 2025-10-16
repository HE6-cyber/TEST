package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.AIGuideBo;
import com.jd.newnethp.diag.front.center.common.domain.AIGuideTree;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoBaseQueryClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生列表能力扩展脚本
 *
 * @author pengdeman
 */
public class DoctorListExtendScript extends SingletonScript {

    /**
     * 医生列表京医服务专区广告位是否展示
     */
    private final String JD_DOCTOR_SERVICE_AREA_SHOW = "jdDoctorServiceAreaShow";
    /**
     * 医生列表中京医服务极速入口卡片的位置
     */
    private final String JD_DOCTOR_SERVICE_LOCATION = "jdDoctorServiceLocation";
    /**
     * 医生列表快速问医生广告位是否展示
     */
    private final String FAST_ASK_DOCTOR_AREA_SHOW = "fastAskDoctorAreaShow";
    /**
     * 医生列表中极速问诊入口卡片的位置
     */
    private final String FAST_ASK_DOCTOR_LOCATION = "fastAskDoctorLocation";

    /**
     * 搜索无结果数据展示区域是否展示，默认展示，true展示，false不展示
     */
    private final String SEARCH_NOT_DATA_AREA_SHOW = "searchNotDataAreaShow";

    /**
     * 医生列表快速问医生广告位是否展示
     */
    private final String HOSPITAL_TAB_SHOW = "hospitalTabShow";

    /**
     * 医生列表快速问医生广告位是否展示
     */
    private final String FOLLOW_DOCTOR_SHOW = "followDoctorShow";
    /**
     * 算法推荐筛选存储地址
     */
    private final String AI_RECOMMEND_FILTER_TAB = "aiRecommendFilterTab";
    /**
     * 算法推荐筛选是否展示
     */
    private final String AI_RECOMMEND_FILTER_TAB_SHOW = "aiRecommendFilterTabShow";
    /**
     * 垂搜列表页停留时间超过{A}分钟 A可配 因为前段不能配置，所以后端下发
     */
    private final String QUERY_DIAG_LIST_COUNTDOWN_TIME = "queryDiagListCountdownTime";
    /**
     * 曝光垂搜医生卡片超过{D}个 D可配 因为前段不能配置，所以后端下发
     */
    private final String QUERY_DIAG_LIST_COUNTDOWN_LIMIT = "queryDiagListCountdownLimit";
    /**
     * 极速文案是否展示
     */
    private final String FAST_DIAG_TEXT_SHOW = "fastDiagTextShow";
    /**
     * 医院名称配置
     */
    private final String HOSPITAL_NAME_CONFIG = "hospitalNameConfig";

    /**
     * 缓存
     */
    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 查询活动系统优惠券信息
     */
    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 通用券列表服务
     */
    @Resource
    private CouponInfoService couponInfoService;

    /**
     * 通用券列表服务
     */
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    /**
     * 倒计时到期时间缓存key
     */
    private static final String NEW_USER_COUNT_DOWN_END_TIME_KEY = "new_user_count_down_end_time_key";

    /**
     * 没有新人券缓存key
     */
    private static final String NOT_DETAIL_COUPON_NEW_USER_COUPON = "notDetailCouponNewUserCoupon_";

    @Autowired
    private BusinessSourceService businessSourceService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;

    @Autowired
    private DepartmentRpc departmentRpc;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Resource
    private VegaService vegaService;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Override
    public Object run(Binding binding) {
        try {

            logger.info("DoctorListExtendScript->binding={}", JsonUtil.toJSONString(binding));
            QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam();
            if (Objects.nonNull(binding.getVariable("queryDoctorListParam"))) {
                queryDoctorListParam = (QueryDoctorListParam) binding.getVariable("queryDoctorListParam");
            }
            DoctorListResultDTO doctorListResultDTO = new DoctorListResultDTO();
            if (Objects.nonNull(binding.getVariable("doctorListResult"))) {
                doctorListResultDTO = (DoctorListResultDTO) binding.getVariable("doctorListResult");
            }
            Map<String, Object> searchResult = new HashMap<>();
            if (Objects.nonNull(doctorListResultDTO.getExtendInfo()) && Objects.nonNull(doctorListResultDTO.getExtendInfo().get("searchResult"))) {
                searchResult = (Map<String, Object>) doctorListResultDTO.getExtendInfo().get("searchResult");
            }
            try {
                doctorListResultDTO.getExtendInfo().put(AI_RECOMMEND_FILTER_TAB_SHOW, true);
                if (CollectionUtil.isEmpty(doctorListResultDTO.getDoctorList()) && Objects.nonNull(queryDoctorListParam) && Objects.nonNull(queryDoctorListParam.getBusinessSource())) {
                    QueryBusinessSourceMappingInfoParam queryBusinessSourceMappingInfoParam = new QueryBusinessSourceMappingInfoParam();
                    queryBusinessSourceMappingInfoParam.setBusinessSource(queryDoctorListParam.getBusinessSource());
                    Map<String, Object> mappingInfo = businessSourceService.queryBusinessSourceMappingInfo(queryBusinessSourceMappingInfoParam);
                    if (MapUtils.isNotEmpty(mappingInfo)) {
                        doctorListResultDTO.getExtendInfo().put(JD_DOCTOR_SERVICE_AREA_SHOW, false);
                        doctorListResultDTO.getExtendInfo().put(FAST_ASK_DOCTOR_AREA_SHOW, false);
                        doctorListResultDTO.getExtendInfo().put(SEARCH_NOT_DATA_AREA_SHOW, false);
                        doctorListResultDTO.getExtendInfo().put(HOSPITAL_TAB_SHOW, false);
                        doctorListResultDTO.getExtendInfo().put(FOLLOW_DOCTOR_SHOW, false);
                    } else {
                        doctorListResultDTO.getExtendInfo().put(JD_DOCTOR_SERVICE_AREA_SHOW, false);
                        doctorListResultDTO.getExtendInfo().put(FAST_ASK_DOCTOR_AREA_SHOW, false);
                        doctorListResultDTO.getExtendInfo().put(SEARCH_NOT_DATA_AREA_SHOW, false);
                        doctorListResultDTO.getExtendInfo().put(HOSPITAL_TAB_SHOW, false);
                        doctorListResultDTO.getExtendInfo().put(FOLLOW_DOCTOR_SHOW, false);
                    }
                }
                if (Objects.nonNull(queryDoctorListParam) && "specialistOnlineDoctorSearch".equals(queryDoctorListParam.getSceneCode())) {
                    doctorListResultDTO.getExtendInfo().put(JD_DOCTOR_SERVICE_AREA_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(FAST_ASK_DOCTOR_AREA_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(SEARCH_NOT_DATA_AREA_SHOW, true);
                    doctorListResultDTO.getExtendInfo().put(HOSPITAL_TAB_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(FOLLOW_DOCTOR_SHOW, false);
                }
                if (Objects.nonNull(queryDoctorListParam) && "specialistOnlineDoctorSearchV2".equals(queryDoctorListParam.getSceneCode())) {
                    doctorListResultDTO.getExtendInfo().put(JD_DOCTOR_SERVICE_AREA_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(FAST_ASK_DOCTOR_AREA_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(SEARCH_NOT_DATA_AREA_SHOW, true);
                    doctorListResultDTO.getExtendInfo().put(HOSPITAL_TAB_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(FOLLOW_DOCTOR_SHOW, false);
                }
                if (Objects.nonNull(queryDoctorListParam) && "suyuHospitalClientDoctorList".equals(queryDoctorListParam.getSceneCode())) {
                    doctorListResultDTO.getExtendInfo().put(JD_DOCTOR_SERVICE_AREA_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(FAST_ASK_DOCTOR_AREA_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(SEARCH_NOT_DATA_AREA_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(HOSPITAL_TAB_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(FOLLOW_DOCTOR_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(FAST_DIAG_TEXT_SHOW, false);
                    doctorListResultDTO.getExtendInfo().put(HOSPITAL_NAME_CONFIG, "宿豫互联网医院");
                }
            } catch (Exception e) {
                logger.error("DoctorListExtendScript->医生列表元素控制异常 error=", e);
            }
            try {
                Map<String, Object> attribute = new HashMap<>();
                if (Objects.nonNull(doctorListResultDTO.getExtendInfo()) && Objects.nonNull(doctorListResultDTO.getExtendInfo().get("attribute"))) {
                    attribute = (Map<String, Object>) doctorListResultDTO.getExtendInfo().get("attribute");
                }
                aiRecommendFilterTab(attribute, doctorListResultDTO, queryDoctorListParam);
            } catch (Exception e) {
                logger.error("DoctorListExtendScript->医生列表推荐筛选处理异常 error=", e);
                Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表扩展脚本DoctorListExtendScript医生列表推荐筛选处理异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            }
            doctorListResultDTO.getExtendInfo().remove("attribute");
            try {
                if (Objects.nonNull(searchResult.get("queryExplain"))) {
                    Map<String, Object> queryExplain = (Map<String, Object>) searchResult.get("queryExplain");
                    if (Objects.nonNull(queryExplain.get("relationWords"))) {
                        doctorListResultDTO.getExtendInfo().put("relationWords", queryExplain.get("relationWords"));
                    }
                    String keywordStr = "";
                    if (Objects.nonNull(queryExplain.get("keywords"))) {
                        doctorListResultDTO.getExtendInfo().put("keywords", queryExplain.get("keywords"));
                        List<String> keywordList = (List<String>) queryExplain.get("keywords");
                        keywordStr = CollectionUtils.isNotEmpty(keywordList) ? keywordList.get(0) : "";
                    }
                    if (CollectionUtils.isNotEmpty(doctorListResultDTO.getDoctorList()) && doctorListResultDTO.getDoctorList().size() < 3) {
                        if (StringUtil.isEmpty(keywordStr)) {
                            doctorListResultDTO.getExtendInfo().put("recommendDoctorText", "抱歉，只检索到\"+doctorListResultDTO.getDoctorList().size()+\"名医生，为您推荐以下搜索结果。");
                        } else {
                            doctorListResultDTO.getExtendInfo().put("recommendDoctorText", "抱歉，只检索到" + doctorListResultDTO.getDoctorList().size() + "名医生，为您推荐\"" + keywordStr + "\"下搜索结果。");
                        }
                    }
                    if (Objects.isNull(doctorListResultDTO.getExtendInfo().get("recommendDoctorText")) && CollectionUtils.isEmpty(doctorListResultDTO.getDoctorList()) && Objects.nonNull(queryExplain.get("hcCates"))) {
                        List<String> hcCates = (List<String>) queryExplain.get("hcCates");
                        if (CollectionUtils.isNotEmpty(hcCates) && Objects.nonNull(hcCates.get(0)) && "medicine".equals(hcCates.get(0))) {
                            if (StringUtil.isEmpty(keywordStr)) {
                                doctorListResultDTO.getExtendInfo().put("recommendDoctorText", "根据您搜索内容，为您推荐权威专家。");
                            } else {
                                doctorListResultDTO.getExtendInfo().put("recommendDoctorText", "根据\"" + keywordStr + "\"适应症为您推荐权威专家");
                            }
                        }
                    }
                    if (Objects.isNull(doctorListResultDTO.getExtendInfo().get("recommendDoctorText")) && CollectionUtils.isEmpty(doctorListResultDTO.getDoctorList())) {
                        if (StringUtil.isEmpty(keywordStr)) {
                            doctorListResultDTO.getExtendInfo().put("recommendDoctorText", "抱歉，未找到相关医生，为您推荐以下搜索结果。");
                        } else {
                            doctorListResultDTO.getExtendInfo().put("recommendDoctorText", "抱歉，未找到相关医生，为您推荐\"" + keywordStr + "\"下搜索结果。");
                        }
                    }
                }

                if (CollectionUtil.isNotEmpty(doctorListResultDTO.getDoctorList()) && queryDoctorListParam.getPageIndex() == 1){
                    if ("specialistOnlineDoctorSearchV2".equals(queryDoctorListParam.getSceneCode())){
                        doctorListResultDTO.getExtendInfo().put("searchDoctorText","已为您匹配到专家在线频道相关医生");
                    }
                    if (BooleanUtils.isTrue((Boolean) doctorListResultDTO.getExtendInfo().get("specialistOnlineDoctorSearchV2Demotion"))){
                        doctorListResultDTO.getExtendInfo().put("searchDoctorText","抱歉，未在专家在线频道找到相关医生，为您推荐更多互联网医院医生");
                        doctorListResultDTO.getExtendInfo().remove("specialistOnlineDoctorSearchV2Demotion");
                    }
                }
                doctorListResultDTO.getExtendInfo().remove("searchResult");
                doctorListResultDTO.getExtendInfo().remove("searchResultDoctorInfo");
            } catch (Exception e) {
                logger.error("DoctorListExtendScript->医生列表推荐医生文案处理异常 error=", e);
                Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表扩展脚本DoctorListExtendScript推荐医生文案处理异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            }
            try {
                if (BooleanUtils.isNotFalse(queryDoctorListParam.getAdvert())){
                    // 医生列表穿插广告位新逻辑开关
                    if (true) {
                        buildAdvertBanner(doctorListResultDTO, queryDoctorListParam);
                    } else {
                        // 上线后，后续删除该分支
                        buildFastDiagCard(doctorListResultDTO.getExtendInfo(), queryDoctorListParam);
                    }
                }
            } catch (Exception e) {
                logger.error("DoctorListExtendScript->医生列表广告banner位逻辑处理异常=", e);
                Profiler.businessAlarm("UmpCustom_DoctorList_AvertBanner_error", String.format("医生列表广告banner位逻辑处理异常。logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            }
            // 垂搜列表页停留时间超过{A}分钟倒计时
            doctorListResultDTO.getExtendInfo().put(QUERY_DIAG_LIST_COUNTDOWN_TIME, 180000);
            // 曝光垂搜医生卡片超过{D}个
            doctorListResultDTO.getExtendInfo().put(QUERY_DIAG_LIST_COUNTDOWN_LIMIT, 10);
            logger.info("DoctorListExtendScript-->pin={},extendInfo={}",queryDoctorListParam.getUserPin(), JsonUtil.toJSONString(doctorListResultDTO.getExtendInfo()));
            try {
                // 医生列表增加限时优惠显示 定向问诊优惠组件的展示逻辑处理 当前医生服务不可用该优惠券，则不展示该标签
                Map<String, Object> param = new HashMap<>();
                param.put("pin", queryDoctorListParam.getUserPin());
                List<CouponForSkuDTO> componentSkuList = new ArrayList<>();
                for (DoctorListItemDTO doctorListItemDTO : doctorListResultDTO.getDoctorList()) {
                    CouponForSkuDTO couponForSkuDTO = new CouponForSkuDTO();
                    couponForSkuDTO.setDoctorId(doctorListItemDTO.getDoctorId());
                    List<Long> skus = new ArrayList<>();
                    if (CollectionUtil.isEmpty(doctorListItemDTO.getServiceList())) {
                        continue;
                    }
                    for (Services services : doctorListItemDTO.getServiceList()) {
                        skus.add(services.getSkuId());
                    }
                    couponForSkuDTO.setPin(queryDoctorListParam.getUserPin());
                    couponForSkuDTO.setSkus(skus);
                    componentSkuList.add(couponForSkuDTO);
                    if (componentSkuList.size() >= 10) {
                        break;
                    }
                }
                param.put("componentSkuList", componentSkuList);
                logger.info("DoctorListExtendScript->execute-FrontFassDoctorDetailCouponExtendScript-param={}", JsonUtil.toJSONString(param));
                // 调用优惠信息组件
                Object res = vegaService.executeScript("FrontFassDoctorDetailCouponExtendScript", param);
                logger.info("DoctorListExtendScript->execute-FrontFassDoctorDetailCouponExtendScript-res={}", JsonUtil.toJSONString(res));
                if (Objects.nonNull(res)) {
                    //熊赟 20250902 PLUS大于其他
                    List list = null;
                    if (doctorListResultDTO.getExtendInfo().containsKey("plusCouponLabelInfo")){
                        Map<String, Object> stringObjectMap = (Map<String, Object>) doctorListResultDTO.getExtendInfo().get("plusCouponLabelInfo");
                        if (stringObjectMap.containsKey("plusCouponLabel")){
                            list = (List) stringObjectMap.get("plusCouponLabel");

                        }
                    }
                    if (CollectionUtils.isEmpty(list)){
                        Map<String, Object> resMap = (Map<String, Object>) res;
                        doctorListResultDTO.getExtendInfo().put("topCouponDetailInfo", resMap);
                    }
                }
            } catch (Exception e) {
                logger.error("DoctorListExtendScript->优惠信息组件处理异常=", e);
            }

            // 移除医生列表item里的医生pin信息，目前只用作内部逻辑使用，网关接口外部不需要返回该属性
            if (CollectionUtils.isNotEmpty(doctorListResultDTO.getDoctorList())) {
                doctorListResultDTO.getDoctorList().forEach(doctorListItemDTO -> doctorListItemDTO.setDoctorPin(null));
            }
            // ai搜索透传返回入参的ai路径信息
            if (!StringUtil.isAnyBlank(queryDoctorListParam.getTreeId(),queryDoctorListParam.getNodeId())){
                doctorListResultDTO.getExtendInfo().put("treeId", queryDoctorListParam.getTreeId());
                doctorListResultDTO.getExtendInfo().put("nodeId", queryDoctorListParam.getNodeId());
            }

            try {
                // 列表新增线下执业科室
                for (DoctorListItemDTO doctorListItemDTO : doctorListResultDTO.getDoctorList()) {
                    if (Objects.nonNull(doctorListItemDTO.getDoctorId()) && Objects.equals(4421124840847L, doctorListItemDTO.getDoctorId())) {
                        logger.info("DoctorListExtendScript->进入线下执业科室逻辑！");
                        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                        doctorDetailClientParam.setDoctorId(doctorListItemDTO.getDoctorId());
                        doctorDetailClientParam.setStatus(1);
                        doctorDetailClientParam.setTenantId("JD8888");
                        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
                        if (Objects.nonNull(doctorInfoDetailClientDTO) && Objects.nonNull(doctorInfoDetailClientDTO.getOfflineDepartName())) {
                            if (Objects.nonNull(doctorListItemDTO.getDoctorInfo()) && Objects.nonNull(doctorListItemDTO.getDoctorInfo().getSecondDepartName())) {
                                doctorListItemDTO.getDoctorInfo().setSecondDepartName(doctorInfoDetailClientDTO.getOfflineDepartName());
                            }
                            if (Objects.nonNull(doctorListItemDTO.getHospitalInfo()) && Objects.nonNull(doctorListItemDTO.getHospitalInfo().getSecondDepartName())) {
                                doctorListItemDTO.getHospitalInfo().setSecondDepartName(doctorInfoDetailClientDTO.getOfflineDepartName());
                            }
                        }
                    }
                }
            } catch (Exception e) {
                logger.error("DoctorListExtendScript->处理医生线下执业科室信息异常！ error=", e);
            }

            setABgetBuriedStr(queryDoctorListParam.getUserPin(),"JDHNethpPatient_90183",doctorListResultDTO);
        } catch (Exception e) {
            logger.error("DoctorListExtendScript->医生列表扩展脚本异常 error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表扩展脚本DoctorListExtendScript异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    private void setABgetBuriedStr(String userPin, String jdhNethpPatient90183, DoctorListResultDTO doctorListResultDTO) {
        List<String> reportABSet = new ArrayList<>();
        if (Objects.nonNull(doctorListResultDTO.getExtendInfo()) && Objects.nonNull(doctorListResultDTO.getExtendInfo().get("reportABSet"))) {
            reportABSet = (List<String>) doctorListResultDTO.getExtendInfo().get("reportABSet");
        }
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(jdhNethpPatient90183);
        pageABTestDTO.setPin(userPin);
        pageABTestDTO.setBoolDefaultValue(false);
        PageTouchstoneResult digitalHumanFlag = grayscaleService.pageTouchstone(pageABTestDTO);

        if(null!=digitalHumanFlag && null!=digitalHumanFlag.getBuriedStr()){
            // 增加棱镜埋点
            String buriedStr = digitalHumanFlag.getBuriedStr();
            reportABSet.add(buriedStr);
        }
        if (CollectionUtils.isNotEmpty(reportABSet)) {
            doctorListResultDTO.getExtendInfo().put("reportABSet", reportABSet);
        }
    }

    /**
     * 构建广告banner信息
     * @param doctorListResult 医生列表结果对象
     * @param queryDoctorListParam 医生列表入参
     */
    private void buildAdvertBanner(DoctorListResultDTO doctorListResult, QueryDoctorListParam queryDoctorListParam) {
        if (Objects.equals(queryDoctorListParam.getSceneCode(), "specialistOnlineDoctorSearchV2")) {
            logger.info("DoctorListExtendScript->buildAdvertBanner->专家在线医生列表不要广告banner! pin={}", queryDoctorListParam.getUserPin());
            return;
        }
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "search_doctor_list_hyentry_template_mapping_new");
        // 获取AI患者主诉，用于替换广告跳转地址上的变量
        Map map = getComplaint(queryDoctorListParam);
        duccConfig = FrontParseParamterUtil.findParamAndReplace(duccConfig, JsonUtil.toJSONString(map));
        JSONObject configJson = JsonUtil.parseObject(duccConfig);
        // hyEntry维度配置
        JSONObject hyEntryJson = null;
        if (StringUtil.isNotBlank(queryDoctorListParam.getHyEntry()) && configJson.containsKey("hyEntryTemplateMappingNewList")) {
            JSONArray mappingNewList = configJson.getJSONArray("hyEntryTemplateMappingNewList");
            for (int i = 0; i < mappingNewList.size(); i++) {
                JSONObject elementJson = mappingNewList.getJSONObject(i);
                if (Objects.equals(queryDoctorListParam.getHyEntry(), elementJson.getString("hyEntry"))) {
                    hyEntryJson = elementJson;
                    break;
                }
            }
        }
        boolean isPlusUser = isPlusUser(queryDoctorListParam.getUserPin());
        // 搜索词无结果配置
        JSONObject searchNotDataConfig = null;
        // 最终返回的广告列表
        JSONArray advertBannerListResult = null;
        // 如果没有匹配到hyEntry维度配置，则使用默认配置
        if (Objects.isNull(hyEntryJson)) {
            // 无hyEntry渠道的默认配置
            JSONObject defaultJson = configJson.getJSONObject("default");
            if (isPlusUser) {
                JSONObject plusUserConfig = defaultJson.getJSONObject("plusUser");
                if (Objects.nonNull(plusUserConfig)) {
                    advertBannerListResult = commonBuildAdvertBannerLogic(queryDoctorListParam, plusUserConfig, "默认配置plus身份配置");
                    searchNotDataConfig = buildSearchNotDataConfigLogic(queryDoctorListParam, plusUserConfig, "默认配置plus身份配置");
                } else {
                    logger.error("DoctorListExtendScript->buildAdvertBanner->默认配置缺少plus身份配置！pin={}", queryDoctorListParam.getUserPin());
                    Profiler.businessAlarm("UmpCustom_DoctorList_AvertBanner_error", String.format("医生列表广告banner位逻辑处理异常。默认配置缺少plus身份配置！pin=%s, logId=%s", queryDoctorListParam.getUserPin(), MDC.get(SystemConstant.RX_LOGID)));
                }
            } else {
                JSONObject commonUserConfig = defaultJson.getJSONObject("commonUser");
                if (Objects.nonNull(commonUserConfig)) {
                    advertBannerListResult = commonBuildAdvertBannerLogic(queryDoctorListParam, commonUserConfig, "默认配置普通用户配置");
                    searchNotDataConfig = buildSearchNotDataConfigLogic(queryDoctorListParam, commonUserConfig, "默认配置plus身份配置");
                } else {
                    logger.error("DoctorListExtendScript->buildAdvertBanner->默认配置缺少普通用户身份配置！pin={}", queryDoctorListParam.getUserPin());
                    Profiler.businessAlarm("UmpCustom_DoctorList_AvertBanner_error", String.format("医生列表广告banner位逻辑处理异常。默认配置缺少普通用户身份配置！pin=%s, logId=%s", queryDoctorListParam.getUserPin(), MDC.get(SystemConstant.RX_LOGID)));
                }
            }
        } else {
            JSONArray userIdentityOperationalPositionInfoList = hyEntryJson.getJSONArray("userIdentityOperationalPositionInfoList");
            if (CollectionUtil.isNotEmpty(userIdentityOperationalPositionInfoList)) {
                if (isPlusUser) {
                    JSONObject plusUserConfig = null;
                    for (int i = 0; i < userIdentityOperationalPositionInfoList.size(); i++) {
                        JSONObject elementJson = userIdentityOperationalPositionInfoList.getJSONObject(i);
                        if (Objects.equals("plusUser", elementJson.getString("userIdentity"))) {
                            plusUserConfig = elementJson;
                            break;
                        }
                    }
                    if (Objects.nonNull(plusUserConfig)) {
                        advertBannerListResult = commonBuildAdvertBannerLogic(queryDoctorListParam, plusUserConfig, "hyEntry维度plus身份配置");
                        searchNotDataConfig = buildSearchNotDataConfigLogic(queryDoctorListParam, plusUserConfig, "默认配置plus身份配置");
                    } else {
                        logger.error("DoctorListExtendScript->buildAdvertBanner->hyEntry配置缺少plus身份配置！pin={}", queryDoctorListParam.getUserPin());
                        Profiler.businessAlarm("UmpCustom_DoctorList_AvertBanner_error", String.format("医生列表广告banner位逻辑处理异常。hyEntry配置缺少plus身份配置！hyEntry=%s, pin=%s, logId=%s", queryDoctorListParam.getHyEntry(), queryDoctorListParam.getUserPin(), MDC.get(SystemConstant.RX_LOGID)));
                    }
                } else {
                    JSONObject commonUserConfig = null;
                    for (int i = 0; i < userIdentityOperationalPositionInfoList.size(); i++) {
                        JSONObject elementJson = userIdentityOperationalPositionInfoList.getJSONObject(i);
                        if (Objects.equals("commonUser", elementJson.getString("userIdentity"))) {
                            commonUserConfig = elementJson;
                            break;
                        }
                    }
                    if (Objects.nonNull(commonUserConfig)) {
                        advertBannerListResult = commonBuildAdvertBannerLogic(queryDoctorListParam, commonUserConfig, "hyEntry维度普通用户配置");
                        searchNotDataConfig = buildSearchNotDataConfigLogic(queryDoctorListParam, commonUserConfig, "默认配置plus身份配置");
                    } else {
                        logger.error("DoctorListExtendScript->buildAdvertBanner->hyEntry配置缺少普通用户身份配置！pin={}", queryDoctorListParam.getUserPin());
                        Profiler.businessAlarm("UmpCustom_DoctorList_AvertBanner_error", String.format("医生列表广告banner位逻辑处理异常。hyEntry配置缺少普通用户身份配置！hyEntry=%s, pin=%s, logId=%s", queryDoctorListParam.getHyEntry(), queryDoctorListParam.getUserPin(), MDC.get(SystemConstant.RX_LOGID)));
                    }
                }
            } else {
                logger.error("DoctorListExtendScript->buildAdvertBanner->hyEntry维度配置缺少用户身份配置！pin={}", queryDoctorListParam.getUserPin());
                Profiler.businessAlarm("UmpCustom_DoctorList_AvertBanner_error", String.format("医生列表广告banner位逻辑处理异常。hyEntry维度配置缺少用户身份配置！hyEntry=%s, pin=%s, logId=%s", queryDoctorListParam.getHyEntry(), queryDoctorListParam.getUserPin(), MDC.get(SystemConstant.RX_LOGID)));
            }
        }
        // 拼接链接参数（query||secondDepartmentId）
        if (CollectionUtil.isNotEmpty(advertBannerListResult)) {
            // 站外链接拼接query词或者科室id无法访问，产品hanxiaojuan1要求跳转链接不带参数
//            if (StringUtil.isNotBlank(queryDoctorListParam.getQuerySentence()) || Objects.nonNull(queryDoctorListParam.getSecondDepartmentId())) {
//                for (int i = 0; i < advertBannerListResult.size(); i++) {
//                    JSONObject advertBanner = advertBannerListResult.getJSONObject(i);
//                    String jumpUrl = advertBanner.getString("jumpUrl");
//                    if (StringUtil.isNotBlank(jumpUrl)) {
//                        if (Objects.nonNull(queryDoctorListParam.getQuerySentence())) {
//                            jumpUrl = jumpUrl + "&querySentence="+queryDoctorListParam.getQuerySentence();
//                        }
//                        if (Objects.nonNull(queryDoctorListParam.getSecondDepartmentId())) {
//                            jumpUrl = jumpUrl + "&secondDepartmentId="+queryDoctorListParam.getSecondDepartmentId();
//                        }
//                        advertBanner.put("jumpUrl", jumpUrl);
//                    }
//                }
//            }
            logger.info("DoctorListExtendScript->buildAdvertBanner->advertBannerListResult={}", JsonUtil.toJSONString(advertBannerListResult));
            if (Objects.isNull(queryDoctorListParam.getBusinessSource()) || !Objects.equals("suyuHospital", queryDoctorListParam.getBusinessSource())) {
                doctorListResult.getExtendInfo().put("operationalPositionInfoList", advertBannerListResult);
            }
        }
        if (Objects.nonNull(searchNotDataConfig)) {
            if (Objects.isNull(queryDoctorListParam.getBusinessSource()) || !Objects.equals("suyuHospital", queryDoctorListParam.getBusinessSource())) {
                doctorListResult.getExtendInfo().put("searchNotDataBannerConfig", searchNotDataConfig);
            }
        }
    }

    /**
     * 构建有搜索词无结果配置
     * @param queryDoctorListParam
     * @param avertBannerConfig
     * @param desc
     * @return
     */
    private JSONObject buildSearchNotDataConfigLogic(QueryDoctorListParam queryDoctorListParam, JSONObject avertBannerConfig, String desc) {
        JSONObject queryWordConfig = avertBannerConfig.getJSONObject("queryWordConfig");
        if (Objects.nonNull(queryWordConfig) && Objects.nonNull(queryWordConfig.get("notResult"))) {
            JSONObject notResult = queryWordConfig.getJSONObject("notResult");
            if (Objects.nonNull(notResult.getJSONArray("operationalPositionInfoList"))) {
                JSONArray searchNotDataConfig = notResult.getJSONArray("operationalPositionInfoList");
                logger.info("DoctorListExtendScript->buildSearchNotDataConfigLogic->有query词但无搜索结果匹配到了广告banner配置！pin={}, queryWord={}, desc={}，searchNotDataConfig={}", queryDoctorListParam.getUserPin(), queryDoctorListParam.getQuerySentence(), desc, JsonUtil.toJSONString(searchNotDataConfig));
                return searchNotDataConfig.getJSONObject(0);
            }
        }
        logger.info("DoctorListExtendScript->buildSearchNotDataConfigLogic->有query词但无搜索结果没有匹配到广告banner配置！pin={}, queryWord={}, desc={}", queryDoctorListParam.getUserPin(), queryDoctorListParam.getQuerySentence(), desc);
        return null;
    }

    /**
     * 通用构建广告banner逻辑
     * @param queryDoctorListParam 接口入参
     * @param avertBannerConfig 广告配置
     */
    private JSONArray commonBuildAdvertBannerLogic(QueryDoctorListParam queryDoctorListParam, JSONObject avertBannerConfig, String desc) {
        JSONArray buildResult = null;
        // query词匹配逻辑
        if (StringUtil.isNotBlank(queryDoctorListParam.getQuerySentence()) && Objects.nonNull(avertBannerConfig.getJSONObject("queryWordConfig"))) {
            JSONObject queryWordConfig = avertBannerConfig.getJSONObject("queryWordConfig");
            if (Objects.nonNull(queryWordConfig.getJSONArray("queryConfigList"))) {
                JSONArray queryConfigList = queryWordConfig.getJSONArray("queryConfigList");
                for (int i = 0; i < queryConfigList.size(); i++) {
                    JSONObject queryConfigItem = queryConfigList.getJSONObject(i);
                    if (Objects.nonNull(queryConfigItem.getString("queryWordList")) && queryConfigItem.getString("queryWordList").contains(queryDoctorListParam.getQuerySentence())) {
                        buildResult = queryConfigItem.getJSONArray("operationalPositionInfoList");
                        logger.info("DoctorListExtendScript->commonBuildAdvertBannerLogic->通过query词匹配到了广告banner配置！pin={}, queryWord={}, desc={}", queryDoctorListParam.getUserPin(), queryDoctorListParam.getQuerySentence(), desc);
                        break;
                    }
                }
            }
        }
        // 科室匹配逻辑
        if (Objects.isNull(buildResult) && Objects.nonNull(queryDoctorListParam.getSecondDepartmentId()) && Objects.nonNull(avertBannerConfig.getJSONObject("departmentConfig"))) {
            JSONObject departmentConfig = avertBannerConfig.getJSONObject("departmentConfig");
            if (Objects.nonNull(departmentConfig.getJSONArray("departmentConfigList"))) {
                JSONArray departmentConfigList = departmentConfig.getJSONArray("departmentConfigList");
                for (int i = 0; i < departmentConfigList.size(); i++) {
                    JSONObject departmentConfigItem = departmentConfigList.getJSONObject(i);
                    if (Objects.nonNull(departmentConfigItem.getString("departmentIdList")) && departmentConfigItem.getString("departmentIdList").contains(queryDoctorListParam.getSecondDepartmentId().toString())) {
                        buildResult = departmentConfigItem.getJSONArray("operationalPositionInfoList");
                        logger.info("DoctorListExtendScript->commonBuildAdvertBannerLogic->通过二级科室id匹配到了广告banner配置！pin={}, secondDepartmentId={}, desc={}", queryDoctorListParam.getUserPin(), queryDoctorListParam.getSecondDepartmentId(), desc);
                        break;
                    }
                }
            }
        }
        // 无query和科室匹配的默认配置
        if (Objects.isNull(buildResult) && Objects.nonNull(avertBannerConfig.getJSONObject("notMatchConfig"))) {
            JSONObject notMatchConfig = avertBannerConfig.getJSONObject("notMatchConfig");
            if (Objects.nonNull(notMatchConfig.getJSONArray("operationalPositionInfoList"))) {
                buildResult = notMatchConfig.getJSONArray("operationalPositionInfoList");
                logger.info("DoctorListExtendScript->commonBuildAdvertBannerLogic->未匹配到query词或者科室走默认配置！pin={}, desc={}", queryDoctorListParam.getUserPin(), desc);
            }
        }
        return buildResult;
    }

    private Map getComplaint(QueryDoctorListParam queryDoctorListParam) {
        Map map = new HashMap();
        try {
            if (StringUtil.isAnyBlank(queryDoctorListParam.getTreeId(),queryDoctorListParam.getNodeId())) {
                return map;
            }
            String treeIdCacheKey = RedisConstant.TREE_ID_CACHE_KEY_PREFIX + queryDoctorListParam.getTreeId();
            String aiGuideBoStr = jimRedisService.get(treeIdCacheKey);
            if (StringUtil.isBlank(aiGuideBoStr) || Objects.equals("-1", aiGuideBoStr)) {
                return map;
            }
            AIGuideBo aiGuideBo = convertedToAIGuideBo(aiGuideBoStr);
            if (Objects.isNull(aiGuideBo.getTree())) {
                return map;
            }
            AIGuideTree tree = aiGuideBo.getTree();
            AIGuideTree currentNode = getCurrentNode(tree.getNode(), queryDoctorListParam.getNodeId());
            if (Objects.nonNull(currentNode) && StringUtil.isNotBlank(currentNode.getComplaint())) {
                map.put("complaint", URLEncoder.encode(currentNode.getComplaint(), "UTF-8"));
            }
        } catch (Exception e) {
            logger.error("DoctorListExtendScript->getComplaint->error=", e);
        }
        logger.info("DoctorListExtendScript->getComplaint->complaint={}", JsonUtil.toJSONString(map));
        return map;
    }

    private void aiRecommendFilterTab(Map<String, Object> attribute, DoctorListResultDTO doctorListResultDTO, QueryDoctorListParam queryDoctorListParam) {
        if (doctorListResultDTO == null || MapUtils.isEmpty(doctorListResultDTO.getExtendInfo()) || !doctorListResultDTO.getExtendInfo().containsKey(AI_RECOMMEND_FILTER_TAB_SHOW)){
            return;
        }
        Boolean b = (Boolean) doctorListResultDTO.getExtendInfo().get(AI_RECOMMEND_FILTER_TAB_SHOW);
        logger.info("aiRecommendFilterTab->aiRecommendFilterTab={},attribute={}",b,JsonUtil.toJSONString(attribute));
        if (!BooleanUtils.isTrue(b)) {
            return;
        }
        if (Objects.isNull(attribute)) {
            attribute = new HashMap<>();
        }
        // 执行实验
        String expPin = Objects.nonNull(queryDoctorListParam.getUserPin()) ? queryDoctorListParam.getUserPin() : "_KfXy90cwpV~0AId0FdM";
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(expPin, "chuisouFilterBar", null, true);
        Boolean grayscaleResultBool = pageTouchstoneResult.getGrayscaleResultBool();
        HashMap<Object, Object> aiRecommendFilterTabHashMap = new HashMap<>();
        aiRecommendFilterTabHashMap.put(AI_RECOMMEND_FILTER_TAB+"ab",pageTouchstoneResult.getBuriedStr());
        //科室、疾病、医院
        Integer filterType = (Integer) attribute.getOrDefault("category", null);
        //科室list、疾病list、医院list，opItems->推荐，filterItems->相关
        List<Map> filterTabAccurate =(List<Map>) attribute.getOrDefault("opItems", new ArrayList<>());
        List<Map> filterTabCorrelation =(List<Map>) attribute.getOrDefault("filterItems", new ArrayList<>());
//        filterType = gettestData(filterType,filterTabAccurate,filterTabCorrelation);
        logger.info("aiRecommendFilterTab->grayscaleResultBool={},filterType={},filterTabAccurate={},filterTabCorrelation={}",grayscaleResultBool,filterType,JsonUtil.toJSONString(filterTabAccurate),JsonUtil.toJSONString(filterTabCorrelation));
        if (CollectionUtil.isNotEmpty(doctorListResultDTO.getDoctorList())&&BooleanUtils.isTrue(grayscaleResultBool) && Integer.valueOf(1).equals(filterType)){
            List<Long> accurate = filterTabAccurate.stream()
                    .filter(map -> map!= null && map.containsKey("id"))
                    .map(map -> Long.valueOf(map.get("id").toString()))
                    .collect(Collectors.toList());
            List<Long> correlation = filterTabCorrelation.stream()
                    .filter(map -> map!= null && map.containsKey("id"))
                    .map(map -> Long.valueOf(map.get("id").toString()))
                    .collect(Collectors.toList());
            Map map = departmentTab(accurate, correlation, queryDoctorListParam.getTenantId(),queryDoctorListParam.getSecondDepartmentId());
            if (map != null && map.containsKey("tiledTab")){
                aiRecommendFilterTabHashMap.put("tiledTab",map.get("tiledTab"));
            }
            if (map != null && map.containsKey("mergeTab")){
                aiRecommendFilterTabHashMap.put("mergeTab",map.get("mergeTab"));
            }
        }
        if (CollectionUtil.isNotEmpty(doctorListResultDTO.getDoctorList()) && BooleanUtils.isTrue(grayscaleResultBool) && Integer.valueOf(2).equals(filterType)){
            List<Long> diseaseIdList = queryDoctorListParam.getDiseaseIdList();
            Long diseaseId = null;
            if (CollectionUtil.isNotEmpty(diseaseIdList)){
                diseaseId = diseaseIdList.get(0);
            }
            Map map = diseaseTab(filterTabAccurate, filterTabCorrelation,diseaseId);
            if (map != null && map.containsKey("tiledTab")){
                aiRecommendFilterTabHashMap.put("tiledTab",map.get("tiledTab"));
            }
            if (map != null && map.containsKey("mergeTab")){
                aiRecommendFilterTabHashMap.put("mergeTab",map.get("mergeTab"));
            }
        }
        if (CollectionUtil.isNotEmpty(doctorListResultDTO.getDoctorList()) && BooleanUtils.isTrue(grayscaleResultBool) && Integer.valueOf(3).equals(filterType)){
            List<Long> accurate = filterTabAccurate.stream()
                    .filter(map -> map!= null && map.containsKey("id"))
                    .map(map -> Long.valueOf(map.get("id").toString()))
                    .collect(Collectors.toList());
            List<Long> correlation = filterTabCorrelation.stream()
                    .filter(map -> map!= null && map.containsKey("id"))
                    .map(map -> Long.valueOf(map.get("id").toString()))
                    .collect(Collectors.toList());
            Map map = hospitalTab(accurate, correlation,queryDoctorListParam.getTenantId(),queryDoctorListParam.getHospitalId(),queryDoctorListParam.getSecondDepartmentId());
            if (map != null && map.containsKey("tiledTab")){
                aiRecommendFilterTabHashMap.put("tiledTab",map.get("tiledTab"));
            }
            if (map != null && map.containsKey("mergeTab")){
                aiRecommendFilterTabHashMap.put("mergeTab",map.get("mergeTab"));
            }
        }
        //tiledTab.filterType =1科室、2疾病、3医院
        //mergeTab.filterType =1两层科室、2两层疾病、3双层循环科室
        doctorListResultDTO.getExtendInfo().put(AI_RECOMMEND_FILTER_TAB,aiRecommendFilterTabHashMap);
        doctorListResultDTO.getExtendInfo().put(AI_RECOMMEND_FILTER_TAB_SHOW, grayscaleResultBool);
    }

    private Integer gettestData(Integer filterType, List<Map> filterTabAccurate, List<Map> filterTabCorrelation) {
        Random random = new Random();
        filterType = random.nextInt(4) + 1;
        if (filterType == 1){
            HashMap<Object, Object> map = new HashMap<>();
            map.put("id",3);
            HashMap<Object, Object> map2 = new HashMap<>();
            map2.put("id",7300030);
            HashMap<Object, Object> map3 = new HashMap<>();
            map3.put("id",7300031);
            filterTabAccurate.add(map);
            filterTabAccurate.add(map2);
            filterTabCorrelation.add(map3);
        }
        if (filterType == 2){
            HashMap<Object, Object> map = new HashMap<>();
            map.put("id",81090);
            map.put("name","糖尿病");
            HashMap<Object, Object> map2 = new HashMap<>();
            map2.put("id",4603);
            map2.put("name","2型糖尿病");
            HashMap<Object, Object> map3 = new HashMap<>();
            map3.put("id",79964);
            map3.put("name","高血压");
            filterTabAccurate.add(map);
            filterTabAccurate.add(map2);
            filterTabCorrelation.add(map3);
        }
        if (filterType == 3 ||filterType == 4){
            HashMap<Object, Object> map = new HashMap<>();
            map.put("id",15010075605L);
            HashMap<Object, Object> map2 = new HashMap<>();
            map2.put("id",15010078325L);
            HashMap<Object, Object> map3 = new HashMap<>();
            map3.put("id",15010071604L);
            filterTabCorrelation.add(map3);
            if (filterType == 4){
                filterType = 3;
                filterTabAccurate.add(map);
                filterTabAccurate.add(map2);
            }
        }
        return filterType;
    }

    private Map hospitalTab(List<Long> filterTabAccurate, List<Long> filterTabCorrelation, String tenantId, Long hospitalId, Integer secondDepartmentId) {
        Map map = new HashMap();
        List<Long> itemIdList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(filterTabAccurate)){
            itemIdList.addAll(filterTabAccurate);
        }
        if (CollectionUtil.isNotEmpty(filterTabCorrelation)){
            itemIdList.addAll(filterTabCorrelation);
        }
        if (CollectionUtil.isEmpty(itemIdList)){
            return map;
        }
        Map tiledTab = new HashMap();
        Map mergeTab = new HashMap();
        if (itemIdList.size() == 1){
            Map<String, Object> param = new HashMap<>();
            param.put("hospitalId", itemIdList.get(0));
            Map hospitalDepartmentMap = (Map) vegaService.executeScript("FrontFassGetHospitalHomeDepartScript", param);
            if (MapUtils.isEmpty(hospitalDepartmentMap) || !hospitalDepartmentMap.containsKey("allSecondDepartList")){
                return map;
            }
            tiledTab.put("filterType",1);
            List<Map> departList = (List<Map>) hospitalDepartmentMap.get("allSecondDepartList");
            List<Map> itemList = departList.stream().map(dep ->{
                Map item = new HashMap();
                item.put("name",dep.get("departName"));
                item.put("value",dep.get("id"));
                item.put("value2",dep.get("firstDepartId"));
                item.put("level",dep.get("departLevel"));
                return item;
            }).collect(Collectors.toList());
            List<Long> ids = departList.stream()
                    .map(m -> (Long) m.get("id"))
                    .collect(Collectors.toList());
            Long topOneId = secondDepartmentId == null ? null : Long.valueOf(secondDepartmentId);
            if (topOneId != null){
                int index = ids.indexOf(topOneId);
                if (index!= -1) {
                    ids.remove(index);
                    ids.add(0, topOneId);
                }
            }
            ids = ids.stream().limit(10).collect(Collectors.toList());

            tiledTab.put("itemList",buildItemListTiledTab(ids,null,itemList, topOneId));
            mergeTab.put("filterType",3);
            mergeTab.put("itemList",getHospitalDepartment(hospitalDepartmentMap));

            map.put("tiledTab",tiledTab);
            map.put("mergeTab",mergeTab);
        } else {
            tiledTab.put("filterType",3);
            Set<Long> set = new HashSet<>(itemIdList);
            HospitalInfoBaseQueryClientParam param = new HospitalInfoBaseQueryClientParam();
            param.setHospitalIdList(set);
            List<HospitalDetailInfoClientDTO> hospitalDetailInfoClientDTOS = hospitalInfoSearchExportClientRpc.queryHospitalDetailList(param);
            List<Map> itemList = null;
            if (CollectionUtil.isNotEmpty(hospitalDetailInfoClientDTOS)){
                itemList = hospitalDetailInfoClientDTOS.stream().map(hospitalDetailInfoClientDTO -> {
                    Map item = new HashMap();
                    item.put("name", hospitalDetailInfoClientDTO.getHospitalName());
//                    if (StringUtil.isNotBlank(hospitalDetailInfoClientDTO.getHospitalDesc())) {
//                        String hospitalDesc = hospitalDetailInfoClientDTO.getHospitalDesc();
//                        String[] split = hospitalDesc.split(",");
//                        item.put("name", split[0]);
//                    }
                    item.put("value", hospitalDetailInfoClientDTO.getHospitalId());
                    return item;
                }).collect(Collectors.toList());
            }
            List<Map> maps = buildItemListTiledTab(itemIdList, null, itemList, hospitalId);
            List<Map> tiledMap = null;
            if (maps != null) {
                tiledMap = maps.stream().limit(5).collect(Collectors.toList());
            }
            tiledTab.put("itemList",tiledMap);
            map.put("tiledTab",tiledTab);
            if (maps != null && maps.size() > 5){
                mergeTab.put("filterType",4);
                mergeTab.put("itemList",buildItemListMergeTabHospital(maps, null));
                map.put("mergeTab",mergeTab);
            }
        }

        return map;
    }
    private List<Map> buildItemListMergeTabHospital(List<Map> accurate, List<Map> correlation) {
        List<Map> list = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(accurate)){
            Map item = new HashMap();
            item.put("name","推荐医院");
            item.put("subList",accurate);
            list.add(item);
        }
        if (CollectionUtil.isNotEmpty(correlation)){
            Map item = new HashMap();
            item.put("name","相关医院");
            item.put("subList",correlation);
            list.add(item);
        }

        return list;

    }
    private List<Map> getHospitalDepartment(Map hospitalDepartmentMap) {
        if (MapUtils.isEmpty(hospitalDepartmentMap)){
            return null;
        }
        List<Map> departList = (List<Map>) hospitalDepartmentMap.get("departList");
        List<Map> itemList = departList.stream().map(dep ->{
            Map item = new HashMap();
            item.put("name",dep.get("departName"));
            item.put("value",dep.get("id"));
            item.put("level",dep.get("departLevel"));
            List<Map> o = (List<Map>) dep.get("subDepartList");
            if (CollectionUtil.isNotEmpty(o)){
                List<Map> collect = o.stream().map(o2 -> {
                    Map item2 = new HashMap();
                    item2.put("name", o2.get("departName"));
                    item2.put("value", o2.get("id"));
                    item2.put("value2", o2.get("firstDepartId"));
                    item2.put("level", o2.get("departLevel"));
                    if (o2.containsKey("tagName")){
                        item2.put("tag", o2.get("tagName"));
                    }
                    return item2;
                }).collect(Collectors.toList());
                item.put("subList",collect);
            }
            return item;
        }).collect(Collectors.toList());

        if (hospitalDepartmentMap.containsKey("allSecondDepartList")){
            List<Map> all = (List<Map>) hospitalDepartmentMap.get("allSecondDepartList");
            List<Map> collect = all.stream().map(o2 -> {
                Map item2 = new HashMap();
                item2.put("name", o2.get("departName"));
                item2.put("value", o2.get("id"));
                item2.put("value2", o2.get("firstDepartId"));
                item2.put("level", o2.get("departLevel"));
                if (o2.containsKey("tagName")){
                    item2.put("tag", o2.get("tagName"));
                }
                return item2;
            }).collect(Collectors.toList());
            //二级全部
            Map map2 = new HashMap();
            map2.put("name","全部科室");
            map2.put("value",-2);
            map2.put("value2",-1);
            map2.put("level",2);
            collect.add(0,map2);
            //一级全部
            Map map = new HashMap();
            map.put("name","全部科室");
            map.put("value",-1);
            map.put("level",1);
            map.put("subList",collect);
            itemList.add(0,map);
        }
        return itemList;
    }

    private Map diseaseTab(List<Map> filterTabAccurate, List<Map> filterTabCorrelation, Long diseaseId) {
        Map reuslt = new HashMap();
        List<Map> accurate = filterTabAccurate.stream()
                .filter(map -> map != null && map.containsKey("id") && map.containsKey("name"))
                .map(map -> {
                    Map item = new HashMap();
                    item.put("value",Long.valueOf(map.get("id").toString()));
                    item.put("name",map.get("name"));
                    return item;
                })
                .collect(Collectors.toList());
        List<Map> correlation = filterTabCorrelation.stream()
                .filter(map -> map != null && map.containsKey("id") && map.containsKey("name"))
                .map(map -> {
                    Map item = new HashMap();
                    item.put("value",Long.valueOf(map.get("id").toString()));
                    item.put("name",map.get("name"));
                    return item;
                })
                .collect(Collectors.toList());
        List<Long> accurateIds = accurate.stream()
                .map(mappingInfo -> (Long) mappingInfo.get("value"))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        List<Long> correlationIds = correlation.stream()
                .map(mappingInfo -> (Long) mappingInfo.get("value"))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        List<Map> itemList = new ArrayList<>();
        itemList.addAll(accurate);
        itemList.addAll(correlation);

        Map tiledTab = new HashMap();
        tiledTab.put("filterType",2);
        List<Map> maps = buildItemListTiledTab(accurateIds, correlationIds, itemList, diseaseId);
        if (CollectionUtil.isNotEmpty(maps)){
            maps = maps.stream().limit(10).collect(Collectors.toList());
        }
        tiledTab.put("itemList",maps);
        reuslt.put("tiledTab",tiledTab);

        if (CollectionUtil.isNotEmpty(maps) && maps.size()>5){
            Map mergeTab = new HashMap();
            mergeTab.put("filterType",2);
            mergeTab.put("itemList",buildItemListMergeTabDisease(accurate,correlation));
            reuslt.put("mergeTab",mergeTab);
        }
        return reuslt;
    }

    private List<Map> buildItemListMergeTabDisease(List<Map> accurate, List<Map> correlation) {
        List<Map> list = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(accurate)){
            Map item = new HashMap();
            item.put("name","推荐疾病");
            item.put("subList",accurate);
            list.add(item);
        }
        if (CollectionUtil.isNotEmpty(correlation)){
            Map item = new HashMap();
            item.put("name","相关疾病");
            item.put("subList",correlation);
            list.add(item);
        }

        return list;

    }


    private Map departmentTab(List<Long> filterTabAccurate, List<Long> filterTabCorrelation, String tenantId, Integer secondDepartmentId) {
        Map map = new HashMap();
        List<Long> departmentIdList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(filterTabAccurate)){
            departmentIdList.addAll(filterTabAccurate);
        }
        if (CollectionUtil.isNotEmpty(filterTabCorrelation)){
            departmentIdList.addAll(filterTabCorrelation);
        }
        if (CollectionUtil.isEmpty(departmentIdList)){
            return map;
        }
        // 所有部门
        if(StringUtils.isNotBlank(tenantId) && tenantId.contains(",")) {
            //公域租户支持私域医生查询
            tenantId = "JD8888";
        }
        List<AllDepartmentDTO> allDepartment  = getAllDepartmentByTenantId(tenantId);
        Map tiledTab = new HashMap();
        tiledTab.put("filterType",1);
        List<Map> itemList = buildItemList(departmentIdList, allDepartment);
        Long topOneId = secondDepartmentId == null ? null : Long.valueOf(secondDepartmentId);
        List<Map> maps = buildItemListTiledTab(filterTabAccurate, filterTabCorrelation, itemList,topOneId);
        if (CollectionUtil.isNotEmpty(maps)){
            maps = maps.stream().limit(10).collect(Collectors.toList());
        }
        tiledTab.put("itemList",maps);
        map.put("tiledTab",tiledTab);

        if (CollectionUtil.isNotEmpty(maps) && maps.size()>5){
            Map mergeTab = new HashMap();
            mergeTab.put("filterType",1);
            mergeTab.put("itemList",buildItemListMergeTabDepartment(filterTabAccurate,filterTabCorrelation,itemList));
            map.put("mergeTab",mergeTab);
        }
        return map;
    }

    private List<Map> buildItemListMergeTabDepartment(List<Long> filterTabAccurate, List<Long> filterTabCorrelation, List<Map> itemList) {
        if (CollectionUtil.isEmpty(itemList)){
            return null;
        }
        List<Map> list = new ArrayList<>();
        Map<Long,Map> map = new HashMap<>();
        for (Map item : itemList) {
            if (item.containsKey("value")){
                map.put((Long) item.get("value"),item);
            }
        }
        if (CollectionUtil.isNotEmpty(filterTabAccurate)){
            List<Map> filterTab = new ArrayList<>();
            for (Long l : filterTabAccurate) {
                Map item = map.get(l);
                if (item != null){
                    filterTab.add(item);
                }
            }
            if (CollectionUtil.isNotEmpty(filterTab)){
                Map item = new HashMap();
                item.put("name","推荐科室");
                item.put("subList",filterTab);
                list.add(item);
            }
        }
        if (CollectionUtil.isNotEmpty(filterTabCorrelation)){
            List<Map> filterTab = new ArrayList<>();
            for (Long l : filterTabCorrelation) {
                Map item = map.get(l);
                if (item != null){
                    filterTab.add(item);
                }
            }
            if (CollectionUtil.isNotEmpty(filterTab)){
                Map item = new HashMap();
                item.put("name","相关科室");
                item.put("subList",filterTab);
                list.add(item);
            }
        }

        return list;
    }

    private List<Map> buildItemListTiledTab(List<Long> filterTabAccurate, List<Long> filterTabCorrelation, List<Map> itemList, Long topOneId) {
        if (CollectionUtil.isEmpty(filterTabAccurate) && CollectionUtil.isEmpty(filterTabCorrelation)){
            return null;
        }
        if (CollectionUtil.isEmpty(itemList)){
            return null;
        }
        List<Map> list = new ArrayList<>();
        List<Long> departmentIdList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(filterTabAccurate)){
            departmentIdList.addAll(filterTabAccurate);
        }
        if (CollectionUtil.isNotEmpty(filterTabCorrelation)){
            for (Long l : filterTabCorrelation) {
                if (!departmentIdList.contains(l)){
                    departmentIdList.add(l);
                }
            }
        }
        Map<Long,Map> map = new HashMap<>();
        for (Map item : itemList) {
            if (item.containsKey("value")){
                map.put((Long) item.get("value"),item);
            }
        }
        for (Long l : departmentIdList) {
            Map item = map.get(l);
            if (item != null){
                if (topOneId != null && Objects.equals(topOneId, l)){
                    list.add(0,item);
                }else {
                    list.add(item);
                }
            }
        }
        return list;
    }

    private List<Map> buildItemList(List<Long> departmentIdList, List<AllDepartmentDTO> allDepartment) {
        List<Map> itemList = new ArrayList<>();
        if (CollectionUtil.isEmpty(allDepartment)){
            return itemList;
        }
        Set<Long> departmentIdSet = new HashSet<>(departmentIdList);
        for (AllDepartmentDTO allDepartmentDTO : allDepartment) {
            if (departmentIdSet.contains(allDepartmentDTO.getId())){
                Map item = new HashMap();
                item.put("name",allDepartmentDTO.getDepartName());
                item.put("value",allDepartmentDTO.getId());
                item.put("level",allDepartmentDTO.getDepartLevel());
                itemList.add(item);
            }
            if (CollectionUtil.isNotEmpty(allDepartmentDTO.getSubDepartList())){
                for (AllDepartmentDTO departmentDTO : allDepartmentDTO.getSubDepartList()) {
                    if (departmentIdSet.contains(departmentDTO.getId())){
                        Map item = new HashMap();
                        item.put("name",departmentDTO.getDepartName());
                        item.put("value2",allDepartmentDTO.getId());
                        item.put("value",departmentDTO.getId());
                        item.put("level",departmentDTO.getDepartLevel());
                        itemList.add(item);
                    }
                }
            }
        }
        return itemList;
    }


    /**
     * 根据租户查询科室
     * @param tenantId
     * @return
     */
    private List<AllDepartmentDTO> getAllDepartmentByTenantId(String  tenantId) {
        tenantId = StringUtil.isBlank(tenantId) ? "JD8888" : tenantId;
        // 所有部门
        TenantLineDepartQuery tenantLineDepartQuery = new TenantLineDepartQuery();
        tenantLineDepartQuery.setTenantCode(tenantId);
        tenantLineDepartQuery.setPatientVisible(1);
        List<TenantLineDepartClientDTO> tenantLineDepartClientDTOS = departmentRpc.queryTenantLineDepartsByQuery(tenantLineDepartQuery);
        List<AllDepartmentDTO> allDepartment = new ArrayList<>();
        if (CollectionUtil.isEmpty(tenantLineDepartClientDTOS)) {
            return null;
        }
        for (TenantLineDepartClientDTO departmentDTO : tenantLineDepartClientDTOS) {
            allDepartment.add(buildAllDepartmentDTOFromTenantLineDepartClientDTO(departmentDTO));
        }

        Optional.ofNullable(allDepartment).ifPresent(a -> {
            long i = -1;
            for (AllDepartmentDTO allDepartmentDTO : a) {
                if (CollectionUtils.isEmpty(allDepartmentDTO.getSubDepartList())) {
                    continue;
                }
                allDepartmentDTO.getSubDepartList().add(0,new AllDepartmentDTO.Builder().id(i--).departName("全部科室").build());

            }
            a.add(0,new AllDepartmentDTO.Builder().id(0L).departName("科室")
                    .subDepartList(Lists.newArrayList(new AllDepartmentDTO.Builder().id(0L).departName("全部科室").build()))
                    .build());
        });
        // 添加全部部门标签
        return allDepartment;
    }


    /**
     * 构建转换对象
     * @param tenantLineDepartClientDTO
     * @return departmentDTO
     */
    private AllDepartmentDTO buildAllDepartmentDTOFromTenantLineDepartClientDTO(TenantLineDepartClientDTO tenantLineDepartClientDTO) {
        if (tenantLineDepartClientDTO == null) {
            return null;
        }

        AllDepartmentDTO allDepartmentDTO = new AllDepartmentDTO();
        allDepartmentDTO.setId(tenantLineDepartClientDTO.getId());
        allDepartmentDTO.setDepartName(tenantLineDepartClientDTO.getDepartName());
        allDepartmentDTO.setDepartLevel(tenantLineDepartClientDTO.getDepartLevel());
        List<TenantLineDepartClientDTO> subList = tenantLineDepartClientDTO.getSubDepartList();

        if (!CollectionUtil.isEmpty(subList)) {
            List<AllDepartmentDTO> allDepartmentSubList = new ArrayList<>();
            allDepartmentDTO.setSubDepartList(allDepartmentSubList);
            for (TenantLineDepartClientDTO dto : subList) {
                allDepartmentSubList.add(buildAllDepartmentDTOFromTenantLineDepartClientDTO(dto));
            }
        }
        return allDepartmentDTO;

    }

    private void buildFastDiagCard(Map<String, Object> extendInfo, QueryDoctorListParam queryDoctorListParam) {
        if (Objects.equals(queryDoctorListParam.getSceneCode(), "specialistOnlineDoctorSearchV2")) {
            return;
        }
        // 执行实验
        String expPin = Objects.nonNull(queryDoctorListParam.getUserPin()) ? queryDoctorListParam.getUserPin() : "_KfXy90cwpV~0AId0FdM";
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(expPin, "doctorListFastCard", null, true);
        Boolean grayscaleResultBool = pageTouchstoneResult.getGrayscaleResultBool();
        if (StringUtil.isNotBlank(pageTouchstoneResult.getBuriedStr())) {
            extendInfo.put("doctorListFastCardBuriedStr", pageTouchstoneResult.getBuriedStr());
        }

        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "search_doctor_list_hyentry_template_mapping");

        if (Objects.nonNull(grayscaleResultBool) && grayscaleResultBool) {
            Map map = new HashMap();
            if (!StringUtil.isAnyBlank(queryDoctorListParam.getTreeId(),queryDoctorListParam.getNodeId())) {
                String treeIdCacheKey = RedisConstant.TREE_ID_CACHE_KEY_PREFIX + queryDoctorListParam.getTreeId();
                String aiGuideBoStr = jimRedisService.get(treeIdCacheKey);
                if (StringUtil.isNotBlank(aiGuideBoStr) && !"-1".equals(aiGuideBoStr)) {
                    AIGuideBo aiGuideBo = convertedToAIGuideBo(aiGuideBoStr);
                    if (aiGuideBo != null && aiGuideBo.getTree() != null) {
                        AIGuideTree tree = aiGuideBo.getTree();
                        AIGuideTree currentNode = getCurrentNode(Arrays.asList(tree), queryDoctorListParam.getNodeId());
                        if (Objects.nonNull(currentNode) && StringUtil.isNotBlank(currentNode.getComplaint())) {
                            String complaint = currentNode.getComplaint();
                            try {
                                complaint = URLEncoder.encode(complaint, "UTF-8");
                            } catch (UnsupportedEncodingException e) {
//                                throw new RuntimeException(e);
                            }
                            map.put("complaint", complaint);
                            logger.info("doctorListFastCard complaint:{}", JsonUtil.toJSONString(map));
                        }
                    }
                }
            }
            duccConfig = FrontParseParamterUtil.findParamAndReplace(duccConfig, JsonUtil.toJSONString(map));
            JSONObject configJson = JsonUtil.parseObject(duccConfig);
            JSONObject defaultJson = configJson.getJSONObject("default");
            JSONObject hyEntryJson = null;
            if (StringUtil.isNotBlank(queryDoctorListParam.getHyEntry()) && configJson.containsKey("hyEntryTemplateMappingNewList")) {
                JSONArray mappingNewList = configJson.getJSONArray("hyEntryTemplateMappingNewList");
                for (int i = 0; i < mappingNewList.size(); i++) {
                    JSONObject elementJson = mappingNewList.getJSONObject(i);
                    if (Objects.equals(queryDoctorListParam.getHyEntry(), elementJson.getString("hyEntry"))) {
                        hyEntryJson = elementJson;
                        break;
                    }
                }
            }
            boolean plusUser = isPlusUser(queryDoctorListParam.getUserPin());
            JSONObject userIdentityJson = null;
            if (Objects.nonNull(hyEntryJson)) {
                if (plusUser) {
                    userIdentityJson = getHyEntryUserIdentityJson("plusUser", hyEntryJson);
                } else {
                    userIdentityJson = getHyEntryUserIdentityJson("commonUser", hyEntryJson);
                }
            }
            if (Objects.isNull(userIdentityJson)) {
                // 说明该entry的配置中没有对这个用户身份进行特殊配置，此时需要从default中取
                if (plusUser) {
                    userIdentityJson = defaultJson.getJSONObject("plusUser");
                } else {
                    userIdentityJson = defaultJson.getJSONObject("commonUser");
                }
            }
            logger.info("DoctorListExtendScript->buildFastDiagCard->userIdentityJson:{}", userIdentityJson.toJSONString());
            if (Objects.isNull(queryDoctorListParam.getBusinessSource()) || !Objects.equals("suyuHospital", queryDoctorListParam.getBusinessSource())) {
                extendInfo.put("operationalPositionInfoList", userIdentityJson.getJSONArray("operationalPositionInfoList"));
            }
        } else {
            // 实验结果-走老
            // 默认位置
            extendInfo.put(JD_DOCTOR_SERVICE_LOCATION, 12);
            extendInfo.put(FAST_ASK_DOCTOR_LOCATION, 3);
            logger.info("DoctorListExtendScript->buildFastDiagCard->hyEntry:{}, duccConfig:{}", queryDoctorListParam.getHyEntry(), duccConfig);
            if (StringUtil.isNotBlank(duccConfig)) {
                JSONObject jsonObject = JsonUtil.parseObject(duccConfig);
                if (jsonObject.containsKey("hyEntryTemplateMappingList")) {
                    JSONArray array = jsonObject.getJSONArray("hyEntryTemplateMappingList");
                    if (array.size() > 0) {
                        for (int i = 0; i < array.size(); i++) {
                            JSONObject itemJson = array.getJSONObject(i);
                            // 配置中能找到，返回配置的位置
                            if (Objects.equals(itemJson.getString("hyEntry"), queryDoctorListParam.getHyEntry())) {
                                extendInfo.put(JD_DOCTOR_SERVICE_LOCATION, itemJson.getInteger(JD_DOCTOR_SERVICE_LOCATION));
                                extendInfo.put(FAST_ASK_DOCTOR_LOCATION, itemJson.getInteger(FAST_ASK_DOCTOR_LOCATION));
                                break;
                            }
                        }
                    }
                }
            }
        }

    }

    /**
     * 在树中递归查找指定nodeId的节点
     * @param nodeList 当前层级的节点列表
     * @param nodeId 要查找的节点ID
     * @return 找到的节点，未找到返回null
     */
    private AIGuideTree getCurrentNode(List<AIGuideTree> nodeList, String nodeId) {
        if (CollectionUtil.isEmpty(nodeList) || StringUtil.isBlank(nodeId)) {
            return null;
        }

        for (AIGuideTree node : nodeList) {

            // 检查当前节点是否匹配
            if (nodeId.equals(node.getNodeId())) {
                return node;
            }

            // 递归搜索子节点
            if (CollectionUtil.isNotEmpty(node.getNode())) {
                AIGuideTree foundNode = getCurrentNode(node.getNode(), nodeId);
                if (foundNode != null) {
                    return foundNode;
                }
            }
        }
        return null;
    }

    /**
     * 转换数据类型
     * @param sourceAsString
     */
    private AIGuideBo convertedToAIGuideBo(String sourceAsString) {
        AIGuideBo aiGuideBo = new AIGuideBo();
        JSONObject jsonObject = JsonUtil.parseObject(sourceAsString);

        // 处理tree字段（嵌套JSON对象）
        try {
            String treeStr = jsonObject.getString("tree");
            if(StringUtil.isNotBlank(treeStr)){
                AIGuideTree tree = JSONObject.parseObject(treeStr, AIGuideTree.class);
                if(Objects.nonNull(tree)){
                    aiGuideBo.setTree(tree);
                }
            }
        } catch (Exception e) {
            logger.error("解析tree字段异常", e);
        }

        // 处理其他字段（通用模式）
        aiGuideBo.setTreeId(jsonObject.getString("treeId"));
        aiGuideBo.setQuery(jsonObject.getString("query"));

        return aiGuideBo;
    }

    private JSONObject getHyEntryUserIdentityJson(String userIdentity, JSONObject hyEntryJson) {
        if (Objects.isNull(hyEntryJson) || !hyEntryJson.containsKey("userIdentityOperationalPositionInfoList")) {
            return null;
        }
        JSONArray jsonArray = hyEntryJson.getJSONArray("userIdentityOperationalPositionInfoList");
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject elementJson = jsonArray.getJSONObject(i);
            if (Objects.equals(userIdentity, elementJson.getString("userIdentity"))) {
                return elementJson;
            }
        }
        return null;
    }

    private boolean isPlusUser(String userPin) {
        PlusBeneficialRemainParamDTO paramDTO = new PlusBeneficialRemainParamDTO();
        paramDTO.setUserPin(userPin);
        paramDTO.setBeneficialProviderList(Lists.newArrayList(16, 202));
        PlusBeneficialRemainDTO dto = beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemainV2(paramDTO);
        if (Objects.nonNull(dto) && Objects.nonNull(dto.getCount()) && dto.getCount() > 0) {
            return true;
        }
        return false;
    }

}
