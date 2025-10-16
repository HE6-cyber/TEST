package com.jd.newnethp.diag.front.center.service.doctor.dto;

import com.jd.newnethp.diag.front.center.common.param.NethpDiagExtendsInfo;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FamilyCardOrderDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.OrderDetailParam;

/**
 * 订单详情页上下文DTO
 * author zhangshaodi
 *
 * @date 2023/3/6 17:49
 */
public class OrderDetailContextDTO {

    /**
     * 问诊单信息
     */
    private NethpDiagInfo nethpDiagInfo;
    /**
     * 问诊单扩展信息
     */
    private NethpDiagExtendsInfo nethpDiagExtendsInfo;

    /**
     * 配置信息
     */
    private OrderDetailModuleDTO orderDetailModuleDTO;
    /**
     * 入参信息
     */
    private OrderDetailParam orderDetailParam;
    /**
     * 返回信息
     */
    private MainOrderDetailDTO result;
    /**
     * 返回信息
     */
    private FamilyCardOrderDetailDTO familyCardResult;

    private String logId;

    private String traceId;

    public NethpDiagInfo getNethpDiagInfo() {
        return nethpDiagInfo;
    }

    public void setNethpDiagInfo(NethpDiagInfo nethpDiagInfo) {
        this.nethpDiagInfo = nethpDiagInfo;
    }

    public NethpDiagExtendsInfo getNethpDiagExtendsInfo() {
        return nethpDiagExtendsInfo;
    }

    public void setNethpDiagExtendsInfo(NethpDiagExtendsInfo nethpDiagExtendsInfo) {
        this.nethpDiagExtendsInfo = nethpDiagExtendsInfo;
    }

    public OrderDetailModuleDTO getOrderDetailModuleDTO() {
        return orderDetailModuleDTO;
    }

    public void setOrderDetailModuleDTO(OrderDetailModuleDTO orderDetailModuleDTO) {
        this.orderDetailModuleDTO = orderDetailModuleDTO;
    }

    public OrderDetailParam getOrderDetailParam() {
        return orderDetailParam;
    }

    public void setOrderDetailParam(OrderDetailParam orderDetailParam) {
        this.orderDetailParam = orderDetailParam;
    }

    public MainOrderDetailDTO getResult() {
        return result;
    }

    public void setResult(MainOrderDetailDTO result) {
        this.result = result;
    }

    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public FamilyCardOrderDetailDTO getFamilyCardResult() {
        return familyCardResult;
    }

    public void setFamilyCardResult(FamilyCardOrderDetailDTO familyCardResult) {
        this.familyCardResult = familyCardResult;
    }
}
