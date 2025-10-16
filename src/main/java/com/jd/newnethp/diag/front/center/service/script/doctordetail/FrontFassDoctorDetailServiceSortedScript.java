package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccSwitchConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.param.JudgeSurveyPlanServiceSortParam;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.PatientSurveyPlanService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.identify.export.dto.DiagDoctorUserRelationInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorUserRelationParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Classname FrontFassDoctorDetailServiceSortedScript
 * @Description 医生服务排序后
 * @Date 2024/6/3 下午5:00
 * @Created by xuheng
 */
public class FrontFassDoctorDetailServiceSortedScript extends SingletonScript {

    /**
     * 初始服务集合数据
     */
    private static final String INITIAL_SERVICE_INFO_LIST = "initialServiceInfoList";
    /**
     * 筛选出最终的服务
     */
    private static final String FINAL_SERVICEMAP = "serviceMap";
    /**
     * 医生详情信息
     */
    private static final String DOCTOR_DOCTORDETAIL = "doctorDetail";
    /**
     * 服务配置
     */
    private static final String SERVICE_CONFIG = "doctorServiceConfig";

    /**
     * 请求参数
     */
    private static final String REQUEST_PARAM = "queryDoctorDetailParam";
    private static final String SPLIT_STR = "-";
    /**
     * 随访服务置顶规则
     */
    private static final List<JSONObject> TOPPERSUIFANG_DEPART_CONFIG = JsonUtil.parseArray("[{\"white_departmentId\":[69],\"white_secondDepartId\":[7300087,7300088,7300222]}]", JSONObject.class);
    /**
     * 搜索关键词置顶配置
     */
    private static final Map<String,String> KEYWORD_SERVICEKEY_DOCTORSERVICES = new HashMap();
    static {
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("图文问诊","1-0");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("限次问诊","1-0-sessionRound");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("电话问诊","3-0");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("门诊加号","4-19");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("私人医生","1-30,1-8");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("视频问诊","2-0");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("团队问诊","1-13");
        KEYWORD_SERVICEKEY_DOCTORSERVICES.put("视频门诊","2-35-videoScheduleDiag");

    }

