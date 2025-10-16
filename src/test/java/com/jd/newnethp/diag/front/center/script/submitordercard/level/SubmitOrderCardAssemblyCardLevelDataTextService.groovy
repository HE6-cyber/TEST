package com.jd.newnethp.diag.front.center.script.submitordercard.level

import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.CardLevelData
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.springframework.beans.factory.annotation.Autowired

/**
 * @Author liliting1
 * @Date 2025/8/25
 * @Description:
 * @Version 1.0
 */
class SubmitOrderCardAssemblyCardLevelDataTextService extends SingletonScript {


    @Autowired
    private GrayscaleService grayscaleService;


    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext;
        CardLevelData cardLevelData = binding.getVariable("cardLevelData") as CardLevelData
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard;

        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);

        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPin(paramVal.getUserPin());
        pageABTestDTO.setPageName("showTimesCard");
        //试金石判断 是否需要展示次卡，如果
        PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(pageABTestDTO);
        //PageTouchstoneResult pageTouchstone = context.findContextVal("pageTouchstone",PageTouchstoneResult.class);
        logger.info("SubmitOrderCardAssemblyCardLevelDataTextService->pageTouchstone:{}", JsonUtil.toJSONString(pageTouchstone));
        logger.info("SubmitOrderCardAssemblyCardLevelDataTextService->cardLevelData:{},pin={}", JsonUtil.toJSONString(cardLevelData),paramVal.getUserPin());
        if (Objects.nonNull(pageTouchstone)){
            String label = pageTouchstone.getLabel()
            //只有new1 new3 改视频的文案
            if (StringUtil.equals(label,"new1")
                    || StringUtil.equals(label,"new3")) {
                cardLevelData.setSubTitle("最长15分钟视频·赠送15分钟图文");

                logger.info("SubmitOrderCardAssemblyCardLevelDataTextService->cardLevelData:{}", JsonUtil.toJSONString(cardLevelData));
            }
        }

        return null;
    }
}
