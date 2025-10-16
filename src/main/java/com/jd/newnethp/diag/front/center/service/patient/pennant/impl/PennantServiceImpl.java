package com.jd.newnethp.diag.front.center.service.patient.pennant.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.cmp.soa.ugc.common.Pagination;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.FloatingWindowTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.GiftSwitch;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.diag.front.center.export.patient.pennant.dto.*;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.pennant.PennantService;
import com.jd.newnethp.diag.front.center.service.patient.pennant.domain.PennantExtInfo;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.gift.DonationRecordExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.gift.GiftBuyPageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.gift.GiftExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jdh.gift.export.dto.DonationRecordDto;
import com.jdh.gift.export.dto.GiftBuyPageDto;
import com.jdh.gift.export.dto.GiftDto;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.qrcode.DoctorQrCodeClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.qrcode.QrCodeClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorQrCodeClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.doctor.base.client.dto.level.DoctorScoreInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.level.DoctorSortScoreQueryClientParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 锦旗服务
 *
 * @author xumiao12
 * @date 2022/12/27 11:06
 */

@Slf4j
@Service
public class PennantServiceImpl implements PennantService {

    @Resource
    private ImMessageExportRpc imMessageExportRpc;

    @Resource
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ABTestService abTestService;
    @Resource
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;
    @Resource
    private ContentExportServiceRpc contentExportServiceRpc;

    @Autowired
    private GiftExportRpc giftExportRpc;
    @Autowired
    private GiftBuyPageExportRpc giftBuyPageExportRpc;

    @Autowired
    private DonationRecordExportRpc donationRecordExportRpc;
    @Value("${ducc-env}")
    private String env;

    private static final String PATIENT = "patient";
    private static final String DOCTOR = "doctor";
    private static final String DARK_COPY_KEY = "darkCopy";
    private static final String DEFAULT_KEY = "_default";
    private static final String PENNANT_INFO_CONFIG = "giftList";
    private static final String PENNANT_PATIENTPAGE_ENTRY = "patientPageEntry";
    private static final String LIST_PENNANT_PATIENTPAGE_ENTRY = "listPatientPageEntry";
    private static final String CUSTOM_PENNANTDESC_KEY = "customPennantDesc";
    private static final String PENNANTDESC_KEY = "pennantDesc";
    private static final String GIFTSORT_KEY = "giftSort";


