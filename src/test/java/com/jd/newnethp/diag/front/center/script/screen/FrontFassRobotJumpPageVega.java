package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugInDiagParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugInDiagResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagGuideService;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotOrderStatusService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotOrderStatusDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotOrderStatusParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author lijinzhao6
 * @description: 进入机器人页面前置判断落地页
 * @date 2024/7/16 16:23
 */
public class FrontFassRobotJumpPageVega extends SingletonScript {

    @Autowired
    private ProDiagGuideService proDiagGuideService;
    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;

    @Autowired
    private RobotOrderStatusService robotOrderStatusService;

    private static final List<String> ITEM_IDS = Arrays.asList("148", "147", "163", "168","170");

    private static final List<String> DRUG_ITEM_IDS = Arrays.asList("147","170");

    private static final String JUMP_URL1 = "https://m.healthjd.com/s/quickinquirybeforeaccept?orderId=%s&hy_entry=SXY_AItoManual";
    private static final String JUMP_URL2 = "https://im.healthjd.com/im/?diagId=%s&hy_entry=SXY_AItoManual";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotJumpPageVega -> run | binding:{}", JSON.toJSONString(binding));

        Object screenItemIdObj = binding.getVariable("screenItemId");
        if (Objects.isNull(screenItemIdObj)) {
            logger.error("FrontFassRobotJumpPageVega screenItemIdObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Object urlObj = binding.getVariable("url");
        if (Objects.isNull(urlObj)) {
            logger.error("FrontFassRobotJumpPageVega url is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Object drugskuIdObj = binding.getVariable("drugskuId");
        if (Objects.isNull(drugskuIdObj)) {
            logger.error("FrontFassRobotJumpPageVega drugskuId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("FrontFassRobotJumpPageVega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String) pinObj;
        String itemId = (String) screenItemIdObj;
        String durgskuId = (String) drugskuIdObj;
        String url = (String) urlObj;

        JSONObject result = new JSONObject();

        if (!ITEM_IDS.contains(itemId)) {
            return result;
        }

        try {
            //营养师和营养师
            final DrugInDiagParamDTO drugInDiagParamDTO = new DrugInDiagParamDTO();
            drugInDiagParamDTO.setDrugSkuId(Long.valueOf(durgskuId));
            drugInDiagParamDTO.setUserPin(userPin);

            final DrugInDiagResultDTO drugInDiagResultDTO = proDiagGuideService.drugInDiag(userPin, drugInDiagParamDTO);
            //待接诊
            if (DrugInDiagResultDTO.STATUS_FAKE_IM.equals(drugInDiagResultDTO.getStatus())) {
                result.put("type", 1);
                result.put("link", String.format(JUMP_URL1, drugInDiagResultDTO.getOrderId()));
                logger.info("FrontFassRobotJumpPageVega -> run | result:{}", JSON.toJSONString(binding));
                return result;
            }
            //IM聊天
            if (DrugInDiagResultDTO.STATUS_REAL_IM.equals(drugInDiagResultDTO.getStatus())) {
                result.put("type", 1);
                result.put("link", String.format(JUMP_URL2, drugInDiagResultDTO.getDiagOrderId()));
                logger.info("FrontFassRobotJumpPageVega -> run | result:{}", JSON.toJSONString(binding));
                return result;
            }

            //药师场景，如果购后，停留当前页面;只有bizCode=drugdetail时判断
            if (DRUG_ITEM_IDS.contains(itemId)) {
                String bizCode = HttpUtil.getParamFromUrl(url, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                logger.info("FrontFassRobotJumpPageVega -> run | bizCode:{}", bizCode);
                if ("drugdetail".equals(bizCode)) {
                    RobotOrderStatusParam statusParam = new RobotOrderStatusParam();
                    statusParam.setPin(userPin);
                    statusParam.setSkuId(Long.parseLong(durgskuId));
                    RobotOrderStatusDTO robotOrderStatusDTO = robotOrderStatusService.showInPreInquiryNewPage(statusParam);

                    Integer code = robotOrderStatusDTO.getCode();
                    if (!Objects.equals(code, 2)) {
                        if (Objects.equals(code, 1)) {
                            //药师场景如果非购后，直接跳转至原真人页面
                            result.put("type", 1);
                            String linkUrl = robotOrderStatusService.getDrugPreInquiryUrl(durgskuId, 1, false);
                            if (StringUtil.isEmpty(linkUrl)) {
                                linkUrl = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1496807124567557&material=1496807124567557&configType=5&hy_entry=ChatBot_Nutritionist";
                            }
                            result.put("link", linkUrl);
                            logger.info("FrontFassRobotJumpPageVega -> run | result:{}", JSON.toJSONString(binding));
                            return result;
                        }
                    }
                }
            }
        } catch (Throwable throwable) {
            logger.info("FrontFassRobotJumpPageVega -> run | throwable", throwable);
        }
        return result;
    }
}
