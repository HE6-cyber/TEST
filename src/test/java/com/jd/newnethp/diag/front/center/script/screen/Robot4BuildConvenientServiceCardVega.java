package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
import com.jd.medicine.reservation.center.export.domain.ScheduleQueryDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.newnethp.diag.common.exchange.rpc.DoctorInfoSearchRpc;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.CommonQueryDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.b2c.export.dto.address.AddressInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import groovy.lang.Binding;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 构建便捷服务卡片
 * @date 2024/7/9 15:04
 */
public class Robot4BuildConvenientServiceCardVega extends SingletonScript {
    @Autowired
    private JimRedisService jimRedisService;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;
    @Resource
    private DoctorListService doctorListService;
    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;
    @Autowired
    private AddressInfoExportRpc addressInfoExportRpc;
    @Autowired
    private DoctorInfoSearchRpc doctorInfoSearchRpc;

    private static final Map<String, String> DEPARTMENT_ID_MAP = new HashMap<>();

    static {
        DEPARTMENT_ID_MAP.put("内分泌科", "7300078");
        DEPARTMENT_ID_MAP.put("消化内科", "7300075");
        DEPARTMENT_ID_MAP.put("血液科", "7300077");
        DEPARTMENT_ID_MAP.put("呼吸内科", "7300072");
        DEPARTMENT_ID_MAP.put("风湿免疫科", "7300079");
        DEPARTMENT_ID_MAP.put("神经内科", "7300074");
        DEPARTMENT_ID_MAP.put("肾病内科", "7300076");
        DEPARTMENT_ID_MAP.put("心血管内科", "7300073");
        DEPARTMENT_ID_MAP.put("老年病科", "7300080");
        DEPARTMENT_ID_MAP.put("普通内科", "7300106");
        DEPARTMENT_ID_MAP.put("感染内科", "7300241");
        DEPARTMENT_ID_MAP.put("胸外科", "7300029");
        DEPARTMENT_ID_MAP.put("心血管外科", "7300028");
        DEPARTMENT_ID_MAP.put("神经外科", "7300027");
        DEPARTMENT_ID_MAP.put("普通外科", "7300026");
        DEPARTMENT_ID_MAP.put("泌尿外科", "7300025");
        DEPARTMENT_ID_MAP.put("胃肠外科", "7300104");
        DEPARTMENT_ID_MAP.put("肛肠科", "7300032");
        DEPARTMENT_ID_MAP.put("肝胆外科", "7300024");
        DEPARTMENT_ID_MAP.put("乳腺外科", "7300030");
        DEPARTMENT_ID_MAP.put("甲状腺外科", "7300033");
        DEPARTMENT_ID_MAP.put("血管外科", "7300031");
        DEPARTMENT_ID_MAP.put("整形外科", "7300201");
        DEPARTMENT_ID_MAP.put("烧伤科", "7300034");
        DEPARTMENT_ID_MAP.put("微创外科", "7300109");
        DEPARTMENT_ID_MAP.put("男科", "7300070");
        DEPARTMENT_ID_MAP.put("产科", "7300085");
        DEPARTMENT_ID_MAP.put("妇科", "7300084");
        DEPARTMENT_ID_MAP.put("生殖健康与不孕症科", "7300086");
        DEPARTMENT_ID_MAP.put("计划生育科", "7300202");
        DEPARTMENT_ID_MAP.put("性病科", "7300036");
        DEPARTMENT_ID_MAP.put("皮肤科", "7300035");
        DEPARTMENT_ID_MAP.put("新生儿科", "7300015");
        DEPARTMENT_ID_MAP.put("小儿内科", "7300016");
        DEPARTMENT_ID_MAP.put("小儿血液科", "7300018");
        DEPARTMENT_ID_MAP.put("小儿呼吸科", "7300121");
        DEPARTMENT_ID_MAP.put("小儿消化科", "7300203");
        DEPARTMENT_ID_MAP.put("小儿神经内科", "7300204");
        DEPARTMENT_ID_MAP.put("小儿心脏科", "7300205");
        DEPARTMENT_ID_MAP.put("小儿肾病科", "7300206");
        DEPARTMENT_ID_MAP.put("小儿内分泌科", "7300207");
        DEPARTMENT_ID_MAP.put("小儿免疫科", "7300208");
        DEPARTMENT_ID_MAP.put("小儿保健科", "7300209");
        DEPARTMENT_ID_MAP.put("小儿康复科", "7300210");
        DEPARTMENT_ID_MAP.put("小儿外科", "7300211");
        DEPARTMENT_ID_MAP.put("小儿心胸外科", "7300212");
        DEPARTMENT_ID_MAP.put("小儿骨科", "7300213");
        DEPARTMENT_ID_MAP.put("小儿泌尿科", "7300214");
        DEPARTMENT_ID_MAP.put("小儿神经外科", "7300215");
        DEPARTMENT_ID_MAP.put("眼科", "7300216");
        DEPARTMENT_ID_MAP.put("角膜科", "7300217");
        DEPARTMENT_ID_MAP.put("小儿眼科", "7300219");
        DEPARTMENT_ID_MAP.put("白内障科", "7300051");
        DEPARTMENT_ID_MAP.put("视光中心", "7300052");
        DEPARTMENT_ID_MAP.put("眼底科", "7300048");
        DEPARTMENT_ID_MAP.put("眼整形科", "7300053");
        DEPARTMENT_ID_MAP.put("眼外伤科", "7300050");
        DEPARTMENT_ID_MAP.put("青光眼科", "7300049");
        DEPARTMENT_ID_MAP.put("耳鼻喉科", "7300046");
        DEPARTMENT_ID_MAP.put("头颈外科", "7300047");
        DEPARTMENT_ID_MAP.put("小儿耳鼻喉科", "7300220");
        DEPARTMENT_ID_MAP.put("口腔综合科", "7300110");
        DEPARTMENT_ID_MAP.put("儿童口腔科", "7300061");
        DEPARTMENT_ID_MAP.put("颌面外科", "7300054");
        DEPARTMENT_ID_MAP.put("正畸科", "7300056");
        DEPARTMENT_ID_MAP.put("牙体牙髓科", "7300058");
        DEPARTMENT_ID_MAP.put("口腔黏膜科", "7300060");
        DEPARTMENT_ID_MAP.put("口腔修复科", "7300055");
        DEPARTMENT_ID_MAP.put("种植科", "7300057");
        DEPARTMENT_ID_MAP.put("牙周科", "7300059");
        DEPARTMENT_ID_MAP.put("精神科", "7300087");
        DEPARTMENT_ID_MAP.put("临床心理科", "7300088");
        DEPARTMENT_ID_MAP.put("成瘾医学科", "7300221");
        DEPARTMENT_ID_MAP.put("青少年儿童心理科", "7300222");
        DEPARTMENT_ID_MAP.put("老年精神科", "7300223");
        DEPARTMENT_ID_MAP.put("睡眠医学科", "7300138");
        DEPARTMENT_ID_MAP.put("中医肾病科", "7300113");
        DEPARTMENT_ID_MAP.put("中医内分泌科", "7300114");
        DEPARTMENT_ID_MAP.put("中医骨科", "7300040");
        DEPARTMENT_ID_MAP.put("中医肿瘤科", "7300044");
        DEPARTMENT_ID_MAP.put("中医外科", "7300105");
        DEPARTMENT_ID_MAP.put("中医儿科", "7300041");
        DEPARTMENT_ID_MAP.put("中医皮肤科", "7300043");
        DEPARTMENT_ID_MAP.put("中医康复科", "7300103");
        DEPARTMENT_ID_MAP.put("中医内科", "7300037");
        DEPARTMENT_ID_MAP.put("中医妇产科", "7300039");
        DEPARTMENT_ID_MAP.put("中医眼科", "7300038");
        DEPARTMENT_ID_MAP.put("针灸推拿科", "7300042");
        DEPARTMENT_ID_MAP.put("中医男科", "7300224");
        DEPARTMENT_ID_MAP.put("中医治未病科", "7300112");
        DEPARTMENT_ID_MAP.put("中医周围血管病科", "7300125");
        DEPARTMENT_ID_MAP.put("中医心身医学科", "7300126");
        DEPARTMENT_ID_MAP.put("中医肝胆科", "7300127");
        DEPARTMENT_ID_MAP.put("中医乳腺科", "7300128");
        DEPARTMENT_ID_MAP.put("中医泌尿科", "7300129");
        DEPARTMENT_ID_MAP.put("中医耳鼻喉科", "7300130");
        DEPARTMENT_ID_MAP.put("中医肛肠科", "7300131");
        DEPARTMENT_ID_MAP.put("中医消化科", "7300132");
        DEPARTMENT_ID_MAP.put("中医呼吸科", "7300133");
        DEPARTMENT_ID_MAP.put("中医风湿免疫科", "7300134");
        DEPARTMENT_ID_MAP.put("中医心内科", "7300135");
        DEPARTMENT_ID_MAP.put("中医神经内科", "7300136");
        DEPARTMENT_ID_MAP.put("中医血液科", "7300137");
        DEPARTMENT_ID_MAP.put("中医老年病科", "7300123");
        DEPARTMENT_ID_MAP.put("中西医结合科", "7300226");
        DEPARTMENT_ID_MAP.put("医疗美容科", "7300099");
        DEPARTMENT_ID_MAP.put("骨科", "7300227");
        DEPARTMENT_ID_MAP.put("手外科", "7300122");
        DEPARTMENT_ID_MAP.put("关节科", "7300089");
        DEPARTMENT_ID_MAP.put("脊柱科", "7300090");
        DEPARTMENT_ID_MAP.put("创伤科", "7300091");
        DEPARTMENT_ID_MAP.put("足踝外科", "7300119");
        DEPARTMENT_ID_MAP.put("肿瘤内科", "7300081");
        DEPARTMENT_ID_MAP.put("肿瘤外科", "7300082");
        DEPARTMENT_ID_MAP.put("肿瘤科", "7300244");
        DEPARTMENT_ID_MAP.put("介入与放疗中心", "7300083");
        DEPARTMENT_ID_MAP.put("肿瘤妇科", "7300144");
        DEPARTMENT_ID_MAP.put("骨肿瘤科", "7300145");
        DEPARTMENT_ID_MAP.put("营养科", "7300228");
        DEPARTMENT_ID_MAP.put("康复医学科", "7300229");
        DEPARTMENT_ID_MAP.put("全科", "7300230");
        DEPARTMENT_ID_MAP.put("预防保健科", "7300231");
        DEPARTMENT_ID_MAP.put("放射科", "7300232");
        DEPARTMENT_ID_MAP.put("影像科", "7300245");
        DEPARTMENT_ID_MAP.put("超声科", "7300233");
        DEPARTMENT_ID_MAP.put("核医学科", "7300234");
        DEPARTMENT_ID_MAP.put("病理科", "7300235");
        DEPARTMENT_ID_MAP.put("疼痛科", "7300236");
        DEPARTMENT_ID_MAP.put("运动医学科", "7300068");
        DEPARTMENT_ID_MAP.put("护理咨询", "7300115");
        DEPARTMENT_ID_MAP.put("健康管理科", "7300116");
        DEPARTMENT_ID_MAP.put("药剂科", "7300117");
        DEPARTMENT_ID_MAP.put("职业地方病科", "7300069");
        DEPARTMENT_ID_MAP.put("结核病科", "7300064");
        DEPARTMENT_ID_MAP.put("高压氧科", "7300065");
        DEPARTMENT_ID_MAP.put("急诊科", "7300120");
        DEPARTMENT_ID_MAP.put("麻醉科", "7300142");
        DEPARTMENT_ID_MAP.put("肝病科", "7300237");
        DEPARTMENT_ID_MAP.put("传染科", "7300238");
        DEPARTMENT_ID_MAP.put("小儿皮肤科", "7300023");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("Robot4BuildConvenientServiceCardVega -> card_chief 推荐便捷卡片 start->");

        JSONObject resultAddChat = new JSONObject();

        if (!binding.hasVariable("streamChatFinish")) {
            logger.error("Robot4BuildConvenientServiceCardVega streamChatFinish is null");
            throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
        }
        String streamChatFinish = (String) binding.getVariable("streamChatFinish");

        if (!binding.hasVariable("screenItemInfo")) {
            logger.error("Robot4BuildConvenientServiceCardVega screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");

        if (!binding.hasVariable("jsonObject")) {
            logger.error("Robot4BuildConvenientServiceCardVega jsonObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject jsonObject = (JSONObject) binding.getVariable("jsonObject");

        String queryType = "";
        if (jsonObject.containsKey("query_type")) {
            List<String> queryTypes = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("query_type")), String.class);
            if (CollectionUtil.isNotEmpty(queryTypes)) {
                queryType = queryTypes.get(0);
            }
        }

        List<String> intentMatch = Arrays.asList("symptom_consult", "diagnosis_assistant", "manual_service");
        List<String> intent = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("intent")), String.class);
        if (CollectionUtil.isNotEmpty(intent) && intentMatch.contains(intent.get(0))) {

            if ("symptom_consult".equals(intent.get(0)) && !"症状".equals(queryType)) {
                logger.info("Robot4BuildConvenientServiceCardVega.buildConvenientServiceCard 意图症状类型 query_type 非症状 request={}", JSON.toJSONString(jsonObject));
                return null;
            }

            //定向垂搜的query字符串
            String doctorQuery = buildConvenientCommendQueryContent(jsonObject, screenItemInfo.getPin(), 1);
            //加号垂搜的query字符串
            String appointmentQuery = buildConvenientCommendQueryContent(jsonObject, screenItemInfo.getPin(), 2);

            // 获取主诉信息
            String chiefComplaint = "";
            if (binding.hasVariable("chiefComplaint")) {
                chiefComplaint = (String) binding.getVariable("chiefComplaint");
            }
            List<Long> departIds = new ArrayList<>();
            if (jsonObject.containsKey("department")) {
                List<String> departmentList = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("department")), String.class);
                for (String d : departmentList) {
                    final String string = DEPARTMENT_ID_MAP.get(d);
                    if (Objects.nonNull(string)) {
                        departIds.add(Long.valueOf(string));
                    }
                }
                if (CollectionUtil.isEmpty(departIds)) {
                    departIds.add(7300230L);
                }
            }

            Map<String, String> aiContent = new HashMap<>();
            aiContent.put("doctorQuery", doctorQuery);
            aiContent.put("appointmentQuery", appointmentQuery);
            aiContent.put("chiefComplaint", chiefComplaint);
            Map<String, Object> businessContent = buildConvenientServiceCard(screenItemInfo.getPin(), aiContent, streamChatFinish, departIds);
            if (!(boolean) businessContent.get("showCard")) {
                return null;
            }
            resultAddChat.put("msgType", "template2");
            resultAddChat.put("nativeId", "00010214");
            resultAddChat.put("templateData", businessContent);
            resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        }

        return resultAddChat;
    }


    private Map<String, Object> buildConvenientServiceCard(String pin, Map<String, String> aiContent, String streamChatId, List<Long> departIds) {
        logger.info("Robot4BuildConvenientServiceCardVega.buildConvenientServiceCard 构建便捷服务卡片 | pin:{}, aiContent={}, streamChatId={}", pin, JSON.toJSONString(aiContent), streamChatId);

        String appointmentQuery = aiContent.getOrDefault("appointmentQuery", "全科");
        String doctorQuery = aiContent.getOrDefault("doctorQuery", "全科");

        Map<String, Object> businessContent = new HashMap<>();
        businessContent.put("showCard", true);

        Set<Integer> doctorServiceTypeIds = new HashSet<>();
        doctorServiceTypeIds.add(1);
        doctorServiceTypeIds.add(1009);
        // 查询推荐图文医生
        List<Long> diagDoctors = searchRecommendDoctors(pin, doctorQuery, doctorServiceTypeIds, 1, departIds);
        //如果没有定向医生，整个卡片不在推出
        if (CollectionUtil.isEmpty(diagDoctors)) {
            logger.info("Robot4BuildConvenientServiceCardVega->buildConvenientServiceCard, 垂搜未获取到医生");
            businessContent.put("showCard", false);
            return businessContent;
        }

        //极速问诊模块
        buildFastConsultationModel(businessContent, aiContent, pin, streamChatId);

        List<String> serviceTabList = new ArrayList<>();
        try {
            // 定向图文服务
            buildDiagServiceDoctorInfoImpl(businessContent, diagDoctors, pin, doctorQuery);
            if (businessContent.containsKey("diagService")) {
                serviceTabList.add("diagService");
            } else {
                businessContent.put("showCard", false);
            }
            Set<Integer> appointmentDoctorsServiceTypeIds = new HashSet<>();
            appointmentDoctorsServiceTypeIds.add(19);
            // 查询加号医生
            List<Long> appointmentDoctors = searchRecommendDoctors(pin, appointmentQuery, appointmentDoctorsServiceTypeIds, 2, departIds);
            if (CollectionUtil.isNotEmpty(appointmentDoctors)) {
                // 线上专家问诊加号
                buildAppointmentServiceDoctorInfoImpl(businessContent, appointmentDoctors, pin, appointmentQuery);
                if (businessContent.containsKey("appointmentService")) {
                    serviceTabList.add("appointmentService");
                }
            }
            businessContent.put("tabList", serviceTabList);
        } catch (Exception e) {
            businessContent.put("showCard", false);
            logger.error("Robot4BuildConvenientServiceCardVega->buildConvenientServiceCard error", e);
        }

        return businessContent;
    }


    private void buildDiagServiceDoctorInfoImpl(Map<String, Object> businessContent, List<Long> doctorIds, String pin, String query) throws UnsupportedEncodingException {
        List<DoctorListItemDTO> doctorListItemDTOS = queryDoctorInfoList(pin, doctorIds);
        List<Map<String, Object>> doctorDiagServices = new ArrayList<>();
        for (DoctorListItemDTO dto : doctorListItemDTOS) {
            Map<String, Object> diagServiceMap = new HashMap<>();
            diagServiceMap.put("doctorListItemDTO", dto);

            Map<String, Object> button = new HashMap<>();
            button.put("buttonName", "去咨询");
            String jumpUrl = "";
            List<DoctorServiceInfo> doctorServiceInfoList = JSONArray.parseArray(JSON.toJSONString(dto.getExtendInfo().get("showServiceInfo")), DoctorServiceInfo.class);
            List<DoctorServiceInfo> collect = doctorServiceInfoList.stream().filter(e -> 1 == e.getServiceTypeId()).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(collect)) {
                jumpUrl = "https://m.healthjd.com/s/preInquiryNew?doctorId=" + dto.getDoctorId() + "&inquiryGuideScene=68&serviceTypeId=1&skuId=" + collect.get(0).getSkuId() + "&sourceId=1";
            }
            button.put("buttonLink", jumpUrl);
            diagServiceMap.put("button", button);
            diagServiceMap.put("doctorLink", "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=" + dto.getDoctorId());
            doctorDiagServices.add(diagServiceMap);
        }
        Map<String, Object> result = new HashMap<>();
        if (!doctorDiagServices.isEmpty()) {
            result.put("doctorList", doctorDiagServices);
            result.put("showMore", "https://m.healthjd.com/doctorHospitalList/2?querySentence=" + URLEncoder.encode(query, "UTF-8"));
            businessContent.put("diagService", result);
        }
    }

    private void buildAppointmentServiceDoctorInfoImpl(Map<String, Object> businessContent, List<Long> doctorIds, String pin, String query) throws UnsupportedEncodingException {
        // 查询医生详情
        List<DoctorListItemDTO> doctorListItemDTOS = queryDoctorInfoList(pin, doctorIds);
        // 预约加号时间
        Map<Long, String> futureDoctorScheduleList = new HashMap<>();
        try {
            futureDoctorScheduleList = getFutureDoctorScheduleList(doctorIds);
            logger.info("Robot4BuildConvenientServiceCardVega -> getFutureDoctorScheduleList data={}", JSON.toJSONString(futureDoctorScheduleList));
        } catch (Exception e) {
            logger.error("Robot4BuildConvenientServiceCardVega -> getFutureDoctorScheduleList | error", e);
        }
        List<Map<String, Object>> doctorAppointmentServices = new ArrayList<>();
        // 查询加号 skuId
        for (DoctorListItemDTO itemDTO : doctorListItemDTOS) {
            Long doctorId = itemDTO.getDoctorId();
            Long appointmentSkuI = queryAppointmentSkuIdByDoctorId(doctorId);
            if (appointmentSkuI != null && futureDoctorScheduleList.containsKey(doctorId)) {
                Map<String, Object> doctorAppointmentService = new HashMap<>();
                doctorAppointmentService.put("doctorListItemDTO", itemDTO);
                if (Strings.isNotBlank(futureDoctorScheduleList.get(doctorId))) {
                    doctorAppointmentService.put("schedule", futureDoctorScheduleList.get(doctorId) + " 可预约");
                } else {
                    doctorAppointmentService.put("schedule", "");
                }

                Map<String, String> button = new HashMap<>();
                button.put("buttonName", "可预约");
                button.put("buttonLink", "https://m.healthjd.com/s/phoneInquiryStep1?doctorId=" + doctorId + "&experimentId=doctorDetail&grayscaleResultBool=true&label=&querySentence=%E5%8A%A0%E5%8F%B7&id=" + doctorId + "&sourceId=1&skuId=" + appointmentSkuI + "&serviceTypeId=4&sceneCode=");
                doctorAppointmentService.put("button", button);
                doctorAppointmentService.put("doctorLink", "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=" + itemDTO.getDoctorId());
                doctorAppointmentServices.add(doctorAppointmentService);
            } else {
                logger.info("Robot4BuildConvenientServiceCardVega -> buildAppointmentServiceDoctorInfoImpl 未有上架加号服务 或者 可预约时间 docId={}", doctorId);
            }
        }
        Map<String, Object> result = new HashMap<>();
        if (!doctorAppointmentServices.isEmpty()) {
            result.put("doctorList", doctorAppointmentServices);
            result.put("showMore", "https://m.healthjd.com/doctorHospitalList/2?doctorServiceTypeIds=19&querySentence=" + URLEncoder.encode(query, "UTF-8"));
            businessContent.put("appointmentService", result);
        }
    }


    private Long queryAppointmentSkuIdByDoctorId(Long doctorId) {
        DoctorServiceQueryClientParam queryClientParam = new DoctorServiceQueryClientParam();
        queryClientParam.setDocId(doctorId);
        queryClientParam.setTenantId("JD8888");
        queryClientParam.setSelectNotOpen(false);
        List<DoctorOpenServiceClientDTO> doctorOpenServiceClientDTOS = doctorSearchRpc.queryDoctorServiceByDocId(queryClientParam);
        if (CollectionUtil.isNotEmpty(doctorOpenServiceClientDTOS)) {
            for (DoctorOpenServiceClientDTO dto : doctorOpenServiceClientDTOS) {
                if (Objects.equals(DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL, dto.getOnSellStatus())) {
                    if (dto.getServiceType() == 4 && dto.getBusinessType() == 19 && "basic".equals(dto.getSceneCode())) {
                        return dto.getSkuId();
                    }
                }
            }
        }
        return null;
    }

    private void buildFastConsultationModel(Map<String, Object> businessContent, Map<String, String> aiContent, String pin, String streamChatId) {
        logger.info("Robot4BuildConvenientServiceCardVega->searchRecommendDoctors buildFastConsultationModel-> start");
        String chiefComplaint = aiContent.getOrDefault("chiefComplaint", "");

        DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setTenantId("JD8888");
        clientParam.setSkuId(9032798L);
        DoctorServiceInfoClientDTO doctorServiceInfo = doctorInfoSearchRpc.queryDoctorServiceBySkuId(clientParam);
        if (java.util.Objects.isNull(doctorServiceInfo) || !Objects.equals(doctorServiceInfo.getOnSellStatus(), 8)) {
            logger.info("Robot4BuildConvenientServiceCardVega->buildFastConsultationModel 下架了！");
            return;
        }
        BigDecimal jdPrice = doctorServiceInfo.getJdPrice();
        Map<String, Object> fastConsultationModel = new HashMap<>();
        String jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&sourceId=1" + "&robotUuid=" + streamChatId;
        final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(pin, streamChatId);
        jimRedisService.setEx(redisKey, chiefComplaint, 30, TimeUnit.DAYS);
        fastConsultationModel.put("show", true);
        fastConsultationModel.put("title", "极速问诊");
        fastConsultationModel.put("subtitle", "24小时在线·平均30秒接诊");
        fastConsultationModel.put("buttonName", "去咨询");
        fastConsultationModel.put("jump_url", jump_url);
        fastConsultationModel.put("isPlus", false);
        fastConsultationModel.put("plusPrice", "0");
        fastConsultationModel.put("originalPrice", jdPrice.setScale(1, RoundingMode.HALF_UP).toString());
        Integer jdPlusBeneficialSurplusCount = getJdPlusBeneficialSurplusCount(pin);
        fastConsultationModel.put("jdPlusBeneficialSurplusCount", jdPlusBeneficialSurplusCount);
        if (Objects.nonNull(jdPlusBeneficialSurplusCount) && jdPlusBeneficialSurplusCount > 0) {
            fastConsultationModel.put("isPlus", true);
        }
        businessContent.put("fastConsultation", fastConsultationModel);
        logger.info("Robot4BuildConvenientServiceCardVega->searchRecommendDoctors businessContent={}", JSON.toJSONString(businessContent));
    }

    private Map<Long, String> getFutureDoctorScheduleList(List<Long> doctorIds) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, 7);
        Date toTime = calendar.getTime();
        Date fromTime = new Date();
        Map<Long, String> doctorTimeMap = new HashMap<>();
        for (Long doctorId : doctorIds) {
            try {
                ScheduleQueryDTO queryDTO = new ScheduleQueryDTO();
                queryDTO.setOriginOrgId(doctorId.toString());
                queryDTO.setTenantId("JD8888");
                queryDTO.setFromDay(fromTime);
                queryDTO.setToDay(toTime);
                // 预约类型，2视频、3电话、4加号
                queryDTO.setItemType(4);
                List<SchedulePlanDTO> schedulePlanDTOS = doctorScheduleHallRpc.getSchedulePlanByDoctorId(queryDTO);
//                logger.info("Robot4BuildConvenientServiceCardVega -> getFutureDoctorScheduleList | schedulePlanDTOS={}", JSON.toJSONString(schedulePlanDTOS));
                String time = formatDate(schedulePlanDTOS);
                if (Strings.isNotBlank(time)) {
                    doctorTimeMap.put(doctorId, time);
                }
            } catch (Exception e) {
                logger.error("Robot4BuildConvenientServiceCardVega -> getFutureDoctorScheduleList | error", e);
            }
        }
        return doctorTimeMap;
    }


    private String formatDate(List<SchedulePlanDTO> schedulePlanDTOS) {
        List<SchedulePlanDTO> schedulePlans = schedulePlanDTOS.stream().filter(e -> e.getTimeUnitCurrStock() > 0).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(schedulePlans)) {
            List<SchedulePlanDTO> collect = schedulePlans.stream().sorted(Comparator.comparing(SchedulePlanDTO::getScheduleDay, Comparator.naturalOrder())).collect(Collectors.toList());
            LinkedHashSet<String> scheduleDays = new LinkedHashSet<>();
            for (SchedulePlanDTO schedulePlanDTO : collect) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M.d");
                Date scheduleDay = schedulePlanDTO.getScheduleDay();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String dateString = sdf.format(scheduleDay);
                LocalDate localDate = LocalDate.parse(dateString);
                String format = localDate.format(formatter);
                scheduleDays.add(format);
                if (scheduleDays.size() > 1) {
                    break;
                }
            }
            return String.join("、", scheduleDays);
        }
        return "";
    }

    private List<DoctorListItemDTO> queryDoctorInfoList(String pin, List<Long> doctorIds) {

        CommonQueryDoctorListParam queryDoctorListParam = new CommonQueryDoctorListParam();
        queryDoctorListParam.setPin(pin);
        queryDoctorListParam.setChannel(DiagChannelEnum.MP.getChannel());
        queryDoctorListParam.setPageIndex(1);
        queryDoctorListParam.setPageSize(doctorIds.size());
        queryDoctorListParam.setUseScene("healthAppRobotRecommendDoctor");
        queryDoctorListParam.setCallSource("healthAppHomePage");
        queryDoctorListParam.setDoctorIds(doctorIds);
        Map<String, Object> extendInfo = new HashMap<>();
        queryDoctorListParam.setExtendInfo(extendInfo);
        logger.info("Robot4BuildConvenientServiceCardVega->run,queryDoctorInfoList query={}", JsonUtil.toJSONString(queryDoctorListParam));
        DoctorListResultDTO doctorListResultDTO = doctorListService.commonQueryDoctorList(queryDoctorListParam);
        logger.info("Robot4BuildConvenientServiceCardVega->run,queryDoctorInfoList={}", JsonUtil.toJSONString(doctorListResultDTO));

        if (CollectionUtil.isEmpty(doctorListResultDTO.getDoctorList())) {
            logger.warn("Robot4BuildConvenientServiceCardVega-select doctor empty");
            return null;
        }
        return doctorListResultDTO.getDoctorList();
    }

    private List<Long> searchRecommendDoctors(String pin, String query, Set<Integer> doctorServiceTypeIds, Integer pageSize, List<Long> departIds) {
        logger.info("Robot4BuildConvenientServiceCardVega->searchRecommendDoctors, pin={}, query={}, serviceType={},departIds={}", pin, query, doctorServiceTypeIds, departIds);
        String sceneCode = "aiDialogDoctorList";
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("pin", pin);
        paramMap.put("pvId", pin);
        paramMap.put("uuid", UUID.randomUUID().toString());
        paramMap.put("pageNo", 1);
        paramMap.put("pageSize", pageSize);

        //租户
        List<String> tenantIds = new ArrayList<>();
        tenantIds.add("JD8888");
        paramMap.put("tenantIds", tenantIds);
        // 综合排序
        paramMap.put("doctorServiceTypeIds", 1);
        //搜索词
        if ("".equals(query)) {
            query = "全科";
        }
        paramMap.put("querySentence", query);
        // 医生服务
        paramMap.put("doctorServiceTypeIds", doctorServiceTypeIds);
        if (CollectionUtil.isNotEmpty(departIds)) {
            paramMap.put("secondDepartmentIdList", departIds);
        }

        Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search(sceneCode, paramMap);
        if (searchResult != null && searchResult.containsKey("doctorInfoList")) {
            logger.info("Robot4BuildConvenientServiceCardVega->run,searchResult={}", JsonUtil.toJSONString(searchResult));
            List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");
            List<Long> doctorIdListSettle = doctorInfoList.stream().map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
            logger.info("Robot4BuildConvenientServiceCardVega->run,doctorInfoList={}", JsonUtil.toJSONString(doctorIdListSettle));
            return doctorIdListSettle;
        }
        return null;
    }

    private Integer getJdPlusBeneficialSurplusCount(String pin) {
        PlusBeneficialRemainParamDTO plusBeneficialRemainParamDTO = new PlusBeneficialRemainParamDTO();
        plusBeneficialRemainParamDTO.setUserPin(pin);
        List<Integer> beneficialProviderList = new ArrayList<>();
        beneficialProviderList.add(16);
        beneficialProviderList.add(202);
        plusBeneficialRemainParamDTO.setBeneficialProviderList(beneficialProviderList);
        PlusBeneficialRemainDTO plusBeneficialRemainDTO = beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemainV2(plusBeneficialRemainParamDTO);
        if (null == plusBeneficialRemainDTO || plusBeneficialRemainDTO.getCount() == null ) {
            return 0;
        }
        return plusBeneficialRemainDTO.getCount();
    }


    /**
     * 构建垂搜 query 词
     *
     * @param jsonObject
     * @param userPin
     * @param type       1 专家 2 加号
     * @return
     */
    private String buildConvenientCommendQueryContent(JSONObject jsonObject, String userPin, Integer type) {
        logger.info("Robot4BuildConvenientServiceCardVega->buildConvenientCommendQueryContent  jsonObject={}", JSON.toJSONString(jsonObject));

        StringBuilder areaListStr = new StringBuilder();
        StringBuilder hospitalListStr = new StringBuilder();
        StringBuilder departmentListStr = new StringBuilder();
        StringBuilder doctorListStr = new StringBuilder();

        if (jsonObject.containsKey("area")) {
            List<String> areaList = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("area")), String.class);
            for (String a : areaList) {
                String[] split = a.split(",");
                areaListStr.append(split[0]);
                break;
            }
        }
        if (jsonObject.containsKey("hospital")) {
            List<String> hospitalList = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("hospital")), String.class);
            for (String h : hospitalList) {
                String[] split = h.split(",");
                hospitalListStr.append(split[0]);
                break;
            }
        }
        if (jsonObject.containsKey("department")) {
            List<String> departmentList = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("department")), String.class);
            for (String d : departmentList) {
                departmentListStr.append(d);
                break;
            }
        }
        if (jsonObject.containsKey("doctor")) {
            List<String> doctorList = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("doctor")), String.class);
            for (String doc : doctorList) {
                String[] split = doc.split(",");
                doctorListStr.append(split[0]);
                break;
            }
        }

        String query = "全科";
        String queryPrefix = "";
        // 如果有医院 默认使用医院， 次之使用地区
        if (!hospitalListStr.toString().isEmpty()) {
            queryPrefix = hospitalListStr.toString();
        } else if (!areaListStr.toString().isEmpty()) {
            queryPrefix = areaListStr.toString();
        }
        if (1 == type) {
            query = queryPrefix + departmentListStr + doctorListStr;
        } else if (2 == type) {
            if (!areaListStr.toString().isEmpty() || !hospitalListStr.toString().isEmpty() || !doctorListStr.toString().isEmpty()) {
                query = queryPrefix + departmentListStr + doctorListStr;
            } else {
                // 当算法未能提取用户地区，获取默认收货地址
                String area = queryUserDefaultAddress(userPin);
                if (!area.isEmpty()) {
                    query = area + departmentListStr;
                } else {
                    // 如果没有收货城市信息 获取对话中的科室
                    query = departmentListStr.toString();
                }
            }
        }
        if (query.isEmpty()) {
            return "全科";
        }
        return query;
    }

    private String queryUserDefaultAddress(String userPin) {
        logger.info("Robot4BuildConvenientServiceCardVega -> queryUserDefaultAddress userPin={}", userPin);
        List<AddressInfoDTO> addressInfoDTOS = addressInfoExportRpc.queryAddressList(userPin);
        logger.info("Robot4BuildConvenientServiceCardVega -> queryUserDefaultAddress addressInfoDTOS={}", JSON.toJSONString(addressInfoDTOS));
        List<String> areaList = Arrays.asList("北京", "上海", "重庆", "天津");
        for (AddressInfoDTO addressInfoDTO : addressInfoDTOS) {
            if (addressInfoDTO.isAddressDefault()) {
                String cityName = addressInfoDTO.getCityName();
                String provinceName = addressInfoDTO.getProvinceName();
                if (areaList.contains(provinceName)) {
                    return provinceName;
                }
                return cityName;
            }
        }
        return "";
    }


}
