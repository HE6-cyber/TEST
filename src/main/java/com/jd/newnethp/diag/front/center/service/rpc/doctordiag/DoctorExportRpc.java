package com.jd.newnethp.diag.front.center.service.rpc.doctordiag;

import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorDiagParam;
import java.util.List;
import java.util.Map;

/**
 * @Author zhangqi1011
 * @Date 2022/10/26 10:47
 * @PackageName:com.jd.newnethp.diag.front.center.service.rpc.doctordiag
 * @ClassName: DoctorExportRpc
 * @Description: 医生问诊数据
 * @Version 1.0
 */
public interface DoctorExportRpc {


    /**
     * 获取医生问诊单信息
     * @return
     */
    Map<Long, List<CriticalDiagInfo>> queryDiagInfoList(List<Long> doctorIdList, Integer limitCount, Integer latestHourAmount);

    /**
     * 获取医生问诊单信息
     * @return
     */
    Map<Long, List<CriticalDiagInfo>> queryDiagInfoList(QueryDoctorDiagParam queryDoctorDiagParam);

}