    /**
     * 外参数置顶配置
     * key是外部的固定参数，不用作排序，不能随意修改
     */
    private static final Map<String,String> OUTKEY_SERVICEKEY_DOCTORSERVICES = new HashMap();
    static {
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("1","1-0-prePsyCounsel");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("2","1-0");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("3","1-0-sessionRound");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("4","3-0");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("5","1-8");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("6","1-30");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("7","2-0");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("8","servicePackage");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("9","4-19");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("10","1-13");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("11","1-0-examineMinutely");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("12","1-0-applyPrescribe");
        OUTKEY_SERVICEKEY_DOCTORSERVICES.put("13","4-23");
    }
    /**
     * 外参数置顶配置  二级科室-诊后
     */
    private static final Map<String,List<String>> DEPARTSORTED_SERVICEKEY_DOCTORSERVICES = new HashMap();
    static {
        //默认
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","2-0","1-8","1-30","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","","2-0","servicePackage","1-13"));
        //精神心理科
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300087-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","2-0","1-13","1-8","1-30","servicePackage","4-19"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300087-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","3-0","1-0","1-0-sessionRound","2-0","1-13","1-8","1-30","4-23","1-0-applyPrescribe","4-19","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300088-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","2-0","1-13","1-8","1-30","servicePackage","4-19"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300088-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","3-0","1-0","1-0-sessionRound","2-0","1-13","1-8","1-30","4-23","1-0-applyPrescribe","4-19","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300222-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","2-0","1-13","1-8","1-30","servicePackage","4-19"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300222-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","3-0","1-0","1-0-sessionRound","2-0","1-13","1-8","1-30","4-23","1-0-applyPrescribe","4-19","servicePackage"));
        //男科
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300070-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","4-19","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300070-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300071-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","4-19","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300071-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        //外科
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300104-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300104-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300109-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300109-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300201-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300201-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300024-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300024-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300025-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300025-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300026-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300026-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300027-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300027-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300028-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300028-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300029-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300029-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300030-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300030-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300031-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300031-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300032-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300032-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300033-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300033-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300034-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","3-0","4-19","1-8","1-30","2-0","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300034-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        //中医科
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300224-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300224-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300037-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300037-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300041-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300041-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300043-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300043-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300040-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300040-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300133-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300133-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300039-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300039-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300132-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300132-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300105-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300105-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300038-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300038-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300131-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300131-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300126-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300126-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300136-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300136-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300127-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300127-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300044-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300044-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300135-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300135-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300042-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300042-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300114-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300114-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300128-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300128-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300112-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300112-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300130-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300130-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300103-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300103-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300113-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300113-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300125-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300125-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300129-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300129-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300134-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300134-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300137-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300137-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300123-false",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0","1-0-sessionRound","1-8","1-30","3-0","2-0","4-19","1-13","servicePackage"));
        DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.put("7300123-true",Arrays.asList("2-35-videoScheduleDiag","1-0-prePsyCounsel","1-0-examineMinutely","4-23","1-0","1-0-sessionRound","4-19","1-0-applyPrescribe","3-0","1-8","1-30","2-0","servicePackage","1-13"));

    }
    @Resource
    private DuccUtil duccUtil;
    @Resource
    private PatientSurveyPlanService patientSurveyPlanService;
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassDoctorDetailServiceSortedScript.run");
        if (!binding.hasVariable(INITIAL_SERVICE_INFO_LIST)
                || !binding.hasVariable(FINAL_SERVICEMAP)
                || !binding.hasVariable(DOCTOR_DOCTORDETAIL)
                || !binding.hasVariable(SERVICE_CONFIG)
                || !binding.hasVariable(REQUEST_PARAM)) {
            logger.info("FrontFassDoctorDetailServiceSortedScript.null");
            return null;
        }
        Map<String,Object> map = new HashMap();

        List<DoctorServiceInfoClientDTO> initialServiceInfoList = (List<DoctorServiceInfoClientDTO>) binding.getVariable(INITIAL_SERVICE_INFO_LIST);
        Map<String, Services> serviceMap = (Map<String, Services>) binding.getVariable(FINAL_SERVICEMAP);
        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable(DOCTOR_DOCTORDETAIL);
//        Map<String, Object> doctorServiceConfig = (Map<String, Object>) binding.getVariable(SERVICE_CONFIG);
        QueryDoctorDetailParam queryDoctorDetailParam = (QueryDoctorDetailParam) binding.getVariable(REQUEST_PARAM);

        Boolean diagFlag = this.checkAfterDiag(queryDoctorDetailParam);
        logger.info("FrontFassDoctorDetailServiceSortedScript->diagFlag val={}", diagFlag);
//        Object serviceSort = null;

        // 随访服务排序特殊规则：诊后时，获取医患最新单查询关联的处方或者电子病例诊断上的疾病和医生上架随访服务的疾病匹配，匹配上则有限展示随访服务
        Boolean sortDegrade = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccSwitchConstant.DOCTOR_DETAIL_SERVICE_SORT_SURVEY_PLAN_DEGRADED, true);
