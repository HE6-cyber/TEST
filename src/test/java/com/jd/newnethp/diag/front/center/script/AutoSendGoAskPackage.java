package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.ProbePackageExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.service.RightsPackageExport;
import com.jd.newnethp.in.diag.export.probepackage.ProbePackageExport;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

public class AutoSendGoAskPackage extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private RightsPackageExport rightsPackageExport;

    @Autowired
    private ProbePackageExportRpc probePackageExportRpc;
    /**
     * 医患关系已删除
     */
    private final String CODE_RELATION_DEL = "200037";

    private static List<Long> notSendGoAskdoctorIdList = new ArrayList<>();

    static {
        //在这里配置的时候需要找在消息的地方也要配置，newnethp_diag_front_center -> message -> front_msg_diag_finish_phone_dd
        notSendGoAskdoctorIdList.add(257910977795L);
        notSendGoAskdoctorIdList.add(272711256999L);
        notSendGoAskdoctorIdList.add(364613587378L);
        notSendGoAskdoctorIdList.add(176910106084L);
        notSendGoAskdoctorIdList.add(256610956618L);
        notSendGoAskdoctorIdList.add(176910114490L);
        notSendGoAskdoctorIdList.add(250110815766L);
        notSendGoAskdoctorIdList.add(250010816013L);
    }
    @Override
    public Object run(Binding binding) {
        try {
            Map paramObj = binding.getVariables();
            logger.info("AutoSendGoAskPackage->run,paramObj={}", JsonUtil.toJSONString(paramObj));
            if(Objects.isNull(paramObj)){
                logger.error("AutoSendGoAskPackage paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(paramObj), DiagInfoDTO.class);
            if(diagInfoDTO == null){
                return true;
            }
            //黑名单内的医生不发送追问包
            if(notSendGoAskdoctorIdList.contains(diagInfoDTO.getReceptionDoctorId())){
                return true;
            }
            try{
                // 看是不是新追问包白名单里的，如果是 ，不发送追问包
                String doctorPin = StringUtil.isNotBlank(diagInfoDTO.getReceptionDoctorPin()) ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin();
                logger.info("AutoSendGoAskPackage->run,doctorPin={}",doctorPin);
                Boolean judgeResult = probePackageExportRpc.judgeDoctorPinInWhiteList(doctorPin);
                logger.info("AutoSendGoAskPackage->run,judgeResult={}", JsonUtil.toJSONString(judgeResult));
                if(null != judgeResult  && judgeResult){
                    return true;
                }
            } catch (Throwable e) {
                logger.error("AutoSendGoAskPackage->run1,error", e);
            }
            String innerBusinessDataJson = diagInfoDTO.getInnerBusinessData();
            if(StringUtil.isBlank(innerBusinessDataJson)){
                return true;
            }
            JSONObject innerBusinessData = JsonUtil.parseObject(innerBusinessDataJson);
            String businessGraySign = innerBusinessData.getString("businessGraySign");
            if(StringUtil.isBlank(businessGraySign) || businessGraySign.length() < 2 || !Objects.equals(businessGraySign.substring(businessGraySign.length()-2, businessGraySign.length()-1), "1")){
                //因为电话问诊修改预约时间进行了整体改造，所有只有新单才走新逻辑，所以当非新单时直接返回空，businessGraySign倒数第二位是1表明为新单
                return true;
            }
            RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
            rightsPackageDTO.setDoctorPin(diagInfoDTO.getDoctorPin());
            rightsPackageDTO.setUserPin(diagInfoDTO.getUserPin());
            rightsPackageDTO.setPatientId(diagInfoDTO.getPatientId());
            rightsPackageDTO.setTenantType(diagInfoDTO.getTenantType());
            rightsPackageDTO.setSid(StringUtil.isBlank(diagInfoDTO.getSid())?diagInfoDTO.getGid():diagInfoDTO.getSid());
            rightsPackageDTO.setSendType(7);
            Date today = new Date();
            Date expiredTime = DateUtil.addDays(today, 1);
            rightsPackageDTO.setExpiredTime(expiredTime);
            rightsPackageDTO.setPackegeType(2);
            rightsPackageDTO.setRights(3);
            logger.info("AutoSendGoAskPackage->addFollowUpPackage-rights-{}", JsonUtil.toJSONString(rightsPackageDTO));
            //发送权益包
            Result<Long> result = rightsPackageExport.addFollowUpPackage(RxClientUtil.getRxClientDTO(null), rightsPackageDTO);
            logger.info("AutoSendGoAskPackage-->addFollowUpPackage,result:{}", JsonUtil.toJSONString(result));
            if (result != null) {
                if (CODE_RELATION_DEL.equals(result.getCode())) {
                    return true;
                }
                if (BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                    return result.getData() > 0;
                }
            }
        } catch (Throwable e) {
            logger.error("AutoSendGoAskPackage->run,error", e);
        }
        return false;
    }
}
