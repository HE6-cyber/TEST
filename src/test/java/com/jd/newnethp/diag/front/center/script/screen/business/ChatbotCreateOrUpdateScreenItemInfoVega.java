package com.jd.newnethp.diag.front.center.script.screen.business;

import cn.hutool.core.map.MapUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.ScreenItemInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.ScreenItemInfoParam;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenItemConfigClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.review.center.export.dto.ScreenItemUpdateParam;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenItemDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName ChatbotCreateOrUpdateScreenItemInfoVega
 * @Author gaoyanguo3
 * @Description
 * @Date 16:37 2025/6/5
 **/
public class ChatbotCreateOrUpdateScreenItemInfoVega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ScreenItemConfigClientRpc screenItemConfigClientRpc;

    @Autowired
    private JimRedisService jimRedisService;


    @Override
    public Object run(Binding binding) {
        logger.info("ChatbotCreateOrUpdateScreenItemInfoVega.binding={}", JsonUtil.toJSONString(binding));
        ScreenItemInfoParam param = (ScreenItemInfoParam) binding.getVariable("param");

        if (Objects.isNull(param)){
            logger.error("ChatbotCreateOrUpdateScreenItemInfoVega.run param 为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.hasBlank(param.getSceneCode(),param.getRouterCode(),param.getScreenItemName(),param.getScreenItemNameImg(),param.getOperatorPin(),param.getBusinessFlag())){
            logger.error("ChatbotCreateOrUpdateScreenItemInfoVega.run param中必填参数 为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String screenItemBaseInfo = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_represent","{}");


        String screenItemExtInfo = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_extInfo_itemId_represent","{}");

        Map<String,Object> screenItemBaseInfoMap = JsonUtil.parseObject(screenItemBaseInfo,Map.class);

        Map<String,Object>   itemBaseConfig = new HashMap<>();
        itemBaseConfig.putAll(screenItemBaseInfoMap);
        itemBaseConfig.put("screenItemId",param.getScreenItemId());
        itemBaseConfig.put("screenItemName",param.getScreenItemName());

        Map<String,Object>  parameterMap =new HashMap<>();
        parameterMap.put("sceneCode",param.getSceneCode());
        parameterMap.put("routerCode",param.getRouterCode());
        parameterMap.put("bizCode",param.getBizCode());
        parameterMap.put("knowledgeId",param.getKnowledgeId());
        parameterMap.put("drugCompany",param.getDrugCompany());
        itemBaseConfig.put("parameterMap",parameterMap);
        itemBaseConfig.put("businessFlag",param.getBusinessFlag());


        Map<String,Object> screenItemExtInfoMap = JsonUtil.parseObject(screenItemExtInfo,Map.class);
        String chatBotPin = (String) screenItemBaseInfoMap.getOrDefault("chatBotPin",null);

        Map<String,Object>   itemExtInfoConfig =new HashMap<>();
        itemExtInfoConfig.put("chatTitleImg",param.getScreenItemNameImg());
        itemExtInfoConfig.putAll(param.getExtInfo());
        if (MapUtil.isNotEmpty(screenItemExtInfoMap)){
            itemExtInfoConfig.putAll(screenItemExtInfoMap);
        }

        Map<String,Object> roleInfo = (Map<String, Object>) screenItemExtInfoMap.getOrDefault("roleInfo",new HashMap<>());
        List<Map<String,Object>>  rolesListMap = (List<Map<String, Object>>) roleInfo.getOrDefault("roles",new ArrayList<>());

        Map<String,Object> roles0 =rolesListMap.get(0);
        roles0.put("name",param.getScreenItemName());
        roleInfo.put("roles",rolesListMap);
        itemExtInfoConfig.put("roleInfo",roleInfo);

        ScreenItemUpdateParam configParam =new ScreenItemUpdateParam();
        configParam.setItemId(param.getScreenItemId());
        configParam.setPin(param.getOperatorPin());
        configParam.setProductCode((String) screenItemBaseInfoMap.getOrDefault("productCode",null));
        configParam.setRoleCode((String) screenItemBaseInfoMap.getOrDefault("roleCode",null));
        configParam.setAiSceneCode(param.getSceneCode());
        configParam.setName(param.getScreenItemName());
        configParam.setBusinessFlag(param.getBusinessFlag());
        configParam.setItemConfig(JsonUtil.toJSONString(itemBaseConfig));
        configParam.setItemExtConfig(JsonUtil.toJSONString(itemExtInfoConfig));

        // 后续增加其他逻辑
        ScreenItemDTO screenItemDTO = screenItemConfigClientRpc.saveScreenItem(configParam);
        if (Objects.isNull(screenItemDTO)){

            logger.error("ChatbotCreateOrUpdateScreenItemInfoVega.run saveScreenItem异常-返回结果为空");
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        itemBaseConfig.put("screenItemId",screenItemDTO.getItemId());
        configParam.setItemId(screenItemDTO.getItemId());


        ScreenItemInfoDTO  screenItemInfoDTO =new ScreenItemInfoDTO();
        screenItemInfoDTO.setScreenItemId(screenItemDTO.getItemId());
        screenItemInfoDTO.setScreenItemName(screenItemDTO.getName());
        screenItemInfoDTO.setChatBotPin(chatBotPin);
        screenItemInfoDTO.setTenantType("JD8888");
        screenItemInfoDTO.setScreenItemNameImg(param.getScreenItemNameImg());

        screenItemInfoDTO.setExtInfo(itemExtInfoConfig);


        // 存储缓存
        String chatBotItemConfigCacheKey = RobotRedisKeyUtil.getChatBotItemConfigCacheKey(screenItemDTO.getItemId());
        jimRedisService.setEx(chatBotItemConfigCacheKey, ChatbotJsonUtils.toJSONString(screenItemDTO),30, TimeUnit.DAYS);

        return screenItemInfoDTO;
    }
}
