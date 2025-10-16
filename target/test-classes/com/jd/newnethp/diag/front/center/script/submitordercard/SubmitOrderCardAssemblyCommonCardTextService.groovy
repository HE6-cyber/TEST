package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.collections.MapUtils
/**
 * @Author liliting1
 * @Date 2025/8/25
 * @Description:
 * @Version 1.0
 */
class SubmitOrderCardAssemblyCommonCardTextService  extends SingletonScript {


    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext;
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard;
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);

        String extraType = showSkuInfoDTO.getExtraType()
        String sceneType = showSkuInfoDTO.getSceneType()
        Map<String,String> extendInfo = showSkuInfoDTO.getExtendsInfo()
        if(MapUtils.isEmpty(extendInfo)){
            extendInfo = Maps.newHashMap();
            showSkuInfoDTO.setExtendsInfo(extendInfo)
        }
        if(Objects.nonNull(paramVal.getSkuId())){
            extendInfo.put("paramSkuId",String.valueOf(paramVal.getSkuId()))
        }
        extendInfo.put("cardScene",context.getScene())

        Boolean hasImageMultiUseCard = context.findContextVal("hasImageMultiUseCard",Boolean.class);
        logger.info("SubmitOrderCardAssemblyCommonCardTextService->hasImageMultiUseCard:{},scene={}", JsonUtil.toJSONString(hasImageMultiUseCard),showSkuInfoDTO.getScene());
        if (Objects.nonNull(hasImageMultiUseCard)){
            //有京东医生次卡服务
            Map<String, String> timesCardServicePackage = context.findContextVal("imageTimesCardServicePackage",Map.class);
            if (showSkuInfoDTO.getScene() == 115 || showSkuInfoDTO.getScene() ==  476) {
                logger.info("SubmitOrderCardAssemblyCommonCardTextService->timesCardServicePackage:{}", JsonUtil.toJSONString(timesCardServicePackage));
                //用户无京医次卡服务,且需要展示次卡
                Map<String, String> info = showSkuInfoDTO.getExtendsInfo();
                if (MapUtils.isNotEmpty(info)) {
                    info.put("multiUseCardServicePackage", timesCardServicePackage);
                    String val = context.findContextVal("submitOrderFeeFloatWindow",String.class);
                    info.put("submitOrderFeeFloatWindow",val);
                }
                PageTouchstoneResult pageTouchstoneResult = context.findContextVal("pageTouchstone",PageTouchstoneResult.class);
                if (Objects.nonNull(pageTouchstoneResult)){
                    List<PageTouchstoneResult> list = new ArrayList<>();
                    list.add(pageTouchstoneResult);
                    info.put("cardAbTestList",list)

                }
            }

        }
        Boolean hasVideoMultiUseCard = context.findContextVal("hasVideoMultiUseCard",Boolean.class);
        PageTouchstoneResult pageTouchstone = context.findContextVal("pageTouchstone",PageTouchstoneResult.class);

        logger.info("SubmitOrderCardAssemblyCommonCardTextService->hasVideoMultiUseCard:{},showSkuInfoDTO={}", JsonUtil.toJSONString(hasVideoMultiUseCard),JsonUtil.toJSONString(showSkuInfoDTO));
        if (Objects.nonNull(hasVideoMultiUseCard)){
            //有京东医生次卡服务
            Map<String, String> videoTimesCardServicePackage = context.findContextVal("videoTimesCardServicePackage",Map.class);
            if (showSkuInfoDTO.getScene() == 675){
                Map<String, String> info = showSkuInfoDTO.getExtendsInfo();
                logger.info("SubmitOrderCardAssemblyCommonCardTextService->videoTimesCardServicePackage:{},info={}", JsonUtil.toJSONString(videoTimesCardServicePackage),info);
                if (MapUtils.isNotEmpty(info)){
                    info.put("multiUseCardServicePackage",videoTimesCardServicePackage);
                }
                if (Objects.nonNull(pageTouchstone)){
                    PageTouchstoneResult pageTouchstoneResult = context.findContextVal("pageTouchstone",PageTouchstoneResult.class);
                    if (Objects.nonNull(pageTouchstoneResult)){
                        List<PageTouchstoneResult> list = new ArrayList<>();
                        list.add(pageTouchstoneResult);
                        info.put("cardAbTestList",list)

                    }
                    String label = pageTouchstone.getLabel()
                    if (StringUtil.equals(label,"new1")
                            || StringUtil.equals(label,"new3")) {
                        //只有new1 new3 改视频的文案
                        // 1、服务名称和利益点更改  副标题：最长x分钟视频·赠送y分钟图文  x、y=15
                            //服务名称：全科医生
                            //标签：平台精选
                            showSkuInfoDTO.setTitle("全科医生");
                            showSkuInfoDTO.setCardLabel("平台精选");
                            showSkuInfoDTO.setSubtitle("严格隐私保护·支持邀请家人");
                        }
                    }

            }

        }

        logger.info("SubmitOrderCardAssemblyCommonCardTextService->hasVideoMultiUseCard:{}", JsonUtil.toJSONString(hasVideoMultiUseCard));

        return showSkuInfoDTO;
    }
}
