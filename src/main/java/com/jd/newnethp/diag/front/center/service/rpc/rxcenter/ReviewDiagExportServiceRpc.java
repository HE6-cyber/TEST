package com.jd.newnethp.diag.front.center.service.rpc.rxcenter;

/**
 * 处方系统复诊提醒相关接口
 * @author chenweixu3
 * @date 2022/12/1 1:13 PM
 **/
public interface ReviewDiagExportServiceRpc {

    /**
     * 查询问诊单复诊提醒内容
     */
    String queryReviewDiaglayer(Long diagId, String sid);

    /**
     * 复诊提醒打标接口
     */
    Boolean markReviewDiag(Long diagId, String sid);

}