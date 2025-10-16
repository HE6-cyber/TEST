package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.enums.WordTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.NonDoctorDiag;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.QuickDiagUserBeneficial;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderCountService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 极速问诊楼层
 *
 * @author dupenglun
 * @date 2021-07-02 14:35
 */
@Service("JGWNonDoctorDiagNew")
public class JGWNonDoctorDiagNewFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private OrderCountService orderCountService;

    @Resource
    private FloorElementRpc floorElementRpc;

    /**
     * plus权益Provider
     */
    private static final Integer JD_PLUS_BENEFICIAL_PROVIDER = 16;

    /**
     * 配置位置  医生
     */
    private static final int CONFIG_LOCATION_DOCTOR = 1;

    /**
     * 配置位置  非医
     */
    private static final int CONFIG_LOCATION_NON_DOCTOR = 2;

    /**
     * 配置位置  医生非医二合一
     */
    private static final int CONFIG_LOCATION_ALL = 3;

    /**
     * 配置类型  关键词
     */
    private static final int CONFIG_TYPE_QUERY = 4;

    private static final int NON_DOCTOR_PRICE_FREE = 1;


    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.JGWNonDoctorDiagNewFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("word") == null) {
            logger.info("JGWNonDoctorDiagNewFloorElementService-->getElement param is null");
            return null;
        }
        Integer wordType = null;
        if (map.get("wordType") != null) {
            wordType = Integer.parseInt(map.get("wordType").toString());
        }
        Integer wordSubType = null;
        if (map.get("wordSubType") != null) {
            wordSubType = Integer.parseInt(map.get("wordSubType").toString());
        }
        WordTypeEnum wordTypeEnum = WordTypeEnum.valueOfByWordTypeAndWordSubType(wordType, wordSubType);
        String keyword = map.get("word").toString();
        //查询疾病词对应疾病信息
        NonDoctorDiag nonDoctorDiag = new NonDoctorDiag();
        String nonDoctorFloorConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.NEW_NON_DOCTOR_FLOOR_CONFIG, "");
        if(StringUtils.isNotBlank(nonDoctorFloorConfig)) {
            JSONObject nonDoctorFllorConfigJSONObject = JSON.parseObject(nonDoctorFloorConfig);
            nonDoctorDiag = nonDoctorFllorConfigJSONObject.getObject(wordTypeEnum.toString(), NonDoctorDiag.class);
            if(nonDoctorDiag == null) {
                logger.info("JGWNonDoctorDiagNewFloorElementService-->getElement nonDoctorDiag is not has config wordTypeEnum={}",wordTypeEnum.toString());
                return null;
            }
        }
        logger.info("JGWNonDoctorDiagNewFloorElementService-->getElement nonDoctorDiag={}",JSON.toJSONString(nonDoctorDiag));
        // 健康建议相关数据处理  替换文案中的占位符 并设置高亮字符
        nonDoctorDiag.setServiceSuggestionHighlightWord(keyword);

        // 处理默认的健康建议 如果非医配置了 进行覆盖
        List<String> serviceSuggestions = nonDoctorDiag.getServiceSuggestions();
        if(!CollectionUtils.isEmpty(serviceSuggestions)) {
            for (int i = 0; i < serviceSuggestions.size(); i++) {
                String serviceSuggestion = serviceSuggestions.get(i);
                serviceSuggestions.set(i,serviceSuggestion.replaceAll("\\{keyword}", keyword));
            }
        }

        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setMaterial(keyword);
        adviceParamDTO.setConfigType(CONFIG_TYPE_QUERY);
        adviceParamDTO.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        // TODO 后续如果扩展业务,使用此接口请联系张雅锋,否则会有未知风险
        AdviceAssociateDTO adviceAssociateDTO = floorElementRpc.queryByMaterial(adviceParamDTO);
        // 如果有词信息 且 非医
        logger.info("JGWNonDoctorDiagNewFloorElementService-->getElement adviceAssociateDTO={}",JSON.toJSONString(adviceAssociateDTO));

        // 默认使用我们的位置配置  医生  非医 二合一
        Integer configLocation = nonDoctorDiag.getConfigLocation();

        // 如果能取到非医的配置 根据医生和非医生进行处理
        if(adviceAssociateDTO != null) {
            // 配置位置 如果非医有值 对默认值进行覆盖
            if(adviceAssociateDTO.getConfigLocation() != null) {
                configLocation = adviceAssociateDTO.getConfigLocation();
                nonDoctorDiag.setConfigLocation(configLocation);
            }
            if(configLocation != null && configLocation.intValue() == CONFIG_LOCATION_DOCTOR) {
                // 医生
                handleDoctor(keyword,nonDoctorDiag,adviceAssociateDTO);
                logger.info("JGWNonDoctorDiagNewFloorElementService-->getElement 医生处理 nonDoctorDiag={}",JSON.toJSONString(nonDoctorDiag));
            } else  if(configLocation != null && configLocation.intValue() == CONFIG_LOCATION_NON_DOCTOR) {
                // 非医
                handleNonDoctor(keyword,nonDoctorDiag,adviceAssociateDTO);
                logger.info("JGWNonDoctorDiagNewFloorElementService-->getElement 非医处理 nonDoctorDiag={}",JSON.toJSONString(nonDoctorDiag));
            } else if(configLocation != null && configLocation.intValue() == CONFIG_LOCATION_ALL) {
                // 医生+非医 二合一
                handleDoctor(keyword,nonDoctorDiag,adviceAssociateDTO);
                handleNonDoctor(keyword,nonDoctorDiag,adviceAssociateDTO);
                logger.info("JGWNonDoctorDiagNewFloorElementService-->getElement 二合一处理 nonDoctorDiag={}",JSON.toJSONString(nonDoctorDiag));
            }
        } else {
            // 如果非医没有配置 开始执行默认逻辑处理
            if(StringUtil.isNotBlank(nonDoctorDiag.getDefaultNonDoctorJumpUrl())) {
                nonDoctorDiag.setNonDoctorJumpUrl(nonDoctorDiag.getDefaultNonDoctorJumpUrl());
            }
        }
        // 如果是医生  把非医清理掉
        if(configLocation != null && configLocation.intValue() == CONFIG_LOCATION_DOCTOR) {
            cleanNonDoctor(nonDoctorDiag);
        }

        // 如果是非医  把医生清理掉
        if(configLocation != null && configLocation.intValue() == CONFIG_LOCATION_NON_DOCTOR) {
            cleanDoctor(nonDoctorDiag);
        }

        // 如果非医免费 将实际价格清除
        if(nonDoctorDiag.getNonDoctorDiagFree() != null && nonDoctorDiag.getNonDoctorDiagFree().equals(NON_DOCTOR_PRICE_FREE)) {
            nonDoctorDiag.setNonDoctorDiagRealPrice("0.00");
        }


        QuickDiagUserBeneficial quickDiagUserBeneficial = queryQuickDiagUserBeneficial(map.get("pin") != null ? map.get("pin").toString() : null);
        nonDoctorDiag.setQuickDiagUserBeneficial(quickDiagUserBeneficial);
        return nonDoctorDiag;
    }

    /**
     * 处理楼层 医生相关部分
     * @param keyword
     * @param nonDoctorDiag
     * @param adviceAssociateDTO
     */
    private void handleDoctor(String keyword,NonDoctorDiag nonDoctorDiag,AdviceAssociateDTO adviceAssociateDTO){
        List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
        if(!CollectionUtils.isEmpty(cardList)) {
            AdviceCardDTO adviceCardDTO = cardList.stream().filter(item -> item.getCardType() != null && item.getCardType().intValue() == 1).findFirst().orElse(null);
            if(adviceCardDTO != null) {
                if(StringUtil.isNotBlank(adviceCardDTO.getTitle())){
                    nonDoctorDiag.setDoctorDiagTitle(adviceCardDTO.getTitle());
                }
                if(StringUtil.isNotBlank(adviceCardDTO.getSubTitle())){
                    nonDoctorDiag.setDoctorDiagSubTitle(adviceCardDTO.getSubTitle());
                }
                if(StringUtil.isNotBlank(adviceCardDTO.getSubTitle2())){
                    nonDoctorDiag.setDoctorDiagSubTitle2(adviceCardDTO.getSubTitle2());
                }
            }
        }

    }
    private void cleanDoctor(NonDoctorDiag nonDoctorDiag){
        nonDoctorDiag.setDoctorDiagTitle(null);
        nonDoctorDiag.setDoctorDiagSubTitle(null);
        nonDoctorDiag.setDoctorDiagSubTitle2(null);
        nonDoctorDiag.setDoctorDiagPlusFlag(null);
        nonDoctorDiag.setDoctorDiagRxFlag(null);
        nonDoctorDiag.setDoctorDiagRealPrice(null);
        nonDoctorDiag.setDoctorDiagOriginalPrice(null);
        nonDoctorDiag.setDoctorDiagJumpUrl(null);
    }
    private void cleanNonDoctor(NonDoctorDiag nonDoctorDiag){
        nonDoctorDiag.setNonDoctorDiagTitle(null);
        nonDoctorDiag.setNonDoctorDiagSubTitle(null);
        nonDoctorDiag.setNonDoctorDiagSubTitle2(null);
        nonDoctorDiag.setNonDoctorDiagRealPrice(null);
        nonDoctorDiag.setNonDoctorDiagOriginalPrice(null);
        nonDoctorDiag.setNonDoctorJumpUrl(null);
        nonDoctorDiag.setServiceSuggestions(null);
        nonDoctorDiag.setNonDoctorDiagFree(null);
    }

    /**
     * 处理楼层非医部分
     * @param keyword
     * @param nonDoctorDiag
     * @param adviceAssociateDTO
     */
    private void handleNonDoctor(String keyword,NonDoctorDiag nonDoctorDiag,AdviceAssociateDTO adviceAssociateDTO){

        // 处理非医卡片信息 包含标题 副标题等
        List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
        if(!CollectionUtils.isEmpty(cardList)) {
            // 查询非医卡片
            AdviceCardDTO adviceCardDTO = cardList.stream().filter(item -> item.getCardType() != null && item.getCardType().intValue() == 2).findFirst().orElse(null);
            // 处理非医卡片的 标题 副标题等信息
            if(adviceCardDTO != null) {
                if(StringUtil.isNotBlank(adviceCardDTO.getTitle())){
                    nonDoctorDiag.setNonDoctorDiagTitle(adviceCardDTO.getTitle());
                }
                if(StringUtil.isNotBlank(adviceCardDTO.getSubTitle())){
                    nonDoctorDiag.setNonDoctorDiagSubTitle(adviceCardDTO.getSubTitle());
                }
                if(StringUtil.isNotBlank(adviceCardDTO.getSubTitle2())){
                    nonDoctorDiag.setNonDoctorDiagSubTitle2(adviceCardDTO.getSubTitle2());
                }
            }
        }

        // 处理跳转地址 主要是将关键词和configId替换到url中
        if(StringUtil.isNotBlank(nonDoctorDiag.getNonDoctorJumpUrl()) && adviceAssociateDTO.getConfigId() != null) {
            String nonDoctorJumpUrl =  nonDoctorDiag.getNonDoctorJumpUrl();
            nonDoctorJumpUrl = nonDoctorJumpUrl.replaceAll("\\{keyword}",keyword);
            nonDoctorJumpUrl = nonDoctorJumpUrl.replaceAll("\\{configId}", String.valueOf(adviceAssociateDTO.getConfigId()));
            nonDoctorDiag.setNonDoctorJumpUrl(nonDoctorJumpUrl);
        } else if(StringUtil.isNotBlank(nonDoctorDiag.getDefaultNonDoctorJumpUrl())){
            // 如果没有返回configId 同时配置了默认跳转地址 那么需要用默认兜底跳转链接地址
            nonDoctorDiag.setNonDoctorJumpUrl(nonDoctorDiag.getDefaultNonDoctorJumpUrl());
        }
        // 开始处理服务建议
        List<AdviceMaterialDTO> materialList = adviceAssociateDTO.getMaterialList();
        if(!CollectionUtils.isEmpty(materialList)) {
            List<String> relativeMaterials = materialList.stream().map(AdviceMaterialDTO::getRelativeMaterial).map(item->item.replaceAll("\\{#word#}",keyword)).collect(Collectors.toList());
            List<String> serviceSuggestions = relativeMaterials;
            if(relativeMaterials.size()>4) {
                serviceSuggestions = relativeMaterials.subList(0, 4);
            }
            nonDoctorDiag.setServiceSuggestions(serviceSuggestions);
            nonDoctorDiag.setServiceSuggestionHighlightWord(keyword);
        }
        // 支付类型  0 免费  1 收费
        if(adviceAssociateDTO.getPayType() != null && adviceAssociateDTO.getPayType().intValue() == 0) {
            // 如果免费 转为老逻辑 1 免费  0 付费
            nonDoctorDiag.setNonDoctorDiagFree(1);
            nonDoctorDiag.setNonDoctorDiagRealPrice("0.00");
        } else if(adviceAssociateDTO.getPayType() != null && adviceAssociateDTO.getPayType().intValue() == 1) {
            //  如果 收费 转为老逻辑 1免费 0 付费
            nonDoctorDiag.setNonDoctorDiagFree(0);
            //  接口无法查询价格 暂时使用ducc配置 已经与业务同步 修改价格钱需要调整配置
           /* if(adviceAssociateDTO.getServiceSku() != null) {
                //
                SearchParam searchParam = new SearchParam();
                List<Long> skuIds = new ArrayList<>();
                skuIds.add(adviceAssociateDTO.getServiceSku());
                searchParam.setSkuList(skuIds);
                Pagination<ProductInfoDTO> productInfoDTOPagination = floorElementRpc.searchProductByMainSite(searchParam);
                if(productInfoDTOPagination != null && !CollectionUtils.isEmpty(productInfoDTOPagination.getData())) {
                    String skuPrice = productInfoDTOPagination.getData().stream().filter(item -> adviceAssociateDTO.getServiceSku().equals(item.getSkuId())).map(ProductInfoDTO::getSkuPrice).map(item->item.setScale(2, RoundingMode.DOWN).toPlainString()).findFirst().orElse(null);
                    nonDoctorDiag.setNonDoctorDiagRealPrice(skuPrice);
                }
            }*/
        }


    }
    /**
     * 查询极速问诊用户权益
     * @param userPin
     * @return
     */
    private QuickDiagUserBeneficial queryQuickDiagUserBeneficial(String userPin){
        QuickDiagUserBeneficial quickDiagUserBeneficial = new QuickDiagUserBeneficial();
        quickDiagUserBeneficial.setResidueCount(0);
        quickDiagUserBeneficial.setTotalCount(0);
        if (StringUtils.isBlank(userPin)) {
            logger.info("QuickDiagFloorElementService-->getElement param is null");
            return quickDiagUserBeneficial;
        }
        quickDiagUserBeneficial.setFastDiagCount(orderCountService.getBeforeDayFastDiagCount());
        //获取极速问诊icon配置信息
        String quickDiagIcon = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JGW_QUICK_DIAG_ICON_CONFIG);
        if (StringUtil.isBlank(quickDiagIcon)) {
            logger.info("QuickDiagFloorElementService-->getElement quickDiagIcon is null");
            return quickDiagUserBeneficial;
        }
        JSONObject quickDiagIconJson = JsonUtil.parseObject(quickDiagIcon);

        try {
            List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(userPin);
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            if(Objects.nonNull(userBeneficialDTO)){
                quickDiagUserBeneficial.setTotalCount(userBeneficialDTO.getTotalCount());
                quickDiagUserBeneficial.setResidueCount(userBeneficialDTO.getResidueCount());
                quickDiagUserBeneficial.setBeneficialProvider(userBeneficialDTO.getBeneficialProvider());
                quickDiagUserBeneficial.setIconUrl(quickDiagIconJson.getString(JD_PLUS_BENEFICIAL_PROVIDER.toString()));
            }
        } catch (Exception e) {
            logger.error("QuickDiagFloorElementService--> query plusBeneficials is error",e);
        }
        logger.info("QuickDiagFloorElementService-->getElement quickDiagUserBeneficial:{}", quickDiagUserBeneficial.toString());
        return quickDiagUserBeneficial;
    }

    /**
     * 校验plus用户权益是否有效
     *
     * @param userBeneficialDTO 权益信息
     * @return
     */
    private Boolean validatePlusUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if (userBeneficialDTO == null) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDTO.getEffectiveDate())
                    && now.before(userBeneficialDTO.getExpiryDate())
                    && (userBeneficialDTO.getResidueCount() > 0 || Integer.valueOf(-1).equals(userBeneficialDTO.getResidueCount()))) {
                return true;
            }
        } catch (Throwable t) {
            logger.error("QuickDiagFloorElementService--> validatePlusUserBeneficial is error", t);
        }

        return false;
    }

    public static void main(String[] args) {
        Map<String,NonDoctorDiag> map = new HashMap<>();

        // 消费医疗
        NonDoctorDiag nonDoctorDiag = new NonDoctorDiag();
        nonDoctorDiag.setDoctorDiagTitle("秒问京医");
        nonDoctorDiag.setDoctorDiagSubTitle("京东医生实时解答，为您提供专业诊断及治疗建议");
        nonDoctorDiag.setDoctorDiagRxFlag(1);
        nonDoctorDiag.setDoctorDiagPlusFlag(1);
        nonDoctorDiag.setDoctorDiagRealPrice("19.90");
        nonDoctorDiag.setNonDoctorDiagRealPrice("9.90");
        List<String> serviceSuggestions = new ArrayList<>();
        serviceSuggestions.add("{keyword}的功效和作用");
        serviceSuggestions.add("{keyword}避坑指导");
        serviceSuggestions.add("{keyword}如何选择{}服务");
        serviceSuggestions.add("{keyword}是否有副作用");
        nonDoctorDiag.setServiceSuggestions(serviceSuggestions);
        nonDoctorDiag.setDoctorDiagJumpUrl("https://m.healthjd.com/s/preInquiry?drugskuId=100035302592&noClear=true&quickAnswer=true&sourceId=1&hy_enrty=TopKingkong_NotDoc");
        map.put(WordTypeEnum.CONSUMER_MEDICINE.toString(),nonDoctorDiag);

        // 宠物医院
        nonDoctorDiag = new NonDoctorDiag();
        nonDoctorDiag.setNonDoctorDiagOriginalPrice("3.99");
        nonDoctorDiag.setNonDoctorDiagRealPrice("0.00");
        serviceSuggestions = new ArrayList<>();
        serviceSuggestions.add("{keyword}的专业介绍");
        serviceSuggestions.add("{keyword}的喂养建议");
        serviceSuggestions.add("最适合{keyword}产品");
        serviceSuggestions.add("{keyword}与爱宠健康");

        nonDoctorDiag.setServiceSuggestions(serviceSuggestions);
        nonDoctorDiag.setDoctorDiagJumpUrl("https://hospital.healthjd.com/pethospital/inquiry/im?drugskuId=&hy_enrty=TopKingkong_NotDoc");
        map.put(WordTypeEnum.PET.toString(),nonDoctorDiag);


        // 医疗器械
        nonDoctorDiag = new NonDoctorDiag();
        nonDoctorDiag.setDoctorDiagTitle("秒问京医");
        nonDoctorDiag.setDoctorDiagSubTitle("京东医生实时解答，为您提供专业诊断及治疗建议");
        nonDoctorDiag.setDoctorDiagRxFlag(1);
        nonDoctorDiag.setDoctorDiagPlusFlag(1);
        nonDoctorDiag.setNonDoctorDiagOriginalPrice("5.00");
        nonDoctorDiag.setNonDoctorDiagRealPrice("0.00");
        serviceSuggestions = new ArrayList<>();
        serviceSuggestions.add("{keyword}有哪些作用");
        serviceSuggestions.add("{keyword}适合我吗");
        serviceSuggestions.add("哪种{keyword}最适合我");
        serviceSuggestions.add("{keyword}使用注意事项");

        nonDoctorDiag.setServiceSuggestions(serviceSuggestions);
        nonDoctorDiag.setDoctorDiagJumpUrl("https://m.healthjd.com/s/preInquiryNew?professionIds=12&pageFrom=JD_Search_Content&hy_enrty=TopKingkong_NotDoc");
        map.put(WordTypeEnum.INSTRUMENTS.toString(),nonDoctorDiag);


        // 营养
        nonDoctorDiag = new NonDoctorDiag();
        nonDoctorDiag.setDoctorDiagTitle("秒问京医");
        nonDoctorDiag.setDoctorDiagSubTitle("京东医生实时解答，为您提供专业诊断及治疗建议");
        nonDoctorDiag.setDoctorDiagRxFlag(1);
        nonDoctorDiag.setDoctorDiagPlusFlag(1);
        nonDoctorDiag.setDoctorDiagRealPrice("19.90");
        nonDoctorDiag.setNonDoctorDiagOriginalPrice("5.00");
        nonDoctorDiag.setNonDoctorDiagRealPrice("0.00");
        serviceSuggestions = new ArrayList<>();
        serviceSuggestions.add("{keyword}有哪些作用");
        serviceSuggestions.add("{keyword}适合我吗");
        serviceSuggestions.add("哪种{keyword}最适合我");
        serviceSuggestions.add("如何服用{keyword}");

        nonDoctorDiag.setServiceSuggestions(serviceSuggestions);
        nonDoctorDiag.setDoctorDiagJumpUrl("https://m.healthjd.com/s/preInquiry?drugskuId=100026863430&noClear=true&quickAnswer=true&sourceId=1&hy_enrty=TopKingkong_NotDoc");
        map.put(WordTypeEnum.NUTRITION.toString(),nonDoctorDiag);

        // 保健
        nonDoctorDiag = new NonDoctorDiag();
        nonDoctorDiag.setDoctorDiagTitle("秒问京医");
        nonDoctorDiag.setDoctorDiagSubTitle("京东医生实时解答，为您提供专业诊断及治疗建议");
        nonDoctorDiag.setDoctorDiagRxFlag(1);
        nonDoctorDiag.setDoctorDiagPlusFlag(1);
        nonDoctorDiag.setDoctorDiagRealPrice("19.90");
        nonDoctorDiag.setNonDoctorDiagOriginalPrice("5.00");
        nonDoctorDiag.setNonDoctorDiagRealPrice("0.00");
        serviceSuggestions = new ArrayList<>();
        serviceSuggestions.add("{keyword}有哪些作用");
        serviceSuggestions.add("{keyword}适合我吗");
        serviceSuggestions.add("哪种{keyword}最适合我");
        serviceSuggestions.add("如何服用{keyword}");

        nonDoctorDiag.setServiceSuggestions(serviceSuggestions);
        nonDoctorDiag.setDoctorDiagJumpUrl("https://m.healthjd.com/s/preInquiryNew?saveSession=true&hy_enrty=TopKingkong_NotDoc");
        map.put(WordTypeEnum.HEALTHCARE.toString(),nonDoctorDiag);


        // 滋补
        nonDoctorDiag = new NonDoctorDiag();
        nonDoctorDiag.setDoctorDiagTitle("秒问京医");
        nonDoctorDiag.setDoctorDiagSubTitle("京东医生实时解答，为您提供专业诊断及治疗建议");
        nonDoctorDiag.setDoctorDiagRxFlag(1);
        nonDoctorDiag.setDoctorDiagPlusFlag(1);
        nonDoctorDiag.setDoctorDiagRealPrice("19.90");
        nonDoctorDiag.setNonDoctorDiagOriginalPrice("9.90");
        nonDoctorDiag.setNonDoctorDiagRealPrice("0.00");
        serviceSuggestions = new ArrayList<>();
        serviceSuggestions.add("{keyword}有哪些作用");
        serviceSuggestions.add("{keyword}适合我吗");
        serviceSuggestions.add("哪种{keyword}最适合我");
        serviceSuggestions.add("如何服用{keyword}");

        nonDoctorDiag.setServiceSuggestions(serviceSuggestions);
        nonDoctorDiag.setDoctorDiagJumpUrl("https://m.healthjd.com/s/preInquiry?drugskuId=100025082018&noClear=true&quickAnswer=true&sourceId=1&hy_enrty=TopKingkong_NotDoc");
        map.put(WordTypeEnum.TONIC.toString(),nonDoctorDiag);

        // 中医
        nonDoctorDiag = new NonDoctorDiag();
        nonDoctorDiag.setNonDoctorDiagRealPrice("9.90");
        serviceSuggestions = new ArrayList<>();
        serviceSuggestions.add("{keyword}怎么办");
        serviceSuggestions.add("{keyword}如何调理");
        serviceSuggestions.add("{keyword}吃什么中药");
        serviceSuggestions.add("{keyword}吃什么养生");

        nonDoctorDiag.setServiceSuggestions(serviceSuggestions);
        nonDoctorDiag.setDoctorDiagJumpUrl("https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1&tenantId=2&PageSource=7&hy_enrty=TopKingkong_NotDoc");
        map.put(WordTypeEnum.TCM.toString(),nonDoctorDiag);

        System.out.println(JSON.toJSONString(map));

    }


}
