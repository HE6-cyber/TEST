package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.doctor.diag.doctorpatient.export.crm.dto.GetQrCodeImageDTO;
import com.jd.nethp.doctor.diag.doctorpatient.export.crm.param.GetQrCodeImageParam;
import com.jd.newnethp.diag.front.center.common.domain.JPeasRequestParam;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctorpatient.QrCodeExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.jingbean.JingBeanJsfFacadeRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 分享医生领取京豆
 * FrontFassIncomeJingBeansByShareDoctor
 * @date 2023-04-25 01:34
 */
public class IncomeJingBeansByShareDoctor extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private QrCodeExportRpc qrCodeExport;

    @Autowired
    private JingBeanJsfFacadeRpc jingBeanJsfFacadeRpc;

    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Autowired
    private DiagDetailExportRpc detailExportRpc;

    @Autowired
    private EnvUtil envUtil;

    private static final String ENTRY = "Askdoc_Appraise";

    /**
     * 生成环境医生主页地址
     */
    private static final String DOCTOR_URL_OL = "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=";

    /**
     * 预发环境医生主页地址
     */
    private static final String DOCTOR_URL_YF = "https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId=";

    /**
     * 京豆个数
     */
    private static final Integer amount = 50;

    @Override
    public Object run(Binding binding) {
        Map result = new HashMap();
        try {
            Map variables = binding.getVariables();
            if(MapUtils.isEmpty(variables)){
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            JSONObject param = new JSONObject(variables);
            Long diagId = param.getLong("diagId");
            String userPin = param.getString("pin");
            if(StringUtil.isBlank(userPin) || diagId == null){
                result.put("result", false);
                return result;
            }
            Integer type = param.getInteger("type");
            DiagDetailDTO diagDetailDTO = detailExportRpc.getNethpDiagDetailByDiagId(diagId, userPin);
            if(diagDetailDTO == null || diagDetailDTO.getDiagInfoDTO() == null || !Objects.equals(diagDetailDTO.getDiagInfoDTO().getUserPin(), userPin)){
                result.put("result", false);
                return result;
            }
            String DOCTOR_URL = envUtil.isYfb() ? DOCTOR_URL_YF : DOCTOR_URL_OL;
            UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
            userOperateMarkDTO.setOperateType(56L);
            userOperateMarkDTO.setSpare(0L);
            userOperateMarkDTO.setPin(String.format("%s_%s", userPin, diagId));
            Boolean read = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
            result.put("result", read);
            result.put("amount", amount);
            if(Objects.equals(type, 1)){
                GetQrCodeImageParam getQrCodeImageParam = new GetQrCodeImageParam();
                //目前是待接诊不可能访问该接口，所以ReceptionDoctorId不可能为空。
                Long doctorId = diagDetailDTO.getDiagInfoDTO().getReceptionDoctorId() != null ? diagDetailDTO.getDiagInfoDTO().getReceptionDoctorId() : diagDetailDTO.getDiagInfoDTO().getDoctorId();
                getQrCodeImageParam.setBusinessCode(doctorId.toString());
                getQrCodeImageParam.setBusinessType("3");
                getQrCodeImageParam.setCacheTime(24*60*60L);
                String url = DOCTOR_URL + doctorId + "&hy_entry=" + ENTRY;
                getQrCodeImageParam.setUrl(url);
                GetQrCodeImageDTO getQrCodeImageDTO = qrCodeExport.getQrCodeImage(getQrCodeImageParam);
                result.put("qrUrl", getQrCodeImageDTO.getQrUrl());
                result.put("url", url);
            }
            if(!read && Objects.equals(type, 2)){
                //发放京豆
                Boolean s = jingBeanJsfFacadeRpc.incomeBeans(buildJPeasRequestParam(userPin, diagId));
                if(BooleanUtils.isTrue(s)){
                    //如果发放成功了，就标记已发放
                    userOperateMarkExportRpc.markRead(userOperateMarkDTO);
                }
                result.put("result", true);
            }
        } catch (Exception e) {
            logger.error("BNHFQuestionnaireResultDoctorShare->run,error", e);
            result.put("result", false);
        }
        return result;
    }

    private JPeasRequestParam buildJPeasRequestParam(String userPin, Long diagId){
        JPeasRequestParam jPeasRequestParam = new JPeasRequestParam();
        jPeasRequestParam.setUserPin(userPin);
        jPeasRequestParam.setCallerId("767");
        jPeasRequestParam.setBusinessId("1604404");
        jPeasRequestParam.setTopBusinessId("10000");
        jPeasRequestParam.setSecondBusinessId("10105");
        jPeasRequestParam.setKey("7da4ea6ab2da4431a891f19b84b5c50b");
        jPeasRequestParam.setAmount(amount);
        jPeasRequestParam.setBusinessBill1(diagId +"");
        jPeasRequestParam.setTitle("皮肤医院专属激励");
        return jPeasRequestParam;
    }

}