    @Override
    public FloatingDTO doctorPennantService(FloatingParam param) {
        FloatingDTO floatingDTO = new FloatingDTO();
        floatingDTO.setWindowType(FloatingWindowTypeEnum.DOCTOR_PENNANT_ENTRY.getTypeKey());
        floatingDTO.setFloatingName("送锦旗");
        // ducc获取医生主页锦旗入口开关为关闭状态，租户纬度和配置开关维度
        // 兼容上线逻辑，上线前只有doctorPin，没有doctorId，遇到这种情况先用pin查询id，以下为兼容性代码
        if (StringUtils.isNotBlank(param.getDoctorPin())) {
            DoctorDetailClientParam clientParam = new DoctorDetailClientParam();
            clientParam.setDoctorPin(param.getDoctorPin());
            clientParam.setTenantId(param.getTenantId());
            DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorInfoSearchExportClientRpc.queryDoctorBaseInfo(clientParam);
            if (doctorBaseInfoClientDTO != null) {
                param.setDoctorId(doctorBaseInfoClientDTO.getDoctorId());
            }
        }
        if (param.getDoctorId() == null || StringUtils.isBlank(param.getTenantId())
                || !this.getDoctorPennantSwitchByDoctorIdPage(param, PATIENT)
                || duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.EVALUATE_PENNANT_TENANTID_BLACKLIST, param.getTenantId())) {
            floatingDTO.setCheckPennantEntry(false);
            return floatingDTO;
        }
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        Boolean pennantVisible = this.checkPennantVisible(param, diagInfoDTO);
        floatingDTO.setCheckPennantEntry(pennantVisible);
        // 不展示锦旗入口，则直接返回
        if (!pennantVisible) {
            return floatingDTO;
        }
        // 构建锦旗入口
        StringBuilder url = new StringBuilder(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_PENNANT_URL));
        url.append("doctorId=");
        if (Objects.nonNull(diagInfoDTO.getReceptionDoctorId())) {
            url.append(diagInfoDTO.getReceptionDoctorId());
        } else {
            url.append(diagInfoDTO.getDoctorId());
        }
        if (diagInfoDTO.getPlatformDiagId() != null) {
            url.append("&diagId=").append(diagInfoDTO.getPlatformDiagId());
        }
        if (StringUtil.isNotBlank(param.getPage())) {
            url.append("&page=").append(param.getPage());
        }
        floatingDTO.setPennantUrl(url.toString());
        return floatingDTO;
    }

    /**
     * 医生主页是否可见锦旗入口
     *
     * @param param com.jd.newnethp.diag.front.center.export.patient.pennant.param.PennantInfoParam
     * @return Boolean
     */
    private Boolean checkPennantVisible(FloatingParam param, DiagInfoDTO returnParam) {
        log.info("PennantServiceImpl -> checkPennantVisible | param:{}", JsonUtil.toJSONString(param));
        // 屏蔽非医
        DoctorDetailClientParam clientParam = new DoctorDetailClientParam();
        clientParam.setDoctorId(param.getDoctorId());
        clientParam.setTenantId(param.getTenantId());
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorInfoSearchExportClientRpc.queryDoctorBaseInfo(clientParam);
        // 医生无效 则返回false
        if (Objects.isNull(doctorBaseInfoClientDTO)) {
            return Boolean.FALSE;
        }
        returnParam.setDoctorId(param.getDoctorId());
        // 医患没有历史会话不展示
        Long diagId = imMessageExportRpc.checkDiagIdNull(param.getUserPin(), doctorBaseInfoClientDTO.getPin());
        DiagInfoDTO diagInfoDTO = null;
        if (Objects.nonNull(diagId)) {
            // 查询问诊单详情
            diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, param.getUserPin());
        }
        //医生主页科普文章
        String json = String.format("{\"tenantId\":\"287\",\"pageSize\":10,\"withContent\":false,\"pageNo\":1,\"contentStatus\":[1],\"contentTypes\":[1,7],\"businessIds\":[375,359,387],\"authors\":[{\"authorId\":\"%s\",\"authorType\":7}]}", param.getDoctorId());
        ContentParam contentParam = JsonUtil.parseObject(json, ContentParam.class);
        Pagination<ContentDTO> contentDTOPagination = contentExportServiceRpc.queryContents(contentParam);
        if (contentDTOPagination != null && CollectionUtil.isNotEmpty(contentDTOPagination.getData())) {
            if (diagInfoDTO != null) {
                returnParam.setPlatformDiagId(diagInfoDTO.getPlatformDiagId());
            }
            return Boolean.TRUE;
        }
        if (diagInfoDTO != null) {
            returnParam.setPlatformDiagId(diagInfoDTO.getPlatformDiagId());
            // 问诊单医患关系状态不对，不展示锦旗入口
            PatientRelationBaseDTO patientRelationBaseDTO = imMessageExportRpc.getPatientRelationBysid(diagInfoDTO.getGid() != null ? diagInfoDTO.getGid() : diagInfoDTO.getSid());
            if (Objects.nonNull(patientRelationBaseDTO) && Objects.nonNull(patientRelationBaseDTO.getDelpStatus()) && Objects.equals(patientRelationBaseDTO.getDelpStatus(), 1)) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

    @Override
    public List<PennantInfoDTO> queryPennantList(FloatingParam floatingParam) {
        List<PennantInfoDTO> pennantInfoDTOList = new ArrayList<>();
        if (floatingParam == null || floatingParam.getDoctorId() == null || StringUtil.isEmpty(floatingParam.getTenantId())) {
            return pennantInfoDTOList;
        }
        // 判断是否展示送锦旗的状态
        FloatingDTO floatingDTO = this.doctorPennantService(floatingParam);
        if (floatingDTO == null || Boolean.FALSE.equals(floatingDTO.getCheckPennantEntry())) {
            return pennantInfoDTOList;
        }
        // 构建锦旗列表
        pennantInfoDTOList = buidPennantList(floatingParam);
        return pennantInfoDTOList;
    }

    /**
     * 构建锦旗列表
     * List<PennantInfoDTO>
     * 获取医生服务信息和锦旗配置，然后根据配置信息和服务信息，创建锦旗信息DTO。
     * 最后，根据锦旗价格AB测试开关的配置，对最后一个锦旗的状态进行分流处理。
     *
     * @param floatingParam
     * @return
     */
    private List<PennantInfoDTO> buidPennantList(FloatingParam floatingParam) {
        /**
         * 1、提取已配置的礼物ids
         * 2、批量获取礼物信息
         * 3、数据构建
         */
        List<PennantInfoDTO> pennantInfoDTOList = new ArrayList<>();
        // 读取锦旗配置
        JSONObject pennantConfig = this.getPennantConfig(floatingParam);
        // 锦旗服务，锦旗暗纹配置,锦旗描述配置
//        JSONObject darkCopy = null;
        List<JSONObject> pennantInfoConfig = null;
        if (pennantConfig != null) {
            // 获取darkCopyJson等配置信息
            pennantInfoConfig = JsonUtil.parseArray(JsonUtil.toJSONString(pennantConfig.get(PENNANT_INFO_CONFIG)), JSONObject.class);
            Integer businessScene = 446;
            // 检查customPriceJson是否不为null且不为空
            if (CollectionUtil.isNotEmpty(pennantInfoConfig)) {
                //提取已配置的礼物ids,
                List<Long> groupIds = pennantInfoConfig.stream()
                        .filter(json -> json.containsKey("giftId"))
                        .map(json -> json.getLong("giftId"))
                        .collect(Collectors.toList());
                List<Long> giftIds = new ArrayList<>();
                for (Long groupId : groupIds) {
                    giftIds.add(groupIdToGiftId(groupId));
                }

                //批量获取礼物信息
                List<GiftDto> giftDtos = giftExportRpc.batchGiftByGiftIds(giftIds);
                if (CollectionUtil.isEmpty(giftDtos)) {
                    return pennantInfoDTOList;
                }
                Map<String, GiftDto> giftMap = giftDtos.stream().collect(Collectors.toMap(giftDto -> giftDto.getGiftId().toString(), giftDto -> giftDto));
                //兼容历史礼物，giftId换groupId
                Map<String, GiftDto> giftMapnew = new HashMap<>();
                for (Map.Entry<String, GiftDto> stringGiftDtoEntry : giftMap.entrySet()) {
                    giftMapnew.put(giftIdToGroupId(stringGiftDtoEntry.getKey(), groupIds), stringGiftDtoEntry.getValue());
                }
                giftMap = giftMapnew;

                // 遍历customPriceJson中的每个分组
                List<JSONObject> collect = pennantInfoConfig.stream()
                        .sorted(Comparator.comparing(json -> {
                            return json.containsKey(GIFTSORT_KEY) ? json.getInteger(GIFTSORT_KEY) : 1;
                        })).collect(Collectors.toList());
                //获取服务
                DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorInfoSearchExportClientRpc.queryFictitiousDoctor(16, TenantTypeEnum.JD_JD.getCode());
                Map<Long, DoctorServiceInfoClientDTO> skuIdMap = new HashMap<>();
                if (doctorInfoDetailClientDTO != null && CollectionUtil.isNotEmpty(doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO())) {
                    skuIdMap = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO().stream()
                            .collect(Collectors.toMap(dto -> dto.getSkuId(), Function.identity(), (existing, replacement) -> existing));
                }

                for (JSONObject pennantInfo : collect) {
                    // 获取礼物信息并创建锦旗信息DTO
                    GiftDto giftDto = giftMap.get(pennantInfo.getLong("giftId").toString());
                    PennantInfoDTO pennantInfoDTO = new PennantInfoDTO();
                    pennantInfoDTO.setGiftId(giftDto.getGiftId().toString());
                    String extendInfo = giftDto.getExtendInfo();
                    JSONObject giftExt = JsonUtil.parseObject(extendInfo);
                    if (MapUtils.isNotEmpty(giftExt)) {
                        pennantInfoDTO.setPennantName(giftDto.getGiftName());
                        pennantInfoDTO.setPennantLogo(giftExt.getString("giftImg"));
                        pennantInfoDTO.setPennantImg(giftExt.getString("giftBigImg"));
                        pennantInfoDTO.setPennantDesc(giftExt.getString("donationText"));
                    }
                    pennantInfoDTO.setPennantId(giftDto.getRelatedSkuId());
                    pennantInfoDTO.setBusinessScene(businessScene);
                    pennantInfoDTO.setCurrentPrice(giftDto.getSettlementValue());
                    DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = skuIdMap.get(giftDto.getRelatedSkuId());
                    if (doctorServiceInfoClientDTO != null) {
                        pennantInfoDTO.setCurrentPrice(doctorServiceInfoClientDTO.getCurrentPrice());
                    }

                    // 如果配置了有锦旗描述，则替换锦旗内容
                    JSONObject jsonObject1 = JsonUtil.parseObject(JsonUtil.toJSONString(pennantInfo));
                    if (jsonObject1 != null) {
                        jsonObject1.remove("pennantName");
                        if (BooleanUtils.isFalse(jsonObject1.getBoolean(CUSTOM_PENNANTDESC_KEY))) {
                            jsonObject1.remove(PENNANTDESC_KEY);
                        }
                        JSONObject source = JsonUtil.parseObject(JsonUtil.toJSONString(pennantInfoDTO));
                        source.putAll(jsonObject1);
                        pennantInfoDTO = JsonUtil.parseObject(JsonUtil.toJSONString(source), PennantInfoDTO.class);
                    }
                    // 组装锦旗额外参数
                    Map<String, Object> extInfoMap = new HashMap<>();
                    BigDecimal riskValueLimit = giftExt.getBigDecimal("riskValueLimit");
                    if (riskValueLimit != null && riskValueLimit.compareTo(BigDecimal.ZERO) > 0) {
                        extInfoMap.put("riskValueLimit", riskValueLimit);
                    }
                    if (pennantInfo.containsKey(DARK_COPY_KEY)) {
                        JSONObject jsonObject = pennantInfo.getJSONObject(DARK_COPY_KEY);
                        extInfoMap.putAll(jsonObject);
                    }
                    // 如果extInfoMap不为空，则转为JSON字符串并设置到锦旗信息DTO中
                    if (!extInfoMap.isEmpty()) {
                        pennantInfoDTO.setExtInfo(JsonUtil.toJSONString(extInfoMap));
                    }
                    // 将锦旗信息DTO添加到列表中
                    pennantInfoDTOList.add(pennantInfoDTO);
                }
            }
        }

        return pennantInfoDTOList;
    }

    private static Map<String, Long> skuidToGiftId_yfb = new HashMap<>();

    static {
        skuidToGiftId_yfb.put("100133072066", 4111L);//牛
        skuidToGiftId_yfb.put("100133074306", 4112L);//鲜花
        skuidToGiftId_yfb.put("100112509257", 4113L);//果篮
        skuidToGiftId_yfb.put("100051530733", 4107L);//医德高尚
        skuidToGiftId_yfb.put("100041560692", 4108L);//济世良医
        skuidToGiftId_yfb.put("100051531159", 4109L);//医者仁心
    }

    private static Map<String, Long> skuidToGiftId_pro = new HashMap<>();

    static {
        skuidToGiftId_pro.put("100133072200", 4111L);//牛
        skuidToGiftId_pro.put("100112508521", 4112L);//鲜花
        skuidToGiftId_pro.put("100133075676", 4113L);//果篮
        skuidToGiftId_pro.put("100051530861", 4107L);//医德高尚
        skuidToGiftId_pro.put("100051530987", 4108L);//济世良医
        skuidToGiftId_pro.put("100051531255", 4109L);//医者仁心
    }

    private Long groupIdToGiftId(Long groupId) {

        Map<String, Long> skuidToGiftId = skuidToGiftId_pro;
        if ("yfb".equals(env)) {
            skuidToGiftId = skuidToGiftId_yfb;
        }
        Map<Long, String> map = skuidToGiftId.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
        String s = map.get(groupId);
        Long giftId = StringUtil.isBlank(s) ? groupId : Long.valueOf(s);
        return giftId;
    }


    private String giftIdToGroupId(String key, List<Long> groupIds) {
        List<String> hexStringList = groupIds.stream()
                .map(longValue -> longValue.toString())
                .collect(Collectors.toList());
        if (hexStringList.contains(key)) {
            return key;
        }
        Map<String, Long> skuidToGiftId = skuidToGiftId_pro;
        if ("yfb".equals(env)) {
            skuidToGiftId = skuidToGiftId_yfb;
        }
        Long groupId = skuidToGiftId.get(key);
        String s = groupId == null ? key : groupId.toString();
        return s;
    }

    /**
     * 获取指定礼物详情
     * {
     * "giftName": "医者仁心",
     * "type": 1,// 1锦旗，2鲜花，3月饼等等
     * "typeName": "锦旗",描述
     * "specification": 1, // 单位
     * "specificationName": "面", // 单位描述
     * "giftImg": "礼物图",
     * "giftBigImg": "背景图",
     * "giftPreviewImg": "缩略图",
     * "style": 1, // 样式
     * "regard":5, // 心意值
     * "styleConfig": {
     * "toPatient": {
     * "title": "医者仁心赠送成功", // 文案
     * "subTitle": "您赠送的锦旗${职业}已收到，感谢您的支持和认可"
     * },
     * "toDoctor": {
     * "title": "{医生-患者}|{医生职业非医-用户}送给您一面锦旗",
     * "subTitle": "医者仁心",
     * "giftText": "该锦旗包含${实付金额}点心意"
     * }
     * }
     * }
     *
     * @param skuId
     * @return
     */
    @Override
    public JSONObject getGiftInfoBySku(Long skuId) {
        if (Objects.isNull(skuId)) {
            return null;
        }
        Map<String, JSONObject> guftInfoBySkuIds = getGuftInfoBySkuIds(Arrays.asList(skuId));
        if (MapUtils.isNotEmpty(guftInfoBySkuIds) && guftInfoBySkuIds.containsKey(skuId.toString())) {
            return guftInfoBySkuIds.get(skuId.toString());
        }
        return null;
    }

    /**
     * 根据sku列表获取配置信息
     *
     * @param giftIds
     * @return
     */
    private Map<String, JSONObject> getGuftInfoBySkuIds(List<Long> giftIds) {
        if (CollectionUtil.isEmpty(giftIds)) {
            return null;
        }
        List<GiftDto> giftDtos = giftExportRpc.batchGiftByGiftIds(giftIds);
        if (CollectionUtil.isEmpty(giftDtos)) {
            return null;
        }
        Map<String, JSONObject> result = Maps.newHashMap();
        for (GiftDto giftDto : giftDtos) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("skuId", giftDto.getRelatedSkuId());
            jsonObject.put("giftId", giftDto.getGiftId());
            jsonObject.put("giftName", giftDto.getGiftName());
            jsonObject.put("type", giftDto.getGiftType());
            jsonObject.put("typeName", giftDto.getGiftTypeDesc());
            jsonObject.put("regard", giftDto.getSettlementValue());
            String extendInfo = giftDto.getExtendInfo();
            if (StringUtil.isNotBlank(extendInfo)) {
                JSONObject jsonObject1 = JsonUtil.parseObject(extendInfo);
                jsonObject.put("specification", jsonObject1.get("specification"));
                jsonObject.put("specificationName", jsonObject1.get("specificationName"));
                jsonObject.put("giftImg", jsonObject1.get("giftImg"));
                jsonObject.put("giftPreviewImg", jsonObject1.get("giftPreviewImg"));
                jsonObject.put("giftBigImg", jsonObject1.get("giftBigImg"));
                jsonObject.put("giftBigImgPC", jsonObject1.get("giftBigImgPC"));
                jsonObject.put("giftBigImgDAPP", jsonObject1.get("giftBigImgDAPP"));
                jsonObject.put("giftDesc", jsonObject1.get("donationText"));
                if (jsonObject1.containsKey("styleConfig")) {
                    String string = jsonObject1.getString("styleConfig");
                    JSONObject styleConfig = JsonUtil.parseObject(string);
                    jsonObject.put("style", styleConfig.get("style"));
                    jsonObject.put("styleConfig", styleConfig);
                }
            }
            result.put(giftDto.getGiftId().toString(), jsonObject);
        }
        return result;
    }


    /**
     * 获取医生锦旗配置。
     * 首先从系统中获取医生锦旗的配置信息。
     * 检查是否包含有效时间段。
     * 如果包含有效时间段且当前时间在时间段内，则返回相关的JSON对象。
     * 如果没有匹配的时间段，则返回默认的配置的JSON对象。
     * <p>
     * 锦旗配置样例
     * {
     * //锦旗落地页底部按钮名称
     * "buttonText": "新春送锦旗",
     * //锦旗落地页底部按钮背景图
     * "buttonImg": "https://m12.360buyimg.com/dripworks/jfs/t1/106055/12/33445/56154/65ba1d3aF74138663/c701cd893441d78d.png",
     * //锦旗落地页导航栏标题
     * "pageTitle": "送锦旗",
     * //锦旗落地页副标题
     * "subtitle": "青龙破水新春至，小手点点祝福到",
     * //锦旗落地页顶部背景
     * "pageTopImg": "https://m12.360buyimg.com/dripworks/jfs/t1/108785/6/48127/15455/65ba1d34Fa95a29ad/f6182bf7ab025d55.png",
     * //锦旗落地页底部按钮文字颜色
     * "buttonTextColor": "#FFFBE3",
     * "appTopImg": "https://m12.360buyimg.com/dripworks/jfs/t1/88752/11/42887/4581/65ba1c70Fbfa9c274/adb892828a44b30c.png",
     * //锦旗落地页按钮提示语
     * "buttonTipText": "您的心意将全部赠予医生，一经送出，不予退款",
     * //im页气泡文案
     * "imPageBubbleText": "为医生送锦旗，感谢医生的辛苦付出~",
     * //锦旗生效时间
     * "effectiveTimePeriod": [
     * "2024-06-05 00:00:00",
     * "2024-07-13 19:37:06"
     * ],
     * //最后一面锦旗是否走试金石控制customPrice属性
     * "pennantInfoTouchstoneSwitch": false,
     * //对应锦旗是否支持自定义价格
     * "customPrice": {
     * "4107": false,
     * "4108": false,
     * "4109": false
     * },
     * //锦旗的自定义价格配置
     * "darkCopy": {
     * "4109": {
     * //输入框暗纹
     * "darkCopyContent": "请输入0.01-500元之间的整数新春",
     * "minPrice": 0.01,
     * "maxPrice": 500,
     * //tost提示语
     * "toastContent": "请输入0.01-500之间的金额新春"
     * }
     * },
     * //锦旗配置信息
     * "pennantInfoConfig": {
     * "4109": {
     * // com.jd.newnethp.diag.front.center.export.patient.pennant.dto.PennantInfoDTO 类中属性值替换
     * "pennantDesc": "在这个春风送暖的节日里，愿我的祝福如医生您给的良药，疗愈一切忧愁；愿您褪去白大褂，回归家庭的温暖！",
     * "pennantReasonList": [
     * {
     * "text": "治愈/改善病情"
     * },
     * {
     * "text": "耐心解答问题"
     * },
     * {
     * "text": "科普文章/患友问诊有帮助"
     * }
     * ]
     * },
     * "4108": {
     * "pennantDesc": "新春的鞭炮声声，是我对您不停的感恩和祝福。愿您在烟花绽放的夜空下，收获满满的幸福和快乐！"
     * },
     * "4107": {
     * "pennantDesc": "您为患者点亮希望，春节时刻，愿万家灯火也为您温暖每一秒。也借此机会祝您新春快乐，阖家欢乐！"
     * }
     * }
     * }
     *
     * @param floatingParam
     * @return
     */
    @Override
    public JSONObject getPennantConfig(FloatingParam floatingParam) {
        String pageData = getPatientPageEntryPage(floatingParam);
        if (StringUtil.isNotBlank(pageData)) {
            // 解析默认数据的 JSON 对象
            JSONObject dataJsonObject = JsonUtil.parseObject(pageData);
            JSONArray listTimePeriodPageId = dataJsonObject.getJSONArray("listTimePeriodPageId");
            Long timePeriodPageId = getTimePeriodPageId(listTimePeriodPageId);
            //rpc 获取
            GiftBuyPageDto giftBuyPageByPageId = giftBuyPageExportRpc.getGiftBuyPageByPageId(timePeriodPageId);
            if (giftBuyPageByPageId != null) {
                JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(giftBuyPageByPageId));
                JSONObject pageElement = JsonUtil.parseObject(JsonUtil.toJSONString(giftBuyPageByPageId.getPageElement()));
                jsonObject.remove("pageElement");
                jsonObject.putAll(pageElement);
                return jsonObject;
            }
        }
        return null;
    }

    private String getPatientPageEntryPage(FloatingParam floatingParam) {
        if (floatingParam == null) {
            return null;
        }
        Integer professionType = null;
        if (floatingParam.getDoctorId() != null) {
            List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOS = getDoctorCombined(Collections.singletonList(floatingParam.getDoctorId()), FrontConstant.JD_TENANT_TYPE);
            NethpDoctorCombinedDTO doctorCombinedDTO = nethpDoctorCombinedDTOS.stream().findFirst().orElse(null);
            if (doctorCombinedDTO == null || StringUtil.isBlank(doctorCombinedDTO.getTenantId())) {
                return null;
            }
            professionType = doctorCombinedDTO.getProfessionType();
            floatingParam.setTenantId(doctorCombinedDTO.getTenantId());
        }

        String patientPageEntryConfig = getPatientPageEntryConfig(professionType);
        if (StringUtil.isBlank(patientPageEntryConfig)) {
            return null;
        }
        JSONObject patientPageEntryConfigObject = StringUtil.isNotBlank(patientPageEntryConfig) ? JsonUtil.parseObject(patientPageEntryConfig) : null;
        // 获取页面维度配置
        String patientPageEntry = patientPageEntryConfigObject.getString(PENNANT_PATIENTPAGE_ENTRY);
        if (StringUtil.isNotBlank(patientPageEntry)) {
            JSONObject jsonObject1 = JsonUtil.parseObject(patientPageEntry);
            String page = StringUtil.isBlank(floatingParam.getPage()) ? DEFAULT_KEY : floatingParam.getPage();
            String pageData = jsonObject1.getString(page);
            return pageData;
        }
        return null;

    }


    @Override
    public PennantInfoDTO findDiagPennant(Long diagId, Integer identity) {
        log.info("PennantServiceImpl -> findDiagPennant, diagId = {}, identity = {}", diagId, identity);
        // 1.查询锦旗虚拟单信息
        DiagInfoDTO diagInfo = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, null);
        if (Objects.isNull(diagInfo)) {
            log.info("PennantServiceImpl -> findDiagPennant, diagInfo is null");
            throw new BusinessException(BusinessErrorCode.SERVICE_CALL_ERROR);
        }
        if (diagInfo.getSkuId() == null || StringUtil.isBlank(diagInfo.getTenantType())) {
            log.info("PennantServiceImpl -> findDiagPennant, diagInfo's skuId or tenantType is null");
            throw new BusinessException(BusinessErrorCode.SERVICE_CALL_ERROR);
        }
        // 2.查询根据sku查询医生服务信息，从医生服务信息中解析锦旗数据
        DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
        clientParam.setSkuId(diagInfo.getSkuId());
        clientParam.setTenantId(diagInfo.getTenantType());
        DoctorServiceInfoClientDTO doctorServiceInfo = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);
        if (Objects.isNull(doctorServiceInfo)) {
            log.info("PennantServiceImpl -> findDiagPennant, doctorServiceInfo is null");
            throw new BusinessException(BusinessErrorCode.SERVICE_CALL_ERROR);
        }
        PennantExtInfo pennantExtInfo = JsonUtil.parseObject(doctorServiceInfo.getExtAttr(), PennantExtInfo.class);
        if (Objects.isNull(pennantExtInfo)) {
            log.info("PennantServiceImpl -> findDiagPennant, pennantExtInfo is null");
            throw new BusinessException(BusinessErrorCode.SERVICE_CALL_ERROR);
        }
        // 3.组装返回数据
        PennantInfoDTO dto = new PennantInfoDTO();
        // 3.1设置锦旗数据
        BeanUtil.copyProperties(pennantExtInfo, dto);
        dto.setPennantDesc(diagInfo.getDiseaseDesc());
        // 3.1设置医生信息
        DoctorInfoDetailClientDTO doctorInfo = null;
        try {
            DoctorDetailClientParam doctorParam = new DoctorDetailClientParam();
            doctorParam.setDoctorId(diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId());
            doctorParam.setTenantId(diagInfo.getTenantType());
            doctorInfo = doctorInfoSearchExportClientRpc.queryDoctorInfoByDocId(doctorParam);
        } catch (Exception e) {
            log.error("PennantServiceImpl -> findDiagPennant, queryDoctorInfoByDocId has error", e);
        }
        if (Objects.nonNull(doctorInfo) && CollectionUtil.isNotEmpty(doctorInfo.getProfessionInfoList())) {
            dto.setDoctorName(doctorInfo.getDoctorName() + doctorInfo.getProfessionInfoList().get(0).getProfessionName());
        } else {
            dto.setDoctorName(diagInfo.getDoctorName() + "医生");
        }
        // 3.2设置文案配置信息
        JSONObject configJson = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PENNANT_MESSAGE_CONFIG, ""));
        if (Objects.isNull(configJson)) {
            log.info("PennantServiceImpl -> findDiagPennant, configJson is null");
            throw new BusinessException(BusinessErrorCode.SERVICE_CALL_ERROR);
        }
        // 支付完成页面使用
        if (Objects.equals(1, identity)) {
            JSONObject jsonObject = configJson.getJSONObject(identity + "");
            JSONObject extJson = new JSONObject();
            extJson.putAll(jsonObject);
            extJson.remove("jumpUrl2");
            extJson.remove("buttonName2");
            // 设置跳转链接
            String sid = StringUtil.isNotEmpty(diagInfo.getSid()) ? diagInfo.getSid() : diagInfo.getGid();
            String jumpUrl = String.format(jsonObject.getString("jumpUrl2"), diagInfo.getDoctorId());
            extJson.put("buttonName", jsonObject.getString("buttonName2"));
            extJson.put("jumpUrl", jumpUrl);
            if (StringUtil.isNotBlank(sid)) {
                PatientRelationBaseDTO patientRelation = null;
                try {
                    patientRelation = imMessageExportRpc.getPatientRelationBysid(sid);
                } catch (Exception e) {
                }
                if (patientRelation != null && patientRelation.getRelationId() != null) {
                    jumpUrl = String.format(jsonObject.getString("jumpUrl"), patientRelation.getRelationId(), diagInfo.getDiagType());
                    extJson.put("buttonName", jsonObject.getString("buttonName"));
                    extJson.put("jumpUrl", jumpUrl);
                }
            }
            // 设置标题
            String title = String.format(jsonObject.getString("title"), dto.getPennantName());
            extJson.put("title", title);
            dto.setExtInfo(JsonUtil.toJSONString(extJson));
        }
        // 医生app锦旗卡片点击跳转页面使用
        else if (Objects.equals(2, identity)) {
            JSONObject jsonObject = configJson.getJSONObject(identity + "");
            // 设置顶部副标题
            String topSubTitle = String.format(jsonObject.getString("topSubTitle"), pennantExtInfo.getPennantName());
            jsonObject.put("topSubTitle", topSubTitle);
            // 设置底部标题
            // 检查doctorInfo是否为空以避免空指针异常
            if (doctorInfo != null && !doctorInfo.getProfessionInfoList().isEmpty()) {
                ProfessionInfoClientDTO firstProfession = doctorInfo.getProfessionInfoList().get(0);
                String bottomTitle = String.format(jsonObject.getString("bottomTitle"), firstProfession.getProfessionName(), doctorInfo.getDoctorName());
                // 使用bottomTitle进行接下来的操作
                jsonObject.put("bottomTitle", bottomTitle);
            }
            // 设置底部二维码
            DoctorQrCodeClientParam doctorQrCodeClientParam = new DoctorQrCodeClientParam();
            doctorQrCodeClientParam.setPin(diagInfo.getDoctorPin());
            doctorQrCodeClientParam.setTenantId(diagInfo.getTenantType());
            DoctorQrCodeClientDTO doctorQrCodeClientDTO = doctorSearchRpc.queryDoctorQrCode(doctorQrCodeClientParam);
            if (doctorQrCodeClientDTO != null && CollectionUtil.isNotEmpty(doctorQrCodeClientDTO.getQrCodeClientDTOList())) {
                for (QrCodeClientDTO item : doctorQrCodeClientDTO.getQrCodeClientDTOList()) {
                    if (Objects.equals(10, item.getCodeType())) {
                        jsonObject.put("qrCode", item.getCodeUrl());
                        break;
                    }
                }
            }
            dto.setExtInfo(JsonUtil.toJSONString(jsonObject));
        }
        return dto;
    }

    /**
     * 根据医生ID和客户端类型来获取医生旗帜的可见状态。具体逻辑如下：
     * 1. 如果传入的医生ID或客户端类型为空，则直接返回假（即旗帜不可见）。
     * 2. 从配置中获取医生旗帜的操作配置，如果配置为空，也返回假。
     * 3. 解析获取到的配置，根据传入的客户端类型（患者或医生），获取相应的开关状态。
     * 4. 如果开关状态为假，直接返回假。
     * 5. 检查配置中是否有黑名单中的医生ID，如果当前医生ID在黑名单中，则根据黑名单逻辑调整开关状态。
     * 6. 如果开关状态为真，并且医生级别的开关也为真，最终返回真；否则返回假。
     *
     * @param doctorId
     * @param client
     * @return
     */
    @Override
    @Deprecated
    public Boolean getDoctorPennantVisibleStatusByDoctorId(Long doctorId, String client) {
        // 检查doctorId是否为null或client是否为空，是则返回Boolean.FALSE
        if (doctorId == null || StringUtil.isBlank(client)) {
            return Boolean.FALSE;
        }
        FloatingParam param = new FloatingParam();
        param.setDoctorId(doctorId);
        param.setPage("IMPage");
        return getDoctorPennantSwitchByDoctorIdPage(param, client);
    }

    private Boolean getDoctorPennantSwitchByDoctorIdPage(FloatingParam param, String client) {
        // 检查doctorId是否为null或client是否为空，是则返回Boolean.FALSE
        if (param.getDoctorId() == null || StringUtil.isBlank(client)) {
            return Boolean.FALSE;
        }
        Map<Long, GiftSwitch> doctorPennantVisibleStatusByDoctorIds = getDoctorPennantVisibleStatusByDoctorIds(Collections.singletonList(param.getDoctorId()), client, param);
        if (doctorPennantVisibleStatusByDoctorIds == null || doctorPennantVisibleStatusByDoctorIds.isEmpty()) {
            return Boolean.FALSE;
        }
        GiftSwitch giftSwitch = doctorPennantVisibleStatusByDoctorIds.get(param.getDoctorId());
        return giftSwitch != null && BooleanUtils.isTrue(giftSwitch.getSwitchStatus());
    }

    @Override
    public JSONObject getIMPagePennantInfo(Long diagId) {
        DiagInfoDTO diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, null);
        FloatingParam param = new FloatingParam();
        param.setDoctorId(diagInfoDTO.getReceptionDoctorId());
        param.setPage("IMPage");
        param.setTenantId(diagInfoDTO.getTenantType());
        param.setSource(diagInfoDTO.getSubsystemDiagSource());

        JSONObject jsonObject = new JSONObject();
        Boolean doctorPennantSwitchByDoctorIdPage = getDoctorPennantSwitchByDoctorIdPage(param, PATIENT);
        jsonObject.put("switch", BooleanUtils.isTrue(doctorPennantSwitchByDoctorIdPage));
        if (BooleanUtils.isTrue(doctorPennantSwitchByDoctorIdPage)) {
            String patientPageEntryPage = getPatientPageEntryPage(param);
            if (StringUtil.isNotBlank(patientPageEntryPage)) {
                JSONObject jsonObject1 = JsonUtil.parseObject(patientPageEntryPage);
                jsonObject.put("imPageBubbleText", jsonObject1.getString("imPageBubbleText"));
                jsonObject.put("imPageBubbleTextShort", jsonObject1.getString("imPageBubbleTextShort"));
                return jsonObject;
            }
        }
        return jsonObject;
    }

    /**
     * 根据医生ID列表和客户端类型获取医生徽章可见状态
     *
     * @param doctorIds 医生ID列表
     * @param client    客户端类型
     * @return 医生ID与徽章可见状态的映射
     */
    @Override
    public Map<Long, GiftSwitch> getDoctorPennantVisibleStatusByDoctorIds(List<Long> doctorIds, String client, FloatingParam param) {
        // 检查doctorIds和client是否为空，如果为空则返回空map
        if (doctorIds == null || doctorIds.isEmpty() || StringUtil.isBlank(client) || param == null) {
            return Collections.emptyMap();
        }
        if (param.getChannel() == null){
            param.setChannel(2);
        }
        if (param.getSource() == null){
            param.setSource(1);
        }
        // 创建一个结果map，初始化所有医生ID对应的值为false
        Map<Long, GiftSwitch> result = new HashMap<>(doctorIds.size());
        for (Long doctorId : doctorIds) {
            GiftSwitch giftSwitch = new GiftSwitch();
            giftSwitch.setDoctorId(doctorId);
            giftSwitch.setSwitchStatus(Boolean.FALSE);
            result.put(doctorId, giftSwitch);
        }

        // 获取医生徽章操作配置，如果为空则返回结果map（默认false）
        String doctorPennantOperateConfig = getPennantSwitch();
        if (StringUtil.isBlank(doctorPennantOperateConfig)) {
            log.info("PennantServiceImpl.getDoctorPennantVisibleStatusByDoctorIds，doctorPennantOperateConfig is null");
            return result;
        }

        // 解析JSON对象并获取配置开关
        JSONObject jsonObject = JsonUtil.parseObject(doctorPennantOperateConfig);
        if (PATIENT.equals(client)) {
            String blackSource = jsonObject.getString("blacklist_source");
            if (StringUtils.isNotBlank(blackSource)) {
                List<Integer> blacklist = JsonUtil.parseArray(blackSource, Integer.class);
                if (!blacklist.isEmpty() && blacklist.contains(param.getSource())) {
                    doctorIds = Collections.emptyList();
                }
            }
            String blackChannel = jsonObject.getString("blacklist_channel");
            if (StringUtils.isNotBlank(blackChannel)) {
                List<Integer> blacklist = JsonUtil.parseArray(blackChannel, Integer.class);
                if (!blacklist.isEmpty() && blacklist.contains(param.getChannel())) {
                    doctorIds = Collections.emptyList();
                }
            }
        }
        // 获取黑名单医生ID列表，将黑名单医生ID从doctorIds中移除
        String blacklist = jsonObject.getString("blacklist_doctorId");
        if (StringUtils.isNotBlank(blacklist)) {
            List<Long> blacklistedIds = JsonUtil.parseArray(blacklist, Long.class);
            List<Long> mutableList = new ArrayList<>(doctorIds);
            mutableList.removeAll(blacklistedIds);
            doctorIds = mutableList;
        }
        if (CollectionUtil.isEmpty(doctorIds)) {
            return result;
        }
        executeOtherSwitch(param, client, doctorIds, jsonObject, result);
        return result;
    }

    private void executeOtherSwitch(FloatingParam param, String client, List<Long> doctorIds, JSONObject jsonObject, Map<Long, GiftSwitch> result) {
        // 如果医生ID列表为空，则提前返回，不执行后续操作
        if (CollectionUtils.isEmpty(doctorIds)) {
            return;
        }
        // 从JSON对象中职业开关列表
        String listPatientPageEntry = jsonObject.getString(LIST_PENNANT_PATIENTPAGE_ENTRY);
        if (StringUtil.isBlank(listPatientPageEntry)) {
            return;
        }
        JSONObject listPatientPageEntryObject = StringUtil.isNotBlank(listPatientPageEntry) ? JsonUtil.parseObject(listPatientPageEntry) : null;

        // 获取医生数据DTO列表
        List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOS = getDoctorCombined(doctorIds, FrontConstant.JD_TENANT_TYPE);
        // 如果医生数据DTO列表为空，则提前返回，不执行后续操作
        if (CollectionUtils.isEmpty(nethpDoctorCombinedDTOS)) {
            return;
        }

        // 将医生数据DTO列表转换成医生ID与DTO对象的映射
        Map<Long, NethpDoctorCombinedDTO> nethpDoctorMap = nethpDoctorCombinedDTOS.stream()
                .collect(Collectors.toMap(NethpDoctorCombinedDTO::getDocId, Function.identity()));

        // 初始化医生级别与分数的映射
        Map<Long, Double> doctorLevelMap = getDoctorLevel(nethpDoctorCombinedDTOS).stream()
                .collect(Collectors.toMap(DoctorScoreInfoClientDTO::getDoctorId, DoctorScoreInfoClientDTO::getScore));
        //租户白名单
        String whiteTenant = jsonObject.getString("whitelist_tenant");
        List<String> whitelist = JsonUtil.parseArray(whiteTenant, String.class);
        // 遍历医生ID列表，对每个医生执行开关逻辑判断
        for (Long doctorId : doctorIds) {
            GiftSwitch giftSwitch = result.get(doctorId);
            NethpDoctorCombinedDTO nethpDoctor = nethpDoctorMap.get(doctorId);
            Double doctorLevel = doctorLevelMap.get(doctorId);
            // 如果医生信息存在且状态不为0，则进行开关逻辑判断
            if (nethpDoctor != null && nethpDoctor.getStatus() != null && nethpDoctor.getStatus() != 0) {

                if (!whitelist.isEmpty() && !whitelist.contains(nethpDoctor.getTenantId())) {
                    continue;
                }
                //判断职业对应页面开关是否为真
                if (MapUtils.isNotEmpty(listPatientPageEntryObject)) {
                    JSONObject jsonObject1 = listPatientPageEntryObject.getJSONObject("show_pennant_operate_config_patientPageEntry_" + nethpDoctor.getProfessionType());
                    checkPageEntry(param, doctorLevel, client, JsonUtil.toJSONString(jsonObject1), giftSwitch);

                }
            }
        }
    }

    private String getPennantSwitch() {
        String config = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "show_pennant_operate_config", "{}");
        Map<String, String> listPatientPageEntry = listpatientPageEntry();
        JSONObject jsonObject = null;
        if (StringUtil.isNotBlank(config)) {
            jsonObject = JsonUtil.parseObject(config);
            jsonObject.put(LIST_PENNANT_PATIENTPAGE_ENTRY, listPatientPageEntry);
        }
        return JsonUtil.toJSONString(jsonObject);
    }

    private Map<String, String> listpatientPageEntry() {
        Map<String, String> patientPageEntry = new HashMap<>();
        Map<String, String> fixConfig = duccUtil.getFixConfig(DuccResource.YUN_YING_CONFIG, "show_pennant_operate_config_patientPageEntry_");
        if (!fixConfig.isEmpty()) {
            patientPageEntry = fixConfig;
        }
        return patientPageEntry;
    }

    private String getPatientPageEntryConfig(Integer professionType) {
        String config = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "show_pennant_operate_config_patientPageEntry_" + professionType, "{}");

        return config;
    }

    @Override
    public JSONObject getPennantPriceLimit(Long skuId, FloatingParam param) {
        if (skuId == null || param == null || StringUtil.isAnyBlank(param.getUserPin(), param.getTenantId())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<PennantInfoDTO> pennantInfoDTOS = buidPennantList(param);
        PennantInfoDTO pennantInfoDTO = pennantInfoDTOS.stream().filter(p -> p.getPennantId().equals(skuId)).findFirst().orElse(null);
        if (pennantInfoDTO == null){
            pennantInfoDTO = pennantInfoDTOS.stream().filter(p -> Long.valueOf(p.getGiftId()).equals(skuId)).findFirst().orElse(null);
        }
        if (pennantInfoDTO != null) {
            String extInfo = pennantInfoDTO.getExtInfo();
            if (StringUtil.isNotBlank(extInfo)) {
                JSONObject jsonObject = JsonUtil.parseObject(extInfo);
//                if (!BooleanUtils.isTrue(jsonObject.getBoolean("customPrice"))) {
//                    jsonObject.clear();
//                    jsonObject.put("customPrice", true);
//                    jsonObject.put("minPrice", pennantInfoDTO.getCurrentPrice().doubleValue());
//                    jsonObject.put("maxPrice", pennantInfoDTO.getCurrentPrice().doubleValue());
//                }
                return jsonObject;
            }
        }
        return null;
    }

    @Override
    public GiftConfigDetailDTO getBaseGiftDetail(GiftDetailParamDTO giftDetailParamDTO) {
        log.info("PennantServiceImpl -> getBaseGiftDetail, giftParamDTO = {}", JsonUtil.toJSONString(giftDetailParamDTO));
        DonationRecordDto donationRecordDto = null;
        Long recordId = null;
        if (StringUtil.isNotBlank(giftDetailParamDTO.getRecordIdstr())) {
            try {
                recordId = Long.parseLong(giftDetailParamDTO.getRecordIdstr());
                donationRecordDto = donationRecordExportRpc.selectByRecordIdAndDoneePin(recordId, giftDetailParamDTO.getUserPin());
            } catch (Throwable e) {
            }
        }
        if (donationRecordDto == null) {
            // 旧方案兼容
            DiagInfoDTO diagInfo = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(giftDetailParamDTO.getDiagId(), giftDetailParamDTO.getUserPin());
            if (Objects.isNull(diagInfo)) {
                log.info("PennantServiceImpl -> getBaseGiftDetail, diagInfo is null");
                throw new BusinessException(BusinessErrorCode.SERVICE_CALL_ERROR);
            }
            if (diagInfo.getSkuId() == null || StringUtil.isBlank(diagInfo.getTenantType())) {
                log.info("PennantServiceImpl -> getBaseGiftDetail, diagInfo's skuId or tenantType is null");
                throw new BusinessException(BusinessErrorCode.SERVICE_CALL_ERROR);
            }
            donationRecordDto = donationRecordExportRpc.getNewestDonationByDoneePinOrderId(diagInfo.getDoctorPin(), diagInfo.getOrderId());
        }
        // 获取配置信息
        JSONObject giftInfoBySku = new JSONObject();
        if (donationRecordDto != null) {
            giftInfoBySku = this.getGiftInfoBySku(donationRecordDto.getGiftId());
//            if (MapUtils.isEmpty(giftInfoBySku)){
//                // todo 报警
//                return null;
//            }
        }
        GiftConfigDetailDTO giftConfigDetailDTO = giftInfoBySku.toJavaObject(GiftConfigDetailDTO.class);
        try {
            String extendInfo = donationRecordDto.getExtendInfo();
            // 3.组装返回数据
            // 3.1设置锦旗数据
            giftConfigDetailDTO.setDiagId(donationRecordDto.getDiagId());
            giftConfigDetailDTO.setGiftDesc(JsonUtil.parseObject(extendInfo).getString("donationText"));
            // 3.1设置医生信息
            DoctorInfoDetailClientDTO doctorInfo = null;
            Long doctorId = JsonUtil.parseObject(extendInfo).getLong("doctorId");
            DoctorDetailClientParam doctorParam = new DoctorDetailClientParam();
            doctorParam.setDoctorId(doctorId);
            doctorParam.setTenantId(donationRecordDto.getTenantId());
            doctorInfo = doctorInfoSearchExportClientRpc.queryDoctorInfoByDocId(doctorParam);
            if (Objects.nonNull(doctorInfo) && CollectionUtil.isNotEmpty(doctorInfo.getProfessionInfoList())) {
                giftConfigDetailDTO.setDoctorName(doctorInfo.getDoctorName());
                giftConfigDetailDTO.setProfessionType(doctorInfo.getProfessionInfoList().get(0).getProfessionType());
                giftConfigDetailDTO.setProfessionName(doctorInfo.getProfessionInfoList().get(0).getProfessionName());
            } else {
                giftConfigDetailDTO.setDoctorName(JsonUtil.parseObject(extendInfo).getString("doctorName"));
                giftConfigDetailDTO.setProfessionType(1);
                giftConfigDetailDTO.setProfessionName("医生");
            }
        } catch (Exception e) {
            log.error("PennantServiceImpl -> getBaseGiftDetail, queryDoctorInfoByDocId has error", e);
        }
        JSONObject styleConfig = giftInfoBySku.getJSONObject("styleConfig");
        // 处理患者文案
        if (Objects.equals(1, giftDetailParamDTO.getRole()) && MapUtils.isNotEmpty(styleConfig)) {
            JSONObject toPatient = styleConfig.getJSONObject("toPatient");
            String title = toPatient.getString("title");
            String subTitle = toPatient.getString("subTitle");
            if (donationRecordDto != null && Integer.valueOf(3).equals(donationRecordDto.getOperationalReviewStatus())) {
                title = toPatient.getString("titleNotPass");
            } else if (donationRecordDto != null && (Integer.valueOf(3).equals(donationRecordDto.getDonationStatus()) || Integer.valueOf(4).equals(donationRecordDto.getDonationStatus()))) {
                title = toPatient.getString("titleCancel");
            }
            giftConfigDetailDTO.setTitle(title);
            if (donationRecordDto != null && Integer.valueOf(1).equals(donationRecordDto.getDonationStatus()) && Integer.valueOf(1).equals(donationRecordDto.getOperationalReviewStatus())) {
                subTitle = toPatient.getString("subTitleRisk");
            } else if (donationRecordDto != null && (Integer.valueOf(3).equals(donationRecordDto.getDonationStatus()) || Integer.valueOf(4).equals(donationRecordDto.getDonationStatus()))) {
                subTitle = toPatient.getString("subTitleCancel");
            }
            if (StringUtil.isNotBlank(subTitle)) {
                String callName = Objects.equals(1, giftConfigDetailDTO.getProfessionType()) ? "医生" : "老师";
                String replace = subTitle.replace("${professionName}", callName);
                giftConfigDetailDTO.setSubTitle(replace);
            }
        } else if (Objects.equals(2, giftDetailParamDTO.getRole()) && MapUtils.isNotEmpty(styleConfig)) {
            JSONObject toDoctor = styleConfig.getJSONObject("toDoctor");
            String userName = Objects.equals(1, giftConfigDetailDTO.getProfessionType()) ? "患者" : "用户";
            String title = toDoctor.getString("title");
            giftConfigDetailDTO.setTitle(title.replace("${userName}", userName));

            giftConfigDetailDTO.setSubTitle(toDoctor.getString("subTitle"));
            String giftText = toDoctor.getString("giftText");
            giftConfigDetailDTO.setGiftText(giftText.replace("${regard}", String.valueOf(giftConfigDetailDTO.getRegard())));
            if (donationRecordDto != null && donationRecordDto.getGiftSettlementValue() != null) {
                giftConfigDetailDTO.setGiftText(giftText.replace("${regard}", donationRecordDto.getGiftSettlementValue().stripTrailingZeros().toPlainString()));
            }
        }

        return giftConfigDetailDTO;
    }

    @Override
    public GiftConfigDetailToPatientDTO getBaseGiftDetailToPatient(GiftDetailParamDTO giftDetailParamDTO) {
        GiftConfigDetailDTO baseGiftDetail = this.getBaseGiftDetail(giftDetailParamDTO);
        GiftConfigDetailToPatientDTO giftConfigDetailToPatientDTO = new GiftConfigDetailToPatientDTO();
        BeanUtil.copyProperties(baseGiftDetail, giftConfigDetailToPatientDTO);
        String s = Objects.equals(baseGiftDetail.getProfessionType(), 1) ? "医生" : "老师";
        giftConfigDetailToPatientDTO.setDoctorName(baseGiftDetail.getDoctorName() + s);
        giftConfigDetailToPatientDTO.setInscribe(Objects.equals(baseGiftDetail.getProfessionType(), 1) ? "患者 赠" : null);
        Map<String, Object> btn = buildBtn(giftDetailParamDTO);
        giftConfigDetailToPatientDTO.setBtn(btn);
        return giftConfigDetailToPatientDTO;
    }

    private Map<String, Object> buildBtn(GiftDetailParamDTO giftDetailParamDTO) {
        Map<String, Object> btn = Maps.newHashMap();
        //设置文案配置信息
        JSONObject configJson = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PENNANT_MESSAGE_CONFIG, ""));
        if (Objects.isNull(configJson)) {
            log.info("PennantServiceImpl -> buildBtn, configJson is null");
            return btn;
        }
        DiagInfoDTO diagInfo = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(giftDetailParamDTO.getDiagId(), giftDetailParamDTO.getUserPin());
        // 支付完成页面使用
        if (Objects.equals(1, giftDetailParamDTO.getRole())) {
            JSONObject jsonObject = configJson.getJSONObject(giftDetailParamDTO.getRole() + "");
            // 设置跳转链接
            String sid = StringUtil.isNotEmpty(diagInfo.getSid()) ? diagInfo.getSid() : diagInfo.getGid();
            String jumpUrl = String.format(jsonObject.getString("jumpUrl2"), diagInfo.getDoctorId());
            btn.put("btnText", jsonObject.getString("buttonName2"));
            btn.put("btnJumpUrl", jumpUrl);
            if (StringUtil.isNotBlank(sid)) {
                PatientRelationBaseDTO patientRelation = null;
                try {
                    patientRelation = imMessageExportRpc.getPatientRelationBysid(sid);
                } catch (Exception e) {
                }
                if (patientRelation != null && patientRelation.getRelationId() != null) {
                    jumpUrl = String.format(jsonObject.getString("jumpUrl"), patientRelation.getRelationId(), diagInfo.getDiagType());
                    btn.put("btnText", jsonObject.getString("buttonName"));
                    btn.put("btnJumpUrl", jumpUrl);
                }
            }
        }
        // 医生app锦旗卡片点击跳转页面使用
        else if (Objects.equals(2, giftDetailParamDTO.getRole())) {
            JSONObject jsonObject = configJson.getJSONObject(giftDetailParamDTO.getRole() + "");
            // 设置底部二维码
            DoctorQrCodeClientParam doctorQrCodeClientParam = new DoctorQrCodeClientParam();
            doctorQrCodeClientParam.setPin(diagInfo.getDoctorPin());
            doctorQrCodeClientParam.setTenantId(diagInfo.getTenantType());
            DoctorQrCodeClientDTO doctorQrCodeClientDTO = doctorSearchRpc.queryDoctorQrCode(doctorQrCodeClientParam);
            if (doctorQrCodeClientDTO != null && CollectionUtil.isNotEmpty(doctorQrCodeClientDTO.getQrCodeClientDTOList())) {
                for (QrCodeClientDTO item : doctorQrCodeClientDTO.getQrCodeClientDTOList()) {
                    if (Objects.equals(10, item.getCodeType())) {
                        btn.put("qrCode", item.getCodeUrl());
                        break;
                    }
                }
            }
        }
        return btn;
    }

    @Override
    public List<GiftConfigDetailDTO> getBaseGiftDetailList(GiftDetailListParamDTO giftDetailListParamDTO) {
        Map<String, JSONObject> giftInfoBySkuIds = this.getGuftInfoBySkuIds(giftDetailListParamDTO.getSkuIds());
        if (MapUtils.isEmpty(giftInfoBySkuIds)) {
            return null;
        }
        List<Long> skuIds = giftDetailListParamDTO.getSkuIds();
        List<GiftConfigDetailDTO> list = Lists.newArrayList();
        for (Long skuId : skuIds) {
            if (giftInfoBySkuIds.containsKey(String.valueOf(skuId))) {
                JSONObject jsonObject = giftInfoBySkuIds.get(String.valueOf(skuId));
                GiftConfigDetailDTO giftConfigDetailDTO = jsonObject.toJavaObject(GiftConfigDetailDTO.class);
                list.add(giftConfigDetailDTO);
            }
        }
        return list;
    }

    private static boolean checkPageEntry(FloatingParam param, Double doctorLevel, String client, String inputJson, GiftSwitch giftSwitch) {
        // 检查输入的 JSON 是否为空
        if (StringUtil.isBlank(inputJson) || giftSwitch == null) {
            return false;
        }

        // 解析输入的 JSON 对象
        JSONObject jsonObject = JsonUtil.parseObject(inputJson);
        String page = (param == null || StringUtil.isBlank(param.getPage())) ? DEFAULT_KEY : param.getPage();
        Boolean patient_switch = jsonObject.getBoolean("patient_switch");
        Boolean doctor_switch = jsonObject.getBoolean("doctor_switch");
        if (client.equals(DOCTOR)) {
            //直接返回医生端开关状态
            giftSwitch.setSwitchStatus(BooleanUtils.isTrue(doctor_switch));
            String firstLineSilkBannerGiftIdList = jsonObject.getString("firstLineSilkBannerGiftIdList");
            String secondLineSilkBannerGiftIdList = jsonObject.getString("secondLineSilkBannerGiftIdList");
            giftSwitch.setFirstLineSilkBannerGiftIdList(JsonUtil.parseArray(firstLineSilkBannerGiftIdList,Long.class));
            giftSwitch.setSecondLineSilkBannerGiftIdList(JsonUtil.parseArray(secondLineSilkBannerGiftIdList,Long.class));
            return BooleanUtils.isTrue(doctor_switch);
        }
        if (client.equals(PATIENT)) {
            String levelSwitch = jsonObject.getString("levelSwitch_doctorLevel");
            JSONObject levelSwitchObject = StringUtil.isNotBlank(levelSwitch) ? JsonUtil.parseObject(levelSwitch) : null;
            Boolean levelSwitchValue = false;
            Boolean pageSwitchValue = false;
            Boolean timePeriodSwitchValue = false;
            if (MapUtils.isNotEmpty(levelSwitchObject)) {
                levelSwitchValue = doctorLevel != null && levelSwitchObject.containsKey(String.valueOf(doctorLevel.intValue())) && levelSwitchObject.getBoolean(String.valueOf(doctorLevel.intValue()));
            }
            // 检查该页数据不为空，且有开关字段和时间字段
            String patientPageEntry = jsonObject.getString(PENNANT_PATIENTPAGE_ENTRY);
            Long timePeriodPageId = null;
            JSONObject dataJsonObject = null;
            if (StringUtil.isNotBlank(patientPageEntry)) {
                JSONObject jsonObject1 = JsonUtil.parseObject(patientPageEntry);
                String pageData = jsonObject1.getString(page);
                if (StringUtil.isNotBlank(pageData)) {
                    // 解析默认数据的 JSON 对象
                    dataJsonObject = JsonUtil.parseObject(pageData);
                    pageSwitchValue = dataJsonObject.getBoolean("switch");
                    JSONArray listTimePeriodPageId = dataJsonObject.getJSONArray("listTimePeriodPageId");
                    timePeriodPageId = getTimePeriodPageId(listTimePeriodPageId);
                    if (timePeriodPageId != null) {
                        timePeriodSwitchValue = true;
                    }
                }
            }
            boolean switchStatus = patient_switch && levelSwitchValue && pageSwitchValue && timePeriodSwitchValue;
            giftSwitch.setSwitchStatus(switchStatus);
            if (BooleanUtils.isTrue(patient_switch) && MapUtils.isNotEmpty(dataJsonObject)) {
                giftSwitch.setPageId(timePeriodPageId);
                giftSwitch.setButtonName(dataJsonObject.getString("buttonName"));
                giftSwitch.setButtonLimitNum(dataJsonObject.getInteger("buttonLimitNum"));
                giftSwitch.setBubbleText(dataJsonObject.getString("bubbleText"));
                giftSwitch.setBubbleTextShort(dataJsonObject.getString("bubbleTextShort"));
                String notAllowedDiagBusinessScene = dataJsonObject.getString("notAllowedDiagBusinessScene");
                if (StringUtil.isNotBlank(notAllowedDiagBusinessScene)) {
                    List<Integer> notAllowedDiagBusinessSceneSet = JsonUtil.parseObject(notAllowedDiagBusinessScene, new TypeReference<List<Integer>>() {
                    });
                    giftSwitch.setNotAllowedDiagBusinessScene(notAllowedDiagBusinessSceneSet);
                }
            }
            log.info("PennantServiceImpl.checkPageEntry,患者端开关={},等级开关={},页面开关={},关联落地页开关={}", patient_switch, levelSwitchValue, pageSwitchValue, timePeriodSwitchValue);
            return switchStatus;
        }
        giftSwitch.setSwitchStatus(false);
        return false;
    }

    private static Long getTimePeriodPageId(JSONArray listTimePeriodPageId) {
        if (CollectionUtil.isEmpty(listTimePeriodPageId)) {
            return null;
        }
        Long pageId = null;
        for (Object o : listTimePeriodPageId) {
            if (Objects.isNull(o)) {
                continue;
            }
            JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(o));
            if (jsonObject.containsKey("effectiveTimePeriod")) {
                // 获取时间段数组
                JSONArray timePeriodArray = jsonObject.getJSONArray("effectiveTimePeriod");
                if (timePeriodArray != null && timePeriodArray.size() >= 2) {
                    LocalDateTime startTime = TimeUtil.parseCustom(timePeriodArray.getString(0), TimeUtil.DEFAULT_PATTERN);
                    LocalDateTime endTime = TimeUtil.parseCustom(timePeriodArray.getString(1), TimeUtil.DEFAULT_PATTERN);
                    if (startTime != null && endTime != null) {
                        // 检查当前时间是否在时间段内
                        boolean isWithinTimePeriod = startTime.isBefore(LocalDateTime.now()) && LocalDateTime.now().isBefore(endTime);
                        if (isWithinTimePeriod && jsonObject.containsKey("pageId")) {
                            String string = jsonObject.getString("pageId");
                            return Long.valueOf(string);
                        }
                    }
                } else {
                    String string = jsonObject.getString("pageId");
                    pageId = Long.valueOf(string);
                }
            } else {
                String string = jsonObject.getString("pageId");
                pageId = Long.valueOf(string);
            }
        }
        return pageId;
    }

    /**
     * @param doctorIds
     * @param jdTenantType
     * @return
     */
    private List<NethpDoctorCombinedDTO> getDoctorCombined(List<Long> doctorIds, String jdTenantType) {
        List<NethpDoctorCombinedDTO> list = new ArrayList<>();
        if (doctorIds.isEmpty()) {
            return list;
        }
        // 创建doctorId的HashSet集合
        Set<Long> doctorIdSet = new HashSet<>(doctorIds);
        List<Set<Long>> sets = chunkSet(doctorIdSet, 10);
        for (Set<Long> set : sets) {
            // 创建DoctorBatchClientParam对象
            DoctorBatchClientParam param = new DoctorBatchClientParam();
            // 设置DoctorBatchClientParam对象的doctorIdSet和tenantId属性
            param.setDoctorIdSet(set);
            param.setTenantId(FrontConstant.JD_TENANT_TYPE);
            // 从缓存中查询医生列表
            List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOS = doctorSearchRpc.queryDoctorListFromCache(param);
            // 如果查询出医生信息不为空，则添加到结果列表中
            if (nethpDoctorCombinedDTOS != null && !nethpDoctorCombinedDTOS.isEmpty()) {
                list.addAll(nethpDoctorCombinedDTOS);
            }
        }
        return list;
    }

    /**
     * 获取医生等级信息
     *
     * @param doctorBaseInfo 医生基本信息列表
     * @return 医生等级信息列表
     */
    private List<DoctorScoreInfoClientDTO> getDoctorLevel(List<NethpDoctorCombinedDTO> doctorBaseInfo) {
        List<DoctorScoreInfoClientDTO> list = new ArrayList<>();

        // 将医生基本信息按租户ID分组，并提取医生ID列表
        Map<String, Set<Long>> map = doctorBaseInfo.stream()
                .collect(Collectors.groupingBy(NethpDoctorCombinedDTO::getTenantId,
                        Collectors.mapping(NethpDoctorCombinedDTO::getDocId, Collectors.toSet())));

        // 如果分组后的map不为空
        if (!map.isEmpty()) {
            // 遍历分组后的map
            for (Map.Entry<String, Set<Long>> entry : map.entrySet()) {
                // 构造查询参数对象
                List<Set<Long>> sets = chunkSet(entry.getValue(), 10);
                if (sets.isEmpty()) {
                    continue;
                }
                for (Set<Long> set : sets) {
                    DoctorSortScoreQueryClientParam param = new DoctorSortScoreQueryClientParam();
                    param.setDoctorIdSet(set);
                    param.setScoreType(21);
                    param.setTenantId(entry.getKey());
                    // 根据医生ID列表查询医生评分信息
                    List<DoctorScoreInfoClientDTO> doctorScoreInfos = doctorInfoSearchExportClientServiceRpc.queryDoctorScoreByDocIdList(param);
                    // 如果查询出医生评分信息不为空，则添加到结果列表中
                    if (doctorScoreInfos != null && !doctorScoreInfos.isEmpty()) {
                        list.addAll(doctorScoreInfos);
                    }
                }

            }
        }
        return list;
    }

    public List<Set<Long>> chunkSet(Set<Long> inputSet, int chunkSize) {
        if (inputSet == null || inputSet.isEmpty()) {
            return Collections.emptyList();
        }

        List<Set<Long>> chunkedSets = new ArrayList<>();
        List<Long> inputList = new ArrayList<>(inputSet);
        for (int i = 0; i < inputList.size(); i += chunkSize) {
            int endIndex = Math.min(i + chunkSize, inputList.size());
            chunkedSets.add(new HashSet<>(inputList.subList(i, endIndex)));
        }
        return chunkedSets;
    }

}