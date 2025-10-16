package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugIdInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugStoreExtendData;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.VideoDiagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.QuickVideoDiagResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.lrj.domain.QuickVideoDiag;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjDiagRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.SubmitOrderService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.SubmitDiagExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageAssignExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.VideoExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.submit.DiagOrderSubmitDTO;
import com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 提单服务实现
 *
 * @author yinqikuo
 * @date 2021-01-04 21:29
 */
@Service
public class SubmitOrderServiceImpl implements SubmitOrderService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private SubmitDiagExportRpc submitDiagExportRpc;

    @Autowired
    private LrjDiagRpc lrjDiagRpc;

    @Autowired
    private TriageAssignExportRpc triageAssignExportRpc;

    @Autowired
    private VideoExportRpc videoExportRpc;

    /**
     * 药诊店极速视频
     *
     * @param videoDiagDTO
     * @return
     */
    @Override
    public QuickVideoDiagResultDTO submitQuickVideoDiagOrderForDrugstore(VideoDiagDTO videoDiagDTO) {
        QuickVideoDiagResultDTO resultDTO = new QuickVideoDiagResultDTO();
        String userPin = videoDiagDTO.getUserPin();
        //查询急速视频是否有进行中的问诊单  返回问诊单号
        QuickVideoDiag quickVideoDiag = lrjDiagRpc.getQuickVideoDiagId(userPin);
        Long ingDiagId = quickVideoDiag.getIngDiagId();
        Long waitDiagId = quickVideoDiag.getWaritDiagId();
        Long waitOrderId = quickVideoDiag.getWaitOrderId();

        if (ingDiagId != null) {
            resultDTO.setIngDiagId(ingDiagId.toString());
            return resultDTO;
        }

        if (waitDiagId == null) {
            // 无进行中的问诊单 并且无待接诊问诊单  需要下问诊单
            DiagOrderParam diagOrderParam = buildSubmitParam(videoDiagDTO);
            DiagOrderSubmitDTO diagOrderSubmitDTO = submitDiagExportRpc.submitOrder(diagOrderParam);
            waitDiagId = diagOrderSubmitDTO.getDiagId();
            waitOrderId = diagOrderSubmitDTO.getOrderId();
        }

        resultDTO.setDiagId(waitDiagId);
        resultDTO.setOrderId(waitOrderId);

        // 下单成功 获取空闲医生
        String doctorPin = triageAssignExportRpc.getFastVideoAssignPinByOrderId(waitOrderId);
        //没空闲医生 等待空闲医生
        if (StringUtil.isEmpty(doctorPin)) {
            //弹等待页面
            resultDTO.setShowPageWaiting(true);
            //徦呼 启动轮询
            Boolean patientPrepareStartVideoResult = videoExportRpc.patientPrepareStartVideo(userPin, waitDiagId);
            logger.info("SubmitOrderServiceImpl-->submitQuickVideoDiagOrderForDrugstore, userPin={}, diagId={}, patientPrepareStartVideoResult={}", userPin, waitDiagId, patientPrepareStartVideoResult);
            return resultDTO;
        }

        //有空闲医生  直接呼叫
        Boolean patientStartVideoResult = videoExportRpc.patientStartVideo(userPin, doctorPin, waitDiagId);
        logger.info("SubmitOrderServiceImpl->submitQuickVideoDiagOrderForDrugstore,patientStartVideoResult, userPin={}, doctorPin={}, patientStartVideoResult={}", userPin, doctorPin, patientStartVideoResult);

        return resultDTO;
    }

    /**
     * 构造提单参数
     *
     * @param videoDiagDTO
     * @return
     */
    private DiagOrderParam buildSubmitParam(VideoDiagDTO videoDiagDTO) {
        DiagOrderParam diagOrderParam = new DiagOrderParam();
        diagOrderParam.setUserPin(videoDiagDTO.getUserPin());
        diagOrderParam.setChannel(videoDiagDTO.getChannel());
        diagOrderParam.setSource(videoDiagDTO.getSource());
        diagOrderParam.setPayType(videoDiagDTO.getPayType());
        diagOrderParam.setPatientId(videoDiagDTO.getPatientId());
        diagOrderParam.setJdv(videoDiagDTO.getJdv());
        diagOrderParam.setDiseaseDesc(videoDiagDTO.getDiseaseDesc());
        diagOrderParam.setDiseasePic(videoDiagDTO.getDiseasePic());

        //构造扩展信息
        DrugStoreExtendData drugStoreExtendData = new DrugStoreExtendData();
        //门店ID
        drugStoreExtendData.setShopId(videoDiagDTO.getShopId());
        //门店名称
        drugStoreExtendData.setShopName(videoDiagDTO.getShopName());
        //药品信息
        Map<Long, Integer> drugIds = videoDiagDTO.getDrugIds();

        if (drugIds != null && drugIds.size() > 0) {
            List<DrugIdInfo> drugIdInfos = drugIds.entrySet().stream().map(i -> {
                DrugIdInfo drugIdInfo = new DrugIdInfo();
                drugIdInfo.setDrugId(i.getKey());
                drugIdInfo.setNum(i.getValue());

                return drugIdInfo;
            }).collect(Collectors.toList());

            drugStoreExtendData.setDrugIdInfos(drugIdInfos);
        }

        /**
         * 如果扩展字段有值则需要判断其长度
         */
        if (StringUtil.isNotBlank(videoDiagDTO.getExtendData()) &&
                videoDiagDTO.getExtendData().length() > 200) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        /**
         * 获取识别疾病标签
         */
        if (StringUtil.isNotBlank(videoDiagDTO.getExtendData())) {
            logger.info("DrugStoreDiagOrderExportImpl-->buildSubmitParam,扩展字段不为空");
            String[] extendDataArr = videoDiagDTO.getExtendData().split("#");
            if (extendDataArr.length > 0) {
                logger.info("DrugStoreDiagOrderExportImpl-->buildSubmitParam,获取到疾病标签:{}", extendDataArr[0]);
                drugStoreExtendData.setDiseaseLabel(extendDataArr[0]);
            }
        }

        if (StringUtil.isNotBlank(videoDiagDTO.getSymptomInfo()) &&
                videoDiagDTO.getSymptomInfo().length() > 200) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }

        drugStoreExtendData.setSymptomInfo(videoDiagDTO.getSymptomInfo());

        diagOrderParam.setBusinessExtendData(JsonUtil.toJSONString(drugStoreExtendData));
        diagOrderParam.setBusinessScene(String.valueOf(videoDiagDTO.getScene()));

        JSONObject paramExtendData = new JSONObject();
        paramExtendData.put("triageDepCode", videoDiagDTO.getTriageDepCode());
        diagOrderParam.setParamExtendData(JsonUtil.toJSONString(paramExtendData));

        return diagOrderParam;
    }
}
