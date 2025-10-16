package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.DoctorInfoForSearchExportServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.doctor.dto.YellowPagesDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.YellowPageDoctorEnumConfig;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.YellowPagesDoctorDTO;
import com.jd.pop.nethp.base.export.param.YellowPagesDoctorQueryParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Map;

/**
 * 金刚位-黄页医生楼层信息
 *
 * @author dupenglun
 * @date 2021-07-13 17:33
 */
@Service("yellowPageDoctor")
public class YellowPageDoctorFloorElemantService implements FloorElementService {

    /**
     * 日志
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    /**
     * 医生查询服务
     */
    @Resource
    private DoctorInfoForSearchExportServiceRpcImpl doctorInfoForSearchExportServiceRpc;

    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Resource
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.YellowPageDoctorFloorElemantService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("doctorId") == null) {
            logger.info("YellowPageDoctorFloorElemantService-->getElement doctorId is null");
            return null;
        }
        //构建方法参数
        YellowPagesDoctorQueryParam queryParam = new YellowPagesDoctorQueryParam();
        queryParam.setYellowpagesDocId(Long.parseLong(map.get("doctorId").toString()));
        JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.YellowPageDoctorFloorElemantService.getElement");
        YellowPagesDoctorDTO yellowPagesDoctorDTO = doctorInfoForSearchExportServiceRpc.queryYellowPagesDoctorDetail(queryParam, jsfClientInfo);
        if (yellowPagesDoctorDTO == null) {
            return null;
        }
        YellowPagesDoctorInfoDTO yellowPagesDoctorInfo = new YellowPagesDoctorInfoDTO();
        BeanUtil.copyProperties(yellowPagesDoctorDTO, yellowPagesDoctorInfo);
        covertDoctorTitleAndHospitalGrade(yellowPagesDoctorInfo);
        return yellowPagesDoctorInfo;
    }

    /**
     * 转换医生职称、医院等级枚举值
     * @param yellowPagesDoctorInfo
     */
    private void covertDoctorTitleAndHospitalGrade(YellowPagesDoctorInfoDTO yellowPagesDoctorInfo) {
        try {
            String yellowPageDoctorConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.YELLOW_PAGE_DOCTOR_ENUM_CONFIG);
            if (StringUtil.isBlank(yellowPageDoctorConfig)) {
                logger.info("YellowPageDoctorFloorElemantService-->getElement yellowPageDoctorConfig is null");
                return;
            }
            YellowPageDoctorEnumConfig yellowPageDoctorEnumConfig = JsonUtil.parseObject(yellowPageDoctorConfig, YellowPageDoctorEnumConfig.class);
            Map<String, String> doctorTitleConfig = yellowPageDoctorEnumConfig.getDoctorTitleConfig();
            Map<String, String> hospitalGradeConfig = yellowPageDoctorEnumConfig.getHospitalGradeConfig();
            if (!doctorTitleConfig.isEmpty()) {
                yellowPagesDoctorInfo.setDoctorTitleName(doctorTitleConfig.get(yellowPagesDoctorInfo.getDocTitle().toString()));
            }
            if (!hospitalGradeConfig.isEmpty()) {
                yellowPagesDoctorInfo.setHospitalGradeName(hospitalGradeConfig.get(yellowPagesDoctorInfo.getHospitalGrade().toString()));
            }
            hospitalBaseInfoService.replaceHospital(Arrays.asList(yellowPagesDoctorInfo),Arrays.asList("hospitalName"),String.valueOf(yellowPagesDoctorInfo.getHospitalId()),yellowPagesDoctorInfo.getClass());
        } catch (Exception e) {
            logger.info("YellowPageDoctorFloorElemantService-->covertDoctorTitleAndHospitalGrade is error");
        }

    }
}
