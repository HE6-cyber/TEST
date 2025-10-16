package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserDirectionalDiagServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.DirectionalDiagNewUserDataDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 电话视频预问诊预期管理增强--查是否定向新和是否弹窗
 *
 * @Author liuxiaoye9
 * @Date 2025/06/09
 * @Description:
 * @Version 1.0
 */
public class FrontFassVedioDiagPreInfoProcessScript extends SingletonScript {

    @Resource
    private NewUserDirectionalDiagServiceExportRpc newUserDirectionalDiagServiceExportRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassVedioDiagPreInfoProcessScript-->入参param={}", JsonUtil.toJSONString(binding));
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        String userPin = (String) binding.getVariable("pin");
        logger.info("FrontFassVedioDiagPreInfoProcessScript-->userPin={}",userPin);
        if (Objects.isNull(userPin)) {
            return null;
        }
        Integer serviceTypeId = (Integer) binding.getVariable("serviceTypeId");
        // 查复诊系统的数据库 判断是否是新人
        DirectionalDiagNewUserDataDTO directionalDiagNewUserDataDTO = new DirectionalDiagNewUserDataDTO();
        directionalDiagNewUserDataDTO.setUserPin(userPin);
        List<DirectionalDiagNewUserDataDTO> directionalDiagNewUserDataDTOS = newUserDirectionalDiagServiceExportRpc.queryPreDirectionalDiagListByUserPin(directionalDiagNewUserDataDTO);
        logger.info("FrontFassVedioDiagPreInfoProcessScript-queryDirectionalDiagInfoByUserPin->directionalDiagNewUserDataDTOS={}", JsonUtil.toJSONString(directionalDiagNewUserDataDTOS));
        // 判断用户的定向问诊数量是否<=1
        if(CollectionUtil.isNotEmpty(directionalDiagNewUserDataDTOS) && directionalDiagNewUserDataDTOS.size()>1){
            result.put("isDirectionalDiagNewUserFlag",0);
        }else{
            result.put("isDirectionalDiagNewUserFlag",1);
        }
        // 判断是否进行弹窗 电话和视频的弹窗
        if(serviceTypeId==3||serviceTypeId==2){
            result.put("isPopFlag",1);
        }else{
            result.put("isPopFlag",0);
        }
        logger.info("FrontFassVedioDiagPreInfoProcessScript-result={}", JsonUtil.toJSONString(result));
        return result;
    }

}
