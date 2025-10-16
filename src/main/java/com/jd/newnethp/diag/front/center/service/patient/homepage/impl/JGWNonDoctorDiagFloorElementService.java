package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.disease.dto.DiseaseSymptomKeywordDTO;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.WordTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.NonDoctorDiag;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.QuickDiagUserBeneficial;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderCountService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * 极速问诊楼层
 *
 * @author dupenglun
 * @date 2021-07-02 14:35
 */
@Service("JGWNonDoctorDiag")
public class JGWNonDoctorDiagFloorElementService implements FloorElementService {



    /**
     * 日志
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    private final static Integer NON_DOCTOR_IS_FREE = 1;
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


    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.JGWNonDoctorDiagFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("word") == null) {
            logger.info("JGWNonDoctorDiagFloorElementService-->getElement param is null");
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
        String nonDoctorFloorConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.NON_DOCTOR_FLOOR_CONFIG, "");
        if(StringUtils.isNotBlank(nonDoctorFloorConfig)) {
            JSONObject nonDoctorFllorConfigJSONObject = JSON.parseObject(nonDoctorFloorConfig);
            nonDoctorDiag = nonDoctorFllorConfigJSONObject.getObject(wordTypeEnum.toString(), NonDoctorDiag.class);
            if(nonDoctorDiag == null) {
                logger.info("JGWNonDoctorDiagFloorElementService-->getElement nonDoctorDiag is not has config wordTypeEnum={}",wordTypeEnum.toString());
                return null;
            }
        }

        // 健康建议相关数据处理  替换文案中的占位符 并设置高亮字符
        nonDoctorDiag.setServiceSuggestionHighlightWord(keyword);
        List<String> serviceSuggestions = nonDoctorDiag.getServiceSuggestions();
        if(!CollectionUtils.isEmpty(serviceSuggestions)) {
            for (int i = 0; i < serviceSuggestions.size(); i++) {
                String serviceSuggestion = serviceSuggestions.get(i);
                serviceSuggestions.set(i,serviceSuggestion.replaceAll("\\{keyword}", keyword));
            }
        }

        DiseaseSymptomKeywordDTO diseaseSymptomInfoByKeyword = floorElementRpc.getDiseaseSymptomInfoByKeyword(keyword);
        // 如果有词信息 且 非医
        if(diseaseSymptomInfoByKeyword != null && diseaseSymptomInfoByKeyword.getIsDoctor() != null && DuccConstant.IS_DOCTOR_NON_DOCTOR.equals(diseaseSymptomInfoByKeyword.getIsDoctor())) {
            // 设置相关信息
            // 设置标题
            if(StringUtil.isNotBlank(diseaseSymptomInfoByKeyword.getTitle())) {
                nonDoctorDiag.setNonDoctorDiagTitle(diseaseSymptomInfoByKeyword.getTitle());
            }
            // 设置副标题
            if(StringUtil.isNotBlank(diseaseSymptomInfoByKeyword.getSubTitle())) {
                nonDoctorDiag.setNonDoctorDiagSubTitle(diseaseSymptomInfoByKeyword.getSubTitle());
            }
            if(diseaseSymptomInfoByKeyword.getIsFree()!= null) {
                // 设置是否免费
                nonDoctorDiag.setNonDoctorDiagFree(diseaseSymptomInfoByKeyword.getIsFree());
                // 如果免费 将实际价格设置为 0.00
                if(NON_DOCTOR_IS_FREE.equals(diseaseSymptomInfoByKeyword.getIsFree())) {
                    nonDoctorDiag.setNonDoctorDiagRealPrice("0.00");
                }
            }
            // 设置跳转地址
            if(StringUtil.isNotBlank(diseaseSymptomInfoByKeyword.getLine())) {
                nonDoctorDiag.setNonDoctorJumpUrl(diseaseSymptomInfoByKeyword.getLine());
            }
        }

        // 如果配置了医生问诊价格 显示用户权益 宠物没有plush权益
        if(!WordTypeEnum.PET.equals(wordTypeEnum)) {
            QuickDiagUserBeneficial quickDiagUserBeneficial = queryQuickDiagUserBeneficial(map.get("pin") != null ? map.get("pin").toString() : null);
            nonDoctorDiag.setQuickDiagUserBeneficial(quickDiagUserBeneficial);
        }

        return nonDoctorDiag;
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
