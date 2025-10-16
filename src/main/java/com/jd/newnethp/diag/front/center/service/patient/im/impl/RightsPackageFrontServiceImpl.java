package com.jd.newnethp.diag.front.center.service.patient.im.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.ButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.im.RightsPackageFrontService;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.FollowUpPackageSendTypeEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/9/23 22:29
 */
@Service
public class RightsPackageFrontServiceImpl implements RightsPackageFrontService {

    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Resource
    private RightsPackageExportRpc rightsPackageExportRpc;
    @Resource
    private DiagDetailExportRpc diagDetailExportRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Override
    public Boolean addFollowUpPackage(String userPin, Long diagId) {

        DiagDetailDTO diagDetail = diagDetailExportRpc.getNethpDiagDetailByDiagId(diagId, userPin);
        if(diagDetail == null){
            logger.info("RightsPackageFrontExportImpl#addFollowUpPackage -> diagDetail is null");
            return false;
        }
        if(diagDetail.getDiagInfoDTO() == null){
            logger.info("RightsPackageFrontExportImpl#addFollowUpPackage -> diagInfoDTO is null");
            return false;
        }

        DiagInfoDTO diagInfoDTO = diagDetail.getDiagInfoDTO();
        //判断是否是支持的场景值
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        if(innerBusinessData == null || innerBusinessData.getBusinessScene() == null){
            logger.info("RightsPackageFrontExportImpl#addFollowUpPackage -> innerBusinessData or businessScene is null");
            return false;
        }
        Integer businessScene = innerBusinessData.getBusinessScene();
        if(!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.TOUCH_FOLLOW_UP_PACKAGE_BUTTON_ALLOWED_BUSINESS_SCENE, businessScene+"")){
            logger.info("RightsPackageFrontExportImpl#addFollowUpPackage -> not allowed businessScene");
            return false;
        }

        String doctorPin = StringUtil.hasBlank(diagInfoDTO.getDoctorPin())?diagInfoDTO.getReceptionDoctorPin():diagInfoDTO.getDoctorPin();
        String sid = StringUtil.hasBlank(diagInfoDTO.getSid())?diagInfoDTO.getGid():diagInfoDTO.getSid();
        String tenantType = diagInfoDTO.getTenantType();
        if(StringUtil.hasBlank(userPin) || StringUtil.hasBlank(doctorPin) || StringUtil.hasBlank(sid) || StringUtil.hasBlank(tenantType)){
            logger.info("RightsPackageFrontExportImpl#addFollowUpPackage -> request param error");
            return false;
        }

        //获取触发追问包配置
        String touchFollowUpPackageConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.TOUCH_FOLLOW_UP_PACKAGE_CONFIG,"");
        if(StringUtil.hasBlank(touchFollowUpPackageConfig)){
            logger.info("RightsPackageFrontExportImpl#addFollowUpPackage -> touchFollowUpPackageConfig is null");
            return false;
        }
        JSONObject jsonObject = JsonUtil.parseObject(touchFollowUpPackageConfig);
        JSONObject followUpPackageConfig=jsonObject.getJSONObject(diagInfoDTO.getDiagType()+"");
        if(followUpPackageConfig == null){
            logger.info("RightsPackageFrontExportImpl#addFollowUpPackage -> diagType={} followUpPackageConfig is null",diagInfoDTO.getDiagType());
            return false;
        }
        Integer expiredTime1 = followUpPackageConfig.getInteger("expiredTime");
        Integer packegeType = followUpPackageConfig.getInteger("packegeType");
        Integer rights = followUpPackageConfig.getInteger("rights");
        Date today = new Date();
        Date expiredTime = DateUtil.addMinutes(today, expiredTime1);

        //组装发包参数
        RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
        rightsPackageDTO.setSid(sid);
        rightsPackageDTO.setTenantType(tenantType);
        rightsPackageDTO.setUserPin(userPin);
        rightsPackageDTO.setDoctorPin(doctorPin);
        rightsPackageDTO.setExpiredTime(expiredTime);
        rightsPackageDTO.setPackegeType(packegeType);
        rightsPackageDTO.setRights(rights);
        rightsPackageDTO.setSendRole("system");
        rightsPackageDTO.setSendType(FollowUpPackageSendTypeEnum.DOCTOR_NO_ANS_SEND.getSendType());

        if(diagInfoDTO.getPatientId() != null){
            rightsPackageDTO.setPatientId(diagInfoDTO.getPatientId());
        }
        if(diagInfoDTO.getVenderId() != null){
            rightsPackageDTO.setVenderId(diagInfoDTO.getVenderId());
        }
        Long aLong = rightsPackageExportRpc.addFollowUpPackage(rightsPackageDTO);
        if(aLong > 0){
            //一个问诊单只能发一次追问的包，所以需要标记下
            try{
                UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
                userOperateMarkDTO.setPin(String.format("%s_%s", userPin, diagId));
                userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
                userOperateMarkDTO.setOperateType(ButtonEnum.TOUCHFOLLOWUPPACKAGE.getOperateType());
                userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
                userOperateMarkDTO.setUserPin(userPin);
                userOperateMarkDTO.setDiagId(diagId);
                userOperateMarkExportRpc.markRead(userOperateMarkDTO);
            }catch (Exception e){
                logger.error("RightsPackageFrontExportImpl#addFollowUpPackage markRead exception");
            }
        }

        return aLong > 0;
    }
}
