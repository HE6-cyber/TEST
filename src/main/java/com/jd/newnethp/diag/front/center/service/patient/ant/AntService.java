package com.jd.newnethp.diag.front.center.service.patient.ant;

import com.jd.hub.export.param.OpenidReplaceParam;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.patient.ant.dto.*;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.AntRequestVo;
import com.jd.newnethp.diag.front.center.service.patient.ant.vo.response.AntResultModel;
import com.jd.newnethp.diag.man.center.export.dto.AntOrderDetailVO;
import com.jd.newnethp.diag.man.center.export.dto.AntOrderFeeVO;
import com.jd.newnethp.diag.man.center.export.dto.AntOrderInfoDTO;
import com.jd.newnethp.diag.man.center.export.param.AntOrderESQueryExportParam;

import java.util.List;

/**
 * @author wangmeng247
 * @date 2019/12/10 18:06:33
 */
public interface AntService {

    /**
     *
     * @param antRequestVo
     * @return
     */
    List<SkuInfoDTO> getAntSkuInfoList(AntRequestVo antRequestVo);

    /**
     *
     * @param antRequestVo
     * @return
     */
    SkuInfoDTO getSkuDetailUrl(AntRequestVo antRequestVo);

    /**
     * 查询订单
     * @param antOrderESQueryExportParam
     * @return
     */
    Pagination<AntOrderDetailVO> listAntOrderDetail(AntOrderESQueryExportParam antOrderESQueryExportParam);

    /**
     * 聚合查询 服务商信息
     * @param antOrderESQueryExportParam
     * @return
     */
    Pagination<AntOrderFeeVO> listAntOrderFee(AntOrderESQueryExportParam antOrderESQueryExportParam);

    /**
     * 查询单条订单信息
     * @param orderId
     * @return
     */
    AntOrderInfoDTO getAntOrderInfoByOrderId(Long orderId);

    /**
     * 同步蚂蚁订单信息
     * @param orderId
     * @return
     */
    Boolean syncOrderStatusToAnt(Long orderId);

    /**
     * vip弹窗
     * @param antRequestVo
     * @return
     */
    Boolean vipTip(AntRequestVo antRequestVo);

    /**
     * 获取血糖仪记录信息
     * @param antRequestVo
     * @return
     */
    List<BloodSugarRecordDTO> getBloodSugarRecord(AntRequestVo antRequestVo);
    /**
     * 获取血糖仪记录信息
     * @param antRequestVo
     * @return
     */
    List<DailyTaskDTO> getDailyTaskInfo(AntRequestVo antRequestVo);
    /**
     * 获取血糖仪记录信息
     * @param antRequestVo
     * @return
     */
    AntResultModel checkPatientIsExit(AntRequestVo antRequestVo);
    /**
     * 获取血糖测量总数
     * @param antRequestVo
     * @return
     */
    AntResultModel getSugarStatistics(AntRequestVo antRequestVo);
    /**
     * 获取名人名言
     * @param antRequestVo
     * @return
     */
    AntResultModel getFamous(AntRequestVo antRequestVo);
    /**
     * 获取医生关键信息
     * @param antRequestVo
     * @return
     */
    AntResultModel getDoctorAndIm(AntRequestVo antRequestVo);

    /**
     * 更新openId
     * @param openidReplaceParam
     * @return
     */
    Boolean updateOpenId(OpenidReplaceParam openidReplaceParam);

    /**
     * 糖尿病中心商详页pv统计
     *
     * @return pv
     */
    Long recordDiabetesCenterPV();

    /**
     * 用户绑定
     * @return
     */
    Boolean antUserBind(AntUserBindDTO antUserBindDTO);

    /**
     * 同步血糖数据
     *
     * @param encryptParam
     * @return
     */
    Boolean patientSyncAbc(String encryptParam);

    /**
     * 查询abc数据
     */
    String queryAbc(String encryptParam);
    /**
     * 同步标签数据
     *
     * @param encryptParam
     * @return
     */
    Boolean patientSyncTag(String encryptParam);

    /**
     * 根据用户获取我的医生
     */
    Result getAntDoctor(String userPin);

    /**
     * 用户同步接口
     */
    Boolean patientSync(String encryptParam);

    /**
     * 0未绑定1已绑定
     *
     * @param pin
     * @return
     */
    boolean getSyncState(String pin, String appId);

    Result getNewPatient(String appId, String openId);
}
