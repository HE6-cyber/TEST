package com.jd.newnethp.diag.front.center.service.patient.familymembers;


import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MembersFamilyDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PatientFamilyMembersDTO;


import java.util.List;

/**
 * 家庭成员列表
 *
 * @author ext.husheng
 * @date 2020-07-03 13:58
 */
public interface FamilyMemberServiceRpc {
	/**
	 * 获取家庭成员列表
	 * @param membersFamilyDTO
	 * @return
	 */
	List<PatientFamilyMembersDTO> getMembersList(MembersFamilyDTO membersFamilyDTO);
}
