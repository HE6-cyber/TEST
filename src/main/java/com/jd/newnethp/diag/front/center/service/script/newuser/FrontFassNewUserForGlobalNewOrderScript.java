package com.jd.newnethp.diag.front.center.service.script.newuser;

import cn.hutool.core.util.ObjectUtil;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.newuser.dto.NewUserCheckVegaResultDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.user.marketing.tags.domain.domain.Result;
import com.jd.user.marketing.tags.domain.domain.UsertagsResultMap;
import com.jd.user.marketing.tags.domain.model.UserMarketingBatchModel;
import com.jd.user.marketing.tags.domain.model.UserMarketingParamModel;
import com.jdh.inter.wrapper.export.newuser.NewUserTagsExportWrapper;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 新人服务：京东新用户 判断是否是新人的脚本
 * 个性化的服务脚本， 根据sceneCode调用 然后返回对应的要校验的内容 如果是调用接口能直接查清楚是否是新人，就直接返回isNewUserFlag标识
 * 如果不能直接判断是否是新人
 * @author liuxiaoye9
 */
public class FrontFassNewUserForGlobalNewOrderScript extends SingletonScript {

    /**
     * 新人视频服务的远程调用接口，用于获取新人相关信息。
     */
    @Resource
    private NewUserTagsExportWrapper newUserTagsExportWrapper;

    /**
     * 主站接口分配的source
     */
    private final String source = "0268";

    /**
     * 主站接口的站点
     */
    private final String site = "cn";

    /**
     * 主站接口入参：全站新的tagtype
     */
    private final String GLOBAL_NEW_ORDER_TAG_TYPE = "global_new_order";

    /**
     * 主站接口入参：全站新的markingId
     */
    private final String GLOBAL_NEW_ORDER_MARKING_ID = "allJdNewUser";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassNewUserForGlobalNewOrderScript->入参为={}", JsonUtil.toJSONString(binding));
        // 判断场景和用户PIN是否为空
        if (Objects.isNull(binding.getVariable("sceneCode")) || Objects.isNull(binding.getVariable("userPin"))) {
            logger.error("FrontFassNewUserForGlobalNewOrderScript->没有传sceneCode业务新人场景，不处理！");
            return null;
        }
        // 查wrapper接口 判断是否是新人
        UserMarketingBatchModel userMarketingBatchModel = new UserMarketingBatchModel();
        userMarketingBatchModel.setPin((String) binding.getVariable("userPin"));
        userMarketingBatchModel.setSite(site);
        userMarketingBatchModel.setSource(source);
        List<UserMarketingParamModel> paramModels = new ArrayList<>();
        UserMarketingParamModel userMarketingParamModel = new UserMarketingParamModel();
        userMarketingParamModel.setMarkingId(GLOBAL_NEW_ORDER_MARKING_ID);
        userMarketingParamModel.setTagType(GLOBAL_NEW_ORDER_TAG_TYPE);
        paramModels.add(userMarketingParamModel);
        userMarketingBatchModel.setParamModels(paramModels);
        NhpClientInfo nhpClientInfo = new NhpClientInfo();
        nhpClientInfo.setAppCode(FrontConstant.JDOS_APP_NAME);
        nhpClientInfo.setClientIp(IpUtil.getInetAddressNoException(false));
        logger.info("FrontFassNewUserForGlobalNewOrderScript->batchValidUser-userMarketingBatchModel={}", JsonUtil.toJSONString(userMarketingBatchModel));
        //  查询主站接口判断是否是全站新
        Result<UsertagsResultMap> usertagsResultMap = newUserTagsExportWrapper.batchValidUser(nhpClientInfo,userMarketingBatchModel);
        logger.info("FrontFassNewUserForGlobalNewScript->batchValidUser-usertagsResultMap={}", JsonUtil.toJSONString(usertagsResultMap));
        UsertagsResultMap usertagsResultData = new UsertagsResultMap();
        if (null!=usertagsResultMap && usertagsResultMap.getSuccess()) {
            usertagsResultData = usertagsResultMap.getData();
        }
        logger.info("FrontFassNewUserForGlobalNewOrderScript->batchValidUser-usertagsResultMap={}", JsonUtil.toJSONString(usertagsResultMap));
        NewUserCheckVegaResultDTO newUserCheckVegaResultDTO = new NewUserCheckVegaResultDTO();
        if(ObjectUtil.isNotEmpty(usertagsResultData)){
            Map<String, Boolean> validUserMap = usertagsResultData.getValidUserMap();
            if(ObjectUtil.isNotEmpty(validUserMap) && validUserMap.containsKey(GLOBAL_NEW_ORDER_MARKING_ID)){
                if(validUserMap.get(GLOBAL_NEW_ORDER_MARKING_ID)){
                    // 是新人
                    newUserCheckVegaResultDTO.setIsNewUserFlag(1);
                    logger.info("FrontFassNewUserForGlobalNewOrderScript-batchValidUser->newUserCheckVegaResultDTO={}", JsonUtil.toJSONString(newUserCheckVegaResultDTO));
                    return newUserCheckVegaResultDTO;
                }
            }
        }
        // 不是新人
        newUserCheckVegaResultDTO.setIsNewUserFlag(0);
        logger.info("FrontFassNewUserForGlobalNewOrderScript-batchValidUser->newUserCheckVegaResultDTO={}", JsonUtil.toJSONString(newUserCheckVegaResultDTO));
        return newUserCheckVegaResultDTO;
    }

}
