package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendParam;
import com.jd.nethp.model.center.export.domain.DoctorRecommendResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Classname RecommendDoctorFloorElementService
 * @Description 推荐医生楼层
 * @Date 2021/4/13 7:53 PM
 * @Created by xuheng
 */
@Service("recommendDoctorFloorStrategy02")
public class RecommendDoctorFloorStrategy02Service implements FloorElementService {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private NethpAICenterRpc nethpAICenterRpc;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.RecommendDoctorFloorStrategy02Service.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {

        String pin = (String)map.get("pin");
        Integer doctorNum = (Integer)map.get("doctorNum");

        DoctorRecommendParam param = JsonUtil.parseObject(JsonUtil.toJSONString(map), DoctorRecommendParam.class);

        param.setSize(doctorNum);

        // 调用互医算法服务
        List<DoctorRecommendResultDTO> doctorRankByGrid = nethpAICenterRpc.getDoctorRankByGrid(param);

        if (doctorRankByGrid == null || CollectionUtil.isEmpty(doctorRankByGrid)){
            return null;
        }

        List<DoctorBaseDTO> dtos = new ArrayList<>();
        for (DoctorRecommendResultDTO dto : doctorRankByGrid) {
            DoctorBaseDTO doctorBaseDTO = new DoctorBaseDTO();
            BeanUtil.copyProperties(dto,doctorBaseDTO);
            doctorBaseDTO.setDocId(Long.valueOf(dto.getDoctorId()));
            doctorBaseDTO.setPin(dto.getDoctorPin());
            dtos.add(doctorBaseDTO);
        }



        return dtos;
    }

}
