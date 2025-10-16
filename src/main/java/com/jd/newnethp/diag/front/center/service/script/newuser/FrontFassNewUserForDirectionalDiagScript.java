package com.jd.newnethp.diag.front.center.service.script.newuser;

import cn.hutool.core.util.ObjectUtil;
import com.jd.health.management.platform.employee.export.dto.ExpectPlusBeneficialRemainDTO;
import com.jd.health.management.platform.employee.export.param.PlusRightsParam;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.service.newuser.dto.NewUserCheckVegaResultDTO;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.PlusRightsExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserDirectionalDiagServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.DirectionalDiagNewUserDataDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 新人服务：定向问诊 查询是否符合定向问诊新用户优惠券发放的新人限制
 * 根据sceneCode调用判断是否是新人的脚本 然后返回对应的要校验的内容或者直接判断好了返回是否是新人的标识
 * 新人判断底数大数据给推，是黑名单，不灌券的，然后实时监听问诊单事件，如果是符合的人医付费定向问诊单 || 诊后报道的已完成事件就写入黑名单
 * @date  2024-12-18
 * @author liuxiaoye9
 */
public class FrontFassNewUserForDirectionalDiagScript extends SingletonScript {

    /**
     * 新人视频服务的远程调用接口，用于获取新人相关信息。
     */
    @Autowired
    private NewUserDirectionalDiagServiceExportRpc newUserDirectionalDiagServiceExportRpc;

    /**
     * 缓存
     */
    @Resource
    private JimRedisService jimRedisService;
    @Autowired
    private PlusRightsExportServiceRpc plusRightsExportServiceRpc;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassNewUserForDirectionalDiagScript->入参为={}", JsonUtil.toJSONString(binding));
        // 判断场景和用户PIN是否为空
        if (!binding.hasVariable("sceneCode") || !binding.hasVariable("userPin")) {
            logger.error("FrontFassNewUserForDirectionalDiagScript->没有传sceneCode业务新人场景，不处理！");
            return null;
        }
        NewUserCheckVegaResultDTO newUserCheckVegaResultDTO = new NewUserCheckVegaResultDTO();
        // 新人前置判断，是plus身份就不是新人
        try {
            PlusRightsParam param = new PlusRightsParam();
            param.setUserPin(binding.getVariable("userPin").toString());
            param.setIsQueryVirtualRight(true);
            ExpectPlusBeneficialRemainDTO remainDTO = plusRightsExportServiceRpc.queryExpectPlusRightsRemain(param);
            boolean isPlus = Objects.nonNull(remainDTO) && Objects.nonNull(remainDTO.getTotalCount()) && remainDTO.getTotalCount() > 0;
            if (isPlus) {
                logger.info("FrontFassNewUserForDirectionalDiagScript->用户是plus身份，不是定向新人！");
                newUserCheckVegaResultDTO.setDiagId(999999999L);
                newUserCheckVegaResultDTO.setIsNewUserFlag(0);
                return newUserCheckVegaResultDTO;
            }
        } catch (Exception e) {
            logger.error("FrontFassNewUserForDirectionalDiagScript->查询plus身份异常！", e);
        }

        // 查复诊系统的数据库 判断是否是新人
        DirectionalDiagNewUserDataDTO directionalDiagNewUserDataDTO = new DirectionalDiagNewUserDataDTO();
        directionalDiagNewUserDataDTO.setUserPin((String) binding.getVariable("userPin"));
        DirectionalDiagNewUserDataDTO directionalDiagNewUserDataDTO1 = newUserDirectionalDiagServiceExportRpc.queryDirectionalDiagInfoByUserPin(directionalDiagNewUserDataDTO);
        logger.info("FrontFassNewUserForDirectionalDiagScript-queryDirectionalDiagInfoByUserPin->directionalDiagNewUserDataDTO1={}", JsonUtil.toJSONString(directionalDiagNewUserDataDTO1));
        if(ObjectUtil.isEmpty(directionalDiagNewUserDataDTO1) || null == directionalDiagNewUserDataDTO1.getDiagId()){
            // 统计每天多少用户符合定向新
            String cacheUserCountKey = "cacheUserCountKey_newUserDirectional_"+directionalDiagNewUserDataDTO.getUserPin()+ FrontDateUtil.getStringFromDate(new Date());
            String cacheUserCount = jimRedisService.get(cacheUserCountKey);
            if (StringUtil.isNotEmpty(cacheUserCount)) {

            }else{
                // 统计每天多少用户符合定向新
                String cacheCountKey = "cacheCountKey_newUserDirectional_"+ FrontDateUtil.getStringFromDate(new Date());
                String cacheCount = jimRedisService.get(cacheCountKey);
                logger.info("FrontFassNewUserForDirectionalDiagScript-统计每天多少用户符合定向新cacheCountKey={},->cacheCount={}",cacheCountKey,cacheCount);

                if (StringUtil.isNotEmpty(cacheCount)) {
                    jimRedisService.incBy(cacheCountKey,1L);
                }else{
                    jimRedisService.setEx(cacheCountKey,"1",15,TimeUnit.DAYS) ;
                }
                jimRedisService.setEx(cacheUserCountKey,"1",2, TimeUnit.DAYS) ;
            }
            // 是新人
            newUserCheckVegaResultDTO.setIsNewUserFlag(1);
            logger.info("FrontFassNewUserForDirectionalDiagScript-queryDirectionalDiagInfoByUserPin->newUserCheckVegaResultDTO={}", JsonUtil.toJSONString(newUserCheckVegaResultDTO));
            return newUserCheckVegaResultDTO;
        }
        // 统计每天多少用户符合定向新
        String cacheUserCountKey = "cacheNotUserCountKey_newUserDirectional_"+directionalDiagNewUserDataDTO.getUserPin()+ FrontDateUtil.getStringFromDate(new Date());
        String cacheUserCount = jimRedisService.get(cacheUserCountKey);
        if (StringUtil.isNotEmpty(cacheUserCount)) {

        }else{
            // 统计每天多少用户符合定向新
            String cacheCountKey = "cacheNotCountKey_newUserDirectional_"+ FrontDateUtil.getStringFromDate(new Date());
            String cacheCount = jimRedisService.get(cacheCountKey);
            logger.info("FrontFassNewUserForDirectionalDiagScript-统计每天多少用户不符合定向新cacheCountKey={},->cacheCount={}",cacheCountKey,cacheCount);

            if (StringUtil.isNotEmpty(cacheCount)) {
                jimRedisService.incBy(cacheCountKey,1L);
            }else{
                jimRedisService.setEx(cacheCountKey,"1",15,TimeUnit.DAYS) ;
            }
            jimRedisService.setEx(cacheUserCountKey,"1",2, TimeUnit.DAYS) ;
        }
        // 不是新人
        newUserCheckVegaResultDTO.setDiagId(directionalDiagNewUserDataDTO1.getDiagId());
        newUserCheckVegaResultDTO.setIsNewUserFlag(0);
        logger.info("FrontFassNewUserForDirectionalDiagScript-queryDirectionalDiagInfoByUserPin->newUserCheckVegaResultDTO={}", JsonUtil.toJSONString(newUserCheckVegaResultDTO));
        return newUserCheckVegaResultDTO;
    }

}
