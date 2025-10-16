package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit.vega;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.DeductionActivityDTO;
import com.jd.medicine.inventory.export.dto.FictitiousActivityDTO;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityDetailResponse;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityRequest;
import com.jd.medicine.reservation.center.export.domain.schedule.DoctorScheduleInfoDTO;
import com.jd.medicine.reservation.center.export.domain.schedule.ScheduleRangeUnitDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.VideoOutpatientDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.param.VideoOutpatientParam;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.domain.AIGuideBo;
import com.jd.newnethp.diag.front.center.common.domain.AIGuideTree;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorScheduleQueryParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.ActivityManageExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance.InsuranceExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserVideoServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scheduleplan.DoctorStoreExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.teamquery.NethpTeamQueryClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.diag.review.center.export.dto.VideoDiagNewUserDataDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import com.jdh.nethp.schedule.client.domain.ScheduleClientParam;
import com.jdh.user.front.jsf.export.dto.coupon.CouponDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 医生列表展示服务入口
 * @author yaohongwei
 * @DATA 2023年5月10日 17:52:33
 * @date 2024-08-22 15:07
 */
public class DoctorListVegaServiceShowNew extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 搜索关键词置顶配置
     */
    private static final Map<String,String> KEYWORD_SERVICEKEY_DOCTORSERVICES = new HashMap();
    static {
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("图文","1-0-basic,1-0-sessionRound");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("预咨询","1-0-prePsyCounsel");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("电话","3-0-basic,3-0-customTime");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("门诊加号","4-19-basic");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("私人医生","1-30-privateDoctorNew1,1-30-privateDoctorNew3,1-30-privateDoctorNew6,1-30-privateDoctorNew12,1-30-privateDocTimesCard1,1-30-privateDocTimesCard2,1-30-privateDocTimesCard3,1-30-privateDocTimesCard4,1-8-family30,1-8-privateDoctor,1-8-family90,1-8-familyprivateDoctor");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("视频","2-0-basic");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("专家团队",
                "1-13-basic,1-13-expert01,1-13-expert02,1-13-expert03,1-13-expert04,1-13-expert05,1-13-expert06,1-13-expert07,1-13-expert08,1-13-expert09"+
                ",1-13-expert10,1-13-expert11,1-13-expert12,1-13-expert13,1-13-expert14,1-13-expert15,1-13-expert16,1-13-expert17,1-13-expert18,1-13-expert19,1-13-expert20,1-13-expert21,1-13-expert22,1-13-expert23,1-13-expert24,1-13-expert25,1-13-expert26,1-13-expert27,1-13-expert28,1-13-expert29,1-13-expert30,1-13-expert31,1-13-expert32,1-13-expert33,1-13-expert34,1-13-expert35,1-13-expert36,1-13-expert37,1-13-expert38,1-13-expert39,1-13-expert40,1-13-expert41,1-13-expert42,1-13-expert43,1-13-expert44,1-13-expert45,1-13-expert46,1-13-expert47,1-13-expert48,1-13-expert49"
        );

    }
    private static final Map<String,String> KEYWORD_SERVICEKEY_DOCTORSERVICES2 = new HashMap();
    static {
        KEYWORD_SERVICEKEY_DOCTORSERVICES2.put("1","1-0-basic");
        KEYWORD_SERVICEKEY_DOCTORSERVICES2.put("10019","1-0-sessionRound");
        KEYWORD_SERVICEKEY_DOCTORSERVICES2.put("3","3-0-basic,3-0-customTime");
        KEYWORD_SERVICEKEY_DOCTORSERVICES2.put("19","4-19-basic");
        KEYWORD_SERVICEKEY_DOCTORSERVICES2.put("8","1-30-privateDoctorNew1,1-30-privateDoctorNew3,1-30-privateDoctorNew6,1-30-privateDoctorNew12,1-30-privateDocTimesCard1,1-30-privateDocTimesCard2,1-30-privateDocTimesCard3,1-30-privateDocTimesCard4,1-8-family30,1-8-privateDoctor,1-8-family90,1-8-familyprivateDoctor");
        KEYWORD_SERVICEKEY_DOCTORSERVICES2.put("2","2-0-basic");
        KEYWORD_SERVICEKEY_DOCTORSERVICES2.put("13",
                "1-13-basic,1-13-expert01,1-13-expert02,1-13-expert03,1-13-expert04,1-13-expert05,1-13-expert06,1-13-expert07,1-13-expert08,1-13-expert09"+
                ",1-13-expert10,1-13-expert11,1-13-expert12,1-13-expert13,1-13-expert14,1-13-expert15,1-13-expert16,1-13-expert17,1-13-expert18,1-13-expert19,1-13-expert20,1-13-expert21,1-13-expert22,1-13-expert23,1-13-expert24,1-13-expert25,1-13-expert26,1-13-expert27,1-13-expert28,1-13-expert29,1-13-expert30,1-13-expert31,1-13-expert32,1-13-expert33,1-13-expert34,1-13-expert35,1-13-expert36,1-13-expert37,1-13-expert38,1-13-expert39,1-13-expert40,1-13-expert41,1-13-expert42,1-13-expert43,1-13-expert44,1-13-expert45,1-13-expert46,1-13-expert47,1-13-expert48,1-13-expert49"
        );

    }
    /**
     * 服务排序规则
     */
    private static final Map<String,List<String>> DEPARTSORTED_SERVICEKEY_DOCTORSERVICES = new HashMap();
    static {
        //默认
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("def",Arrays.asList(
                "1-0-prePsyCounsel","1-0-basic","1-0-sessionRound"
                ,"3-0-basic","3-0-customTime"
                ,"2-0-basic"
                ,"1-30-privateDoctorNew1","1-30-privateDoctorNew3","1-30-privateDoctorNew6","1-30-privateDoctorNew12","1-30-privateDocTimesCard1","1-30-privateDocTimesCard2","1-30-privateDocTimesCard3","1-30-privateDocTimesCard4"
                ,"1-8-family30","1-8-family90","1-8-privateDoctor","1-8-familyprivateDoctor"
                ,"1-13-basic","1-13-familyDoctorTeam","1-13-expert01","1-13-expert02","1-13-expert03","1-13-expert04","1-13-expert05","1-13-expert06","1-13-expert07","1-13-expert08","1-13-expert09"+ "1-13-expert10","1-13-expert11","1-13-expert12","1-13-expert13","1-13-expert14","1-13-expert15","1-13-expert16","1-13-expert17","1-13-expert18","1-13-expert19"
                ,"4-19-basic"));
    }

    /**
     * 私人医生次卡展示顺序
     */
    private static final Map<String, Integer> privateDoctorServiceOrder = new HashMap();
    static {
        privateDoctorServiceOrder.put("1-8-family30",0);
        privateDoctorServiceOrder.put("1-8-family90",0);
        privateDoctorServiceOrder.put("1-8-privateDoctor",0);
        privateDoctorServiceOrder.put("1-8-familyprivateDoctor",0);
        privateDoctorServiceOrder.put("1-30-privateDoctorNew1",1);
        privateDoctorServiceOrder.put("1-30-privateDoctorNew3",1);
        privateDoctorServiceOrder.put("1-30-privateDoctorNew6",1);
        privateDoctorServiceOrder.put("1-30-privateDoctorNew12",1);
        privateDoctorServiceOrder.put("1-30-privateDocTimesCard1",2);
        privateDoctorServiceOrder.put("1-30-privateDocTimesCard2",2);
        privateDoctorServiceOrder.put("1-30-privateDocTimesCard3",2);
        privateDoctorServiceOrder.put("1-30-privateDocTimesCard4",2);
    }

    private static final Set<String> testResult = Sets.newHashSet("base","old1","old2","new1","new2","new3","new4","new5");

    /**
     * 共享线程池，用于异步执行任务
     */
    @Autowired
    private ExecutorService commonThreadPoolTaskExecutor;
    /**
     * 用于调用医生端的Rpc接口，获取医生排班信息等数据。
     */
    @Autowired
    private DoctorStoreExportRpc doctorStoreExportRpc;
    /**
     * 用于调用医生端的Rpc接口，获取新用户视频问诊信息等数据。
     */
    @Autowired
    private NewUserVideoServiceExportRpc newUserVideoServiceExportRpc;

    @Autowired
    private ActivityManageExportServiceRpc activityManageExportServiceRpc;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private NethpTeamQueryClientRpc nethpTeamQueryClientRpc;
    @Autowired
    private JimRedisService jimRedisService;
    private static final String SPLIT_STR = "-";

    /**
     * 用于调用保险服务的Rpc接口
     */
    @Autowired
    private InsuranceExportServiceRpc insuranceExportServiceRpc;

    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;

    /**
     * 获取医生列表信息，包括医生基本信息和服务价格信息。
     * @param binding 绑定对象，包含 doctorItemList、doctorListSearchSuppor 和 doctorInfoMap 等变量。
     * @return 返回一个 Map 对象，其中键为医生 ID，值为包含医生基本信息和服务价格信息的 Map 对象。
     */
    @Override
    public Object run(Binding binding) {

        // 返回数据结构 Map<医生id字符串类型，Map<属性名，属性值>>
        Map<String, Map<String, Object>> result = new HashMap<>();

        // 搜索返回的医生列表信息
        List<DoctorListItemDTO> doctorListItemDtos = null;
        if (Objects.nonNull(binding.getVariable("doctorItemList"))) {
            doctorListItemDtos = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
            logger.info("DoctorListVegaServiceShowNew script doctorListItemDtos = {}", JsonUtil.toJSONString(doctorListItemDtos));
        }
        if (CollectionUtil.isEmpty(doctorListItemDtos)) {
            return result;
        }

        // 医生信息
        DoctorListSearchSupportDTO doctorListSearchSuppor = null;
        if (Objects.nonNull(binding.getVariable("doctorListSearchSuppor"))) {
            doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
            logger.info("DoctorListVegaServiceShow script doctorListSearchSuppor = {}", JsonUtil.toJSONString(doctorListSearchSuppor));
        }

        // 医生列表接口入参
        QueryDoctorListParam queryDoctorListParam = null;
        if (Objects.nonNull(doctorListSearchSuppor) && Objects.nonNull(doctorListSearchSuppor.getQueryDoctorListParam())) {
            queryDoctorListParam = doctorListSearchSuppor.getQueryDoctorListParam();
        }

        List<DoctorDetailInfoDTO> doctorDetailsDTOS = null;
        if (Objects.nonNull(doctorListSearchSuppor)) {
            if (Objects.nonNull(doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.DOCTOR_DETAILS))) {
                doctorDetailsDTOS = (List<DoctorDetailInfoDTO>) doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.DOCTOR_DETAILS);
                logger.info("DoctorListVegaServiceShowNew script doctorDetailsDTOS = {}", JsonUtil.toJSONString(doctorDetailsDTOS));
            }
        }

        Map<Long, DoctorDetailInfoDTO> doctorInfoMap = null;
        if (Objects.nonNull(binding.getVariable("doctorInfoMap"))) {
            doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("doctorInfoMap");
            logger.info("DoctorListVegaServiceShowNew script doctorInfoMap = {}", JsonUtil.toJSONString(doctorInfoMap));
        }

        if (CollectionUtil.isEmpty(doctorDetailsDTOS) && Objects.isNull(doctorInfoMap)) {
            return result;
        }
        // 医生列表基础信息 Map<医生id, 医生信息>
        if (Objects.isNull(doctorInfoMap)) {
            doctorInfoMap =  doctorDetailsDTOS.stream().collect(Collectors.toMap(DoctorDetailInfoDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
        }
        // 查询医生的义诊活动信息
        List<Long> doctorIds = doctorInfoMap.values().stream().map(DoctorDetailInfoDTO::getDoctorId).collect(Collectors.toList());
        Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);

        // 服务价格处理-处理千人千价加费减费以及千人千价实验
        Map<String, Map<String, Object>> servicePriceInfo = this.servicePriceProcesser(doctorInfoMap, doctorListSearchSuppor, doctorListItemDtos, activityMap);

        // 视频门诊活动
        List<FictitiousActivityDTO> fictitiousActivityList = null;
        // 视频门诊排班
        Map<Long, List<VideoOutpatientDTO>> scheduleMap = new HashMap<>();
        // 是否下过视频问诊单
        Boolean isVideoDiag = Boolean.FALSE;
        String pin = Objects.nonNull(doctorListSearchSuppor.getPin()) ? doctorListSearchSuppor.getPin() : "null";
        // 服务跳转链接拼接实参
        Map urlParamMap = new HashMap();
        try {
            if (Objects.nonNull(doctorListSearchSuppor.getPin())) {
                logger.info("DoctorListVegaServiceShowNew->进入视频门诊逻辑，pin={}", doctorListSearchSuppor.getPin());
                CompletableFuture<VideoDiagNewUserDataDTO> videoDiagNewUserDataFutrue = CompletableFuture.supplyAsync(() -> {
                    VideoDiagNewUserDataDTO videoDiagNewUserDataDTO = new VideoDiagNewUserDataDTO();
                    videoDiagNewUserDataDTO.setUserPin(pin);
                    return newUserVideoServiceExportRpc.queryVideoDiagInfoByUserPin(videoDiagNewUserDataDTO);
                }, commonThreadPoolTaskExecutor);

                CompletableFuture<List<FictitiousActivityDTO>> fictitiousActivityListFutrue = CompletableFuture.supplyAsync(() -> {
                    DeductionActivityDTO deductionActivityDTO = new DeductionActivityDTO();
                    // 99表示视频门诊新人
                    deductionActivityDTO.setActivityTypeId(99);
                    return activityManageExportServiceRpc.queryActivityDetailByActivityTypeId(deductionActivityDTO);
                }, commonThreadPoolTaskExecutor);

                List<Long> doctorIdList = doctorListItemDtos.stream().map(DoctorListItemDTO::getDoctorId).collect(Collectors.toList());
                CompletableFuture<List<VideoOutpatientDTO>> videoOutpatientListFutrue = CompletableFuture.supplyAsync(() -> {
                    VideoOutpatientParam videoOutpatientParam = new VideoOutpatientParam();
                    videoOutpatientParam.setDoctorIdList(doctorIdList);
                    videoOutpatientParam.setTenantType("JD8888");
                    videoOutpatientParam.setScheduleTime(new Date());
                    return doctorStoreExportRpc.getVideoOutpatientForDoctorIdList(videoOutpatientParam);
                }, commonThreadPoolTaskExecutor);

                CompletableFuture.allOf(videoDiagNewUserDataFutrue, videoOutpatientListFutrue, fictitiousActivityListFutrue).join();
                VideoDiagNewUserDataDTO videoDiagNewUserData = videoDiagNewUserDataFutrue.join();
                List<VideoOutpatientDTO> videoOutpatientList = videoOutpatientListFutrue.join();
                fictitiousActivityList = fictitiousActivityListFutrue.join();
                logger.info("DoctorListVegaServiceShowNew->videoDiagNewUserData={}", JSON.toJSONString(videoDiagNewUserData));
                logger.info("DoctorListVegaServiceShowNew->videoOutpatientList={}", JSON.toJSONString(videoOutpatientList));
                logger.info("DoctorListVegaServiceShowNew->fictitiousActivityList={}", JSON.toJSONString(fictitiousActivityList));
                if (CollectionUtil.isNotEmpty(videoOutpatientList)) {
                    scheduleMap = videoOutpatientList.stream().collect(Collectors.groupingBy(VideoOutpatientDTO::getDoctorId));
                }
                if (Objects.isNull(videoDiagNewUserData) || Objects.isNull(videoDiagNewUserData.getDiagId())) {
                    isVideoDiag = Boolean.TRUE;
                }
                if (queryDoctorListParam != null){
                    String treeIdCacheKey = RedisConstant.TREE_ID_CACHE_KEY_PREFIX + queryDoctorListParam.getTreeId();
                    String aiGuideBoStr = jimRedisService.get(treeIdCacheKey);
                    if (StringUtil.isNotBlank(aiGuideBoStr) && !"-1".equals(aiGuideBoStr)) {
                        AIGuideBo aiGuideBo = convertedToAIGuideBo(aiGuideBoStr);
                        if (aiGuideBo != null && aiGuideBo.getTree() != null) {
                            AIGuideTree tree = aiGuideBo.getTree();
                            AIGuideTree currentNode = getCurrentNode(Arrays.asList(tree), queryDoctorListParam.getNodeId());
                            if (Objects.nonNull(currentNode) && StringUtil.isNotBlank(currentNode.getComplaint())) {
                                String complaint = currentNode.getComplaint();

                                complaint = URLEncoder.encode(complaint, "UTF-8");
                                urlParamMap.put("complaint", complaint);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("DoctorListVegaServiceShowNew 视频门诊逻辑 error", e);
        }

        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
            DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(doctorListItemDto.getDoctorId());
            logger.info("DoctorListVegaServiceShowNew.doctorInfoDto doctorInfoDto:{}", JsonUtil.toJSONString(doctorInfoDto));
            //医生服务处理-筛选、排序、置顶、截取逻辑处理
            buildDoctorService(result,doctorInfoDto,doctorListSearchSuppor,servicePriceInfo,urlParamMap);
            //图文服务取立减价格
            doctorCardDiscountLabel(doctorListItemDto,result,servicePriceInfo);
            // 处理医生主页挑战地址
            this.doctorHomeUrl(doctorListSearchSuppor, doctorListItemDto, queryDoctorListParam,urlParamMap);
            // 处理准时保展示逻辑
            this.doctorOnTimeInsurance(doctorListSearchSuppor, doctorListItemDto);
            // ****视频门诊逻辑*****
            if (Objects.nonNull(doctorListSearchSuppor.getPin())) {
                this.videoDiagLogic(isVideoDiag, result, doctorListItemDto, scheduleMap, fictitiousActivityList);
            }
        }

        logger.info("DoctorListVegaServiceShowNew.result doctorListItemDtos:{}", JsonUtil.toJSONString(doctorListItemDtos));
        dealFinalPrice(doctorListSearchSuppor, doctorListItemDtos, activityMap, result);

        logger.info("DoctorListVegaServiceShowNew.result result:{}", JsonUtil.toJSONString(result));

        return result;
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
            if (nodeId.equals(node.getNodeId()) && node.getParentNodeId() != null) {
                return node;
            }

            // 递归搜索子节点
            if (CollectionUtil.isNotEmpty(node.getNode())) {
                AIGuideTree foundNode = getCurrentNode(node.getNode(), nodeId);
                if (foundNode != null && foundNode.getParentNodeId() != null) {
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

    /**
     * 构建入参
     * @param doctorScheduleQueryParam
     * @return
     */
    private ScheduleClientParam buildScheduleParam(DoctorScheduleQueryParam doctorScheduleQueryParam){
        ScheduleClientParam param = new ScheduleClientParam();
        param.setFromDay(doctorScheduleQueryParam.getFromDay());
        param.setBusinessTypeId(1102); // 医生端需要传的  电话问诊业务类型  固定1102
        // 返回的时间是7天的  从选择的时间加7天 就是结束的时间
        Integer rangeDays = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_PHONE_DIAG_SCHEDULE_RANGE_DAYS, 7);
        Date toDate = DateUtil.addDays(doctorScheduleQueryParam.getFromDay(), rangeDays);
        param.setToDay(toDate);
        param.setOriginOrgId(doctorScheduleQueryParam.getDoctorId().toString());
        param.setToken("ab321d");
        param.setTenantId(doctorScheduleQueryParam.getTenantType());
        if (StringUtil.isBlank(doctorScheduleQueryParam.getTenantType())) {
            param.setTenantId("JD8888");
        }
        // 2视频 3电话
        param.setItemType(doctorScheduleQueryParam.getItemType());
        param.setOriginItemId(doctorScheduleQueryParam.getSkuId() != null ? doctorScheduleQueryParam.getSkuId().toString() : null);
        return param;
    }

    /**
     * 将分钟数转换为两位数的字符串表示形式。
     * @param minute 分钟数。
     * @return 转换后的两位数字符串表示形式。
     */
    private String parseMinute(Integer minute){
        if(Objects.isNull(minute)){
            return "00";
        }
        return Objects.equals(minute, 0) ? "00" : String.valueOf(minute);
    }

    /**
     * 视频门诊处理逻辑
     * @param result 搜索列表结果
     * @param doctorListItem 医生列表信息
     * @param scheduleMap 排班信息
     * @param fictitiousActivityList 视频门诊活动信息
     */
    private void videoDiagLogic(boolean vodeoDiagNewuser, Map<String, Map<String, Object>> result, DoctorListItemDTO doctorListItem, Map<Long, List<VideoOutpatientDTO>> scheduleMap, List<FictitiousActivityDTO> fictitiousActivityList) {
        try {
            logger.info("DoctorListVegaServiceShowNew->videoDiagLogic->进入了视频门诊逻辑！！");
            // 视频门诊可约排班周期
            String appointmentTimeStr = null;
            // 是否有可约时间排班
            Boolean isAppointmentTime = Boolean.FALSE;
            if (Objects.nonNull(scheduleMap.get(doctorListItem.getDoctorId()))) {
                List<VideoOutpatientDTO> videoOutpatientList = scheduleMap.get(doctorListItem.getDoctorId());
                if (Objects.nonNull(videoOutpatientList.get(0).getDoctorScheduleInfos())) {
                    DoctorScheduleInfoDTO doctorScheduleInfo = videoOutpatientList.get(0).getDoctorScheduleInfos().stream().filter(x -> Objects.equals(x.getItemType(), 12)).findFirst().orElse(null);
                    if (Objects.nonNull(doctorScheduleInfo) && CollectionUtil.isNotEmpty(doctorScheduleInfo.getRangeList())) {
                        // 获取当前时间
                        LocalTime currentTime = LocalTime.now();
                        // 获取当前的小时和分钟
                        int currentHour = currentTime.getHour();
                        int currentMinute = currentTime.getMinute();
                        //获取最近的可约排班
                        ScheduleRangeUnitDTO recently = doctorScheduleInfo.getRangeList().stream()
                                .filter(x -> x.getTimeUnitCurrStock() > 0)
                                .filter(x -> {
                                    if (x.getEndHour() > currentHour) {
                                        return true;
                                    } else if (Objects.equals(x.getEndHour(), currentHour)) {
                                        return x.getStartMinute() >= currentMinute;
                                    } else {
                                        return false;
                                    }
                                }).sorted((x, y) -> {
                                    if (!x.getEndHour().equals(y.getEndHour())){
                                        return x.getEndHour() - y.getEndHour();
                                    } else {
                                        return x.getEndMinute() - y.getEndMinute();
                                    }
                                }).findFirst().orElse(null);
                        if (Objects.nonNull(recently)) {
                            isAppointmentTime = Boolean.TRUE;
                            appointmentTimeStr = String.format("%s:%s-%s:%s可约", recently.getStartHour(), parseMinute(recently.getStartMinute()), recently.getEndHour(), parseMinute(recently.getEndMinute()));
                        }
                    }
                }
            }
            // 判断视频门诊活动是否有效
            BigDecimal discountAmount = null;
            BigDecimal thresholdAmount = null;
            if (CollectionUtil.isNotEmpty(fictitiousActivityList) && Objects.nonNull(fictitiousActivityList.get(0).getDiscountAmount())){
                discountAmount = new BigDecimal(fictitiousActivityList.get(0).getDiscountAmount());
                thresholdAmount = new BigDecimal(fictitiousActivityList.get(0).getThresholdAmount());
            }
            // 视频门诊服务漏出规则（有上架视频门诊服务+有效排班）
            if (CollectionUtil.isNotEmpty(doctorListItem.getServiceList()) && isAppointmentTime) {
                Services services = doctorListItem.getServiceList().stream()
                        .filter(x -> Objects.equals(x.getOnSellStatus(), 8))
                        .filter(x -> Objects.equals(x.getServiceTypeId(), 2) && Objects.equals(x.getBusinessTypeId(), 35) && Objects.equals(x.getSceneCode(), "videoScheduleDiag"))
                        .findFirst().orElse(null);
                if (Objects.nonNull(services)) {
                    // 把其他服务都移除
                    result.get(doctorListItem.getDoctorId().toString()).remove("showServiceInfo");
                    List<DoctorServiceInfo> serviceInfoList = new ArrayList<>();
                    DoctorServiceInfo doctorServiceInfo = new DoctorServiceInfo();
                    doctorServiceInfo.setServiceTypeId(services.getServiceTypeId());
                    doctorServiceInfo.setBusinessType(services.getBusinessTypeId());
                    doctorServiceInfo.setSceneCode(services.getSceneCode());
                    doctorServiceInfo.setJdPrice(new BigDecimal(services.getJdPrice()));
                    doctorServiceInfo.setServiceTypeName("视频门诊");
                    doctorServiceInfo.setJumpUrl("https://m.healthjd.com/s/videoInquiryNew?doctorId="+doctorListItem.getDoctorId()+"&id="+doctorListItem.getDoctorId()+"&skuId="+services.getSkuId()+"&serviceTypeId=2");
                    doctorServiceInfo.setOnSellStatus(services.getOnSellStatus());
                    doctorServiceInfo.setSkuId(services.getSkuId());
                    BigDecimal oriCurrentPrice = new BigDecimal(services.getCurrentPrice());
                    doctorServiceInfo.setCurrentPrice(oriCurrentPrice);
                    doctorServiceInfo.setJdPriceDesc("¥"+oriCurrentPrice.stripTrailingZeros().toPlainString()+"起");
                    doctorListItem.setBackgroundImg("https://img11.360buyimg.com/imagetools/jfs/t1/160410/14/40108/5772/64dc8064Fcc1abf2e/0d1dc1d789648e01.png");
                    // 有视频门诊活动
                    if (Objects.nonNull(discountAmount) && vodeoDiagNewuser) {
                        //计算价格
                        BigDecimal currentPrice = null;
                        if (Objects.nonNull(services.getCurrentPrice())) {
                            currentPrice = new BigDecimal(services.getCurrentPrice());
                        }
                        if (Objects.nonNull(currentPrice) && currentPrice.compareTo(thresholdAmount) >= 0) {
                            BigDecimal newPrice = currentPrice.subtract(discountAmount);
                            doctorServiceInfo.setCurrentPrice(newPrice);
                            doctorServiceInfo.setJdPriceDesc("¥"+newPrice.stripTrailingZeros().toPlainString()+"起");
                        }
                        // 展示标签
                        doctorListItem.getExtendInfo().put("videoDiagNewUserDiscount", "立减"+discountAmount+"元");
                    }
                    // 添加视频门诊服务
                    serviceInfoList.add(doctorServiceInfo);
                    result.get(doctorListItem.getDoctorId().toString()).put("showServiceInfo", serviceInfoList);
                    // 展示最新排班时间区间
                    doctorListItem.getFeedbackInfo().setRecentlySchedule(appointmentTimeStr);
                }
            }
        } catch (Exception e) {
            logger.error("DoctorListVegaServiceShowNew 视频门诊逻辑 error", e);
        }
    }

    /**
     * 生成医生主页的 URL
     * @param doctorListSearchSuppor 搜索支持对象
     * @param doctorDetailInfoDTO 医生详细信息对象
     * @param queryDoctorListParam 查询医生列表的参数对象
     * @param urlParamMap URL 参数映射表
     */
    private void doctorHomeUrl(DoctorListSearchSupportDTO doctorListSearchSuppor, DoctorListItemDTO doctorDetailInfoDTO, QueryDoctorListParam queryDoctorListParam, Map urlParamMap) {
        String querySentence = null;
        StringBuilder urlSb = new StringBuilder("https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId="+doctorDetailInfoDTO.getDoctorId());
        try {
            Map<String, Object> paramContext = doctorListSearchSuppor.getParamContext();
            try{
                logger.info("DoctorListVegaServiceShowNew.filterServiceInfo paramContext:{}", JsonUtil.toJSONString(paramContext));
                if (paramContext.containsKey(DoctorCompConstants.QUERY_SENTENCE) && Objects.nonNull(paramContext.get(DoctorCompConstants.QUERY_SENTENCE))){
                    querySentence = doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.QUERY_SENTENCE).toString();
                } else {
                    querySentence = null;
                }
            }catch (Exception e){

            }
            if (StringUtils.isNotEmpty(querySentence)){
                urlSb.append("&querySentence=").append(querySentence);
            }
            if (Objects.nonNull(queryDoctorListParam) && Objects.nonNull(queryDoctorListParam.getBusinessSource())) {
                urlSb.append("&businessSource=").append(queryDoctorListParam.getBusinessSource());
            }
            Object complaint = null;
            if (MapUtils.isNotEmpty(urlParamMap) && urlParamMap.containsKey("complaint")) {
                complaint = urlParamMap.get("complaint");
                urlSb.append("&userChiefComplaint=").append(urlParamMap.get("complaint"));
            }
            Map<String, Object> extendInfo = doctorDetailInfoDTO.getExtendInfo();
            if (extendInfo == null){
                extendInfo = new HashMap<>();
            }
            if (Objects.nonNull(complaint)){
                extendInfo.put("userChiefComplaint",complaint.toString());
            }
            extendInfo.put("doctorHomeUrl",urlSb.toString());
        }catch (Exception e){

        }
    }

    /**
     * 检查医生是否有准时保服务，并在医生详情中添加相应的标识。
     * @param doctorListSearchSuppor 搜索医生列表的支持DTO，包含用户Pin码。
     * @param doctorDetailInfoDTO 医生详细信息DTO，包含医生服务列表。
     */
    private void doctorOnTimeInsurance(DoctorListSearchSupportDTO doctorListSearchSuppor, DoctorListItemDTO doctorDetailInfoDTO) {
        try {
            // 如果有义诊服务，就不展示准时保了
//            if(null != doctorDetailInfoDTO.getPriceDiscountsVolunteerDiag()){
//                if(doctorDetailInfoDTO.getPriceDiscountsVolunteerDiag().getVolunteerDiag() && doctorDetailInfoDTO.getPriceDiscountsVolunteerDiag().getActivityRemainingNum()>0){
//                    return;
//                }
//            }
            // 定向图文的skuId
            List<Services> finalServiceInfoList = doctorDetailInfoDTO.getServiceList();
            if(CollectionUtil.isEmpty(finalServiceInfoList)){
                return;
            }
            List<Long> timelyShieldSkuId = new ArrayList<>();
            for (Services services : finalServiceInfoList){
                // 获取到限次图文127的skuId
                if(null!=services.getServiceGroupId() && services.getServiceGroupId().equals(1009) && Objects.equals(services.getOnSellStatus(), 8)){
                    timelyShieldSkuId.add(services.getSkuId());
                }
                // 获取到定向图文的skuId
                if(null!=services.getServiceTypeId() && services.getServiceTypeId().equals(1) && services.getBusinessTypeId()==0 &&services.getSceneCode().equals("basic")){
                    timelyShieldSkuId.add(services.getSkuId());
                }
            }

            if(CollectionUtil.isEmpty(timelyShieldSkuId)){
                return;
            }
            // 封装入参
            // 判断是否有准时保服务
            List<CheckPolicyEligibilityRequest> checkPolicyEligibilityRequestList = new ArrayList<>();
            timelyShieldSkuId.stream().forEach(skuId->{
                // 封装入参
                CheckPolicyEligibilityRequest checkPolicyEligibilityRequest2 = new CheckPolicyEligibilityRequest();
                checkPolicyEligibilityRequest2.setUserPin(doctorListSearchSuppor.getPin());
                checkPolicyEligibilityRequest2.setSkuId(skuId);
                checkPolicyEligibilityRequest2.setPolicyTypeId("timelyShield");
                checkPolicyEligibilityRequestList.add(checkPolicyEligibilityRequest2);
            });
            // 判断是否有准时保服务
            List<CheckPolicyEligibilityDetailResponse> checkPolicyEligibilityDetailResponses = insuranceExportServiceRpc.batchCheckPolicyEligibility(checkPolicyEligibilityRequestList);

            if(areAnyEligible(checkPolicyEligibilityDetailResponses)){
                Map<String, Object> extendInfo = doctorDetailInfoDTO.getExtendInfo();
                if (extendInfo == null){
                    extendInfo = new HashMap<>();
                }
                extendInfo.put("isOnTimeInsuranceUrl","https://pro.m.jd.com/mall/active/BU7FEWvhhysMD6pMM5AbZqmW2kF/index.html?showhead=no");
                extendInfo.put("isOnTimeInsuranceFlag",Boolean.TRUE);
                logger.info("DoctorListVegaServiceShowNew->doctorOnTimeInsurance,extendInfo={}", JsonUtil.toJSONString(extendInfo));
                doctorDetailInfoDTO.setExtendInfo(extendInfo);
            }
        }catch (Exception e){
            logger.error("DoctorListVegaServiceShowNew->doctorOnTimeInsurance,error.e",e);
        }
    }

    /**
     * 判断是否有符合条件的政策。
     * @param checkPolicyEligibilityDetailResponses 政策检查结果列表。
     * @return 如果有至少一个政策类型为'timelyShield'且isEligible为true，则返回true；否则返回false。
     */
    public static boolean areAnyEligible(List<CheckPolicyEligibilityDetailResponse> checkPolicyEligibilityDetailResponses) {
        if (CollectionUtil.isEmpty(checkPolicyEligibilityDetailResponses)) {
            return false;
        }
        return checkPolicyEligibilityDetailResponses.stream()
                .anyMatch(response -> "timelyShield".equals(response.getPolicyTypeId()) && Objects.equals(response.isEligible(),Boolean.TRUE));
    }

    /**
     * 根据医生服务信息和价格信息，为医生图文服务添加立减标签。
     * @param doctorListItemDto 医生列表项DTO，包含医生ID和扩展信息。
     * @param result 结果Map，用于查找医生服务信息。
     * @param servicePriceInfo 服务价格信息Map，用于查找算法立减价格。
     */
    private void doctorCardDiscountLabel(DoctorListItemDTO doctorListItemDto, Map<String, Map<String, Object>> result, Map<String, Map<String, Object>> servicePriceInfo) {
        if (result.isEmpty() || doctorListItemDto == null || servicePriceInfo.isEmpty()){
            return;
        }
        List<DoctorServiceInfo> serviceInfoList = null;
        if (result.containsKey(doctorListItemDto.getDoctorId().toString())){
            Map<String, Object> stringObjectMap = result.get(doctorListItemDto.getDoctorId().toString());
            if (stringObjectMap.containsKey("showServiceInfo")){
                serviceInfoList = (List<DoctorServiceInfo>) stringObjectMap.get("showServiceInfo");
            }
        }
        if (CollectionUtil.isEmpty(serviceInfoList)){
            return;
        }
        List<DoctorServiceInfo> imgSeervcie = serviceInfoList.stream().filter(serviceInfo -> serviceInfo.getServiceTypeId() == 1 && serviceInfo.getBusinessType() == 0).collect(Collectors.toList());
        //图文服务取立减价格
        BigDecimal algorithmPrice = null;
        if (CollectionUtil.isNotEmpty(imgSeervcie)){
            for (DoctorServiceInfo serviceInfo : imgSeervcie) {
                String key = doctorListItemDto.getDoctorId() + "_" + serviceInfo.getSkuId();
                Map<String, Object> priceMap = new HashMap<>();
                if (!servicePriceInfo.isEmpty() && servicePriceInfo.containsKey(key)){
                    priceMap = servicePriceInfo.get(key);
                    Map<String, Object> extendInfo = doctorListItemDto.getExtendInfo();
                    if(Objects.isNull(extendInfo)){
                        extendInfo = Maps.newHashMap();
                    }
                    Map<String,Object> eventTracking = (Map<String, Object>) priceMap.get("eventTracking");
                    if(MapUtils.isNotEmpty(eventTracking) && eventTracking.containsKey("individual_price_id")){
                        extendInfo.put("individual_price_id",eventTracking.get("individual_price_id"));
                    }
                }
                if (serviceInfo.getServiceTypeId() == 1 && serviceInfo.getBusinessType() == 0){
                    if (priceMap.containsKey("algorithmPrice")){
                        algorithmPrice = (BigDecimal) priceMap.get("algorithmPrice");
                    }
                }
            }
        }
        // 医生图文立减标签处理-算法立减价格处理
        if (Objects.nonNull(algorithmPrice) && algorithmPrice.compareTo(BigDecimal.ZERO) > 0) {
            if (Objects.nonNull(doctorListItemDto.getExtendInfo())) {
                doctorListItemDto.getExtendInfo().put("discountLabelDesc", "立减"+algorithmPrice);
                doctorListItemDto.getExtendInfo().put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
            } else {
                Map<String, Object> extendInfo = new HashMap<>();
                extendInfo.put("discountLabelDesc", "立减"+algorithmPrice);
                extendInfo.put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
                doctorListItemDto.setExtendInfo(extendInfo);
            }
        }
    }

    /**
     * 根据搜索条件和服务价格信息，过滤出符合条件的医生服务信息。
     * @param result 存储最终结果的映射表
     * @param doctorInfoDto 医生详细信息DTO
     * @param doctorListSearchSuppor 搜索支持DTO
     * @param servicePriceInfo 服务价格信息映射表
     * @param urlParamMap URL参数映射表
     */
    private void buildDoctorService(Map<String, Map<String, Object>> result, DoctorDetailInfoDTO doctorInfoDto, DoctorListSearchSupportDTO doctorListSearchSuppor, Map<String, Map<String, Object>> servicePriceInfo,Map urlParamMap) {
        String querySentence = null;
        Map<String, Object> paramContext = doctorListSearchSuppor.getParamContext();
        try{
            logger.info("DoctorListVegaServiceShowNew.filterServiceInfo paramContext:{}", JsonUtil.toJSONString(paramContext));
            if (paramContext.containsKey(DoctorCompConstants.QUERY_SENTENCE) && Objects.nonNull(paramContext.get(DoctorCompConstants.QUERY_SENTENCE))){
                querySentence = doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.QUERY_SENTENCE).toString();
            } else {
                querySentence = null;
            }
        }catch (Exception e){

        }

        //新集合,放置过滤后的数据
        List<DoctorServiceInfo> filterServiceInfo = new ArrayList<>();
        if (CollectionUtil.isEmpty(doctorInfoDto.getDoctorServiceInfoList())) {
            return;
        }
        // 过滤上下架
        logger.info("DoctorListVegaServiceShowNew.filterServiceInfo DoctorServiceInfoList:{}", JsonUtil.toJSONString(doctorInfoDto.getDoctorServiceInfoList()));
        List<DoctorServiceInfo> onsellList = doctorInfoDto.getDoctorServiceInfoList().stream().filter(doctorService -> doctorService.getOnSellStatus() == 8).collect(Collectors.toList());
        Map<String, DoctorServiceInfo> serviceMap = onsellList.stream()
                .collect(Collectors.toMap(item -> item.getServiceTypeId() + "-" + item.getBusinessType() + "-" + item.getSceneCode(), item -> item, (existing, replacement) -> existing));
        List<String> strings = DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.get("def");
        List<DoctorServiceInfo> finalFilterServiceInfo = filterServiceInfo;
        Map<String, DoctorServiceInfo> finalServiceMap = serviceMap;
        strings.stream().forEachOrdered(s->{
            if (StringUtil.isNotBlank(s) && finalServiceMap.containsKey(s)){
                finalFilterServiceInfo.add(finalServiceMap.get(s));
            }
        });
        logger.info("DoctorListVegaServiceShowNew.filterServiceInfo finalFilterServiceInfo:{}", JsonUtil.toJSONString(finalFilterServiceInfo));


        // 多个图文同时存在,保留sessionRound
        List<DoctorServiceInfo> imgTextServiceFilter = filterServiceInfo.stream()
                .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0 )).collect(Collectors.toList());
        if (imgTextServiceFilter.size() > 1) {
            List<DoctorServiceInfo> sessionRoundService = imgTextServiceFilter.stream()
                    .filter(doctorServiceInfo -> doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0 && Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(sessionRoundService)){
                imgTextServiceFilter.removeAll(sessionRoundService);
                filterServiceInfo.removeAll(imgTextServiceFilter);
            }
        }
        logger.info("DoctorListVegaServiceShowNew.filterServiceInfo 图文服务筛选后返回结果:{}", JsonUtil.toJSONString(filterServiceInfo));

        // 多个电话同时存在,保留最低价
        List<DoctorServiceInfo> phoneServiceFilter = filterServiceInfo.stream()
                .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 3 && doctorServiceInfo.getBusinessType() == 0 )).collect(Collectors.toList());
        if (phoneServiceFilter.size() > 1) {
            // 获取价格最低的电话服务
            DoctorServiceInfo doctorServiceInfo = phoneServiceFilter.stream()
                .min(Comparator.comparing(DoctorServiceInfo::getJdPrice))
                .orElse(null);
            if (doctorServiceInfo != null){
                phoneServiceFilter.remove(doctorServiceInfo);
            }
            filterServiceInfo.removeAll(phoneServiceFilter);
        }
        logger.info("DoctorListVegaServiceShowNew.filterServiceInfo,电话服务筛选后返回结果:{}",JsonUtil.toJSONString(filterServiceInfo));
        Map<String,String> replaceUrlMap = new HashMap<>();
        Set<Long> teamSkuIdSet = getTeamSkuIdSet(doctorInfoDto.getDoctorId());
        if (CollectionUtil.isNotEmpty(teamSkuIdSet)) {
            // 多个专家团队同时存在,保留最低价,
            List<DoctorServiceInfo> zhuanjiaServiceFilter = filterServiceInfo.stream()
                    .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 13 && teamSkuIdSet.contains(doctorServiceInfo.getSkuId()))).collect(Collectors.toList());
            if (zhuanjiaServiceFilter.size() > 1) {
                replaceUrlMap.put("1-13","list");
                // 获取价格最低的服务
                DoctorServiceInfo doctorServiceInfo = zhuanjiaServiceFilter.stream()
                        .min(Comparator.comparing(DoctorServiceInfo::getJdPrice))
                        .orElse(null);
                if (doctorServiceInfo != null){
                    zhuanjiaServiceFilter.remove(doctorServiceInfo);
                }
                filterServiceInfo.removeAll(zhuanjiaServiceFilter);
            }else if (zhuanjiaServiceFilter.size() == 1){
                DoctorServiceInfo doctorServiceInfo = zhuanjiaServiceFilter.get(0);
                if (doctorServiceInfo != null && doctorServiceInfo.getTeamId() == null){
                    replaceUrlMap.put("1-13","list");
                }
            }
            logger.info("DoctorListVegaServiceShowNew.filterServiceInfo,专家团队服务筛选后返回结果:{}",JsonUtil.toJSONString(filterServiceInfo));

        }
        //多个私人医生服务按优先级取号服务并获取到最低价
        List<DoctorServiceInfo> sirenServiceFilter = filterServiceInfo.stream()
                .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && (doctorServiceInfo.getBusinessType() == 30 || doctorServiceInfo.getBusinessType() == 8))).collect(Collectors.toList());
        if (sirenServiceFilter.size() > 1){
            Integer nowShowOrder = null;
            List<DoctorServiceInfo> highOrderPrivateServices = new ArrayList<>();
            for (DoctorServiceInfo doctorServiceInfo : sirenServiceFilter) {
                String orderKey = doctorServiceInfo.getServiceTypeId() +"-"+ doctorServiceInfo.getBusinessType() +"-"+ doctorServiceInfo.getSceneCode();
                Integer order = privateDoctorServiceOrder.get(orderKey);
                if(nowShowOrder == null || nowShowOrder < order){
                    highOrderPrivateServices.clear();
                    nowShowOrder = order;
                }
                if(order.equals(nowShowOrder)){
                    highOrderPrivateServices.add(doctorServiceInfo);
                }
            }
            //最低价服务逻辑，若存在多个同价sku，任意取一个
            DoctorServiceInfo doctorServiceInfo = highOrderPrivateServices.stream()
                    .min(Comparator.comparing(DoctorServiceInfo::getJdPrice))
                    .orElse(null);
            if (doctorServiceInfo != null){
                sirenServiceFilter.remove(doctorServiceInfo);
            }
            filterServiceInfo.removeAll(sirenServiceFilter);
        }

        logger.info("DoctorListVegaServiceShowNew.filterServiceInfo queryDoctorListParam={},私人医生服务筛选后返回结果:{}", JsonUtil.toJSONString(doctorListSearchSuppor.getQueryDoctorListParam()),JsonUtil.toJSONString(filterServiceInfo));
        if (doctorListSearchSuppor.getQueryDoctorListParam() != null){
            //关键词置顶
            servicesTopperKeyWord(filterServiceInfo,doctorListSearchSuppor.getQueryDoctorListParam().getQuerySentence());
            logger.info("DoctorListVegaServiceShowNew->servicesTopperKeyWord->result val={}", JSON.toJSONString(filterServiceInfo));
            //筛选置顶
            servicesTopperServiceType(filterServiceInfo,doctorListSearchSuppor.getQueryDoctorListParam().getDoctorServiceTypeIds());
            logger.info("DoctorListVegaServiceShowNew->servicesTopperServiceType->result val={}", JSON.toJSONString(filterServiceInfo));
        }

        //截取服务数量
        if (CollectionUtil.isNotEmpty(filterServiceInfo)){
            int limit = 2;
            if (doctorListSearchSuppor.getQueryDoctorListParam() != null &&
                    (KEYWORD_SERVICEKEY_DOCTORSERVICES.containsKey(doctorListSearchSuppor.getQueryDoctorListParam().getQuerySentence()) || CollectionUtil.isNotEmpty(doctorListSearchSuppor.getQueryDoctorListParam().getDoctorServiceTypeIds()))){
                limit = 1;
            }
            filterServiceInfo = filterServiceInfo.size() > limit ? filterServiceInfo.subList(0, limit) : filterServiceInfo;
        }

        //填充服务跳转url
        if (CollectionUtil.isNotEmpty(filterServiceInfo)){
            String tenantId = getTenantId(doctorListSearchSuppor);
            logger.info("tenantId===={}", tenantId);
            Map<String, String> newMap = new HashMap<>();
            for (Map.Entry<String, String> entry : KEYWORD_SERVICEKEY_DOCTORSERVICES.entrySet()) {
                String[] services = entry.getValue().split(",");
                for (String service : services) {
                    newMap.put(service, entry.getKey());
                }
            }
            filterServiceInfo.stream()
                    .forEach(serviceInfo -> {
                        String urlByTenantId = getUrlByTenantId(tenantId, doctorInfoDto, serviceInfo, replaceUrlMap,urlParamMap,doctorListSearchSuppor);
                        serviceInfo.setJumpUrl(urlByTenantId);
                        String jdPriceDesc = null;
                        //门诊加号只展示“服务名称”；其他服务正常展示“服务名称”+“¥*起”
                        if (serviceInfo.getServiceTypeId() == 4 && serviceInfo.getBusinessType() == 19) {
                        }else {
                            BigDecimal showPrice = serviceInfo.getJdPrice();
                            String key = doctorInfoDto.getDoctorId()+"_"+serviceInfo.getSkuId();
                            if (org.apache.commons.collections4.MapUtils.isNotEmpty(servicePriceInfo.get(key))) {
                                Map<String, Object> priceMap = servicePriceInfo.get(key);
                                if (Objects.nonNull(priceMap.get("finalPrice"))) {
                                    showPrice = (BigDecimal) priceMap.get("finalPrice");
                                    //算法价格抹零
                                    showPrice = showPrice.setScale(0, RoundingMode.DOWN);
                                }
                            }
                            jdPriceDesc = "￥" + showPrice.stripTrailingZeros().toPlainString() + "起";
                        }

                        serviceInfo.setJdPriceDesc(jdPriceDesc);
                        serviceInfo.setServiceTypeName(newMap.get(serviceInfo.getServiceTypeId() +"-"+ serviceInfo.getBusinessType() +"-"+ serviceInfo.getSceneCode()));
                    });
        }

        if (CollectionUtil.isNotEmpty(filterServiceInfo)) {
            DoctorServiceInfo doctorServiceInfo = filterServiceInfo.stream().filter(e ->"1-0".equals(e.getServiceTypeId()+"-"+e.getBusinessType())).findFirst().orElse(null);
            if (StringUtils.isNotEmpty(querySentence) && doctorServiceInfo != null){
                doctorServiceInfo.setJumpUrl(doctorServiceInfo.getJumpUrl()+"&querySentence="+querySentence);
            }
            Map<String, Object> map = new HashMap<>();
            map.put("showServiceInfo", filterServiceInfo);
            logger.info("DoctorListVegaServiceShow.filterServiceInfo doctorId:{}, map:{}",doctorInfoDto.getDoctorId(), JsonUtil.toJSONString(map));
            result.put(doctorInfoDto.getDoctorId().toString(), map);
        }
    }

    /**
     * 根据关键词将相关服务置顶
     * @param list 医生服务信息列表
     * @param keyWord 关键词
     */
    private void servicesTopperKeyWord(List<DoctorServiceInfo> list, String keyWord) {
        if (StringUtil.isBlank(keyWord) || !KEYWORD_SERVICEKEY_DOCTORSERVICES.containsKey(keyWord)){
            return;
        }
        logger.info("DoctorListVegaServiceShow.servicesTopperKeyWord={},keyWord={}",JsonUtil.toJSONString(list),keyWord);
        String serviceKey = KEYWORD_SERVICEKEY_DOCTORSERVICES.get(keyWord);
        if (StringUtil.isBlank(serviceKey)) {
            return;
        }
        String[] split = serviceKey.split(",");
        List<Long> skuIds = new ArrayList<>();
        Map<String, DoctorServiceInfo> serviceMap = list.stream()
                .collect(Collectors.toMap(item -> item.getServiceTypeId() +"-"+ item.getBusinessType() +"-"+ item.getSceneCode(), item -> item));
        for (String s : split) {
            DoctorServiceInfo service = serviceMap.get(s);
            if (service != null){
                skuIds.add(service.getSkuId());
            }
        }
        if (CollectionUtil.isEmpty(skuIds)) {
            return;
        }
        DoctorServiceInfo keywordItem = null;
        for (DoctorServiceInfo item : list) {
            if (skuIds.contains(item.getSkuId())) {
                keywordItem = item;
                break;
            }
        }
        if (keywordItem != null) {
            list.remove(keywordItem);
            list.add(0,keywordItem);
        }
    }


    /**
     * 根据关键字对医生服务列表进行排序。
     * @param list 医生服务信息列表。
     * @param keyWord 关键字列表。
     */
    private void servicesTopperServiceType(List<DoctorServiceInfo> list, List<Integer> keyWord) {
        if (CollectionUtil.isEmpty(keyWord)) {
            return;
        }
        logger.info("DoctorListVegaServiceShow.servicesTopperServiceType={},keyWord={}",JsonUtil.toJSONString(list),keyWord);
        List<Long> skuIds = new ArrayList<>();
        // 根据服务类型、业务类型和场景代码创建服务信息的映射
        Map<String, DoctorServiceInfo> serviceMap = list.stream()
                .collect(Collectors.toMap(item -> item.getServiceTypeId() +"-"+ item.getBusinessType() +"-"+ item.getSceneCode(), item -> item));
        for (Integer i : keyWord) {
            if (i == null) {
                continue;
            }
            String serviceKey = KEYWORD_SERVICEKEY_DOCTORSERVICES2.get(i.toString());
            if (StringUtil.isBlank(serviceKey)) {
                continue;
            }
            // 遍历每个关键字，获取关联的服务键，并将对应服务添加到skuIds列表中
            String[] split = serviceKey.split(",");
            for (String s : split) {
                DoctorServiceInfo service = serviceMap.get(s);
                if (service != null) {
                    skuIds.add(service.getSkuId());
                }
            }

        }
        // 如果未找到相关的skuIds，则返回
        if (CollectionUtil.isEmpty(skuIds)) {
            return;
        }
        // 创建临时列表以根据skuIds重新排序DoctorServiceInfo对象
        List<DoctorServiceInfo> temp = new ArrayList<>();
        Map<Long, DoctorServiceInfo> skuId_map = list.stream().collect(Collectors.toMap(item -> item.getSkuId(), Function.identity()));
        for (Long skuId : skuIds) {
            DoctorServiceInfo doctorServiceInfo = skuId_map.get(skuId);
            temp.add(doctorServiceInfo);
        }
        //根据临时列表重新排序原始列表
        if (CollectionUtil.isNotEmpty(temp)) {
            list.removeAll(temp);
            list.addAll(0,temp);
        }
    }

    /**
     * 计算平台服务费和算法价格
     * @param doctorInfoMap
     * @param doctorListSearchSuppor
     * @param doctorListItemDtos
     * @return map
     */
    private Map<String, Map<String, Object>> servicePriceProcesser (Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorListItemDtos, Map<String, ActivitySkuDTO> activityMap) {
        Map<String, Map<String, Object>> servicePriceInfo = new HashMap<>();
        try {
            String pin = doctorListSearchSuppor.getPin();
            // 未登录时不计算平台服务费和平台立减
            if (StringUtil.isBlank(pin)) {
                return new HashMap<String, Map<String, Object>>();
            }
//            PageABTestDTO pageABTestDTO = new PageABTestDTO();
//            pageABTestDTO.setPageName("qianrenDoctorList");
//            pageABTestDTO.setPin(pin);
//            pageABTestDTO.setBoolDefaultValue(false);
//            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
//            Map<String, Object> extendInfo = doctorListSearchSuppor.getExtendInfo();
//            if(Objects.isNull(extendInfo)){
//                extendInfo = Maps.newHashMap();
//            }
//            extendInfo.put("touchstone_expids",pageTouchstoneResult.getBuriedStr());
//            if (!testResult.contains(pageTouchstoneResult.getGrayscaleResultString())) {
//                return new HashMap<String, Map<String, Object>>();
//            }
            List<Map<String, Object>> doctorInfoList = new ArrayList<>();
            logger.info("DoctorListVegaServiceShowNew->servicePriceProcesserxx->doctorInfoList={}", JsonUtil.toJSONString(doctorListItemDtos));
            for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
                DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(doctorListItemDto.getDoctorId());
                if (Objects.nonNull(doctorInfoDto) && Objects.nonNull(doctorInfoDto.getTenantId()) && Objects.equals("JD1000", doctorInfoDto.getTenantId())) {
                    logger.info("DoctorListVegaServiceShowNew->卫材不处理计算价格逻辑！");
                    continue;
                }
                if (CollectionUtil.isEmpty(doctorInfoDto.getDoctorServiceInfoList())) {
                    logger.info("DoctorListVegaServiceShowNew->servicePriceProcesser->此医生服务为空，doctorId={}", doctorListItemDto.getDoctorId());
                    continue;
                }
                List<DoctorServiceInfo> onsellList = doctorInfoDto.getDoctorServiceInfoList().stream().filter(doctorService -> doctorService.getOnSellStatus() == 8).collect(Collectors.toList());
                List<DoctorServiceInfo> imgTextServiceFilter = onsellList.stream()
                        .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0
                                && (Objects.equals(doctorServiceInfo.getSceneCode(),"basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")))).collect(Collectors.toList());

                logger.info("DoctorListVegaServiceShowNew->servicePriceProcesserxx->imgTextServiceFilter={}", JsonUtil.toJSONString(imgTextServiceFilter));
                if (CollectionUtil.isEmpty(imgTextServiceFilter)) {
                    logger.info("DoctorListVegaServiceShowNew->servicePriceProcesser->此医生基础图文服务为空，doctorId={}", doctorListItemDto.getDoctorId());
                    continue;
                }
                for(DoctorServiceInfo doctorServiceInfo : imgTextServiceFilter) {
                    ActivitySkuDTO activitySku = activityMap.get(doctorInfoDto.getDoctorId() + "-" + doctorServiceInfo.getSkuId());
                    // 有义诊活动不做价格处理
                    if (Objects.isNull(activitySku) || activitySku.getRemainingNum() == 0) {
                        Map<String, Object> doctorInfo = new HashMap<>();
                        doctorInfo.put("doctorId", doctorListItemDto.getDoctorId());
                        doctorInfo.put("skuId", doctorServiceInfo.getSkuId().toString());
                        doctorInfo.put("servicePrice", doctorServiceInfo.getJdPrice());
                        doctorInfo.put("secondDepartmentId",String.valueOf(doctorInfoDto.getSecondDepartId()));
                        doctorInfoList.add(doctorInfo);
                    } else {
                        logger.info("DoctorListVegaServiceShowNew->servicePriceProcesser->医生={} skuid={} 参加了义诊活动！activitySku={}", doctorListItemDto.getDoctorId(), doctorServiceInfo.getSkuId(), JsonUtil.toJSONString(activitySku));
                    }
                }
            }
            logger.info("DoctorListVegaServiceShowNew->servicePriceProcesserxx->doctorInfoList={}", JsonUtil.toJSONString(doctorInfoList));
            if (CollectionUtil.isEmpty(doctorInfoList)) {
                return servicePriceInfo;
            }
            Map<String, Object> param = new HashMap<>();
            param.put("patientPin", doctorListSearchSuppor.getPin());
            param.put("doctorInfoList", doctorInfoList);
            param.put("pageFlag","doctor_list_search");
            param.put("platformDiscountChainName","predictBatch_00");
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new3")){
//                param.put("platformDiscountChainName","predictBatch_7");
//            }
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new4")){
//                param.put("platformDiscountChainName","predictBatch_80");
//            }
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"old1") ||
//                    Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"old2") ||
//                    Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new1") ||
//                    Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new2")){
//                param.put("platformDiscountChainName","predictBatch_7");
//            }
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new3")){
//                param.put("platformDiscountChainName","predictBatch_7");
//            }
            Map<String, Map<String, Object>> servicePriceInfoTemp = (Map<String, Map<String, Object>>) vegaService.executeScript("CalculatingServicePriceScript", param);
            if (MapUtils.isEmpty(servicePriceInfoTemp)) {
                logger.info("DoctorListVegaServiceShowNew->servicePriceProcesser->没查到CalculatingServicePriceScript信息");
                return servicePriceInfo;
            }
            servicePriceInfo = servicePriceInfoTemp;
        } catch(Exception e) {
            logger.error("DoctorListVegaServiceShowNew->servicePriceProcesser error=", e);
        }
        return servicePriceInfo;
    }

    /**
     * 获取租户ID
     * @param doctorListSearchSupport 搜索医生列表的支持DTO
     * @return 租户ID
     */
    private String getTenantId(DoctorListSearchSupportDTO doctorListSearchSupport) {
        // 默认租户ID
        final String DEFAULT_TENANT_ID = "JD8888";

        if (Objects.isNull(doctorListSearchSupport) || Objects.isNull(doctorListSearchSupport.getQueryDoctorListParam())) {
            return DEFAULT_TENANT_ID;
        }

        // 提取租户ID
        String tenantId = doctorListSearchSupport.getQueryDoctorListParam().getTenantId();

        // 检查租户ID是否为空或者包含逗号
        if (StringUtils.isBlank(tenantId) || tenantId.contains(",")) {
            return DEFAULT_TENANT_ID;
        }

        return tenantId;
    }

    /**
     * 根据租户ID、医生信息、服务信息、替换URL映射、URL参数映射和搜索支持DTO生成跳转URL。
     * @param tenantId 租户ID
     * @param doctorInfoDto 医生详细信息DTO
     * @param doctorServiceInfo 医生服务信息
     * @param replaceUrlMap 替换URL映射
     * @param urlParamMap URL参数映射
     * @param doctorListSearchSuppor 搜索支持DTO
     * @return 跳转URL，若无配置则返回null
     */
    private String getUrlByTenantId(String tenantId, DoctorDetailInfoDTO doctorInfoDto, DoctorServiceInfo doctorServiceInfo,
                                    Map<String, String> replaceUrlMap, Map urlParamMap,DoctorListSearchSupportDTO doctorListSearchSuppor) {

        JSONObject linkUrlConfig = getLinkUrlConfig();
        if (MapUtils.isEmpty(linkUrlConfig)){
            logger.info("DoctorListVegaServiceShowNew-getLinkUrl 无url配置链接 linkUrlConfig={}",linkUrlConfig);
            return null;
        }
        String key = tenantId+SPLIT_STR+doctorServiceInfo.getServiceTypeId()+SPLIT_STR+doctorServiceInfo.getBusinessType()+SPLIT_STR+doctorServiceInfo.getSceneCode();
        if (!linkUrlConfig.containsKey(key)) {
            key = tenantId+SPLIT_STR+doctorServiceInfo.getServiceTypeId()+SPLIT_STR+doctorServiceInfo.getBusinessType();
        }
        if (!linkUrlConfig.containsKey(key)) {
            key = doctorServiceInfo.getServiceTypeId()+SPLIT_STR+doctorServiceInfo.getBusinessType();
        }

        //同一服务不同跳转url配置
        String  replaceUrlKey = doctorServiceInfo.getServiceTypeId() + SPLIT_STR + doctorServiceInfo.getBusinessType();
        if (MapUtils.isNotEmpty(replaceUrlMap) && replaceUrlMap.containsKey(replaceUrlKey)){
            key = key+replaceUrlMap.get(replaceUrlKey);
        }
        if (!linkUrlConfig.containsKey(key)) {
            logger.info("DoctorListVegaServiceShowNew-getLinkUrl 无url配置链接 key={}",key);
            return null;
        }
        String url = linkUrlConfig.getString(key);
        Map<String, Object> map = new HashMap<>();
        map.putAll(urlParamMap);
        map.put("skuId",doctorServiceInfo.getSkuId());
        map.put("doctorId",doctorInfoDto.getDoctorId());
        map.put("serviceTypeId",doctorServiceInfo.getServiceTypeId());
        map.put("businessType",doctorServiceInfo.getBusinessType());
        map.put("doctorPin",doctorInfoDto.getDoctorPin());
        map.put("secondDepartmentId",doctorInfoDto.getSecondDepartId());
        map.put("doctorName",doctorInfoDto.getDoctorName());
        map.put("teamId",doctorServiceInfo.getTeamId());
        // 2025.05.23 增加diagId 方便回显主诉等信息 https://joyspace.jd.com/pages/eweSFZsQtbQHAkSiClqu
        Map<String, Object> paramContext = doctorListSearchSuppor.getParamContext();
        try{
            Long diagId=null;
            logger.info("DoctorListVegaServiceShowNew.getUrlByTenantId paramContext:{}", JsonUtil.toJSONString(paramContext));
            if (paramContext.containsKey("diagId") && Objects.nonNull(paramContext.get("diagId"))
                &&paramContext.containsKey("diagType") && Objects.nonNull(paramContext.get("diagType"))
                    &&paramContext.containsKey("cancelStatus") && Objects.nonNull(paramContext.get("cancelStatus"))
                    &&paramContext.containsKey("patientId") && Objects.nonNull(paramContext.get("patientId"))){
                // 只有!(10004||10005 ) &取消才带主诉 || 10001 带主诉
                Integer diagType = (Integer) paramContext.get("diagType");
                Integer cancelStatus = (Integer) paramContext.get("cancelStatus");
                if(10001 == diagType){
                    diagId = (Long) doctorListSearchSuppor.getParamContext().get("diagId");
                }else{
                    if(10004 != diagType && 10005 != diagType){
                        if (CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus)
                                || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus)){
                            diagId = (Long) doctorListSearchSuppor.getParamContext().get("diagId");
                        }
                    }
                }
            }
            if(null!=diagId){
                map.put("diagId",diagId);
            }
        }catch (Exception e){
            logger.error("DoctorListVegaServiceShowNew.getUrlByTenantId getDiagId error.e", e);
        }
        //map.put("querySentence",);

        url = ParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONStringWithDateFormat(map));
        url = url.replaceAll("\"", "");
        logger.info("DoctorListVegaServiceShowNew-getLinkUrl-1-url={}",url);
        url = removeEmptyDiagid(url);
        logger.info("DoctorListVegaServiceShowNew-getLinkUrl-1-url1={}",url);
        return url;

    }

    /**
     * 从给定 URL 中移除不包含值的 "diagid" 参数。
     * @param url 要处理的 URL。
     * @return 处理后的 URL。
     */
    private String removeEmptyDiagid(String url) {
        try{
            int idx = url.indexOf('?');
            if (idx == -1) return url;
            String base = url.substring(0, idx);
            String queryAndAnchor = url.substring(idx + 1);

            String[] parts = queryAndAnchor.split("#", 2);
            String query = parts[0];
            String anchor = parts.length > 1 ? "#" + parts[1] : "";

            StringBuilder sb = new StringBuilder(base);
            StringBuilder qsb = new StringBuilder();
            for (String param : query.split("&")) {
                // 不加包含 diagid= 的且后面没值的参数
                if (!param.equals("diagId=") && !param.startsWith("diagId=&") && !param.matches("diagId=")) {
                    // 也可以写成  !(param.startsWith("diagid=") && param.length() == "diagid=".length())
                    if (!param.startsWith("diagId=") || param.length() > "diagId=".length()) {
                        if (qsb.length() > 0) qsb.append("&");
                        qsb.append(param);
                    }
                }
            }
            if (qsb.length() > 0) {
                sb.append("?").append(qsb);
            }
            sb.append(anchor);
            return sb.toString();
        } catch (Exception e) {
            logger.error("DoctorListVegaServiceShowNew->removeEmptyDiagid.error=", e);
            return url;
        }
    }

    /**
     * 获取医生跳转链接配置信息。
     * @return 医生跳转链接配置信息的JSONObject对象，若配置信息为空则返回null。
     */
    private JSONObject getLinkUrlConfig() {
        String config = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, "doctorService_jump_url", "{}");
        if (StringUtils.isNotBlank(config)) {
            return JsonUtil.parseObject(config);
        }
        return null;

    }

    /**
     * 获取指定医生ID的团队SKU ID集合。
     * @param doctorId 医生ID
     * @return 团队SKU ID集合
     */
    private Set<Long> getTeamSkuIdSet(Long doctorId) {
        String cacheKey = new StringBuilder("NewNethpFront:DoctorList:DoctorTeamCache:doctorId:").append(doctorId).toString();
        String cacheValue = jimRedisService.get(cacheKey);
        if (StringUtil.isNotBlank(cacheValue)) {
            Set<Long> skuIdSet = JsonUtil.parseObject(cacheValue, new TypeReference<Set<Long>>() {});
            return skuIdSet;
        }

        NethpTeamListQueryParam param = new NethpTeamListQueryParam();
        param.setDoctorId(doctorId);
        param.setOnSellStatus(8);
//         专家类型 1专家团队；2是基层专家团队（基层保供）
//        param.setTeamType(1);
        // 只查自己创建的团队
        param.setCreatOnly(true);
        // 不返回成员，也就是出参中List<NethpTeamMemberDTO> teamMemberDTOS对象为null
        param.setHaveMember(false);
        // 0代表页面上可以露出看的团队，这个字段的含义是指派，医生团队分大小团队，isAssigned==1的是小团队，小团队不能被用户看到，用户只能下单到大团队，医生再指派到小团队
        param.setIsAssigned(0);
        param.setPageIndex(1);
        param.setPageSize(200);
        Set<Long> skuIdSet = null;
        try {
            Pagination<NethpTeamDTO> pagination = nethpTeamQueryClientRpc.getDoctorPageList(param);
            if (Objects.nonNull(pagination) && CollectionUtil.isNotEmpty(pagination.getData())) {
                skuIdSet = pagination.getData().stream().map(e -> e.getNethpTeamInfoDTO().getSkuId()).collect(Collectors.toSet());
            } else {
                skuIdSet = Collections.EMPTY_SET;
            }
        } catch (Exception e) {
            logger.error("DoctorListVegaServiceShowNew->nethpTeamQueryClientRpc.getDoctorPageList error=", e);
        }
        //jimRedisService.set(cacheKey, JsonUtil.toJSONString(skuIdSet), 30, TimeUnit.SECONDS, true);
        jimRedisService.setEx(cacheKey, JsonUtil.toJSONString(skuIdSet), 30, TimeUnit.SECONDS);
        return skuIdSet;
    }

    /**
     * 处理医生列表的最终价格。
     * @param doctorListSearchSuppor 搜索支持DTO，包含用户pin、渠道等信息。
     * @param doctorListItemDtos 医生列表项DTO，包含医生服务信息。
     * @param activityMap 活动sku DTO映射，用于判断是否有义诊活动。
     * @param result 医生列表的最终结果，包括医生服务信息和价格信息。
     */
    private void dealFinalPrice(DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorListItemDtos, Map<String, ActivitySkuDTO> activityMap, Map<String, Map<String, Object>> result) {
        try {
            PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(doctorListSearchSuppor.getPin());
            if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
                doctorListSearchSuppor.getExtendInfo().put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
            }
            logger.info("DoctorListVegaServiceShowNew->dealFinalPrice,grayOfPlusV2：{}, QueryDoctorListParam-is-null:{}",grayOfPlusV2Result.getGrayscaleResultString(), Objects.isNull(doctorListSearchSuppor.getQueryDoctorListParam()));
            if (!Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) && !Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
                // 老逻辑，不走到手价
                return;
            }
            String tenantId = getTenantId(doctorListSearchSuppor);
            JdhFinalPriceParam param = new JdhFinalPriceParam();
            param.setUserPin(doctorListSearchSuppor.getPin());
            param.setTenantId(tenantId);
            param.setChannel(doctorListSearchSuppor.getChannel());
            param.setCalculateType("show");
            param.setFirstCalculate(true);
            List<JdhFinalPriceSkuParam> skuParamList = new ArrayList<>();
            param.setSkuParamList(skuParamList);

            for (Map.Entry<String, Map<String, Object>> entry : result.entrySet()) {
                String doctorId = entry.getKey();
                Map<String, Object> value = entry.getValue();
                List<DoctorServiceInfo> filterServiceInfo = (List<DoctorServiceInfo>) value.get("showServiceInfo");
                for (DoctorServiceInfo doctorServiceInfo : filterServiceInfo) {
                    ActivitySkuDTO activitySku = activityMap.get(doctorId + "-" + doctorServiceInfo.getSkuId());
                    // 有义诊活动不做价格处理
                    if (Objects.nonNull(activitySku) && activitySku.getRemainingNum() > 0) {
                        doctorServiceInfo.setJdVolunteer(true);
                        continue;
                    }
                    if (Objects.isNull(doctorServiceInfo.getSkuId())) {
                        continue;
                    }
                    doctorServiceInfo.setPlatformDiscountChainName("predictBatch_00");
                    JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                    skuParam.setSkuId(String.valueOf(doctorServiceInfo.getSkuId()));
                    String businessSource = Objects.nonNull(doctorListSearchSuppor.getQueryDoctorListParam()) ? doctorListSearchSuppor.getQueryDoctorListParam().getBusinessSource() : null;
                    skuParam.setBusinessScene(getBusinessScene(doctorServiceInfo.getServiceTypeId(), doctorServiceInfo.getBusinessType(), doctorServiceInfo.getSceneCode(), tenantId, businessSource, false));
                    skuParam.setPlatformDiscountChainName("predictBatch_00");
                    skuParam.setSkuNum(1);
                    skuParamList.add(skuParam);
                }
            }

            if (CollectionUtil.isEmpty(skuParamList)) {
                logger.info("准备调用到手价接口，无sku，不再调用,DoctorListVegaServiceShowNew.dealFinalPrice.1160");
                return;
            }

            // 有没有减10优惠券
            boolean discount10 = false;
            // 有没有减20优惠券
            boolean discount20 = false;
            logger.info("调用到手价接口,DoctorListVegaServiceShowNew.dealFinalPrice.1290，vega部署的代码行号是1184");
            Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = new HashMap<>();
            if (StringUtil.isNotBlank(doctorListSearchSuppor.getPin())) {
                try {
                    JdhFinalPriceResultDTO resultDTO = finalPriceExportRpc.getJdhFinalPrice(param);
                    feeMap = resultDTO.getFeeMap();
                } catch (Exception e) {
                    logger.error("DoctorListVegaServiceShowNew->finalPriceExportRpc.getJdhFinalPrice error=", e);
                }
            }

            for (Map.Entry<String, Map<String, Object>> entry : result.entrySet()) {
                Map<String, Object> value = entry.getValue();
                List<DoctorServiceInfo> filterServiceInfo = (List<DoctorServiceInfo>) value.get("showServiceInfo");
                for (DoctorServiceInfo doctorServiceInfo : filterServiceInfo) {
                    if (feeMap.containsKey(String.valueOf(doctorServiceInfo.getSkuId()))) {
                        JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(doctorServiceInfo.getSkuId()));
                        doctorServiceInfo.setCurrentPrice(feeDetailDTO.getFinalPrice());
                        doctorServiceInfo.setJdPriceDesc(feeDetailDTO.getSkuPrice().stripTrailingZeros().toPlainString() + "起");
                        doctorServiceInfo.setFinalPriceFlag("jdhFinalPrice");
                        doctorServiceInfo.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
                        List<CouponDTO> canUseCouponList = feeDetailDTO.getCanUseCouponList();
                        // 若有优惠券 且 还没找到减20优惠券，就继续循环找找，如果已经找到了减20的优惠券，就找全了券，就不用再循环找了
                        if (CollectionUtil.isNotEmpty(canUseCouponList) && !discount20) {
                            for (CouponDTO couponDTO : canUseCouponList) {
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
//                        if (CollectionUtil.isNotEmpty(feeDetailDTO.getCanUseCouponList())) {
//                            logger.info("DoctorListVegaServiceShowNew->dealFinalPrice,skuId:{}, skuJdPrice:{}, skuCurrentPrice:{}, fpJdPrice:{}, fpCurrentPrice:{}",
//                                    doctorServiceInfo.getSkuId(), doctorServiceInfo.getJdPrice(), doctorServiceInfo.getCurrentPrice(), feeDetailDTO.getSkuPrice(), feeDetailDTO.getFinalPrice());
//                        }
                    }
                }
            }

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

            doctorListSearchSuppor.getExtendInfo().put("plusCouponLabelInfo", plusCouponLabelInfo);
            logger.info("DoctorListVegaServiceShowNew->dealFinalPrice,plusCouponLabelInfo：{}", JsonUtil.toJSONString(plusCouponLabelInfo));
        } catch (Exception e) {
            logger.error("发生错误", e);
        }
    }

    /**
     * 根据服务类型、业务类型、场景代码、租户ID、业务来源和是否一致获取业务场景。
     * @param serviceType 服务类型
     * @param businessType 业务类型
     * @param sceneCode 场景代码
     * @param tenantId 租户ID
     * @param businessSource 业务来源
     * @param isYiZhen 是否一致
     * @return 业务场景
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
        logger.info("DoctorListVegaServiceShowNew->grayOfPlusV2,grayResult:{}", JsonUtil.toJSONString(grayResult));
//        return grayResult.getGrayscaleResultString();
        return grayResult;
    }

}