//        List<Services> filerResult = serviceMap.values().stream().filter(ser -> (ser.getServiceTypeId() == 4 && ser.getBusinessTypeId() == 23)).collect(Collectors.toList());
        Optional<Services> first = serviceMap.values().stream().filter(ser -> (Objects.equals(ser.getServiceTypeId(), Integer.valueOf(4)) && Objects.equals(ser.getBusinessTypeId(), Integer.valueOf(23)))).findFirst();
        if (!sortDegrade && first.isPresent() && diagFlag) {
            JudgeSurveyPlanServiceSortParam param = new JudgeSurveyPlanServiceSortParam();
            param.setDoctorId(queryDoctorDetailParam.getDoctorId());
            param.setTenantId(queryDoctorDetailParam.getTenantId());
            param.setUserPin(queryDoctorDetailParam.getPin());
            param.setDoctorPin(doctorDetail.getDoctorPin());
            Boolean judgeResult = patientSurveyPlanService.judgeSurveyPlanServiceSort("doctorDetaiServiceSort", param);
            logger.info("FrontFassDoctorDetailServiceSortedScript->judgeResult val={}, skuId={}", judgeResult, param.getSkuId());
            if (judgeResult && Objects.nonNull(param.getSkuId())) {
//                serviceSort = doctorServiceConfig.get(DoctorDetailConstant.SURVEY_PLAN_AFTER_SERVICE_SORT_KEY);
                List<DoctorServiceInfoClientDTO> doctorServiceInfo = initialServiceInfoList.stream().filter(ser -> ser.getSkuId().equals(param.getSkuId())).collect(Collectors.toList());
                DoctorServiceInfoClientDTO originDoctorService = null;
                if (CollectionUtil.isNotEmpty(doctorServiceInfo)) {
                    originDoctorService = doctorServiceInfo.get(0);
                }
                DoctorServiceInfoClientDTO finalOriginDoctorService = originDoctorService;
                // 处理完的康复指导价格已经是最低价格
//                serviceMap.values().stream().filter(ser -> (ser.getServiceTypeId() == 4 && ser.getBusinessTypeId() == 23)).forEach(s -> {
                serviceMap.values().stream().filter(ser -> (Objects.equals(ser.getServiceTypeId(), Integer.valueOf(4)) && Objects.equals(ser.getBusinessTypeId(), Integer.valueOf(23)))).forEach(s -> {
                    s.setSkuId(param.getSkuId());
                    if (Objects.nonNull(finalOriginDoctorService)) {
                        if (Objects.nonNull(finalOriginDoctorService.getJdPrice())) {
                            s.setJdPrice(processPrice(finalOriginDoctorService.getJdPrice()));
                        }
                        if (Objects.nonNull(finalOriginDoctorService.getCurrentPrice())) {
                            // 如果不是原价格替换服务去掉价格后的"起"字（因为可能不是最低价）
                            if (!s.getCurrentPrice().equals(processPrice(finalOriginDoctorService.getCurrentPrice()))) {
                                s.setPriceDesc(null);
                            }
                            s.setCurrentPrice(processPrice(finalOriginDoctorService.getCurrentPrice()));
                        }
                        if (Objects.nonNull(param.getTemplateName())) {
                            s.setServiceTypeName(DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getName());
                        }
                    }
                });
            }
        }
        List<String> strings = DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.get(doctorDetail.getSecondDepartId() + SPLIT_STR + diagFlag);
        if (CollectionUtil.isEmpty(strings)){
            strings = DEPARTSORTED_SERVICEKEY_DOCTORSERVICES.get(SPLIT_STR + diagFlag);
        }
        logger.info("kjsdhfkjhskfj={}",JsonUtil.toJSONString(strings));
