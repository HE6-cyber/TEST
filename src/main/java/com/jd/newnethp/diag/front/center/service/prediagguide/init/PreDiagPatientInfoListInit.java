package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.export.dto.DiagDiseaseDescDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.PatientDiagInfoService;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author zhangqi1011
 * @Date 2023/2/1 20:37
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.init
 * @ClassName: PreDiagPatientInfoListInit
 * @Description:  患者档案信息初始化数据
 * @Version 1.0
 */
@Component
@Slf4j
public class PreDiagPatientInfoListInit extends AbstractPreDiagGuideCodeInitComponent {

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        if(StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return null;
        }
        String userChiefComplaint = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.HOME_PAGE_QUERY_WORD,String.class);
        if(StringUtil.isBlank(userChiefComplaint)){
            userChiefComplaint = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.USER_CHIEF_COMPLAINT,String.class);
        }
        List<PatientInfoListItemDTO> patientInfo = null;
        try {
            patientInfo = getPatientList(preDiagGuideBaseParam.getUserPin());
            if(StringUtil.isNotBlank(userChiefComplaint)){
                Boolean res = userPrivacyExportRpc.getUserPrivacy(preDiagGuideBaseParam.getUserPin());
                log.info("PreDiagPatientInfoListInit--->res：{}",res);
                if (!res){
                    for(PatientInfoListItemDTO patientInfoListItemDTO : patientInfo){
                        //根据患者隐私状态转换患者姓名
                        String privacyName = MaskUtil.maskPrivacyName(patientInfoListItemDTO.getPatientName());
                        log.info("PreDiagPatientInfoListInit--->隐私患者姓名转换：{}",privacyName);
                        patientInfoListItemDTO.setPatientName(privacyName);
                    }
                }
            }
            context.put(PreDiagGuideConstant.CONTEXT_PARAM_PATIENT_INFO_LIST,patientInfo);
        }catch (Exception e){
            log.info("PreDiagPatientInfoListInit--->error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.PRE_DIAG_PATIENT_INIT_ERROR,
                    String.format("预问诊查询患者信息异常 userPin=%s, scene=%s, logId=[%s], error=%s", preDiagGuideBaseParam.getUserPin(), preDiagGuideBaseParam.getScene(), MDC.get(SystemConstant.RX_LOGID),e.getMessage()));
        }

        context.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO, CollectionUtil.isNotEmpty(patientInfo));

        return context;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PATIENT_INFO_LIST;
    }

    /**
     * 获取患者档案
     * @param userPin 患者pin
     * @return List<PatientInfoListItemDTO> 患者档案信息
     */
    private List<PatientInfoListItemDTO> getPatientList(String userPin) {

        List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(userPin);
        List<PatientInfoListItemDTO> patientInfoListItemDTOList = new ArrayList<>();
        if (!CollectionUtil.isEmpty(intHosPatientInfoDTOS)) {
            for (IntHosPatientInfoDTO intHosPatientInfoDTO : intHosPatientInfoDTOS) {
                patientInfoListItemDTOList.add(buildPatientInfoListItemDTO(intHosPatientInfoDTO));
            }
        }
        return patientInfoListItemDTOList;

    }

    /**
     * 通过 IntHosPatientInfoDTO 对象构造 PatientInfoListItemDTO 对象 收敛返回字段
     *
     * @param intHosPatientInfoDTO 患者档案信息
     * @return PatientInfoListItemDTO
     */
    private PatientInfoListItemDTO buildPatientInfoListItemDTO(IntHosPatientInfoDTO intHosPatientInfoDTO) {

        PatientInfoListItemDTO patientInfoListItemDTO = new PatientInfoListItemDTO();
        patientInfoListItemDTO.setPatientId(intHosPatientInfoDTO.getPatientId());
        patientInfoListItemDTO.setPatientName(intHosPatientInfoDTO.getPatientName());
        patientInfoListItemDTO.setSex(intHosPatientInfoDTO.getSex());
        patientInfoListItemDTO.setAge(intHosPatientInfoDTO.getAge());
        patientInfoListItemDTO.setPhone(intHosPatientInfoDTO.getMaskPhone());
        patientInfoListItemDTO.setVerifyStatus(intHosPatientInfoDTO.getVerifyStatus());
        if (intHosPatientInfoDTO.getBirthday() != null){
            Date date = DateUtil.parseDateWithPatterns(intHosPatientInfoDTO.getBirthday(), FrontConstant.PATIENTINFO_BIRTHDAY_STYLE);
            patientInfoListItemDTO.setBirthday(DateUtil.formatDate(date,"yyyy-MM-dd HH:mm:ss"));
        }

        return patientInfoListItemDTO;
    }
}
