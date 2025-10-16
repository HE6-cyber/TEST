package com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.impl;


import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.doctor.center.export.core.dto.PropertyInfoDTO;
import com.jd.newnethp.diag.doctor.center.export.core.enums.PropertyConfAppIdEnum;
import com.jd.newnethp.diag.doctor.center.export.core.enums.PropertyConfSceneEnum;
import com.jd.newnethp.diag.doctor.center.export.core.param.PropertyConfParam;
import com.jd.newnethp.diag.doctor.center.export.core.service.NhdPropertyExport;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.DoctorRightsRpc;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 获取追问包次数
 *
 * @author ext.husheng
 * @date 2020-06-19 17:41
 */
@Service
public class DoctorRightsRpcImpl implements DoctorRightsRpc {
	/**
	 * 打印日志
	 */
	private final Logger logger = LoggerFactory.getLogger(getClass());

	/**
	 * rpc调用，获得次数
	 */
	@Autowired
	private NhdPropertyExport nhdPropertyExport;

	/**
	 * 获取追问包次数
	 *
	 * @param doctorPin
	 * @return
	 */
	@Override
	public Integer getRights(String doctorPin) {
		logger.info("com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.impl.DoctorRightsRpcImpl.getRights|doctorPin->{}", JsonUtil.toJSONString(doctorPin));
		Integer rights = null;
		//获取次数字段 app2.0
		//入参封装
		PropertyConfParam propertyConfParam = new PropertyConfParam();
		propertyConfParam.setPin(doctorPin);
		propertyConfParam.setKey("reportRigths");
		propertyConfParam.setAppId(PropertyConfAppIdEnum.NEW_APP_2.getCode().toString());
		propertyConfParam.setScene(PropertyConfSceneEnum.RIGHT_PACKAGE_SCENE.getCode());

		//获取追问包次数
		Result<List<PropertyInfoDTO>> listResult = nhdPropertyExport.queryNhdProperties(propertyConfParam);
		logger.info("ReviewCenterRemoteServiceImpl->sendRightsPackage-getRights-listResult->{}", JsonUtil.toJSONString(listResult));

		rights = getRightResult(listResult);

		if (rights == null) {
			propertyConfParam.setPin("system");
			listResult = nhdPropertyExport.queryNhdProperties(propertyConfParam);
			rights = getRightResult(listResult);
		}
		logger.info("ReviewCenterRemoteServiceImpl->sendRightsPackage-getRights-getRightResult-end>{}", JsonUtil.toJSONString(rights));

		//如果rpc未取到追问包次数设置
		if (rights == null) {
			rights = 5;
		}
		return rights;
	}


	private Integer getRightResult(Result<List<PropertyInfoDTO>> listResult) {
		Integer rights = null;
		if (listResult != null && !CollectionUtils.isEmpty(listResult.getData())) {

			for (PropertyInfoDTO datum : listResult.getData()) {
				if ("reportRigths".equals(datum.getKey()) && StringUtils.isNotBlank(datum.getValue()) && StringUtils.isNumeric(datum.getValue())) {
					rights = Integer.valueOf(datum.getValue());
					return rights;
				}
			}
		}
		logger.info("ReviewCenterRemoteServiceImpl->sendRightsPackage-getRights-getRightResult->{}", JsonUtil.toJSONString(rights));

		return rights;
	}
}
