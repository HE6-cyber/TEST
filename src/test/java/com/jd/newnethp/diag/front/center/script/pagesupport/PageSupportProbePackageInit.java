package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.rightspackage.RightsPackageService;
import com.jd.newnethp.diag.front.center.service.rpc.review.ProbePackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.diag.review.center.export.dto.*;
import com.jd.newnethp.diag.review.center.export.service.TimeLimitExport;
import com.jd.newnethp.in.diag.export.probepackage.dto.ProbePackageDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Objects;

import static org.apache.commons.lang3.time.DateFormatUtils.format;

public class PageSupportProbePackageInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 格式化
     */
    private static final String DATE_FORMAT_STR="yyyy-MM-dd HH:mm";

    @Autowired
    private ProbePackageExportRpc probePackageExportRpc;

    @Autowired
    private RightsPackageService rightsPackageService;

    @Resource
    private RightsPackageExportRpc rightsPackageExportRpc;

    /**
     * timeLimitExport
     */
    @Autowired
    private TimeLimitExport timeLimitExport;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("PageSupportProbePackageInit-->queryProbePackage,初始化追问包组件");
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

        //只有限次图文场景查追问包
        String innerBusinessData = diagInfo.getInnerBusinessData();
        Integer businessScene = null;
        if(StringUtil.isNotBlank(innerBusinessData)){
            JSONObject innerBusinessDataJson = JsonUtil.parseObject(innerBusinessData);
            businessScene = innerBusinessDataJson.getInteger("businessScene");
        }

        String businessSceneStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PROBE_PACKAGE_BUSINESSSCENE,"");
        HashSet<String> businessSceneSet = new HashSet<>(Arrays.asList(businessSceneStr.split(",")));
        if(!(businessSceneSet!= null && businessScene != null && !businessSceneSet.isEmpty() && businessSceneSet.contains(businessScene)) && diagInfo.getBusinessStatus() == 2){
            return null;
        }
        JSONObject init = new JSONObject();
        init.put("memberInfoType", true);
        if(diagInfo.getDiagType().equals(10008)){
            MemberInfoDTO memberInfoDTO = new MemberInfoDTO();
            memberInfoDTO.setDiagId(diagInfo.getPlatformDiagId());
            memberInfoDTO.setPatientPin(diagInfo.getUserPin());
            //  2是私人医生复诊权益类型
            memberInfoDTO.setMemberType(2);
            MemberInfoDTO result = rightsPackageService.queryByPatientPinAndDiagIdAndType(memberInfoDTO);
            if (result != null && DateUtil.compareDate(result.getMemberEndTime(), new Date()) == 1) {
                init.put("memberInfoType", false);
            }
        }
        // 查询会话id
        String sid = StringUtil.isBlank(diagInfo.getSid()) ? diagInfo.getGid():diagInfo.getSid();

        Integer packageType;
        if(2==diagInfo.getDiagnoseStatus() && !CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())
                && !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus())){
            init.put("packageType", 1);
            packageType =1;
        }else{
            init.put("packageType", 2);
            packageType =2;
        }
        logger.info("PageSupportProbePackageInit-->queryProbePackage,packageType:{}",packageType);
        // 查询追问包信息
        ProbePackageDTO probePackageDTO = probePackageExportRpc.queryProbePackage(diagInfo.getUserPin(),sid,diagInfo.getTenantType(),packageType);
        if (probePackageDTO == null){
            probePackageDTO = new ProbePackageDTO();
        }
        if (probePackageDTO.getRights() == null){
            probePackageDTO.setRights(0);
        }
        try{
            // 判断是新流程还是老流程
            Boolean judgeResult = probePackageExportRpc.judgeDoctorPinInWhiteList(diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin());
            if(!judgeResult){
                // 老流程
                init.put("newOld", 1);
            }else{
                // 新流程里的逻辑处理：
                // 判断新流程里有没有此会话的数据，如果有 属于新流程，如果没有，判断老的里有数据没，有属于老的，否则是新的
                if(null == probePackageDTO || StringUtil.isBlank(probePackageDTO.getText())){
                    // 判断老流程是否有此会话的追问包数据
                    // 先查老的诊后追问包 判断是是否有轮次
                    RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
                    rightsPackageDTO.setSid(sid);
                    rightsPackageDTO.setTenantType(diagInfo.getTenantType());
                    FollowUpPackageDTO followUpPackageRestInfo = rightsPackageExportRpc.getFollowUpPackageRestInfo(rightsPackageDTO);
                    boolean haveAfterFlag = false;
                    if (followUpPackageRestInfo != null && null != followUpPackageRestInfo.getFollowUpPackageNum() &&  0 < followUpPackageRestInfo.getFollowUpPackageNum()) {
                        //有问诊轮次
                        haveAfterFlag = true;
                    }
                    boolean haveLimitFlag = false;
                    if(!haveAfterFlag){
                        // 在查老的诊中追问包 判断是否有轮次
                        TimeLimitDTO timeLimitDTO = new TimeLimitDTO();
                        timeLimitDTO.setDiagId(diagInfo.getPlatformDiagId());
                        timeLimitDTO.setUserPin(diagInfo.getUserPin());
                        logger.info("PageSupportProbePackageInit.initData timeLimitDTO:{}", JsonUtil.toJSONString(timeLimitDTO));
                        Result<TimeLimitRestInfoDTO> diagInResult = timeLimitExport.getRestTime(RxClientUtil.getRxClientDTO(null), timeLimitDTO);
                        logger.info("PageSupportProbePackageInit.initData diagInResult:{}", JsonUtil.toJSONString(diagInResult));
                        if (diagInResult != null && BusinessErrorCode.SUCCESS.getCode().equals(diagInResult.getCode())
                                && diagInResult.getData() != null && diagInResult.getData().getRestTime() > 0) {
                            //有问诊轮次
                            haveLimitFlag = true;
                        }
                    }
                    // 只要限次和诊后追问包 有一个有值 就属于老的流程，否则属于新的流程
                    if(haveAfterFlag || haveLimitFlag){
                        init.put("newOld", 1);
                    }else{
                        init.put("newOld", 2);
                    }
                }else{
                    init.put("newOld", 2);
                }
            }
        }catch (Throwable e){
            logger.error("PageSupportProbePackageInit-->查老流程出异常-exception", e);
            init.put("newOld", 1);
        }
        if(null != probePackageDTO && null != probePackageDTO.getExpiredTime()){
            String dateString = TimeUtil.dateToString(probePackageDTO.getExpiredTime(), "yyyy-MM-dd HH:mm");
            init.put("expiredTimeStr", dateString);
            if(2==diagInfo.getDiagnoseStatus() && !CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfo.getCancelStatus())
                    && !CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfo.getCancelStatus())){
                init.put("text", "您有"+probePackageDTO.getRights()+"次追问机会，可在当前问诊结束前使用");
            }else{
                init.put("text", "您有"+probePackageDTO.getRights()+"次追问机会，可在"+dateString+"前使用");
            }
        }
        init.put("probePackageDTO", probePackageDTO);
        return init;
    }
    /**
     * 按指定格式格式化日期
     */
    private String formatDate(Date date, String pattern) {
        String formatDate = null;
        if (date != null && pattern != null && pattern.length() > 0) {
            formatDate = format(date, pattern);
        }
        return formatDate;
    }
}
