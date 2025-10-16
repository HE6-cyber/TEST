package com.jd.newnethp.diag.front.center.service.rpc.o2o;

import com.jdh.o2oservice.export.angel.dto.JdhStationDto;
import com.jdh.o2oservice.export.angel.query.StationGeoForManQuery;

import java.util.List;

public interface StationReadExportServiceRpc {
    /**
     * 查询sku可履约的站点
     * @param manQuery
     * @return
     */
    List<JdhStationDto> queryJdhStationGeoForMan(StationGeoForManQuery manQuery);
}
