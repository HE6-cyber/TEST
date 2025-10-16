package com.jd.newnethp.diag.front.center.service.utils;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Classname UserBeneficialUtil
 * @Description 权益属性提取工具类
 * @Date 2023/5/19 10:21 上午
 * @Created by xuheng
 */
public class UserBeneficialUtil {
    private static final Logger logger = LogUtil.getLogger(UserBeneficialUtil.class);

    /**
     * 问诊单类型属性id
     */
    private static Long DIAGTYPE_PROPSID=138608536715265L;
    /**
     * 问诊单场景值属性id
     */
    private static Long DIAGSCENE_PROPSID=1662269514905L;
    /**
     * @param userBeneficialDTO
     * 获取权益对应的问诊单类型diagType
     * @return
     */
    public static Integer getDiagType(UserBeneficialDTO userBeneficialDTO){
        if (userBeneficialDTO != null && CollectionUtil.isEmpty(userBeneficialDTO.getRightProps())){
            logger.info("UserBeneficialUtil#getDiagType.RightProps is null");
            return null;
        }
        Map<Long, RightPropsRelationDTO> map = new HashMap<>();
        try {
            map = userBeneficialDTO.getRightProps().stream().collect(Collectors.toMap(RightPropsRelationDTO::getPropId, Function.identity(), (key1, key2) -> key2));
        } catch (Exception e) {
            logger.error("UserBeneficialUtil#getDiagType.RightProps to map is error.",e);
        }
        RightPropsRelationDTO rightPropsRelationDTO = map.get(DIAGTYPE_PROPSID);
        if (rightPropsRelationDTO == null){
            logger.info("UserBeneficialUtil#getDiagType.RightProps 138608536715265L is null");
            return null;
        }

        String propvalueName = rightPropsRelationDTO.getPropvalueName();
        if (StringUtil.isEmpty(propvalueName)){
            logger.info("UserBeneficialUtil#getDiagType.RightProps propvalueName is null");
            return null;
        }
        Integer diagType = null;
        try {
            diagType = Integer.valueOf(propvalueName);
        } catch (Exception e) {
            logger.error("UserBeneficialUtil#getDiagType.RightProps propvalueName not number");
        }
        return diagType;
    }

    /**
     * @param userBeneficialDTO
     * 获取权益对应的问诊单场景getDiagScene
     * @return
     */
    public static Integer getDiagScene(UserBeneficialDTO userBeneficialDTO){
        if (userBeneficialDTO != null && CollectionUtil.isEmpty(userBeneficialDTO.getRightProps())){
            logger.info("UserBeneficialUtil#getDiagScene.RightProps is null");
            return null;
        }
        Map<Long, RightPropsRelationDTO> map = new HashMap<>();
        try {
            map = userBeneficialDTO.getRightProps().stream().collect(Collectors.toMap(RightPropsRelationDTO::getPropId, Function.identity(), (key1, key2) -> key2));
        } catch (Exception e) {
            logger.error("UserBeneficialUtil#getDiagScene.RightProps to map is error.",e);
        }
        RightPropsRelationDTO rightPropsRelationDTO = map.get(DIAGSCENE_PROPSID);
        if (rightPropsRelationDTO == null){
            logger.info("UserBeneficialUtil#getDiagScene.RightProps 1662269514905L is null");
            return null;
        }

        String propvalueName = rightPropsRelationDTO.getPropvalueName();
        if (StringUtil.isEmpty(propvalueName)){
            logger.info("UserBeneficialUtil#getDiagScene.RightProps propvalueName is null");
            return null;
        }
        Integer diagType = null;
        try {
            diagType = Integer.valueOf(propvalueName);
        } catch (Exception e) {
            logger.error("UserBeneficialUtil#getDiagScene.RightProps propvalueName not number");
        }
        return diagType;
    }

    /**
     * 校验plus用户权益是否有效
     *
     * @param userBeneficialDTO 权益信息
     * @return
     */
    public static Boolean validateUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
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
            logger.error("UserBeneficialUtil--> validateUserBeneficial is error", t);
        }

        return false;
    }

    public static UserBeneficialDTO getSumCountBeneficial(List<UserBeneficialDTO> userBeneficialDTOS){
        if(CollectionUtil.isEmpty(userBeneficialDTOS)){
            return null;
        }
        UserBeneficialDTO userBeneficialDTO = null;
        Map<String,Integer> realTotalCountMap = Maps.newHashMap();
        Map<String,Integer> realResidueCountMap = Maps.newHashMap();
        Map<String,Integer> virtualTotalCountMap = Maps.newHashMap();
        Map<String,Integer> virtualResidueCountMap = Maps.newHashMap();
        for (UserBeneficialDTO item : userBeneficialDTOS) {
            Boolean check = validateUserBeneficial(item);
            logger.info("UserBeneficialUtil-->getSumCountBeneficial-validateUserBeneficial,beneficialId:{},result:{}",item.getBeneficialId(),check);
            if(check){
                Map<String, Object> extend = item.getExtend();
                if(MapUtils.isNotEmpty(extend) && extend.containsKey("specialFlag") && Objects.equals("virtualRight",extend.get("specialFlag"))){
                    // 假权益
                    virtualTotalCountMap.put(String.valueOf(item.getPackageId()),item.getTotalCount());
                    virtualResidueCountMap.put(String.valueOf(item.getPackageId()),item.getResidueCount());
                }else{
                    // 真权益
                    realTotalCountMap.put(String.valueOf(item.getPackageId()),item.getTotalCount());
                    realResidueCountMap.put(String.valueOf(item.getPackageId()),item.getResidueCount());
                }
                if(Objects.isNull(userBeneficialDTO)){
                    userBeneficialDTO = item;
                }
            }
        }
        if(Objects.nonNull(userBeneficialDTO)){
            logger.info("UserBeneficialUtil-->getSumCountBeneficial-realTotalCountMap:{},realResidueCountMap:{},virtualTotalCountMap:{},virtualResidueCountMap:{}",
                    JsonUtil.toJSONString(realTotalCountMap),JsonUtil.toJSONString(realResidueCountMap),JsonUtil.toJSONString(virtualTotalCountMap),JsonUtil.toJSONString(virtualResidueCountMap));
            // 找真权益
            if(MapUtils.isNotEmpty(realTotalCountMap)){
                userBeneficialDTO.setTotalCount(realTotalCountMap.values().stream().reduce(Integer::sum).orElse(0));
                userBeneficialDTO.setResidueCount(realResidueCountMap.values().stream().reduce(Integer::sum).orElse(0));
            }else{
                userBeneficialDTO.setTotalCount(virtualTotalCountMap.values().stream().reduce(Integer::sum).orElse(0));
                userBeneficialDTO.setResidueCount(virtualResidueCountMap.values().stream().reduce(Integer::sum).orElse(0));
            }
        }
        return userBeneficialDTO;
    }
}
