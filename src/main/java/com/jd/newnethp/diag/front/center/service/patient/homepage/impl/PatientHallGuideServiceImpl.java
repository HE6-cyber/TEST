package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallGuideCardDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.HallGuidePadding;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 门诊大厅 引导卡片
 *
 * @author liujiangshan
 * @version 1.0
 * @date 2022/5/15 2:49 下午
 */
@Slf4j
@Service("patientHallGuide")
public class PatientHallGuideServiceImpl implements FloorElementService {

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

    @Autowired
    private Map<String, HallGuidePadding> hallGuidePaddingMap;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.PatientHallGuideServiceImpl.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        log.info("PatientHallGuideServiceImpl getElement begin,param:{}", map);
        List<PatientHallBO.CardBO> configList= duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_GUIDE_CARD,PatientHallBO.CardBO.class);
        List<HallGuideCardDTO> resultList=new ArrayList<>();
        for(PatientHallBO.CardBO bo:configList){
            HallGuideCardDTO dto=new HallGuideCardDTO();
            BeanUtils.copyProperties(bo,dto);
            //subTitle是动态判断的。需要额外处理
            if(!StringUtil.isEmpty(bo.getSubTitleRule())){
                List<String> subTitleList=hallGuidePaddingMap.get(bo.getSubTitleRule()).padding(bo);
                if(!CollectionUtil.isEmpty(subTitleList)){
                    dto.setSubTitleList(subTitleList);
                }
            }
            resultList.add(dto);
        }
        log.info("PatientHallGuideServiceImpl getElement success,the result is:{}", resultList);
        return resultList;
    }
}
