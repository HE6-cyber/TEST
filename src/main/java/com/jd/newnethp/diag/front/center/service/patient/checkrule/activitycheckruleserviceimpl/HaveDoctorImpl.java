package com.jd.newnethp.diag.front.center.service.patient.checkrule.activitycheckruleserviceimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.DoctorInfoSimpleDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.ActivityCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 描述 有医生
 * author zhangshaodi
 *
 * @date 2022/8/12 13:11
 */
@Component("haveDoctor")
public class HaveDoctorImpl implements ActivityCheckRuleService {
    private String KEY = "medical_workers_day##";
    private String COMMA = ",";
    private String SPLIT_AND = "&";
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Override
    public Boolean checkRule(String userPin, ActivityDTO activityDTO, ActivityItemDTO activityItemDTO) {

        String key = KEY+userPin;

        String doctorIds = jimRedisService.get(key);
        logger.info("isHaveDoctorImpl userPin={},doctorIds={}",userPin,doctorIds);
        if (StringUtil.isBlank(doctorIds)){
            return true;
        }

        String[] split = doctorIds.split(COMMA);
        Map<String,Long> doctorIdAndDiagIdMap = new HashMap<>();
        Set<Long> doctorIdSet = new TreeSet<>();
        for(int i=0 ;i <split.length;  i++ ){
            String doctorIdAndDiagId = split[i];
            String[] doctorIdAndDiagIdSplit = doctorIdAndDiagId.split(SPLIT_AND);
            doctorIdAndDiagIdMap.put(doctorIdAndDiagIdSplit[0],Long.valueOf(doctorIdAndDiagIdSplit[1]));
            doctorIdSet.add(Long.valueOf(doctorIdAndDiagIdSplit[0]));
        }

        DoctorListClientParam param = new DoctorListClientParam();
        param.setDoctorIdSet(doctorIdSet);
        param.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        param.setPageIndex(1);
        param.setPageSize(100);
        param.setStatus(-1);
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByDoctorIdListEs(param);

        if(CollectionUtil.isEmpty(doctorInfoClientDTOS)){
            return true;
        }

        List<DoctorInfoSimpleDTO> list = new ArrayList<>();

        for (DoctorInfoClientDTO doctorInfoClientDTO:doctorInfoClientDTOS){
            DoctorInfoSimpleDTO doctorInfoSimpleDTO=  new DoctorInfoSimpleDTO();
            doctorInfoSimpleDTO.setDoctorId(doctorInfoClientDTO.getDocId());
            doctorInfoSimpleDTO.setDoctorName(doctorInfoClientDTO.getDocName());
            doctorInfoSimpleDTO.setDoctorHeadPic(doctorInfoClientDTO.getDocHeadPic());
            doctorInfoSimpleDTO.setHospitalName(doctorInfoClientDTO.getHospitalName());
            doctorInfoSimpleDTO.setSecondDepartName(doctorInfoClientDTO.getSecondDepartName());
            doctorInfoSimpleDTO.setDiagId(doctorIdAndDiagIdMap.get(doctorInfoClientDTO.getDocId()+""));
            list.add(doctorInfoSimpleDTO);
        }
        activityItemDTO.getActiveStateDTO().setDoctorInfoSimpleDTO(list);
        return false;
    }
}
