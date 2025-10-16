package com.jd.newnethp.diag.front.center.service.patient.familymembers.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.MaskUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MembersFamilyDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PatientFamilyMembersDTO;
import com.jd.newnethp.diag.front.center.service.patient.familymembers.FamilyMemberServiceRpc;
import com.jd.pop.patient.client.domain.PatientInfoDTO;
import com.jd.pop.patient.client.service.PatientInfoManageService;
import com.jd.ump.annotation.JProfiler;
import com.jdh.marketing.soa.client.domain.JsfResult;
import com.jdh.marketing.soa.client.service.jdhrecord.HealthRightPatient4OuterService;
import com.jdh.marketing.soa.client.service.jdhrecord.dto.RightPatient4FamilyDoctorDto;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * rpc调用获取家庭成员信息
 *
 * @author ext.husheng
 * @date 2020-07-02 09:40
 */
@Service
public class FamilyMemberServiceImpl implements FamilyMemberServiceRpc {

	/**
	 * 日志
	 */
	private Logger logger = LogUtil.getLogger(getClass());

	@Autowired(required = false)
	private HealthRightPatient4OuterService healthRightPatientService;

	@Autowired
	private PatientInfoManageService patientInfoManageService;


	@Override
	@JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.familymembers.impl.FamilyMemberServiceImpl.getMembersList")
	public List<PatientFamilyMembersDTO> getMembersList(MembersFamilyDTO membersFamilyDTO) {
		logger.info("FamilyMemberServiceImpl-->getMembersList,入参membersFamilyDTO={}", JsonUtil.toJSONString(membersFamilyDTO));
		if (null == membersFamilyDTO || null == membersFamilyDTO.getPin() || null == membersFamilyDTO.getRightId()) {
			throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
		}
		JsfResult<List<RightPatient4FamilyDoctorDto>> jsfResult = healthRightPatientService.getFDPatientInfoListByPinAndRightId(membersFamilyDTO.getPin(), membersFamilyDTO.getRightId());
		logger.info("FamilyMemberServiceImpl-->getMembersList,jsfResult={}", JsonUtil.toJSONString(jsfResult));
		com.jd.pop.patient.client.domain.JsfResult<List<PatientInfoDTO>> PatientInfoResult = patientInfoManageService.getPatientInfoList(membersFamilyDTO.getPin());
		logger.info("FamilyMemberServiceImpl-->getMembersList,PatientInfoResult={}", JsonUtil.toJSONString(PatientInfoResult));
		List<PatientFamilyMembersDTO> rightPatient4FamilyDoctorDtoList = new ArrayList<>();
		if (PatientInfoResult != null  && PatientInfoResult.getData() != null && jsfResult != null &&  jsfResult.getData() != null) {
			rightPatient4FamilyDoctorDtoList = assembleData(jsfResult.getData(), PatientInfoResult.getData());
		}

		logger.info("FamilyMemberServiceImpl-->getMembersList,rightPatient4FamilyDoctorDtoList={}", JsonUtil.toJSONString(rightPatient4FamilyDoctorDtoList));

		return rightPatient4FamilyDoctorDtoList;
	}


	/**
	 * 组装家庭成员列表
	 *
	 * @param rightPatient4FamilyDoctorDtoList
	 * @param patientInfoDTOList
	 * @return List<PatientFamilyMembersDTO>
	 */
	private List<PatientFamilyMembersDTO> assembleData(List<RightPatient4FamilyDoctorDto> rightPatient4FamilyDoctorDtoList, List<PatientInfoDTO> patientInfoDTOList) {
		logger.info("FamilyMemberServiceImpl-->assembleData,rightPatient4FamilyDoctorDtoList={},patientInfoDTOList={}", JsonUtil.toJSONString(rightPatient4FamilyDoctorDtoList),JsonUtil.toJSONString(patientInfoDTOList));
		List<PatientFamilyMembersDTO> patientFamilyMembersDTOList = new ArrayList<>();
		for (RightPatient4FamilyDoctorDto familyDoctorDto : rightPatient4FamilyDoctorDtoList) {
			for (PatientInfoDTO patientInfoDTO : patientInfoDTOList) {
				if (patientInfoDTO.getPatientId().equals(familyDoctorDto.getPatientId())) {
					PatientFamilyMembersDTO patientFamilyMembersDTO = new PatientFamilyMembersDTO();
					BeanUtils.copyProperties(patientInfoDTO,patientFamilyMembersDTO);
					patientFamilyMembersDTO.setAge(patientInfoDTO.getAgeStr());
					patientFamilyMembersDTO.setPhone(MaskUtil.maskMobile(patientInfoDTO.getPhone()));
					patientFamilyMembersDTO.setMaskPhone(MaskUtil.maskMobile(patientInfoDTO.getPhone()));
					patientFamilyMembersDTOList.add(patientFamilyMembersDTO);
				}

			}
		}


		return patientFamilyMembersDTOList;
	}
}
