package com.jd.newnethp.diag.front.center.service.script.newuser;

import cn.hutool.core.util.ObjectUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.newuser.dto.NewUserCheckVegaResultDTO;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserVideoServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.VideoDiagNewUserDataDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 根据sceneCode调用判断是否是新人的脚本 然后返回对应的要校验的内容或者直接判断好了返回是否是新人的标识
 * 新人判断底数大数据给推，是黑名单，不灌券的，然后实时监听问诊单事件，如果是视频问诊单的进行中已完成事件就写入黑名单
 * 新人服务：视频问诊判断是否是新人的脚本
 * @author liuxiaoye9
 */
public class FrontFassNewUserForVideoClinicScript extends SingletonScript {

    /**
     * 新人视频服务的远程调用接口，用于获取新人相关信息。
     */
    @Autowired
    private NewUserVideoServiceExportRpc newUserVideoServiceExportRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassNewUserForVideoClinicScript->入参为={}", JsonUtil.toJSONString(binding));
        // 判断场景和用户PIN是否为空
        if (Objects.isNull(binding.hasVariable("sceneCode")) || Objects.isNull(binding.hasVariable("userPin"))) {
            logger.error("FrontFassNewUserForVideoClinicScript->没有传sceneCode业务新人场景，不处理！");
            return null;
        }
        // 查复诊系统的数据库 判断是否是新人
        VideoDiagNewUserDataDTO videoDiagNewUserDataDTO = new VideoDiagNewUserDataDTO();
        videoDiagNewUserDataDTO.setUserPin((String) binding.getVariable("userPin"));
        VideoDiagNewUserDataDTO videoDiagNewUserDataDTO1 = newUserVideoServiceExportRpc.queryVideoDiagInfoByUserPin(videoDiagNewUserDataDTO);
        logger.info("FrontFassNewUserForVideoClinicScript-queryVideoDiagInfoByUserPin->videoDiagNewUserDataDTO1={}", JsonUtil.toJSONString(videoDiagNewUserDataDTO1));
        NewUserCheckVegaResultDTO newUserCheckVegaResultDTO = new NewUserCheckVegaResultDTO();
        if(ObjectUtil.isEmpty(videoDiagNewUserDataDTO1) || null == videoDiagNewUserDataDTO1.getDiagId()){
            // 是新人
            newUserCheckVegaResultDTO.setIsNewUserFlag(1);
            logger.info("FrontFassNewUserForVideoClinicScript-queryVideoDiagInfoByUserPin->newUserCheckVegaResultDTO={}", JsonUtil.toJSONString(newUserCheckVegaResultDTO));
            return newUserCheckVegaResultDTO;
        }
        // 不是新人
        newUserCheckVegaResultDTO.setDiagId(videoDiagNewUserDataDTO1.getDiagId());
        newUserCheckVegaResultDTO.setIsNewUserFlag(0);
        logger.info("FrontFassNewUserForVideoClinicScript-queryVideoDiagInfoByUserPin->newUserCheckVegaResultDTO={}", JsonUtil.toJSONString(newUserCheckVegaResultDTO));
        return newUserCheckVegaResultDTO;
    }

}
