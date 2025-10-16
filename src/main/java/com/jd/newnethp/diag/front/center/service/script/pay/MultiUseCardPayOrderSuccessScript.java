package com.jd.newnethp.diag.front.center.service.script.pay;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.health.management.platform.employee.export.dto.terse.UserRightgroupStandardDTO;
import com.jd.health.management.platform.employee.export.dto.terse.UserServicePackageStandardDTO;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rightspackage.RightsPackageService;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 *
 * 次卡购后
 *
 * @author liliting1
 */
public class MultiUseCardPayOrderSuccessScript extends SingletonScript {

    @Autowired
    private RightsPackageService rightsPackageService;

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;


    @Autowired
    private GrayscaleService grayscaleService;


    @Override
    public Object run(Binding binding) {
        try {
            logger.info("PayOrderSuccessScript-》pin={}, param={}", binding.getVariable("pin"), JsonUtil.toJSONString(binding));
            if (Objects.isNull(binding.getVariable("pin"))) {
                logger.error("PayOrderSuccessScript->用户pin为空！");
                throw BusinessException.asBusinessException(BusinessErrorCode.PIN_IS_NULL);
            }
            if (Objects.isNull(binding.getVariable("orderId"))) {
                logger.error("PayOrderSuccessScript->diagId为空！");
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Long orderId =  (Long) binding.getVariable("orderId");

            Long diagId =  (Long) binding.getVariable("diagId");

            // 如果次卡服务包配置不为null
            String pin = (String) binding.getVariable("pin");
            try {
                List<Integer> businessSceneList = Lists.newArrayList(866,867);
                DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(pin, diagId);
                if (diagInfoDTO != null){
                    InnerBusinessData innerBusinessDataInfo = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(),InnerBusinessData.class);
                    logger.info("MultiUseCardPayOrderSuccessScript->run-error,innerBusinessDataInfo={}",innerBusinessDataInfo);

                    if (innerBusinessDataInfo == null || !businessSceneList.contains(innerBusinessDataInfo.getBusinessScene())){
                        return null;
                    }
                }

            }catch (Exception e){
                logger.error("MultiUseCardPayOrderSuccessScript->run-error",e);
            }

            Map<String, Object> result = new HashMap<>();

            List<Map> buttonList = new ArrayList<>();

            List<UserServicePackageStandardDTO> userServicePackageDTO = rightsPackageService.
                    queryStandardUserServicePackageByOrderId(orderId, pin);
            String jumpUrl = "https://myhealth.jd.com/jkgl/list";
            if (CollectionUtil.isNotEmpty(userServicePackageDTO)){
                UserServicePackageStandardDTO userServicePackageStandardDTO = userServicePackageDTO.get(0);
                List<UserRightgroupStandardDTO> userRightgroupStandardDTOS = userServicePackageStandardDTO.getRightgroups();
                UserRightgroupStandardDTO userRightgroupStandardDTO = userRightgroupStandardDTOS.get(0);
                String skipUrl = userRightgroupStandardDTO.getSkipUrl();
                JSONObject jsonObject = JsonUtil.parseObject(skipUrl);
                jumpUrl = jsonObject.getString("url");
                result.put("packageId",userServicePackageStandardDTO.getServicePackageConfigId());
                result.put("skuId",userServicePackageStandardDTO.getSkuNo());
                PageABTestDTO pageABTestDTO = new PageABTestDTO();
                pageABTestDTO.setPin(pin);
                pageABTestDTO.setPageName("showTimesCard");
                //试金石判断 是否需要展示次卡，如果
                PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(pageABTestDTO);
                result.put("pageTouchstone",pageTouchstone);

            }
            //https://myhealth.jd.com/jkgl/list
            Map<String, Object> leftMap = new HashMap<>();
            leftMap.put("buttonTitle","暂不使用");
            leftMap.put("buttonId",1);
            leftMap.put("buttonType","notUse");
            leftMap.put("buttonUrl","https://myhealth.jd.com/jkgl/list?dateset=134702679195657");
            buttonList.add(leftMap);

            Map<String, Object> rightMap = new HashMap<>();
            rightMap.put("buttonTitle","立即使用");
            rightMap.put("buttonUrl",jumpUrl);
            rightMap.put("buttonId",2);
            rightMap.put("buttonType","useNow");

            buttonList.add(rightMap);

            result.put("buttonList",buttonList);



            logger.info("PayOrderSuccessScript->pin={}, result={}", pin, JsonUtil.toJSONString(result));

            return result;
        } catch (Exception e) {
            logger.error("PayOrderSuccessScript 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_FASS_SCRIPT_ERROR, String.format("PayOrderSuccessScript脚本执行异常,pin=%s, logId=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

}
