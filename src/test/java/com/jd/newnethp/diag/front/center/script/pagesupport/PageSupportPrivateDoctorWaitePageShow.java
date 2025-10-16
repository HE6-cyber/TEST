package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoForAppExportServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.dto.ProfessionInfoDTO;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 私人医生待接诊页文案
 * author zhangshaodi
 *
 * @date 2023/5/18 20:10
 */
public class PageSupportPrivateDoctorWaitePageShow extends SingletonScript {
    @Autowired
    private DoctorInfoForAppExportServiceRpc doctorInfoForAppExportServiceRpc;
    @Autowired
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;
    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }

        String userPin = contextParam.getString("userPin");
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);

        //1、当前单是是否是私人医生订单
        Boolean privateDiag = isPrivateDiag(diagInfo);
        if(!privateDiag){
            return null;
        }

        Integer diagnoseStatus = diagInfo.getDiagnoseStatus();
        if(diagnoseStatus != DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus() || diagInfo.getCancelStatus() == CancelStatusEnum.CANCELED.getCancelStatus()){
            return null;
        }
        //查医生详情，获取平均接诊时长 和 职业信息
        Long doctorId = diagInfo.getReceptionDoctorId() == null ? diagInfo.getDoctorId() : diagInfo.getReceptionDoctorId();
//        Long doctorId = diagInfo.getDoctorId();
        DoctorInfoDetailDTO doctorInfoDetailDTO = getDoctorInfoDetailDTO(userPin, doctorId);
        if(doctorInfoDetailDTO == null){
            return null;
        }

        List<ProfessionInfoDTO> professionInfoList = doctorInfoDetailDTO.getProfessionInfoList();
        if(CollectionUtil.isEmpty(professionInfoList)){
            return null;
        }

        JSONObject jsonObject = new JSONObject();
        JSONObject init = new JSONObject();
        init.put("averageResponseTime", 60L);

        if(doctorInfoDetailDTO.getAverageResponseTime() != null){
            init.put("averageResponseTime", doctorInfoDetailDTO.getAverageResponseTime().longValue());
            DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(doctorInfoDetailDTO.getDoctorId());
            //前端会根据这个字段来判断展示格式，电话问诊要展示预约时间，所以不能有这个字段
            if (responseTimeDTO != null && !diagInfo.getDiagType().equals(30000)) {
                init.put(PageSupportConstant.CONTEXT_PARAM_AVERAGE_RESPONSE_TIME_DTO, responseTimeDTO);
            }
        }

        ProfessionInfoDTO professionInfoDTO = professionInfoList.get(0);
        Integer businessScene = diagInfo.getInnerBusinessDataInfo().getBusinessScene();

        /**
         *
         * 私人医生父单：
         * 状态：{医生=私人医生，非医=会员服务}服务待{职业}确认
         * 预计**内确认（取平均接诊时长）
         * 若24小时内{职业}未确认，平台将自动为您退费
         *
         *
         *         1、图文子单：
         *         状态：等待{职业}接诊
         *         预计**内接诊（取平均接诊时长）
         *         已通知{职业}尽快接诊，超时自动取消订单
         *
         *         2、电话子单：
         *         状态：等待{职业}接诊
         *         预约时间：年月日 时分秒（取预约时间）
         *         已通知{职业}尽快接诊，超时自动取消订单
         *
         *         3、视频子单：
         *         状态：等待{职业}接诊
         *         预计**内接诊（取平均接诊时长）；
         *         已通知{职业}尽快接诊，超时自动取消订单
         *
         *
         */

        init.put("title", "等待"+professionInfoDTO.getProfessionName()+"接诊");
        init.put("secondTitle", "已通知"+professionInfoDTO.getProfessionName()+"尽快接诊，超时自动取消订单");
        if(professionInfoDTO.getProfessionType() != 1){
            init.put("title", "等待"+professionInfoDTO.getProfessionName()+"接单");
            init.put("secondTitle", "已通知"+professionInfoDTO.getProfessionName()+"尽快接单，超时自动取消订单");
        }
        //私人医生 父单
        if(businessScene == 496){
            init.put("parent", true);
            if(professionInfoDTO.getProfessionType() == 1){
                init.put("title", "私人医生服务待"+professionInfoDTO.getProfessionName()+"确认");
                init.put("secondTitle", "已通知"+professionInfoDTO.getProfessionName()+"尽快接诊，超时自动退款");
            }else{
                init.put("title", "会员服务待"+professionInfoDTO.getProfessionName()+"确认");
                init.put("secondTitle", "已通知"+professionInfoDTO.getProfessionName()+"尽快接单，超时自动退款");
            }
        }

        //设置电话的预约时间
        if(businessScene == 498){
            Date appointmentTime = diagInfo.getAppointmentTime();
            init.put("appointmentTime", appointmentTime);
        }

        jsonObject.put("privateDoctorWati", init);
        return jsonObject;
    }

    /**
     * 查医生信息
     * @param userPin
     * @param doctorId
     * @return
     */
    private DoctorInfoDetailDTO getDoctorInfoDetailDTO(String userPin,Long doctorId){
        DoctorDetailParam doctorDetailParam = new DoctorDetailParam();
        doctorDetailParam.setDoctorId(doctorId);
        doctorDetailParam.setPin(userPin);
        DoctorInfoDetailDTO doctorInfoDetailDTO = doctorInfoForAppExportServiceRpc.queryDoctorDetail(doctorDetailParam);
        return doctorInfoDetailDTO;
    }
    /**
     * 当前单是是否是私人医生订单
     * @param diagInfo
     * @return
     */
    private Boolean isPrivateDiag(DiagInfoDTO diagInfo){
        //是否是私人医生订单
        List list = new ArrayList();
        list.add(496);
        list.add(497);
        list.add(498);
        list.add(499);
        Integer businessScene = diagInfo.getInnerBusinessDataInfo().getBusinessScene();
        return list.contains(businessScene);
    }
}
