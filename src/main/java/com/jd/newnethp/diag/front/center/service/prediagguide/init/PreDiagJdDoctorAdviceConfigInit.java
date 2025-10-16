package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.CardInfoDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Description: 预问诊组件化 处理：问医生、秒问京医等
 * @Author liliting1
 * @Date 2022/10/17 10:08 下午
 */
@Component
public class PreDiagJdDoctorAdviceConfigInit extends AbstractPreDiagGuideCodeInitComponent {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PreDiagJdDoctorAdviceConfigInit.class);

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 灰度接口
     */
    @Autowired
    private GrayscaleService grayscaleService;

    private static final String tenantType = TenantTypeRelationEnum.JD_JD.getCode();

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        logger.info("PreDiagJdDoctorAdviceConfigInit->getPreDiagExecuteInitData|preDiagGuideBaseParam={}",JsonUtil.toJSONString(preDiagGuideBaseParam));

        Boolean havaScene = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PRE_DIAG_RUN_JD_ADVICE_CONFIG_SCENE, preDiagGuideBaseParam.getScene());
        if(!havaScene){
            return null;
        }
        String userChiefComplaint = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.HOME_PAGE_QUERY_WORD,String.class);
        if(StringUtil.isBlank(userChiefComplaint)){
            userChiefComplaint = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.USER_CHIEF_COMPLAINT,String.class);
        }
        Object configIdObj = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONFIG_ID,Object.class);
        Object materialObj = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.MATERIAL,Object.class);
        Object configTypeObj = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONFIG_TYPE,Object.class);
        Object pageFrom = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.PAGE_FROM,Object.class);
        Object queryWord = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.QYERY_WORD,Object.class);
        AdviceAssociateDTO adviceAssociateDTO = null;
        Boolean abSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.TWO_IN_ONE_PRE_SWITCH, true);
        if(abSwitch){
            adviceAssociateDTO = this.getAdviceAssociateDTO(preDiagGuideBaseParam);
        } else {
            // 如果没有物料、没有configId、或者没有configType就是直接进入秒问京医
            // queryWord  这个参数是query词  如果为null也直接走秒问京医配置
            if (Objects.isNull(configIdObj) || Objects.isNull(materialObj) || Objects.isNull(configTypeObj) || Objects.isNull(queryWord)) {
                //1、京医服务配置 查询和处理
                AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
                adviceParamDTO.setTenantId(tenantType);
                adviceParamDTO.setConfigType(AdviceConfigEnumCollection.ConfigType.JD_DOCTOR.getType());
                adviceParamDTO.setPin(preDiagGuideBaseParam.getUserPin());
                adviceAssociateDTO = adviceConfigQueryExportRpc.queryNoMaterialNoChannel(adviceParamDTO);
            } else {
                Long configId = Long.valueOf(configIdObj.toString());
                String material = materialObj.toString();
                Integer configType = Integer.valueOf(configTypeObj.toString());
                AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
                adviceParamDTO.setConfigId(configId);
                adviceParamDTO.setTenantId("JD8888");
                adviceParamDTO.setMaterial(material);
                adviceParamDTO.setConfigType(configType);
                adviceParamDTO.setPin(preDiagGuideBaseParam.getUserPin());
                Integer channel = getChannel(pageFrom, configType);
                //如果是 渠道是6：搜索金刚页  需要区分问医生还是问非医
                if (Objects.equals(channel, AdviceConfigEnumCollection.ConfigChannelEnum.SEARCH_JINGANG.getCode())) {
                    //0:问医生
                    adviceParamDTO.setRole(0);
                }
                adviceAssociateDTO = adviceConfigQueryExportRpc.queryByConfigAndMaterial(adviceParamDTO);
                Date nowTime = new Date();
                if (adviceAssociateDTO == null
                        || adviceAssociateDTO.getUseStatus() == null
                        || adviceAssociateDTO.getStartTime() == null
                        || adviceAssociateDTO.getEndTime() == null
                        || adviceAssociateDTO.getUseStatus() != 1
                        || adviceAssociateDTO.getStartTime().after(nowTime)
                        || adviceAssociateDTO.getEndTime().before(nowTime)
                ) {
                    logger.info("PreDiagSkuInfoInitImpl--> find skuInfo is null");
                    return null;
                }
            }
        }
        //3、服务卡片
        return dealAdviceConfig(adviceAssociateDTO, preDiagGuideBaseParam.getUserPin(),userChiefComplaint);
    }

    /**
     *
     * @param preDiagGuideBaseParam
     * @return
     */
    private AdviceAssociateDTO getAdviceAssociateDTO(PreDiagGuideBaseParam preDiagGuideBaseParam){
        Object configIdObj = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONFIG_ID,Object.class);
        Object materialObj = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.MATERIAL,Object.class);
        Object configTypeObj = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONFIG_TYPE,Object.class);
        Object pageFrom = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.PAGE_FROM,Object.class);
        Object queryWord = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.QYERY_WORD,Object.class);
        AdviceAssociateDTO adviceAssociateDTO = null;
        if (!Objects.isNull(configIdObj) && !Objects.isNull(configTypeObj) && !Objects.isNull(materialObj)) {
            Long configId = Long.valueOf(configIdObj.toString());
            String material = materialObj.toString();
            Integer configType = Integer.valueOf(configTypeObj.toString());
            AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
            adviceParamDTO.setConfigId(configId);
            adviceParamDTO.setTenantId("JD8888");
            adviceParamDTO.setMaterial(material);
            adviceParamDTO.setConfigType(configType);
            adviceParamDTO.setPin(preDiagGuideBaseParam.getUserPin());
            Integer channel = getChannel(pageFrom,configType);
            //如果是 渠道是6：搜索金刚页  需要区分问医生还是问非医
            if (Objects.equals(channel,AdviceConfigEnumCollection.ConfigChannelEnum.SEARCH_JINGANG.getCode())){
                //0:问医生
                adviceParamDTO.setRole(0);
            }
            adviceAssociateDTO = adviceConfigQueryExportRpc.queryByConfigAndMaterial(adviceParamDTO);
            Date nowTime = new Date();
            if(adviceAssociateDTO == null
                    || adviceAssociateDTO.getUseStatus() == null
                    || adviceAssociateDTO.getStartTime() == null
                    || adviceAssociateDTO.getEndTime() == null
                    || adviceAssociateDTO.getUseStatus() != 1
                    || adviceAssociateDTO.getStartTime().after(nowTime)
                    || adviceAssociateDTO.getEndTime().before(nowTime)
            ){
                logger.info("PreDiagSkuInfoInitImpl--> find skuInfo is null");
                return null;
            }
        }
        // 如果没有物料、没有configId、或者没有configType就是直接进入秒问京医
        // queryWord  这个参数是query词  如果为null也直接走秒问京医配置
        if(Objects.isNull(configIdObj) || Objects.isNull(materialObj) || Objects.isNull(configTypeObj) || Objects.isNull(queryWord)){
            //1、京医服务配置 查询和处理
            AdviceParamDTO adviceParamDTODoctor = new AdviceParamDTO();
            adviceParamDTODoctor.setTenantId(tenantType);
            adviceParamDTODoctor.setConfigType(AdviceConfigEnumCollection.ConfigType.JD_DOCTOR.getType());
            adviceParamDTODoctor.setPin(preDiagGuideBaseParam.getUserPin());
            AdviceAssociateDTO adviceAssociateDTODoctor = adviceConfigQueryExportRpc.queryNoMaterialNoChannel(adviceParamDTODoctor);
            if(adviceAssociateDTO == null){
                adviceAssociateDTO = adviceAssociateDTODoctor;
            }
            if(adviceAssociateDTO != null && Objects.nonNull(adviceAssociateDTODoctor)) {
                //因为头图需要走秒问京医，猜你想问需要查询当前配置
                adviceAssociateDTO.setCardList(adviceAssociateDTODoctor.getCardList());
            }
        }
        return adviceAssociateDTO;
    }



    private Integer getChannel(Object pageFrom, Integer configType) {
        //渠道处理
        String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_AND_CHANNEL_MAPPING,"{\"SkuDetailQA\":2,\"DrugDetail\":3}");
        Map<String,Integer> map = JsonUtil.parseObject(json,new TypeReference<Map<String,Integer>>(){});
        //获取非医配置位，可能没有pageFrom，默认是：商详问医生  渠道就是1
        Integer channel = 1;
        if (Objects.nonNull(pageFrom)) {
            channel = map.get(pageFrom);
            //如果有pageFrom，但是pageFrom映射不到任何渠道，说明是没有渠道，兜底到-1
            channel =  channel == null ? -1 : channel;
        }else{
            //
            if (AdviceConfigEnumCollection.ConfigType.QUERY.getType().equals(configType)){
                channel = 5;
            }
        }
        return channel;
    }

    //针对每个实验都要控制是否展示猜你想问
    private boolean twoInOneAb(String userPin, AdviceAssociateDTO adviceConfigDTO){
        if (CollectionUtil.isEmpty(adviceConfigDTO.getMaterialList())) {
            return false;
        }
        if(!Objects.equals(adviceConfigDTO.getConfigLocation(), 3)){
            return true;
        }
        PageABTestDTO pageABTestDTOTwoInOne = new PageABTestDTO();
        pageABTestDTOTwoInOne.setPin(userPin);
        pageABTestDTOTwoInOne.setPageName("twoInOneRevisedVersion");
        //试金石判断走新老页面
        PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTOTwoInOne);
        String grayscaleResultString = result.getGrayscaleResultString();
        JSONObject abSwitchJson = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.TWO_IN_ONE_QUERYQUESTION_AB_SWITCH, JSONObject.class, new JSONObject());
        Boolean abSwitch = abSwitchJson.getBoolean(grayscaleResultString);
        if(Objects.equals(abSwitch, false)){
            return false;
        }
        return true;
    }
    private ConcurrentMap<String, Object> dealAdviceConfig(AdviceAssociateDTO adviceConfigDTO, String userPin,String userChiefComplaint) {
        logger.info("PreDiagJdDoctorAdviceConfigInit->dealAdviceConfig|adviceConfigDTO={}",JsonUtil.toJSONString(adviceConfigDTO));

        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        if (StringUtils.isNotEmpty(userChiefComplaint)){
            contextMap.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,userChiefComplaint);
        }
        if(adviceConfigDTO == null){
            return contextMap;
        }
        Boolean haveGuessAsk = this.twoInOneAb(userPin, adviceConfigDTO);
        LocalDateTime now = LocalDateTime.now();
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, haveGuessAsk);
        if (CollectionUtil.isNotEmpty(adviceConfigDTO.getCardList())) {
            List<AdviceCardDTO> cardList = adviceConfigDTO.getCardList();
            //卡片处理
            for (AdviceCardDTO adviceCardDTO : cardList) {
                String json = adviceCardDTO.getExtendData();
                if (StringUtil.isEmpty(json)){
                    continue;
                }
                if (!Objects.equals(adviceCardDTO.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.DOCTOR.getType())
                        && !Objects.equals(adviceCardDTO.getCardType(), AdviceConfigEnumCollection.CardTypeEnum.JD_DOCTOR_AND_SEARCH.getType())){
                    logger.info("PreDiagJdDoctorAdviceConfigInit->dealAdviceConfig|不是问医生卡片,直接跳过");
                    continue;
                }
                contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVA_SERVICE_INTRODUCE_CARD, true);
                JSONObject jsonObject = JsonUtil.parseObject(json);
                List<CardInfoDTO> cardInfoDTOS =  JsonUtil.parseArray(jsonObject.getString("introduceCardList"),CardInfoDTO.class);
                logger.info("PreDiagJdDoctorAdviceConfigInit->dealAdviceConfig|cardInfoDTOS={}",JsonUtil.toJSONString(cardInfoDTOS));
                if (CollectionUtil.isNotEmpty(cardInfoDTOS)) {
                    for (CardInfoDTO cardInfoDTO : cardInfoDTOS) {
                        String imgUrl = cardInfoDTO.getImgUrl();
                        String titleColor = cardInfoDTO.getTitleColor();
                        //一张图片和背景颜色时，不需要判断时间
                        if (cardInfoDTOS.size() == 1){
                            adviceConfigDTO.setPreGuideTitleBarColor(titleColor);
                            adviceConfigDTO.setIntroduceCardUrl(imgUrl);
                            break;
                        }
                        //多张图片和背景颜色时，需要判断时间，根据时间范围展示不同的图片
                        List<Integer> time = cardInfoDTO.getTime();
                        Integer startHour = time.get(0);
                        Integer endHour = time.get(1);
                        if(startHour < endHour){
                            LocalDateTime start = now.withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                            LocalDateTime end = now.withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                            if((now.isEqual(start) || now.isAfter(start))
                                    && now.isBefore(end)){
                                adviceConfigDTO.setPreGuideTitleBarColor(titleColor);
                                adviceConfigDTO.setIntroduceCardUrl(imgUrl);
                            }
                        }else {
                            Integer nowHour = now.getHour();
                            if(nowHour < startHour && nowHour >= endHour){
                                continue;
                            }
                            LocalDateTime start = null;
                            LocalDateTime end = null;
                            // 跨明天
                            if(nowHour >= startHour){
                                start = now.withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                                end = now.plusDays(1).withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                            }
                            // 跨昨天
                            if(nowHour <= endHour){
                                start = now.plusDays(-1).withHour(startHour).withMinute(0).withSecond(0).withNano(0);
                                end = now.withHour(endHour).withMinute(0).withSecond(0).withNano(0);

                            }
                            if((now.isEqual(start) || now.isAfter(start))
                                    && now.isBefore(end)){
                            adviceConfigDTO.setPreGuideTitleBarColor(titleColor);
                            adviceConfigDTO.setIntroduceCardUrl(imgUrl);
                        }
                    }
//                        LocalDateTime start = LocalDateTime.now().withHour(startHour).withMinute(0).withSecond(0).withNano(0);
//                        LocalDateTime end = LocalDateTime.now().withHour(endHour).withMinute(0).withSecond(0).withNano(0);
//
//
//                        if ((start.isBefore(now) || Objects.equals(start, now)) || (now.isBefore(end) || Objects.equals(end, now))) {
//                            // start <= now <= end  命中
//                            adviceConfigDTO.setPreGuideTitleBarColor(titleColor);
//                            adviceConfigDTO.setIntroduceCardUrl(imgUrl);
//                        }
                    }
                }
            }
        }
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, adviceConfigDTO);
        //猜你想问查询类型('1'代表同时查运营端配置和AI，'2'代表只查询运营端配置)
        String guessAskQueryType = Objects.equals(adviceConfigDTO.getGuessAskDataSource(),2) ? "1" : (haveGuessAsk ? "2" : "");
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE,guessAskQueryType);
        logger.info("PreDiagJdDoctorAdviceConfigInit->dealAdviceConfig|adviceConfigDTO={}, guessAskQueryType={}, haveGuessAsk={}",JsonUtil.toJSONString(adviceConfigDTO), guessAskQueryType, haveGuessAsk);
        return contextMap;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_JD_DOCTOR_ADVICE_CONFIG;
    }


}