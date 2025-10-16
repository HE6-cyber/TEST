package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.depart.DepartStatisticsClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartStatisticsClientParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 金刚位-科室词落地页科室信息
 *
 * @author dupenglun
 * @date 2021-08-05 14:09
 */
@Service("JGWDepartment")
public class JGWDepartmentFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private GenericService genericService;

    @Resource
    private FloorElementRpc floorElementRpc;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.JGWDepartmentFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("departId") == null) {
            logger.info("JGWDepartmentFloorElementService-->getElement param is null");
            return null;
        }
        Object element = null;
        NhpClientInfo nhpClientInfo = ClientUtil.buildNhpClientInfo(null);
        GenericDTO genericDTO = new GenericDTO();
        //泛化标识
        genericDTO.setGenericId(map.get("floorName").toString());
        DepartStatisticsClientParam departStatisticsClientParam = new DepartStatisticsClientParam();
        departStatisticsClientParam.setSecondDepartId(Long.parseLong(map.get("departId").toString()));
        DepartStatisticsClientDTO departStatisticsClientDTO = floorElementRpc.queryDepartStatistics(departStatisticsClientParam);
        return departStatisticsClientDTO;
    }
}
