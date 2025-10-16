package com.jd.newnethp.diag.front.center.service.rpc.cloudvideo;

import com.jd.healthy.cloud.pacs.export.workflow.dto.ReportMsgDetailDto;

public interface ApplyReportExportServiceRpc {

    /**
     * 根据报告id获取报告详情
     * https://cf.jd.com/pages/viewpage.action?pageId=623793133#id-25.04.02.01.%E5%8C%BB%E7%94%9F%E5%BE%85%E5%A4%84%E7%90%86%E6%8A%A5%E5%91%8A%E7%94%B3%E8%AF%B7%E5%8D%95%E4%BF%A1%E6%81%AF%E6%9F%A5%E8%AF%A2%E6%8E%A5%E5%8F%A3-2.4.%E6%A0%B9%E6%8D%AE%E6%8A%A5%E5%91%8Aid%E8%8E%B7%E5%8F%96%E6%8A%A5%E5%91%8A%E8%AF%A6%E6%83%85
     * @param reportId 报告id
     * @return
     */
    ReportMsgDetailDto queryByReportId(Long reportId);

    /**
     * IM点击卡片，调用私域接口获取报告详情跳转链接；
     * https://cf.jd.com/pages/viewpage.action?pageId=623793133#id-25.04.02.01.%E5%8C%BB%E7%94%9F%E5%BE%85%E5%A4%84%E7%90%86%E6%8A%A5%E5%91%8A%E7%94%B3%E8%AF%B7%E5%8D%95%E4%BF%A1%E6%81%AF%E6%9F%A5%E8%AF%A2%E6%8E%A5%E5%8F%A3-2.4.%E6%A0%B9%E6%8D%AE%E6%8A%A5%E5%91%8Aid%E8%8E%B7%E5%8F%96%E6%8A%A5%E5%91%8A%E8%AF%A6%E6%83%85
     * @param scene 固定传 1
     * @param endType 固定传 1
     * @param reportId 报告Id
     * @param diagId 问诊id
     * @param pin
     * @return
     */
    String getReportLink(Integer scene, Integer endType, Long reportId, Long diagId, String pin);

}