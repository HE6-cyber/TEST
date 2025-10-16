package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DepartmentStoreNumDto;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DepartmentStoreParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.homefloordata.HomeFloorDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDepartmentParam;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorDataService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorStoreExportServiceRpc;
import groovy.util.logging.Slf4j;
import org.apache.commons.beanutils.ConvertUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * 门诊大厅首页数据接口
 * @Author: hanpanpan
 * @Date: 2022/4/1
 * @Time: 14:22
 * @Description:
 */
@Service
@Slf4j
public class FloorDataPatientHallServiceImpl implements FloorDataService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorStoreExportServiceRpc doctorStoreExportRpc;



    @Override
    public boolean isAccept(Map map) {
        if (map.get("pitId") == null) {
            logger.info("FloorDataPatientHallServiceImpl-->getFloorData param is null");
            return false;
        }
        String pitId= map.get("pitId").toString();
        return duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.DLOOR_DATA_PATIENT_HALL_PIT,pitId);
    }

    /**
     * 获取楼层信息
     *
     * @param map 接口入参
     */
    @Override
    public Object getFloorData(Map map) {
        List<DepartmentStoreNumDto> departmentStoreNumDTOS = doctorStoreExportRpc.listDepartmentStoreNum(PatientHallAssembler.buildDepartmentStoreParam(new HallDepartmentParam()), PatientHallAssembler.buildClientInfo(""));
        if(CollectionUtil.isEmpty(departmentStoreNumDTOS)){
            return null;
        }
        List<HallDepartmentDTO> allDepList=departmentStoreNumDTOS.stream().sorted((i1,i2)->{return i2.getStoreNum()-i2.getStoreNum();}).map(item->{
            HallDepartmentDTO dto=new HallDepartmentDTO();
            dto.setDepartmentId(item.getDepartmentId());
            dto.setDepartmentName(item.getDepartmentName());
            dto.setReservationNum(item.getStoreNum());
            return dto;
        }).collect(Collectors.toList());
        return allDepList.size()>=4?allDepList.subList(0,4):allDepList;
    }
}
