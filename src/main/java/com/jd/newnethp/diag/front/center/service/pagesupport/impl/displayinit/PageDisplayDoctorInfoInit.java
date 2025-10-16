package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Component("pageDisplayDoctorInfoInit")
public class PageDisplayDoctorInfoInit implements PageDisplayInitData {

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        SurveyTaskGroupDTO surveyTaskGroupDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TASK_GROUP, SurveyTaskGroupDTO.class);
        if(Objects.isNull(surveyTaskGroupDTO)){
            return;
        }
        String tenantType = pageDisplayContext.find("tenantType", String.class);
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(surveyTaskGroupDTO.getDoctorId());
        doctorDetailClientParam.setTenantId(StringUtil.isBlank(tenantType) ? "JD8888":tenantType);
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
        if(Objects.isNull(doctorBaseInfoClientDTO)){
            return;
        }

        //医院名称屏蔽
        hospitalBaseInfoService.replaceHospital(Arrays.asList(doctorBaseInfoClientDTO),Arrays.asList("hospitalName"),String.valueOf(doctorBaseInfoClientDTO.getHospitalId()), DoctorBaseInfoClientDTO.class);

        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_DOCTOR_INFO,doctorBaseInfoClientDTO);
    }
}
