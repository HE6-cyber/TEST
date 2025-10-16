package com.jd.newnethp.diag.front.center.service.patient.doctorsidefront;

/**
 * 医生追问包次数获取
 *
 * @author ext.husheng
 * @date 2020-06-19 17:38
 */
public interface DoctorRightsRpc {
	/**
	 * 获取追问包次数
	 * @param doctorPin
	 * @return
	 */
	public Integer getRights(String doctorPin);
}
