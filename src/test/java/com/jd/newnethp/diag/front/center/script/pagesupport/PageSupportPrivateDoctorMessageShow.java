package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.message.center.export.util.DongDongSIdUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import groovy.lang.Tuple2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import java.util.*;
import java.util.stream.Collectors;

/**
 * IM页是否有私人医生服务
 * @author zhangshaodi
 * @date 2023-05-13 17:34
 */
public class PageSupportPrivateDoctorMessageShow extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private MemberInfoExportRpc memberInfoExportRpc;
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
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        DiagInfoDTO currentDiagInfo = JsonUtil.parseObject(contextParam.getString(PageSupportConstant.CONTEXT_PARAM_CURRENT_DIAG_INFO), DiagInfoDTO.class);
        if(currentDiagInfo == null){
            currentDiagInfo = diagInfo;
        }
        InnerBusinessData innerBusinessDataInfo = diagInfo.getInnerBusinessDataInfo();
        if(innerBusinessDataInfo == null || innerBusinessDataInfo.getBusinessScene() == null){
            return null;
        }

        JSONObject jsonObject = new JSONObject();
        JSONObject init = new JSONObject();
        jsonObject.put("haveNewPrivateDoctor", init);
        init.put("newPrivateDoctor", false);

        Long orderId = diagInfo.getOrderId();
        init.put("customerServiceName", "联系客服");
        init.put("customerService", "https://jdcs.m.jd.com/chat/index.action?venderId=1&appId=jd.waiter&customerAppId=im.customer&entry=jd_m_internethospital_patient&orderId="+orderId);
        init.put("customerServiceIcon", "https://img12.360buyimg.com/imagetools/jfs/t1/47122/26/21936/3841/6461c81eF260a52c8/4893c6031aae3456.png");

        //判断是否群聊
        if(isGroup(diagInfo)){
            init.put("teamMemberName", "团队成员");
            init.put("teamMember", "https://m.healthjd.com/s/doctorteam/member?diagId="+diagInfo.getPlatformDiagId());
        }else{
            init.put("praiseName", "评价");
            init.put("praise", "https://m.healthjd.com/s/EvaluationManage/EvaluationDetail?orderId="+orderId);
            init.put("praiseIcon", "https://img12.360buyimg.com/imagetools/jfs/t1/164987/6/37766/2092/6461c81eF2329893a/8a43b9fad072787e.png");
        }

        /**
         * 底部推私人医生服务标识
//         * 1、当前单是私人医生（含老私人医生服务）订单
//         * 1、当前单是新私人医生（不含老私人医生服务，即老私人医生不推荐私人医生服务）订单
         * 1、老私人医生不展示，其他情况都展示
         * 2、且已结束（正常结束或取消）
         * 3、且没有追问次数
         * 4、且有私人医生服务-展示
         */

        //1、当前单是是否是新私人医生订单
        Boolean isOldPrivateDiag = isOldPrivateDiag(diagInfo);
        logger.info("PageSupportPrivateDoctorMessageShow isOldPrivateDiag:{}", isOldPrivateDiag);
        //3、且有私人医生服务-展示
        List<MemberInfoDTO> memberInfoDTOs = getPrivateMember(diagInfo, contextParam);
        logger.info("PageSupportPrivateDoctorMessageShow memberInfoDTO:{}",JsonUtil.toJSONString(memberInfoDTOs));
        if(CollectionUtil.isEmpty(memberInfoDTOs)){
            return jsonObject;
        }
        //2、且没有追问次数
        String sid = StringUtil.isBlank(diagInfo.getSid()) ? diagInfo.getGid():diagInfo.getSid();
        Boolean haveFollowUpPackage = isHaveFollowUpPackage(sid, diagInfo.getTenantType(), contextParam);
        logger.info("PageSupportPrivateDoctorMessageShow haveFollowUpPackage:{}", haveFollowUpPackage);

        Boolean isNewPrivateFinish = isNewPrivateFinish(diagInfo);
        logger.info("PageSupportPrivateDoctorMessageShow isNewPrivateFinish:{}", isNewPrivateFinish);
        List<MemberInfoDTO> newPrivatememberInfoDTOList = memberInfoDTOs.stream().filter(item -> item.getMemberType() == 4).collect(Collectors.toList());
        MemberInfoDTO finallyMemberInfo = getMemberInfo(newPrivatememberInfoDTOList, currentDiagInfo, diagInfo);
        logger.info("PageSupportPrivateDoctorMessageShow->run,finallyMemberInfo={}", JsonUtil.toJSONString(finallyMemberInfo));
        if(!isOldPrivateDiag && isNewPrivateFinish && !haveFollowUpPackage && CollectionUtil.isNotEmpty(newPrivatememberInfoDTOList)){
            init.put("newPrivateDoctor", true);
            //服务列表时需要传参,因为没返回主键ID，并且分片表主键会重复，所有直接传父单ID保持唯一即可
            init.put("memberInfoId", finallyMemberInfo.getDiagId());
        }
        Boolean isDoctor = contextParam.getBoolean(PageSupportConstant.CONTEXT_PARAM_IS_DOCTOR);
        logger.info("PageSupportPrivateDoctorMessageShow isDoctor:{}", isDoctor);
        /**
         * 左上角状态
         * 只有父单才展示
         */
        if(CollectionUtil.isNotEmpty(newPrivatememberInfoDTOList) && isParentDiag(diagInfo)){
            try {
                MemberInfoDTO memberInfoDTO = newPrivatememberInfoDTOList.stream().filter(item -> item.getDiagId().equals(diagInfo.getPlatformDiagId())).findFirst().orElse(null);
                if(memberInfoDTO != null) {
                    Date memberEndTime = memberInfoDTO.getMemberEndTime();
                    Long dateDifferce = TimeUtil.dateDifferce(memberEndTime);
                    init.put("privateDoctorServiceRemindTime", dateDifferce);
                    if (isDoctor) {
                        init.put("privateDoctorService", "私人医生");
                    } else {
                        init.put("privateDoctorService", "会员服务");
                    }
                }
            }catch (Exception e){
                logger.error("PageSupportPrivateDoctorMessageShow TimeUtil.dateDifferce error",e);
            }
        }


        /**
         * 头部信息
//         * 1、当前单是私人医生（含老私人医生服务）订单
//         * 2、问诊中或有追问包
//         * 3、且有私人医生服务-展示
         *
         * 1、有私人医生服务
         * A:老私人医生展示
         * B：新私人医生1： 问诊中、
         *            2：已取消、已完成且有追问包
         */

        //1、当前单是是否是私人医生订单
        if((isOldPrivateDiag || (isNewPrivateInDiag(diagInfo) || (isNewPrivateFinish && haveFollowUpPackage))) && CollectionUtil.isNotEmpty(memberInfoDTOs) ){
            //判断职业信息
            if(isDoctor){
                init.put("newPrivateTitle", "私人医生服务");
            }else{
                init.put("newPrivateTitle", "会员服务");
            }
            List<MemberInfoDTO> oldPrivatememberInfoDTOList = memberInfoDTOs.stream().filter(item -> item.getMemberType() == 2).collect(Collectors.toList());
            // 当前单是老私人医生订单
            if(isOldPrivateDiag && CollectionUtil.isNotEmpty(oldPrivatememberInfoDTOList)){
                String dateString = TimeUtil.dateToString(oldPrivatememberInfoDTOList.get(0).getMemberEndTime(), "yyyy.MM.dd");
                init.put("memberEndTime", dateString);
            }else{
                if(Objects.nonNull(finallyMemberInfo)){
                    String dateString = TimeUtil.dateToString(finallyMemberInfo.getMemberEndTime(), "yyyy.MM.dd");
                    init.put("memberEndTime", dateString);
                    String businessField = finallyMemberInfo.getBusinessField();
                    //{"businessScene":496,"doctorServiceSkuId":100058737543,"orderId":271296847547,"servicePackageConfigId":138601062989953,"servicePackageId":138611150815233}
                    JSONObject jsonObject1 = JsonUtil.parseObject(businessField);
                    String servicePackageId = jsonObject1.getString("servicePackageId");
                    init.put("newPrivateUrl", "https://myhealth.jd.com/jkgl/servicelanding?servicePackageRecordId="+servicePackageId);
                }
            }
        }
        logger.info("PageSupportPrivateDoctorMessageShow jsonObject:{}", JsonUtil.toJSONString(jsonObject));
        return jsonObject;
    }

    /**
     * 举例说明：患者按照时间下了医生以下单：
     * A(私人医生父单)，a(子单)
     * D（普通订单）
     * B(私人医生父单)，b(子单，最新单)
     *
     *
     * 案例1：患者点击a单进入会话时，最新单展示b；若A私人医生为进行中，则会话里展示A的服务数据；若A服务到期，则展示B的服务数据。
     * 案例2：患者点击D单进入会话时，最新单展示b，会话里展示B的私人医生数据。
     * 案例3:：患者点击b单进入会话时，最新单展示b，会话里展示B的私人医生数据。
     * @param newPrivatememberInfoDTOList
     * @param currentDiagInfo
     * @param diagInfo
     * @return
     */
    private MemberInfoDTO getMemberInfo(List<MemberInfoDTO> newPrivatememberInfoDTOList, DiagInfoDTO currentDiagInfo, DiagInfoDTO diagInfo){
        //如果当前单或者当前单的父单是私人医生订单时，直接就返回该私人医生信息
        MemberInfoDTO memberInfoDTO = newPrivatememberInfoDTOList.stream().filter(item -> item.getDiagId().equals(currentDiagInfo.getPlatformDiagId()) || item.getDiagId().equals(currentDiagInfo.getParentDiagid())).findFirst().orElse(null);
        if(memberInfoDTO != null){
            return memberInfoDTO;
        }
        memberInfoDTO = newPrivatememberInfoDTOList.stream().filter(item -> item.getDiagId().equals(diagInfo.getPlatformDiagId()) || item.getDiagId().equals(diagInfo.getParentDiagid())).findFirst().orElse(null);
        if(memberInfoDTO != null){
            return memberInfoDTO;
        }
        memberInfoDTO = newPrivatememberInfoDTOList.get(0);
        return memberInfoDTO;
    }

    /**
     * 当前单是是否是老私人医生订单
     * @param diagInfo
     * @return
     */
    private Boolean isOldPrivateDiag(DiagInfoDTO diagInfo){
        //是否是老私人医生订单
        Integer businessScene = diagInfo.getInnerBusinessDataInfo().getBusinessScene();
        return businessScene == 70;
    }

    private Boolean isNewPrivateFinish(DiagInfoDTO diagInfo){
        if(diagInfo.getDiagnoseStatus() == 11 || (diagInfo.getCancelStatus() ==42 || diagInfo.getCancelStatus() ==41)){
            return true;
        }
        return false;
    }

    private Boolean isNewPrivateInDiag(DiagInfoDTO diagInfo){
        if(diagInfo.getDiagnoseStatus() == 2 && diagInfo.getCancelStatus() !=42 && diagInfo.getCancelStatus() !=41){
            return true;
        }
        return false;
    }

    /**
     * 判断是否群聊
     * @param diagInfo
     * @return
     */
    private Boolean isGroup(DiagInfoDTO diagInfo){
        Integer diagType = diagInfo.getDiagType();
        String sid = StringUtil.isBlank(diagInfo.getSid()) ? diagInfo.getGid() : diagInfo.getSid();
        Integer groupFlag = DongDongSIdUtil.isGroupSid(sid) ? 2 : 0;

        if((diagType == 10015 || diagType == 10013) || groupFlag ==2){
            return true;
        }
        return false;
    }

    /**
     * 当前单是否是购买以私人医生的订单
     * 方法名起名不准确,后续看代码的人需要注意
     * @param diagInfo
     * @return
     */
    private Boolean isParentDiag(DiagInfoDTO diagInfo){
        Integer businessScene = diagInfo.getInnerBusinessDataInfo().getBusinessScene();
        return businessScene == 496;
    }

    /**
     * 是否有追问包
     * @param sid
     * @param tenantType
     * @return
     */
    private Boolean isHaveFollowUpPackage(String sid,String tenantType, JSONObject contextParam){
        //组装发包参数
        RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
        rightsPackageDTO.setSid(sid);
        rightsPackageDTO.setTenantType(tenantType);
        FollowUpPackageDTO followUpPackageRestInfo = contextParam.getObject(PageSupportConstant.CONTEXT_PARAM_FOLLWO_UP_PACKAGE_REST_INFO, FollowUpPackageDTO.class);
        logger.info("PageSupportPrivateDoctorMessageShow followUpPackageRestInfo:{}", JsonUtil.toJSONString(followUpPackageRestInfo));
        if(followUpPackageRestInfo != null && followUpPackageRestInfo.getFollowUpPackageNum() > 0){
            return true;
        }
        return false;
    }

    /**
     * 查私人医生服务（只查新私人医生服务）
     * @param diagInfo
     * @return
     */
    private List<MemberInfoDTO> getPrivateMember(DiagInfoDTO diagInfo, JSONObject contextParam){
        if(diagInfo.getPatientId() == null){
            return  null;
        }
        //CONTEXT_PARAM_HAVE_PATIENT_ID是新增的，其他预发分支会报错，异常了默认走通过逻辑，上线前删除
        try {
            Boolean havaPatientId = contextParam.getBoolean(PageSupportConstant.CONTEXT_PARAM_HAVE_PATIENT_ID);
            if(!havaPatientId){
                return null;
            }
        } catch (Exception e) {

        }
        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setPatientPin(diagInfo.getUserPin());
        memberInfoQueryDTO.setPatientId(diagInfo.getPatientId());
        Long doctorId = diagInfo.getReceptionDoctorId() == null ? diagInfo.getDoctorId() : diagInfo.getReceptionDoctorId();
        memberInfoQueryDTO.setDoctorId(doctorId);
        memberInfoQueryDTO.setQueryType(4);
        memberInfoQueryDTO.setMemberTypeList(Lists.newArrayList(2,4));
        //查私人医生服务
        List<MemberInfoDTO> memberInfoDTOS = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);
        logger.info("PageSupportPrivateDoctorMessageShow memberInfoDTOS:{}", JsonUtil.toJSONString(memberInfoDTOS));
        if(CollectionUtils.isEmpty(memberInfoDTOS)){
            return null;
        }
        Date nowDate = new Date();
        List<MemberInfoDTO> memberInfoDTOList = memberInfoDTOS.stream().filter(item -> item.getStatus() == 1
                && (item.getMemberType() == 2 || item.getMemberType() == 4)
                && TimeUtil.isTimeBetweenAppointTime(nowDate, item.getMemberStartTime(), item.getMemberEndTime())).collect(Collectors.toList());
        return memberInfoDTOList;
    }

}
