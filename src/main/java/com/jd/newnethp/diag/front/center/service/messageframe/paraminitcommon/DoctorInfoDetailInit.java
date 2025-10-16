package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.pop.nethp.base.export.service.DoctorInfoForAppExportService;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * doctorInfoDetail初始化
 * 【注】如只需要医生基本信息，请使用 DoctorBaseInfoClientDTOInit
 * @author chenweixu3
 * @date 2021-04-19 18:27
 */
@Service
@Deprecated
public class DoctorInfoDetailInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorInfoDetailInit.class);

    @Autowired
    private DoctorInfoForAppExportService doctorInfoForAppExportService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.doctorInfoDetailInit.queryDoctorDetail");
        DoctorInfoDetailDTO doctorInfoDetail = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DoctorInfoDetailInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            Long doctorId = diagInfo.getDoctorId();
            DoctorDetailParam queryParam = new DoctorDetailParam();
            queryParam.setDoctorId(doctorId);
            logger.debug("DoctorInfoDetailInit#getDoctorInfoDetail -> 入参 doctorId={}", doctorId);
            com.jd.pop.nethp.base.export.JsfResult<DoctorInfoDetailDTO> result = doctorInfoForAppExportService.queryDoctorDetail(queryParam);
            logger.debug("DoctorInfoDetailInit#getDoctorInfoDetail -> 返回 result={}", JsonUtil.toJSONString(result));
            if (result.getData() != null) {
                doctorInfoDetail = result.getData();
                String doctorGoodAt = doctorInfoDetail.getDoctorGoodAt();
                if(StringUtil.isNotBlank(doctorGoodAt)){
                    // 修复医生擅长包含换行符 00010080 无法正常展示 @陈伟旭
                    doctorGoodAt = doctorGoodAt.replaceAll("\n", "");
                    doctorGoodAt = doctorGoodAt.replaceAll("\r", "");
                    // 修复医生擅长超过100字符 00010080 无法正常展示 @张凯
                    if (doctorGoodAt.length() > 100) {
                        doctorGoodAt = doctorGoodAt.substring(0,100) + "...";
                    }
                }
                doctorInfoDetail.setDoctorGoodAt(doctorGoodAt);
                doctorInfoDetail.setDoctorTagDTOMap(null);
            }
        } catch (DataInitException de) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DoctorInfoDetailInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DoctorInfoDetailInit#initData -> has error", e);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("DoctorInfoDetailInit#initData -> doctorInfoDetail={}", JsonUtil.toJSONString(doctorInfoDetail));
        return doctorInfoDetail;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DOCTORINFODETAIL_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DOCTORINFODETAIL_OF_MESSAGE_DATA_INIT.getKey();
    }

}