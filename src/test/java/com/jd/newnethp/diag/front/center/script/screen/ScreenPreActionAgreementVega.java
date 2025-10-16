package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenPreActionConfig;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenPreActionItem;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * Created with JD.com
 * link : 用户协议
 *
 * @Author: sunkuankuan1
 * @Date: 2023/10/17/17:36
 * @Description: 检测工具-检测项详情-校验用户协议脚本
 */
public class ScreenPreActionAgreementVega extends SingletonScript {

    private String SCRIPT_KEY = ScreenPreActionAgreementVega.class.getSimpleName();

    private String KEY_AGREEMENT_VERSION = "diagId";
    private String KEY_AGREEMENT_ID = "operateType";
    private String KEY_NOT_PASS = "NotPass";
    /**
     * 算法服务
     */
    @Autowired
    UserOperateMarkExportRpc userOperateMarkExportRpc;

    /**
     * 运行
     *
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("ScreenPreActionAgreementVega-->inter");
        Map<String, Object> result = new HashMap<>();
        try {
            //获取pin
            String pin = null;
            if (binding.hasVariable("pin")) {
                pin = (String) binding.getVariable("pin");
            }
            if (StringUtil.isBlank(pin)) {
                logger.error("ScreenPreActionAgreementVega paramObj.pin is blank");
                throw new BusinessException(AppBusinessErrorCode.WHITE_PIN_IS_NULL);
            }

            ScreenPreActionConfig preActionConfig = null;
            if (binding.hasVariable("param")) {
                preActionConfig = (ScreenPreActionConfig) binding.getVariable("param");
            }
            logger.info("获取preActionConfig配置={}", JSON.toJSONString(preActionConfig));
            if (Objects.isNull(preActionConfig)) {
                logger.error("ScreenPreActionAgreementVega paramObj.screenItemInfo is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Optional<ScreenPreActionItem> actionItemOp = getScriptInputMap(SCRIPT_KEY, preActionConfig);
            if (actionItemOp.isPresent()) {
                //默认配置文件是正确的
                ScreenPreActionItem screenPreActionItem = actionItemOp.get();
                logger.info("获取screenPreActionItem配置={}", JSON.toJSONString(screenPreActionItem));
                final Map<String, Object> scriptInputMap = screenPreActionItem.getScriptInputMap();
                if (!isAgree(pin,(Long) scriptInputMap.get(KEY_AGREEMENT_ID),(Long) scriptInputMap.get(KEY_AGREEMENT_VERSION))) {
                    result.put(SCRIPT_KEY, KEY_NOT_PASS);
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        } catch (BusinessException e) {
            logger.error("ScreenPreActionAgreementVega#run BusinessException", e);
//            result.put(SCRIPT_KEY, KEY_NOT_PASS);
        } catch (Exception e) {
            logger.error("ScreenPreActionAgreementVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREEN_PRE_ACTION_AGREEMENT_VEGA_ERROR
                    , String.format("ScreenPreActionAgreementVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
//            result.put(SCRIPT_KEY, KEY_NOT_PASS);
        }
        logger.info("ScreenPreActionAgreementVega--result={}", com.alibaba.fastjson.JSON.toJSONString(result));
        return result;

    }
    //是否已同意协议
    private boolean isAgree(String userPin,Long agreementId,Long agreementVersion){
        UserOperateMarkDTO operateMarkDTO = new UserOperateMarkDTO();
        operateMarkDTO.setDiagId(agreementVersion);
        operateMarkDTO.setPin(String.format("%s_%s", userPin, agreementVersion));

        operateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        operateMarkDTO.setOperateType(agreementId);
        operateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        logger.info("用户协议校验,入参={}", JSON.toJSONString(operateMarkDTO));
        boolean read = userOperateMarkExportRpc.isRead(operateMarkDTO);
        logger.info("用户协议校验,出参={}",read);
        return read;
    }

    private Optional<ScreenPreActionItem> getScriptInputMap(String scriptKey, ScreenPreActionConfig preActionConfig) {
        List<ScreenPreActionItem> checkQueue = preActionConfig.getCheckQueue();
        if (CollectionUtil.isNotEmpty(checkQueue)) {
            Optional<ScreenPreActionItem> scriptInputMapOp = checkQueue.stream()
                    .filter(i -> i.getScript().equalsIgnoreCase(scriptKey)).findAny();
            if (scriptInputMapOp.isPresent()) {
                return scriptInputMapOp;
            }
        }
        return Optional.empty();
    }

}
