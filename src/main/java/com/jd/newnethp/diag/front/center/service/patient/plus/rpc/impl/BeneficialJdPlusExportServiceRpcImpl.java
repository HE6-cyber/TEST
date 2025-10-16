package com.jd.newnethp.diag.front.center.service.patient.plus.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.CheckAndGetPlusBeneficialDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.medicine.settlement.purse.export.plus.BeneficialJdPlusExportService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 请填写类的描述
 *
 * @author wangyongpeng11
 * @date 2019-12-20 16:33
 */
@Service
public class BeneficialJdPlusExportServiceRpcImpl implements BeneficialJdPlusExportServiceRpc {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 自动注入外部依赖方法
     */
    @Autowired
    private BeneficialJdPlusExportService beneficialJdPlusExportService;

    /**
     * @param userPin 用户pin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.BeneficialJdPlusExportServiceRpcImpl.checkCanGetPlusBeneficial", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CheckAndGetPlusBeneficialDTO checkCanGetPlusBeneficial(String userPin) {
        logger.info("BeneficialJdPlusExportServiceRpcImpl-->checkCanGetPlusBeneficial before rcp call| userPin={}", userPin);
        CheckAndGetPlusBeneficialDTO result = new CheckAndGetPlusBeneficialDTO();         // 初始默认值
        if (userPin == null){
            return result;
        }
        // 直接远程rpc调用外部服务实现
        JsfResult<CheckAndGetPlusBeneficialDTO> jsfResult = beneficialJdPlusExportService.checkCanGetPlusBeneficial(userPin);
        logger.info("BeneficialJdPlusExportServiceRpcImpl-->checkCanGetPlusBeneficial after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * @param userPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.BeneficialJdPlusExportServiceRpcImpl.getPlusBeneficial", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean getPlusBeneficial(String userPin) {
        logger.info("BeneficialJdPlusExportServiceRpcImpl-->getPlusBeneficial before rcp call| userPin={}", userPin);
        Boolean result = false;         // 初始默认值
        if (userPin == null){
            return result;
        }
        // 直接远程rpc调用外部服务实现
        JsfResult<Boolean> jsfResult = beneficialJdPlusExportService.getPlusBeneficial(userPin);
        logger.info("BeneficialJdPlusExportServiceRpcImpl-->getPlusBeneficial after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.BeneficialJdPlusExportServiceRpcImpl.isPlus", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isPlus(String userPin) {
        logger.info("BeneficialJdPlusExportServiceRpcImpl-->isPlus before rcp call| userPin={}", userPin);
        Boolean result = false;         // 初始默认值
        if (userPin == null){
            return result;
        }
        // 直接远程rpc调用外部服务实现
        JsfResult<Boolean> jsfResult = beneficialJdPlusExportService.isPlus(userPin);
        logger.info("BeneficialJdPlusExportServiceRpcImpl-->isPlus after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.BeneficialJdPlusExportServiceRpcImpl.queryPlusBeneficialRemain", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PlusBeneficialRemainDTO queryPlusBeneficialRemain(PlusBeneficialRemainParamDTO param) {
        try {
            logger.info("BeneficialJdPlusExportServiceRpcImpl->queryPlusBeneficialRemain->param={}", JsonUtil.toJSONString(param));
            if (Objects.isNull(param) || Objects.isNull(param.getUserPin()) || Objects.isNull(param.getBeneficialProvider())) {
                logger.error("BeneficialJdPlusExportServiceRpcImpl->queryPlusBeneficialRemain->param error");
                return null;
            }
            JsfResult<PlusBeneficialRemainDTO> plusBeneficialRemain = beneficialJdPlusExportService.queryPlusBeneficialRemain(param);
            logger.info("BeneficialJdPlusExportServiceRpcImpl->queryPlusBeneficialRemain->plusBeneficialRemain={}", JsonUtil.toJSONString(plusBeneficialRemain));
            if (Objects.nonNull(plusBeneficialRemain) && BusinessErrorCode.SUCCESS.getCode().equals(plusBeneficialRemain.getCode()) && Objects.nonNull(plusBeneficialRemain.getData())) {
                return plusBeneficialRemain.getData();
            }
        } catch (Exception e) {
            logger.error("BeneficialJdPlusExportServiceRpcImpl->queryPlusBeneficialRemain->error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.BeneficialJdPlusExportServiceRpcImpl.queryPlusBeneficialRemainV2", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PlusBeneficialRemainDTO queryPlusBeneficialRemainV2(PlusBeneficialRemainParamDTO param) {
        try {
            logger.info("BeneficialJdPlusExportServiceRpcImpl->queryPlusBeneficialRemainV2->param={}", JsonUtil.toJSONString(param));
            if (Objects.isNull(param) || Objects.isNull(param.getUserPin())) {
                logger.error("BeneficialJdPlusExportServiceRpcImpl->queryPlusBeneficialRemainV2->param error");
                return null;
            }
            JsfResult<PlusBeneficialRemainDTO> plusBeneficialRemain = beneficialJdPlusExportService.queryPlusBeneficialRemain(param);
            logger.info("BeneficialJdPlusExportServiceRpcImpl->queryPlusBeneficialRemainV2->plusBeneficialRemain={}", JsonUtil.toJSONString(plusBeneficialRemain));
            if (Objects.nonNull(plusBeneficialRemain) && BusinessErrorCode.SUCCESS.getCode().equals(plusBeneficialRemain.getCode()) && Objects.nonNull(plusBeneficialRemain.getData())) {
                return plusBeneficialRemain.getData();
            }
        } catch (Exception e) {
            logger.error("BeneficialJdPlusExportServiceRpcImpl->queryPlusBeneficialRemainV2->error", e);
        }
        return null;
    }
}
