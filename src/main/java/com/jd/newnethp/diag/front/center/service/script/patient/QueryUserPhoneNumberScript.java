package com.jd.newnethp.diag.front.center.service.script.patient;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.security.tdeclient.TDEClient;
import com.jd.tp.common.utils.Objects;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author liliting1
 * @Date 2024/2/5
 * @Description:
 * @Version 1.0
 */
public class QueryUserPhoneNumberScript extends SingletonScript {

    @Resource
    private NethpDiagInfoRpc nethpDiagInfoRpc;

    @Resource
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc ;

    @Resource
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("QueryUserPhoneNumberScript,run,binding={}", JSONObject.toJSONString(binding));
        String pin = (String) binding.getVariable("pin");
        if (StringUtil.isEmpty(pin)){
            return null;
        }
        Object patientId = binding.getVariable("patientId");
        if (Objects.isNull(patientId)){
            return null;
        }
        PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(pin, (Long)patientId);
        if (patientBaseInfoDTO == null){
            return null;
        }
        String phoneEncrypted = patientBaseInfoDTO.getPhoneEncrypted();
        String phoneNo = this.acesDecryptString(phoneEncrypted);
        if (StringUtil.isEmpty(phoneNo)){
             phoneNo = nethpDiagInfoRpc.getMobileByPin(pin);
        }
        Map resultMap = new HashMap();
        resultMap.put("clearPhone", phoneNo);
        resultMap.put("maskPhone", patientBaseInfoDTO.getPhoneMask());

        return resultMap;
    }

    /**
     * aces解密
     * @param plstr
     * @return
     */
    public String acesDecryptString(String plstr) {
        String deStr = plstr;
        String aces_token = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ACES_TOKEN, "");
        if (StringUtil.isBlank(aces_token)) {
            throw new BusinessException(AppBusinessErrorCode.ACES_TOKEN_EXCEPTION);
        }
        JSONObject tokenConfig = JsonUtil.parseObject(aces_token);
        String token = tokenConfig.getString("token");
        if (StringUtil.isBlank(token)) {
            throw new BusinessException(AppBusinessErrorCode.ACES_TOKEN_EXCEPTION);
        }
        TDEClient client;
        try {
            client = TDEClient.getInstance(token, true);
            // 解密得到明文
            deStr = client.decryptString(plstr);
            logger.info("PatientHealthFileServiceImpl-->aces|解密得到的明文deStr:{}", deStr);
        } catch (Exception e) {
            logger.info("PatientHealthFileServiceImpl-->aces|无法解密", e);
            throw new BusinessException(AppBusinessErrorCode.ACES_DECODE_EXCEPTION);
        }
        return deStr;
    }
}
