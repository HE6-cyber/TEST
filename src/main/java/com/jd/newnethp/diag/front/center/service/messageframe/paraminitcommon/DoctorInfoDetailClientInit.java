package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.pop.nethp.base.export.service.DoctorInfoForAppExportService;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * doctorInfoDetailClientDTO初始化
 * 【注】如只需要医生基本信息，请使用 DoctorBaseInfoClientDTOInit
 *
 * @author chaijin12
 */
@Service
public class DoctorInfoDetailClientInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DoctorInfoDetailClientInit.class);

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorInfoForAppExportService doctorInfoForAppExportService;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.doctorInfoDetailInit.queryDoctorDetail");
        JSONObject doctorDetail = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DoctorInfoDetailClientInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            Long doctorId = diagInfo.getDoctorId();
            DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
            queryParam.setDoctorId(doctorId);
            queryParam.setTenantId(diagInfo.getTenantType());
            logger.debug("DoctorInfoDetailClientInit#getDoctorInfoDetail -> 入参 doctorId={}", doctorId);
            DoctorInfoDetailClientDTO doctorInfoDetail = doctorSearchRpc.queryDoctorInfoByDocId(queryParam);
            logger.debug("DoctorInfoDetailClientInit#getDoctorInfoDetail -> 返回 result={}", JsonUtil.toJSONString(doctorInfoDetail));
            if (doctorInfoDetail != null) {
                doctorDetail = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(doctorInfoDetail));

                //简化医生擅长
                String doctorGoodAt = simplifyGoodAt(doctorInfoDetail.getDoctorGoodAt());
                if (StringUtil.isNotBlank(doctorGoodAt)) {
                    doctorInfoDetail.setDoctorGoodAt(doctorGoodAt);
                }

                //好评率为空兜底
                Double patientEvaluationRate = doctorInfoDetail.getPatientEvaluationRate();
                if(Objects.isNull(patientEvaluationRate) || patientEvaluationRate<=0){
                    doctorDetail.put("patientEvaluationRate", "-");
                }else{
                    int rate = (int)(patientEvaluationRate * 100);
                    if(rate>100){
                        rate=100;
                    }
                    doctorDetail.put("patientEvaluationRate", rate+"%");
                }

                //简化从业年限
                Date practiceTime = doctorInfoDetail.getPracticeTime();
                if (Objects.nonNull(practiceTime)) {
                    String practiceString = getWorkingYear(practiceTime);
                    doctorDetail.put("practiceString", practiceString);
                }else{
                    doctorDetail.put("practiceString", "-");
                }

                //简化接诊人数
                Long receivePatientNum = doctorInfoDetail.getReceivePatientNum();
                if (Objects.nonNull(receivePatientNum)) {
                    String receivePatientString = simplifyReceivePatientNum(receivePatientNum);
                    doctorDetail.put("receivePatientNum", receivePatientString);
                }else{
                    doctorDetail.put("receivePatientNum", "-");
                }

                //简化医生标签
                String doctorKey = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_TAG_KEY);
                if (StringUtil.isNotEmpty(doctorKey)) {
                    doctorDetail.put("doctorTagKey", simplifyDoctorKey(doctorKey));
                }

                doctorInfoDetail.setDoctorTagDTOMap(null);
            }
        } catch (DataInitException de) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("DoctorInfoDetailClientInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DoctorInfoDetailClientInit#initData -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("DoctorInfoDetailClientInit#initData -> doctorInfoDetail={}", doctorDetail.toJSONString());
        return doctorDetail;
    }

    private String[] simplifyDoctorKey(String doctorKey) {
        String[] tags = null;
        if (StringUtil.isNotEmpty(doctorKey)) {
            String[] tagList = doctorKey.split(",");
            if (tagList.length > 3) {
                List<String> list = Arrays.asList(tagList);
                Collections.shuffle(list);
                tags = list.subList(0, 3).toArray(new String[0]);
            } else {
                return tagList;
            }
        }
        return tags;
    }

    public String simplifyReceivePatientNum(Long receivePatientNum) {
        if (receivePatientNum == null || receivePatientNum <= 0) {
            return "-";
        }
        if (receivePatientNum > 100000) {
            return "10W+";
        }
        if(receivePatientNum < 10000){
            return receivePatientNum.toString();
        }
        Long f = receivePatientNum / 10000;
        Long d = receivePatientNum / 1000 % 10;
        return f + "." + d + "万";
    }

    public String simplifyGoodAt(String goodAt) {
        if (StringUtil.isNotBlank(goodAt)) {
            // 修复医生擅长包含换行符 00010080 无法正常展示 @陈伟旭
            goodAt = goodAt.replaceAll("\n", "");
            goodAt = goodAt.replaceAll("\r", "");
            // 修复医生擅长超过100字符 00010080 无法正常展示 @张凯
            if (goodAt.length() > 100) {
                goodAt = goodAt.substring(0, 100) + "...";
            }
        }
        return goodAt;
    }

    /**
     * 获取从业年限：线上取整
     *
     * @param workTime
     * @return
     */
    private String getWorkingYear(Date workTime) {
        if (workTime == null) {
            return null;
        }
        Calendar now = Calendar.getInstance();
        Calendar birth = Calendar.getInstance();
        birth.setTime(workTime);

        int year = now.get(Calendar.YEAR) - birth.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH) - birth.get(Calendar.MONTH);
        int day = now.get(Calendar.DAY_OF_MONTH) - birth.get(Calendar.DAY_OF_MONTH);
        if (month < 0) {
            year--;
            month += 12;
        }
        if (day < 0) {
            if (month == 0) {
                year--;
                month += 11;
                day += 30;
            } else {
                month--;
                day += 30;
            }
        }
        if (month > 0 || day > 0) {
            year++;
        }
        if(year==0){
            year++;
        }
        return year + "年";
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.DOCTOR_INFO_DETAIL_CLIENT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.DOCTOR_INFO_DETAIL_CLIENT.getKey();
    }

}