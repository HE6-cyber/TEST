package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendParam;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.utils.DeviceNumUtil;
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
@Service("recommendDoctorFloorStrategy03")
public class RecommendDoctorFloorStrategy03Service implements FloorElementService {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private NethpAICenterRpc nethpAICenterRpc;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.RecommendDoctorFloorStrategy03Service.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {

        String sceneCode = (String)map.get("sceneCode");
        Integer doctorNum = (Integer)map.get("doctorNum");

        DoctorRecommendParam param = JsonUtil.parseObject(JsonUtil.toJSONString(map), DoctorRecommendParam.class);

        param.setSize(doctorNum);

        // 调用互医算法服务
        // 首页改版二期-登录后置，无pin放入设备号
        if (map.get("pin") == null) {
            String deviceNo = DeviceNumUtil.getDeviceNumFromRequest(map.get("agent") != null ? map.get("agent").toString() : null);
            if (StringUtil.isNotBlank(deviceNo)) {
                map.put("deviceNo", deviceNo);
            }
        }
        List<DoctorRecommendRankDTO> doctorRecommendRankDTOS = nethpAICenterRpc.doctorRecommend(sceneCode, map);

        if (doctorRecommendRankDTOS == null || CollectionUtil.isEmpty(doctorRecommendRankDTOS)){
            return null;
        }

        List<DoctorBaseDTO> dtos = new ArrayList<>();
        for (DoctorRecommendRankDTO dto : doctorRecommendRankDTOS) {
            DoctorBaseDTO doctorBaseDTO = new DoctorBaseDTO();
            BeanUtil.copyProperties(dto,doctorBaseDTO);
            doctorBaseDTO.setDocId(Long.valueOf(dto.getDoctorId()));
            doctorBaseDTO.setPin(dto.getDoctorPin());
            dtos.add(doctorBaseDTO);
        }



        return dtos;
    }

}
