package com.jd.newnethp.diag.front.center.service.patient.order.rpc;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.trade.center.export.domain.diag.query.DiagInfoDTOQuery;
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagFixedInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuResultDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.prediag.PrePopupsActsDTO;
import com.jd.newnethp.diag.patient.center.export.core.param.GuideGreetingParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagBaseInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.CheckProductReceivedParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.DiagnoseEndParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 订单服务 rpc 接口
 *
 * @author liudehui1
 * @date 2019-11-14 10:30
 */
public interface OrderServiceRpc {

    /**
     * 获取sku信息系
     */
    ShowSkuResultDTO getQuickShowSkuInfo(Integer businessScene, String userPin, String body);

    /**
     * 获取sku信息系
     */
    ShowSkuResultDTO getSkuList(GuideGreetingParam param);

    /**
     * 获取预问诊页面弹窗行为(废弃)
     * @param map
     * @return
     */
    @Deprecated
    PrePopupsActsDTO getPopupsActs(Map map);

    /**
     * 获取sku信息系
     */
    CardResultDTO getQuickShowSkuInfoTransformation(Integer businessScene, String userPin, String body);

    /**
     * 获取sku信息系
     */
    CardResultDTO getSkuListTransformation(GuideGreetingParam param);

    /**
     * 获取sku信息系
     */
    BigDecimal getSkuJdPrice(Long skuId);

    /**
     * 根据问诊单号查询问诊信息
     * @param diagId
     * @return
     */
    DiagFixedInfoDTO getNethpDiagFixedInfoByDiagId(Long diagId, String userPin);


    /**
     * 根据问诊单号查询问诊详细信息
     * @param diagId
     * @return
     */
    DiagDetailDTO getNethpDiagDetailByDiagId(Long diagId, String userPin);


    /**
     * 批量查询问诊单信息
     *
     * @param diagIds
     * @return
     */
    List<DiagInfoDTO> getNethpDiagDetailByDiagIdBatch(List<Long> diagIds);

    /**
     * 根据订单id获取问诊单信息
     * @param orderId
     * @param userPin
     * @return
     */
    DiagInfoDTO getNethpDiagInfoByOrderId(Long orderId, String userPin);

    /**
     * 查询患者某个权益id是否已经创建订单
     * @param userPin
     * @param beneficialId
     * @return
     */
    DiagInfoDTO queryDiagnosingByBeneficialId(String userPin, Long beneficialId);

    /**
     * 交易系统查询问诊单
     * @param nhpClientInfo
     * @param diagQueryParam
     * @return
     */
    @Deprecated
    DiagBaseInfoDTO getNethpDiagInfoAndInnerByDiagId(NhpClientInfo nhpClientInfo, DiagQueryParam diagQueryParam);


    /**
     * 根据问诊单id获取问诊单信息
     *
     * @param diagQueryParam
     * @return
     */
    @Deprecated
    com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO getNethpDiagInfoByDiagId(NhpClientInfo nhpClientInfo, DiagQueryParam diagQueryParam);

    /**
     * 根据问诊单号查询问诊详细信息
     *
     * @param diagQueryParam
     * @return
     */
    @Deprecated
    com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO getTradeNethpDiagDetailByDiagId(NhpClientInfo nhpClientInfo, DiagQueryParam diagQueryParam);

    /**
     * 结束问诊单
     *
     * @param nhpClientInfo
     * @param diagnoseEndParam
     * @return
     */
    Boolean diagnoseEnd(NhpClientInfo nhpClientInfo, DiagnoseEndParam diagnoseEndParam);

    /**
     * 获取问诊信息
     * @param diagInfoDTOQuery
     * @return
     */
    com.jd.medicine.b2c.trade.center.export.domain.diag.DiagInfoDTO getDiagInfo(DiagInfoDTOQuery diagInfoDTOQuery);

    /**
     * 查询问诊单信息
     *
     * @param nhpClientInfo 客户端信息
     * @param param 入参
     * @return 问诊单信息
     */
    List<QueryDiagListDTO> queryAllDiagInfoList (NhpClientInfo nhpClientInfo, QueryEsListParam param);

    /**
     * 判断是否待收货
     *
     * @param nhpClientInfo
     * @param checkProductReceivedParam
     * @return
     */
    Boolean checkProductReceived(NhpClientInfo nhpClientInfo, CheckProductReceivedParam checkProductReceivedParam);

    /**
     * 查询多个缓存列表
     *
     * @param param 参数
     * @return {@link List}<{@link DiagBaseInfoDTO}>
     */
    List<com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO> queryMultipleCacheList( DiagQueryParam param);
}
