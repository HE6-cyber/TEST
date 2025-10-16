package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.outpatienthall.DoctorStoreExport;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DepartmentStoreNumDto;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorStoreDto;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DepartmentStoreParam;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DoctorStoreParam;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorStoreExportServiceRpc;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 医生商店,科室及预约信息
 * 接口文档：https://cf.jd.com/pages/viewpage.action?pageId=833331733
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/12 10:37 上午
 */
@Slf4j
@Service
public class DoctorStoreExportServiceRpcImpl implements DoctorStoreExportServiceRpc {

    /**
     * 医生端
     */
    @Autowired
    private DoctorStoreExport doctorStoreExport;

    /**
     * 查询各科室某天的号源信息
     *
     * @param departmentStoreParam 查询条件
     * @param clientInfo           基础信息
     * @return 科室及号源信息列表
     */
    @Override
    public List<DepartmentStoreNumDto> listDepartmentStoreNum(DepartmentStoreParam departmentStoreParam, ClientInfo clientInfo) {
        log.info("listDepartmentStoreNum|rpc call before,clientInfo:{}", JsonUtil.toJSONString(clientInfo));
        log.info("listDepartmentStoreNum|rpc call before,departmentStoreParam:{}", JsonUtil.toJSONString(departmentStoreParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_STORE_DEPARTMENT_RPC);
        try {
            JsfResult<List<DepartmentStoreNumDto>> result = doctorStoreExport.listDepartmentStoreNum(clientInfo, departmentStoreParam);
            log.info("listDepartmentStoreNum|rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("listDepartmentStoreNum|rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return new ArrayList<>();
    }

    /**
     * 按医生查询号源信息
     *
     * @param doctorStoreParam 查询条件
     * @param clientInfo       基础信息
     * @return 医生号源信息
     */
    @Override
    public List<DoctorStoreDto> listDoctorStoreInfo(DoctorStoreParam doctorStoreParam, ClientInfo clientInfo) {
        log.info("listDoctorStoreInfo|rpc call before,clientInfo:{}", JsonUtil.toJSONString(clientInfo));
        log.info("listDoctorStoreInfo|rpc call before,doctorStoreParam:{}", JsonUtil.toJSONString(doctorStoreParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_STORE_LIST_RPC);
        try {
            JsfResult<List<DoctorStoreDto>> result = doctorStoreExport.listDoctorStoreInfo(clientInfo, doctorStoreParam);
            log.info("listDoctorStoreInfo|rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("listDoctorStoreInfo|rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return new ArrayList<>();
    }

    /**
     * 查询单个号源信息
     *
     * @param doctorStoreParam 查询条件
     * @param clientInfo       基础信息
     * @return 医生号源信息
     */
    @Override
    public DoctorStoreDto getDoctorStoreInfo(DoctorStoreParam doctorStoreParam, ClientInfo clientInfo) {
        log.info("getDoctorStoreInfo|rpc call before,clientInfo:{}", JsonUtil.toJSONString(clientInfo));
        log.info("getDoctorStoreInfo|rpc call before,doctorStoreParam:{}", JsonUtil.toJSONString(doctorStoreParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_STORE_INFO_RPC);
        try {
            JsfResult<DoctorStoreDto> result = doctorStoreExport.getDoctorStoreInfo(clientInfo, doctorStoreParam);
            log.info("getDoctorStoreInfo|rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("getDoctorStoreInfo|rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    /**
     * 批量查询医生号源信息
     *
     * @param doctorStoreParam 查询条件
     * @param clientInfo       基础信息
     * @return 医生号源信息
     */
    @Override
    public Map<Long, List<DoctorStoreDto>> mapDoctorStoreInfoForDoctorIdList(DoctorStoreParam doctorStoreParam, ClientInfo clientInfo) {
        log.info("mapDoctorStoreInfoForDoctorIdList|rpc call before,clientInfo:{}", JsonUtil.toJSONString(clientInfo));
        log.info("mapDoctorStoreInfoForDoctorIdList|rpc call before,doctorStoreParam:{}", JsonUtil.toJSONString(doctorStoreParam));
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTOR_STORE_MAP_RPC);
        try {
            JsfResult<Map<Long, List<DoctorStoreDto>>> result =
                    doctorStoreExport.mapDoctorStoreInfoForDoctorIdList(clientInfo, doctorStoreParam);
            log.info("mapDoctorStoreInfoForDoctorIdList|rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("mapDoctorStoreInfoForDoctorIdList|rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return new HashMap<>(2);
    }
}
