package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 预问诊门诊大厅卡片
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/15 2:49 下午
 */
@Slf4j
@Service("preDiagPatientHall")
public class PreDiagPatientHallServiceImpl implements FloorElementService {

    /**
     * 切量为100%时,未登录也执行灰度
     * c的hashcode对100取模为99
     */
    private static final String GRAY_PIN = "c";
    /**
     * 工具类
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 灰度工具
     */
    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object getElement(Map map) {
        log.info("PreDiagPatientHallServiceImpl getElement begin,param:{}", JSONObject.toJSON(map));
        // 灰度逻辑
        Object pin = map.get("pin");
        String userPin = Objects.isNull(pin) ? GRAY_PIN : String.valueOf(pin);
        // 根据pin获取灰度结果,不配置灰度逻辑则跳过、pin不在灰度范围则跳过
        boolean isGrayPin = grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_HALL_SWITCH, userPin, false);
        if (Boolean.FALSE.equals(isGrayPin)) {
            return null;
        }
        Object id = map.get("departmentId");
        if (Objects.isNull(id)) {
            log.error("PreDiagPatientHallServiceImpl getElement failed,the departmentId is null!!!");
            return null;
        }
        // ducc配置为空则不展示
        String configStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_PRE_DIAG_DEPARTMENT, "");
        if (StringUtil.isEmpty(configStr)) {
            log.error("PreDiagPatientHallServiceImpl getElement failed,the ducc config of patient_hall_pre_diag_department is null!!!");
            return null;
        }
        // 获取ducc所有科室配置
        PatientHallBO.PreDiagBO preDiagBO = JsonUtil.parseObject(configStr, PatientHallBO.PreDiagBO.class);
        Set<Long> departmentIds = Optional.ofNullable(preDiagBO.getSortList())
                .map(sortList -> sortList.stream().map(PatientHallBO.SortBO::getDepartmentId).collect(Collectors.toSet()))
                .orElse(Collections.emptySet());
        Long departmentId = Long.parseLong(String.valueOf(id));
        // 返回结果
        String url = null;
        if (departmentIds.contains(departmentId)) {
            url = preDiagBO.getUrl();
        }
        log.info("PreDiagPatientHallServiceImpl getElement success,the url is:{}", url);
        return url;
    }
}
