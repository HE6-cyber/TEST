package com.jd.newnethp.diag.front.center.service.rpc.o2o.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.o2o.StationReadExportServiceRpc;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.o2oservice.common.result.response.Response;
import com.jdh.o2oservice.export.angel.StationReadExportService;
import com.jdh.o2oservice.export.angel.dto.JdhStationDto;
import com.jdh.o2oservice.export.angel.query.StationGeoForManQuery;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class StationReadExportServiceRpcImpl implements StationReadExportServiceRpc {

    @Autowired
    private StationReadExportService stationReadExportService;
    public List<JdhStationDto> queryJdhStationGeoForMan(StationGeoForManQuery manQuery){
        if(Objects.isNull(manQuery) || CollectionUtil.isEmpty(manQuery.getSkuNos())){
            log.info("StationReadExportServiceRpcImpl->queryJdhStationGeoForMan param is error");
            return null;
        }
        if(CollectionUtil.isEmpty(manQuery.getAddressDetailList()) ){
            log.info("StationReadExportServiceRpcImpl->queryJdhStationGeoForMan address is empty");
            return null;
        }
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.o2o.impl.PromiseJsfExportRpcImpl.queryJdhStationGeoForMan");
        try {
            log.info("StationReadExportServiceRpcImpl->queryJdhStationGeoForMan:{}", JsonUtil.toJSONString(manQuery));
            Response<List<JdhStationDto>> listResponse = stationReadExportService.queryJdhStationGeoForMan(manQuery);
            log.info("StationReadExportServiceRpcImpl->queryJdhStationGeoForMan,result:{}", JsonUtil.toJSONString(listResponse));
            if (Objects.isNull(listResponse) || !listResponse.isSuccess()) {
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return listResponse.getData();
        } catch (Exception e) {
            log.error("StationReadExportServiceRpcImpl->queryJdhStationGeoForMan", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
