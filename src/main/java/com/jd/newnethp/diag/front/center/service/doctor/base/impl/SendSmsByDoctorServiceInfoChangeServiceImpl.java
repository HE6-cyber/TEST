//package com.jd.newnethp.diag.front.center.service.doctor.base.impl;
//
//import com.alibaba.fastjson.JSONObject;
//import com.jd.medicine.base.common.constant.SystemConstant;
//import com.jd.medicine.base.common.exception.BusinessException;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.medicine.base.common.util.StringUtil;
//import com.jd.newnethp.diag.front.center.common.enums.DoctorInfoChangeTypeEnum;
//import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
//import com.jd.newnethp.diag.front.center.export.message.dto.DoctorInfoChangeParam;
//import com.jd.newnethp.diag.front.center.service.doctor.base.DoctorInfoChangeService;
//import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAsyncService;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.slf4j.MDC;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
///**
// * @author zhangzengke
// * @description
// * @date 2022/4/22
// */
//@Service("SendSmsByDoctorServiceInfoChangeService")
//public class SendSmsByDoctorServiceInfoChangeServiceImpl implements DoctorInfoChangeService {
//
//    /**
//     * logger
//     */
//    private static final Logger logger = LoggerFactory.getLogger(SendSmsByDoctorServiceInfoChangeServiceImpl.class);
//
//    /**
//     * 变更类型
//     */
//    public static final String OPERATION_TYPE = "operationType";
//
//    /**
//     * 新增
//     */
//    public static final String INSERT = "INSERT";
//
//    /**
//     * 申请开药服务id
//     */
//    public static final int APPLY_PRESCRIBE_MEDICINE = 1034;
//
//    /**
//     *
//     */
//    @Autowired
//    private DoctorDetailAsyncService doctorDetailAsyncService;
//
//    @Override
//    public Boolean doBusiness(DoctorInfoChangeParam param) {
//
//        logger.info("SendSmsByDoctorServiceInfoChangeServiceImpl doBusiness start param={}",JsonUtil.toJSONString(param));
//        JSONObject jsonObject = JsonUtil.parseObject(param.getChangeValue());
//        Integer serviceGroupTypeId = jsonObject.getInteger(DoctorInfoChangeTypeEnum.SERVICE_GROUP.getServiceId());
//
//        //申请开药服务id
//        if (serviceGroupTypeId == APPLY_PRESCRIBE_MEDICINE){
//            String operationType = jsonObject.get(OPERATION_TYPE) == null?null:jsonObject.get(OPERATION_TYPE).toString();
//            if (StringUtil.isEmpty(operationType)){
//                throw new BusinessException(AppBusinessErrorCode.UNDEFINE_DOCTOR_SERVICE_CHANGE_TYPE_CLASS);
//            }
//
//            if (!INSERT.equals(operationType)){
//                return Boolean.TRUE;
//            }
//            if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
//                param.setLogId(MDC.get(SystemConstant.RX_LOGID));
//            }
//
//            //异步处理通知患者医生开通信息
//            doctorDetailAsyncService.notifyPatientsApplyAsync(param);
//        }else {
//            logger.info("SendSmsByDoctorServiceInfoChangeServiceImpl doBusiness 服务id不关注 serviceGroupTypeId={}",serviceGroupTypeId);
//        }
//
//        return Boolean.TRUE;
//    }
//}