//        if (Objects.isNull(serviceSort)) {
//            //科室排序规则
//            if (diagFlag){
//                serviceSort = doctorServiceConfig.get(DoctorDetailConstant.BEFORE_SERVICE_SORT_KEY + SPLIT_STR + doctorDetail.getSecondDepartId());
//            }else {
//                serviceSort = doctorServiceConfig.get(DoctorDetailConstant.AFTER_SERVICE_SORT_KEY + SPLIT_STR + doctorDetail.getSecondDepartId());
//            }
//            //默认排序规则
//            if (Objects.isNull(serviceSort)){
//                if (diagFlag){
//                    serviceSort = doctorServiceConfig.get(DoctorDetailConstant.BEFORE_SERVICE_SORT_KEY);
//                }else {
//                    serviceSort = doctorServiceConfig.get(DoctorDetailConstant.AFTER_SERVICE_SORT_KEY);
//                }
//            }
//        }

        LinkedList<Services> result;
        if (Objects.isNull(strings)) {
            result = new LinkedList<>(serviceMap.values());
        }else {
            result = new LinkedList<>();
//            Map<String, Integer> serviceSortMap = (Map<String, Integer>) serviceSort;
//            serviceSortMap.entrySet().stream().sorted(Map.Entry.comparingByValue()).forEachOrdered(entry -> {
//                if (Objects.nonNull(serviceMap.get(entry.getKey()))) {
//                    result.add(serviceMap.get(entry.getKey()));
//                }
//            });
            strings.stream().forEachOrdered(s->{
                if (StringUtil.isNotBlank(s) && serviceMap.containsKey(s)){
                    result.add(serviceMap.get(s));
                }
            });
        }
        //随访置顶
        logger.info("FrontFassDoctorDetailServiceSortedScript->getSortedServiceVal->result val1={}", JSON.toJSONString(result));
        servicesTopperSuifang(result, diagFlag, doctorDetail);
        logger.info("FrontFassDoctorDetailServiceSortedScript->getSortedServiceVal->result val2={}", JSON.toJSONString(result));
        //关键词置顶
        servicesTopperKeyWord(result,queryDoctorDetailParam.getKeyWord(), doctorDetail,serviceMap);
        logger.info("FrontFassDoctorDetailServiceSortedScript->getSortedServiceVal->result val3={}", JSON.toJSONString(result));
        //外部参数置顶
        servicesTopperOutKey(result,queryDoctorDetailParam.getOutKey(), doctorDetail,serviceMap);

        logger.info("FrontFassDoctorDetailServiceSortedScript->getSortedServiceVal->result val={}", JSON.toJSONString(result));
        map.put("result",result);
        return map;
    }

    private void servicesTopperOutKey(LinkedList<Services> result, String outKey, DoctorInfoDetailClientDTO doctorDetail, Map<String, Services> serviceMap) {
        if (StringUtil.isBlank(outKey) || !OUTKEY_SERVICEKEY_DOCTORSERVICES.containsKey(outKey) || MapUtils.isEmpty(serviceMap)){
            return;
        }
        String s = OUTKEY_SERVICEKEY_DOCTORSERVICES.get(outKey);
        if (StringUtil.isBlank(s)){
            return;
        }
        Services service = serviceMap.get(s);
        if (service == null){
            return;
        }
        LinkedList<Services> finalResult = new LinkedList<>(result);
        LinkedList<Services> services = finalResult.stream()
                .filter(item -> item.getSkuId().equals(service.getSkuId()))
                .findFirst()
                .map(keywordItem -> {
                    LinkedList<Services> tempList = new LinkedList<>(finalResult);
                    tempList.remove(keywordItem);
                    tempList.add(0, keywordItem);
                    return tempList;
                })
                .orElse(finalResult);
        result.clear();
        result.addAll(services);
    }

    private void servicesTopperKeyWord(LinkedList<Services> result, String keyWord, DoctorInfoDetailClientDTO doctorDetail, Map<String, Services> serviceMap) {
        if (StringUtil.isBlank(keyWord) || !KEYWORD_SERVICEKEY_DOCTORSERVICES.containsKey(keyWord) || MapUtils.isEmpty(serviceMap)){
            return;
        }
        logger.info("nbvmxzcbvzmxnbc={},keyWord={},serviceMap={}",JsonUtil.toJSONString(result),keyWord,JsonUtil.toJSONString(serviceMap));
        String serviceKey = KEYWORD_SERVICEKEY_DOCTORSERVICES.get(keyWord);
        if (StringUtil.isBlank(serviceKey)) {
            return;
        }
        String[] split = serviceKey.split(",");
        List<Long> skuIds = new ArrayList<>();
        for (String s : split) {
            Services service = serviceMap.get(s);
            if (service != null){
                skuIds.add(service.getSkuId());
            }
        }
        if (CollectionUtil.isEmpty(skuIds)) {
            return;
        }
        Services keywordItem = null;
        for (Services item : result) {
            if (skuIds.contains(item.getSkuId())) {
                keywordItem = item;
                break;
            }
        }
        if (keywordItem != null) {
            result.remove(keywordItem);
            result.addFirst(keywordItem);
        }
    }

    private void servicesTopperSuifang(LinkedList<Services> result, Boolean diagFlag, DoctorInfoDetailClientDTO doctorDetail) {
        LinkedList<Services> finalResult = new LinkedList<>(result);
        boolean checkDepartId = checkDepartId(doctorDetail);
        LinkedList<Services> services = finalResult.stream()
                .filter(item -> {
                    boolean suifang = Objects.equals(item.getServiceTypeId(), Integer.valueOf(4)) && Objects.equals(item.getBusinessTypeId(), Integer.valueOf(23)) && item.getSkuId() != null;
                    return suifang && diagFlag && !checkDepartId;
                })
                .findFirst()
                .map(keywordItem -> {
                    LinkedList<Services> tempList = new LinkedList<>(finalResult);
                    tempList.remove(keywordItem);
                    tempList.add(0, keywordItem);
                    return tempList;
                })
                .orElse(finalResult);
        result.clear();
        result.addAll(services);
    }

    private static boolean checkDepartId(DoctorInfoDetailClientDTO doctorDetail) {
        if (doctorDetail == null) {
            return true;
        }
        for (JSONObject jsonObject : TOPPERSUIFANG_DEPART_CONFIG) {
            if (Objects.isNull(jsonObject)) {
                continue;
            }
            List<Integer> white_cid1 = null;
            List<Long> white_cid2 = null;
            List<Integer> black_cid1 = null;
            List<Long> black_cid2 = null;
            if (jsonObject.containsKey("white_departmentId")) {
                white_cid1 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("white_departmentId")), Integer.class);
            }
            if (jsonObject.containsKey("white_secondDepartId")) {
                white_cid2 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("white_secondDepartId")), Long.class);
            }
            if (jsonObject.containsKey("black_departmentId")) {
                black_cid1 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("black_departmentId")), Integer.class);
            }
            if (jsonObject.containsKey("black_secondDepartId")) {
                black_cid2 = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("black_secondDepartId")), Long.class);
            }
            if ((CollectionUtil.isEmpty(white_cid1) || white_cid1.contains(doctorDetail.getDepartmentId()))
                    && (CollectionUtil.isEmpty(white_cid2) || white_cid2.contains(doctorDetail.getSecondDepartId()))
                    && (CollectionUtil.isEmpty(black_cid1) || !black_cid1.contains(doctorDetail.getDepartmentId()))
                    && (CollectionUtil.isEmpty(black_cid2) || !black_cid2.contains(doctorDetail.getSecondDepartId()))
            ) {
                return true;
            }
        }
        return false;
    }


    /**
     * 判断诊前诊后订单
     *
     * @param queryDoctorDetailParam 查询参数
     * @return 判断结果  诊前=false 诊后=true
     */
    private Boolean checkAfterDiag(QueryDoctorDetailParam queryDoctorDetailParam){
        QueryDoctorUserRelationParam param  = new QueryDoctorUserRelationParam();
        param.setUserPin(queryDoctorDetailParam.getPin());
        param.setDoctorId(queryDoctorDetailParam.getDoctorId());
        List<DiagDoctorUserRelationInfo> diagDoctorUserRelationInfos = diagInfoQueryExportRpc.queryDoctorUserRelations(param);
        if (CollectionUtil.isEmpty(diagDoctorUserRelationInfos)){
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }


    /**
     * 价格四舍五入，并去掉小数点
     * @param price 价格
     * @return 处理后价格
     */
    private String processPrice(BigDecimal price){
        if(price == null){
            return "0";
        }
        if(price.equals(BigDecimal.ZERO)){
            return "0";
        }
        if(new BigDecimal(price.intValue()).compareTo(price)==0){
            //是整数
            return price.setScale(0, BigDecimal.ROUND_HALF_UP).toString();
        }else{
            //包含小数
            return price.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        }
    }
}
