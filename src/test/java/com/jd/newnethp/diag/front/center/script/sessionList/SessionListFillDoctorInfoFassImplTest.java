package com.jd.newnethp.diag.front.center.script.sessionList;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamQueryParam;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.BusinessLineEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctorteam.DoctorTeamService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ActiveDoctorExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorWorkStatusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListConstants;
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionInfoDTO;
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionListRequestParam;
import com.jd.newnethp.diag.message.center.export.util.DongDongSIdUtil;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 会话列表-医生信息
 * @author chenweixu3
 * @date 2023/5/11 5:50 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({ MockUtil.class})
@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
public class SessionListFillDoctorInfoFassImplTest extends SingletonScript {

    @Test
    public void test(){
        SessionListRequestParam requestParam = new SessionListRequestParam();
        requestParam.setUserPin("hyxinren211");
        requestParam.setPageNum(0);
        requestParam.setTenantType("JD8888");
        Map<String, Object> contextParam = new HashMap<>();
        contextParam.put("requestParam", requestParam);
        ListBaseContext context = ListBaseContext.builder()
                .businessLine(BusinessLineEnum.SESSION_LIST.getBusinessLine())
                .userPin(requestParam.getUserPin())
                .pageParam(null)
                .contextParam(contextParam)
                .build();
        BeanConfig beanConfig = new BeanConfig();
        beanConfig.setBeanName("SessionListDataQueryFassImpl");
        beanConfig.setFaasBeanName("SessionListDataQueryFassImpl");
        String s = "[{\"cancelStatus\":0,\"dataType\":1,\"diagId\":2218113559688125,\"diagLimitTimes\":2602413837,\"doctorId\":311412132771,\"doctorPatientRelation\":\"小鱼_zouy12695162761937\",\"doctorPin\":\"小鱼_zouy\",\"expireTime\":1687363200000,\"lastChatTime\":1684739942010,\"patientId\":\"12695162761937\",\"patientName\":\"测试邹余\",\"payTime\":1684738296000,\"status\":1,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"beneficialId\":138777895371137,\"dataType\":2,\"department\":\"精神科\",\"diagDeadLine\":1687363200000,\"diagId\":2218113560860864,\"diagType\":10000,\"doctorName\":\"测试zouyu11-12345678\",\"doctorPatientRelation\":\"小鱼_zouy12695162761937\",\"doctorPin\":\"小鱼_zouy\",\"doctorPortrait\":\"jfs/t1/93264/8/34033/36410/63969b4cE16dc82ff/465e8d0f0ed55692.jpg\",\"hospital\":\"测试互联网医院0222\",\"lastChatTime\":1684741772984,\"lastContent\":\"图文问诊\",\"packageName\":\"私人医生\",\"patientId\":\"12695162761937\",\"patientName\":\"测试邹余\",\"relationId\":\"51401731118937\",\"rolePrefix\":\"我\",\"sid\":\"1060003998791\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"department\":\"中医内科\",\"diagId\":2218113560031448,\"diagType\":10008,\"doctorName\":\"测试wanglixin29-3\",\"doctorPatientRelation\":\"jd_fgikunsrfwwg12695162761937\",\"doctorPin\":\"jd_fgikunsrfwwg\",\"doctorPortrait\":\"jfs/t1/93330/5/34242/61157/64674fd3Fa35a7286/cd9d707239fc8365.jpg\",\"hospital\":\"首都医科大学附属北京同仁医院亦庄分院\",\"lastChatTime\":1684741251793,\"lastContent\":\"服务已开始\",\"patientId\":\"12695162761937\",\"patientName\":\"测试邹余\",\"relationId\":\"51403730731376\",\"rolePrefix\":\"系统消息\",\"sid\":\"1060004004673\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"venderId\":8888},{\"dataType\":2,\"department\":\"呼吸内科\",\"diagId\":2218113559688213,\"diagType\":10030,\"doctorName\":\"测试wanglixin29-2\",\"doctorPatientRelation\":\"jd_ubcdlijgaeal12695162761937\",\"doctorPin\":\"jd_ubcdlijgaeal\",\"doctorPortrait\":\"jfs/t1/180188/16/11741/62226/60dad270Ede9805a0/c22010113d879903.jpg\",\"hospital\":\"首都医科大学附属北京同仁医院\",\"lastChatTime\":1684741150667,\"lastContent\":\"服务已取消\",\"patientId\":\"12695162761937\",\"patientName\":\"测试邹余\",\"relationId\":\"51403731090129\",\"rolePrefix\":\"系统消息\",\"sid\":\"dyf2-a85dac8b53157ba3445a3401c3e7a81c\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"department\":\"精神科\",\"diagId\":80444706119618,\"diagType\":10004,\"doctorName\":\"测试zouyu11-12345678\",\"doctorPatientRelation\":\"小鱼_zouy12691162418337\",\"doctorPin\":\"小鱼_zouy\",\"doctorPortrait\":\"jfs/t1/93264/8/34033/36410/63969b4cE16dc82ff/465e8d0f0ed55692.jpg\",\"hospital\":\"测试互联网医院0222\",\"lastChatTime\":1684463274804,\"lastContent\":\"明年\",\"patientId\":\"12691162418337\",\"patientName\":\"何星\",\"relationId\":\"51396726037628\",\"rolePrefix\":\"测试zouyu11-12345678\",\"sid\":\"dyf2-1c21e92cfb30189aa794a0b6e191e322\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"department\":\"性病科\",\"diagId\":21666778948771,\"diagType\":10000,\"doctorName\":\"测试liuzhanhui123456\",\"doctorPatientRelation\":\"丹小依1211887599894\",\"doctorPin\":\"丹小依\",\"doctorPortrait\":\"jfs/t1/149405/7/29400/101375/632196ceEcb1b295f/5f7854a7ec6c137b.jpg\",\"hospital\":\"首都医科大学附属北京同仁医院\",\"lastChatTime\":1684684906285,\"lastContent\":\"您有新消息\",\"patientId\":\"1211887599894\",\"patientName\":\"邹一\",\"relationId\":\"50888242265622\",\"rolePrefix\":\"测试liuzhanhui123456\",\"sid\":\"dyf2-4324d721da6d3a422242967d2ca81dcc\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"department\":\"心血管内科\",\"diagId\":22179712279770,\"diagType\":30000,\"doctorName\":\"测试芝芝\",\"doctorPatientRelation\":\"jd_scntsljjdqky12695162761937\",\"doctorPin\":\"jd_scntsljjdqky\",\"doctorPortrait\":\"jfs/t1/138778/15/27736/77226/62cfc9a3E11a78a5a/f3f5559ad7483f66.jpg\",\"hospital\":\"北京妇产医院\",\"lastChatTime\":1684671605157,\"lastContent\":\"服务已结束，后续如您有任何病情变化或不适，请及时上线咨询或线下医院就诊。\",\"patientId\":\"12695162761937\",\"patientName\":\"测试邹余\",\"relationId\":\"51401730731232\",\"rolePrefix\":\"系统消息\",\"sid\":\"dyf2-04b7b2b31aa3852255bd54a7722ce7c4\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"department\":\"心血管内科\",\"diagId\":2217813462633917,\"diagType\":10030,\"doctorName\":\"测试liuyangzhi6\",\"doctorPatientRelation\":\"13522505057_p12695162761937\",\"doctorPin\":\"13522505057_p\",\"doctorPortrait\":\"jfs/t1/165508/4/25788/137934/62c2a520E2806965a/3362e17e75475db9.jpg\",\"hospital\":\"中国医学科学院北京协和医院\",\"lastChatTime\":1684589331304,\"lastContent\":\"用药提醒\",\"patientId\":\"12695162761937\",\"patientName\":\"测试邹余\",\"relationId\":\"51400728739076\",\"rolePrefix\":\"医生\",\"sid\":\"dyf2-6dbba849a80a6cf11725618e0204e3e0\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"venderId\":8888},{\"dataType\":2,\"department\":\"心血管内科\",\"diagId\":2217913494595536,\"diagType\":10000,\"doctorName\":\"测试芝芝\",\"doctorPatientRelation\":\"jd_scntsljjdqky12682161745523\",\"doctorPin\":\"jd_scntsljjdqky\",\"doctorPortrait\":\"jfs/t1/138778/15/27736/77226/62cfc9a3E11a78a5a/f3f5559ad7483f66.jpg\",\"hospital\":\"北京妇产医院\",\"lastChatTime\":1684575066840,\"lastContent\":\"请详细描述您的问题，您共有5次提问机会\",\"patientId\":\"12682161745523\",\"patientName\":\"何星\",\"relationId\":\"51401731044421\",\"rolePrefix\":\"系统消息\",\"sid\":\"dyf2-0182c9fa347f255f8cb7085303910675\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"diagId\":22072126972566,\"diagType\":10000,\"doctorPatientRelation\":\"小鱼_zouy63547669758977\",\"doctorPin\":\"小鱼_zouy\",\"lastChatTime\":1684548986739,\"lastContent\":\"随访计划卡片\",\"patientId\":\"63547669758977\",\"patientName\":\"测试验证六\",\"relationId\":\"51207480247693\",\"rolePrefix\":\"系统消息\",\"sid\":\"1060001196475\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"venderId\":8888},{\"dataType\":2,\"department\":\"心血管内科\",\"diagId\":22178707796133,\"diagType\":10008,\"doctorName\":\"测试liuyangzhi6\",\"doctorPatientRelation\":\"13522505057_p12691162418337\",\"doctorPin\":\"13522505057_p\",\"doctorPortrait\":\"jfs/t1/165508/4/25788/137934/62c2a520E2806965a/3362e17e75475db9.jpg\",\"hospital\":\"中国医学科学院北京协和医院\",\"lastChatTime\":1684496471016,\"lastContent\":\"有罪猪猪最桌子\",\"patientId\":\"12691162418337\",\"patientName\":\"何星\",\"relationId\":\"51400728919446\",\"rolePrefix\":\"我\",\"sid\":\"dyf2-0b355b3b44184ffc0b08e2ac2f7bc378\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"department\":\"中医男科\",\"diagId\":2217813463584115,\"diagType\":10030,\"doctorName\":\"测试敬博\",\"doctorPatientRelation\":\"jd_75c849d58db2d12695162761937\",\"doctorPin\":\"jd_75c849d58db2d\",\"doctorPortrait\":\"jfs/t1/117287/21/36220/64726/6454cf37F95385b98/47c1505922e52314.jpg\",\"hospital\":\"北京医院\",\"lastChatTime\":1684495490772,\"lastContent\":\"服务已结束，后续如您有任何病情变化或不适，请及时上线咨询或线下医院就诊。\",\"patientId\":\"12695162761937\",\"patientName\":\"测试邹余\",\"relationId\":\"51400728797486\",\"rolePrefix\":\"系统消息\",\"sid\":\"dyf2-89748c584362e8c82be51dafc4e070b3\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"department\":\"中医内科\",\"diagId\":2214712367334397,\"diagType\":10004,\"doctorName\":\"测试chengang69\",\"doctorPatientRelation\":\"764276959_m12610154070901\",\"doctorPin\":\"764276959_m\",\"doctorPortrait\":\"jfs/t1/191686/12/6005/40306/60b5d342E0bb774d3/4ddaebc17a5ca9ef.jpg\",\"hospital\":\"北京积水潭医院\",\"lastChatTime\":1684463553721,\"lastContent\":\"处方被驳回，已通知医生重新开方\",\"patientId\":\"12610154070901\",\"patientName\":\"何星\",\"relationId\":\"51368688942327\",\"rolePrefix\":\"系统消息\",\"sid\":\"dyf2-763b1ccaba3909a55454fa6d98f7ebc9\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"venderId\":8888},{\"dataType\":2,\"department\":\"中医内科\",\"diagId\":2217813440987068,\"diagType\":30000,\"doctorName\":\"测试zouyu11-1\",\"doctorPatientRelation\":\"jd_shmjfwywlhpc12691162418337\",\"doctorPin\":\"jd_shmjfwywlhpc\",\"doctorPortrait\":\"jfs/t1/217578/18/27431/96642/642c1557Fb2411dff/2439b924ad39e320.jpg\",\"hospital\":\"其他医院\",\"lastChatTime\":1684431855176,\"lastContent\":\"服务已结束，后续如您有任何病情变化或不适，请及时上线咨询或线下医院就诊。\",\"patientId\":\"12691162418337\",\"patientName\":\"何星\",\"relationId\":\"51396726121201\",\"rolePrefix\":\"系统消息\",\"sid\":\"dyf2-7901e67a9b837976ae2f4cd920fc7d6d\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"department\":\"中医内科\",\"diagId\":2217613389064791,\"diagType\":30000,\"doctorName\":\"测试zouyu11-1\",\"doctorPatientRelation\":\"jd_shmjfwywlhpc12692162521198\",\"doctorPin\":\"jd_shmjfwywlhpc\",\"doctorPortrait\":\"jfs/t1/217578/18/27431/96642/642c1557Fb2411dff/2439b924ad39e320.jpg\",\"hospital\":\"其他医院\",\"lastChatTime\":1684325169285,\"lastContent\":\"ki\",\"patientId\":\"12692162521198\",\"patientName\":\"测试啊\",\"relationId\":\"51397727490814\",\"rolePrefix\":\"测试zouyu11-1\",\"sid\":\"dyf2-da8a7b259fde0ee72d9dba67cdd515ab\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888},{\"dataType\":2,\"diagId\":220528941604353,\"diagType\":10000,\"doctorPatientRelation\":\"小鱼_zouy55600108537857\",\"doctorPin\":\"小鱼_zouy\",\"lastChatTime\":1684308767522,\"lastContent\":\"随访计划卡片\",\"patientId\":\"55600108537857\",\"patientName\":\"冯红云\",\"relationId\":\"51242514543709\",\"rolePrefix\":\"系统消息\",\"sid\":\"1060001592283\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"venderId\":8888},{\"dataType\":2,\"department\":\"中医内科\",\"diagId\":2217613380478596,\"diagType\":30000,\"doctorName\":\"测试汪小豆\",\"doctorPatientRelation\":\"jd_52dd80452fb9512692162521198\",\"doctorPin\":\"jd_52dd80452fb95\",\"doctorPortrait\":\"jfs/t1/210922/18/29205/103908/639855c2E6b45485f/ef87118e3fd69a6d.jpg\",\"hospital\":\"北京医院\",\"lastChatTime\":1684304744363,\"lastContent\":\"服务已结束，后续如您有任何病情变化或不适，请及时上线咨询或线下医院就诊。\",\"patientId\":\"12692162521198\",\"patientName\":\"测试啊\",\"relationId\":\"51398727854020\",\"rolePrefix\":\"系统消息\",\"sid\":\"1060003987051\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"venderId\":8888},{\"dataType\":2,\"department\":\"精神科\",\"diagId\":2216512990478074,\"diagType\":30000,\"doctorName\":\"测试zouyu11-12345678\",\"doctorPatientRelation\":\"小鱼_zouy12682161745523\",\"doctorPin\":\"小鱼_zouy\",\"doctorPortrait\":\"jfs/t1/93264/8/34033/36410/63969b4cE16dc82ff/465e8d0f0ed55692.jpg\",\"hospital\":\"测试互联网医院0222\",\"lastChatTime\":1684233620520,\"lastContent\":\"图文问诊\",\"patientId\":\"12682161745523\",\"patientName\":\"何星\",\"relationId\":\"51387717265620\",\"rolePrefix\":\"医生\",\"sid\":\"dyf2-3970c0c014cafbea7c4aad25827679ef\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"venderId\":8888},{\"dataType\":2,\"department\":\"中医内科\",\"diagId\":2217413317112542,\"diagType\":30000,\"doctorName\":\"测试汪小豆\",\"doctorPatientRelation\":\"jd_52dd80452fb9512691162418337\",\"doctorPin\":\"jd_52dd80452fb95\",\"doctorPortrait\":\"jfs/t1/210922/18/29205/103908/639855c2E6b45485f/ef87118e3fd69a6d.jpg\",\"hospital\":\"北京医院\",\"lastChatTime\":1684144802159,\"lastContent\":\"服务已取消\",\"patientId\":\"12691162418337\",\"patientName\":\"测试啊测试\",\"relationId\":\"51396726108834\",\"rolePrefix\":\"系统消息\",\"sid\":\"1060003980659\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"venderId\":8888}]\n";
        List<SessionInfoDTO> sessionInfoDTOList = JsonUtil.parseObject(s, new TypeReference<List<SessionInfoDTO>>(){});
        List<Object> result = new ArrayList<>(sessionInfoDTOList);
        context.putProcessResultData("SessionListDataQueryFassImpl", result);
        Map<String, Object> param = new HashMap<>();
        param.put("queryBean", "SessionListDataQueryFassImpl");
        param.put("context", context);
        param.put("beanConfig", beanConfig);
        final Binding binding = new Binding(param);
        run(binding);
        System.out.println(JsonUtil.toJSONString(context.getProcessResultData()));
    }

    private final Logger log = LoggerFactory.getLogger(getClass());
    
    @Mock
    private DoctorSearchRpc doctorSearchRpc;
    @Mock
    private DoctorTeamService doctorTeamService;
    @Mock
    private ActiveDoctorExportRpc activeDoctorExportRpc;
    @Mock
    private DoctorWorkStatusExportServiceRpc doctorWorkStatusExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        PowerMockito.when(doctorSearchRpc.queryDoctorInfoByEsParam(Mockito.any())).thenReturn(queryDoctorInfoByEsParam());
        PowerMockito.when(doctorTeamService.getDoctorTeamBaseInfo(Mockito.any())).thenReturn(getDoctorTeamBaseInfo());
        PowerMockito.when(activeDoctorExportRpc.queryDcotorActive(Mockito.any())).thenReturn(queryDcotorActiveA());
        PowerMockito.when(doctorWorkStatusExportServiceRpc.queryDcotorActive(Mockito.any())).thenReturn(queryDcotorActiveB());
        CallerInfo callerInfo = UmpUtil.getInstance().start("ListDataProcess.sessionList.SessionListFillDoctorInfoFassImpl");
        try {
            String queryBean = (String) binding.getVariable("queryBean");
            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            log.debug("SessionListFillDoctorInfoFassImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
            List<SessionInfoDTO> processDataList = (List<SessionInfoDTO>) context.getProcessResultData().get(queryBean);
            if (CollectionUtils.isEmpty(processDataList)) {
                return null;
            }
            Map<String, List<Long>> docIdsMap = getDocIdMap(processDataList);
            if (MapUtils.isEmpty(docIdsMap)) {
                return null;
            }
            Map<Long, DoctorInfoClientDTO> doctorInfoMap = queryBaseInfoByDocIdsMap(docIdsMap);
            if (MapUtils.isEmpty(doctorInfoMap)) {
                return null;
            }
            fillDoctorInfo(processDataList, doctorInfoMap);
            fillDoctorOnLineStatus(processDataList, doctorInfoMap);
            log.debug("SessionListFillDoctorInfoFassImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            throw t;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    private List<DoctorInfoClientDTO> queryDoctorInfoByEsParam() {
        String s = "[{\"assistantServiceDoctorNum\":0,\"averageResponseTime\":0.0,\"canOpenTcmRx\":0,\"docHeadPic\":\"jfs/t1/155192/21/37652/55948/616e3fedE2c6f70ec/755a650ad0b2002e.jpg\",\"docId\":311812127605,\"doctorAssistantNum\":0,\"doctorServiceInfoList\":[],\"familyDocBindNum\":0,\"patientEvaluationRate\":0.0,\"peoAverageResponseTime\":0.0,\"peoPatientEvaluationRate\":0.0,\"peoReceivePatientNum\":0,\"pin\":\"jd_jKuAlWcjvRiI\",\"receivePatientNum\":0},{\"assistantServiceDoctorNum\":0,\"averageResponseTime\":0.0,\"canOpenTcmRx\":0,\"docHeadPic\":\"jfs/t1/173830/2/2743/20944/606ed616E5f0362ff/1d56dec098802603.jpg\",\"docId\":292511768072,\"doctorAssistantNum\":0,\"doctorServiceInfoList\":[],\"familyDocBindNum\":0,\"patientEvaluationRate\":0.0,\"peoAverageResponseTime\":0.0,\"peoPatientEvaluationRate\":0.0,\"peoReceivePatientNum\":0,\"pin\":\"jd_nEAuvSvaRaSX\",\"receivePatientNum\":0},{\"assistantServiceDoctorNum\":0,\"averageResponseTime\":0.0,\"canOpenTcmRx\":0,\"docHeadPic\":\"jfs/t1/158051/34/6347/14656/601eb1c6E324d5710/2996011e928d2ffa.jpg\",\"docId\":286511656425,\"doctorAssistantNum\":0,\"doctorServiceInfoList\":[],\"familyDocBindNum\":0,\"patientEvaluationRate\":0.0,\"peoAverageResponseTime\":0.0,\"peoPatientEvaluationRate\":0.0,\"peoReceivePatientNum\":0,\"pin\":\"JRSD_jkZeA5990\",\"receivePatientNum\":0}]";
        return JsonUtil.parseObject(s, new TypeReference<List<DoctorInfoClientDTO>>(){});
    }

    private DoctorTeamPageDTO getDoctorTeamBaseInfo() {
        String s = "";
        return JsonUtil.parseObject(s, new TypeReference<DoctorTeamPageDTO>(){});
    }

    private Map<Long,Boolean> queryDcotorActiveA() {
        String s = "";
        return JsonUtil.parseObject(s, new TypeReference<Map<Long,Boolean>>(){});
    }

    private Map<Long, Boolean>queryDcotorActiveB() {
        String s = "";
        return JsonUtil.parseObject(s, new TypeReference<Map<Long,Boolean>>(){});
    }

    /**
     * 生成按租户分组的医生id集合
     * Map<tenantType, List<doctorId>>
     */
    private Map<String, List<Long>> getDocIdMap(List<SessionInfoDTO> processDataList) {
        Map<String, List<Long>> doctorIdMap = new HashMap<>();
        for (SessionInfoDTO sessionInfoDTO : processDataList) {
            String key = sessionInfoDTO.getTenantType();
            if (doctorIdMap.containsKey(key)) {
                doctorIdMap.get(key).add(sessionInfoDTO.getDoctorId());
            } else {
                List<Long> doctorIdList = new ArrayList<>();
                doctorIdList.add(sessionInfoDTO.getDoctorId());
                doctorIdMap.put(key, doctorIdList);
            }
        }
        return doctorIdMap;
    }

    /**
     * 根据doctorId批量查询医生信息
     */
    public Map<Long, DoctorInfoClientDTO> queryBaseInfoByDocIdsMap(Map<String, List<Long>> docIdsMap) {
        if (MapUtils.isEmpty(docIdsMap)) {
            return null;
        }
        List<DoctorInfoClientDTO> doctorInfoList = new ArrayList<>();
        for (Map.Entry<String, List<Long>> item : docIdsMap.entrySet()) {
            String tenantType = item.getKey();
            List<Long> doctorIds = item.getValue();
            if (CollectionUtil.isEmpty(doctorIds)) {
                continue;
            }
            if (doctorIds.size() > 100) {
                int pageNum = (int) Math.ceil(doctorIds.size() * 1.0 / 100);
                for (int i = 0; i < pageNum; i++) {
                    int count = i + 1;
                    int toIndex = count * 2;
                    if (count == pageNum) {
                        toIndex = doctorIds.size();
                    }
                    int fromIndex = i * 2;
                    List<Long> subDocIds = doctorIds.subList(fromIndex, toIndex);
                    List<DoctorInfoClientDTO> subTenantDoctorInfoList = getDoctorInfoListByDocIds(tenantType, subDocIds);
                    if (CollectionUtil.isNotEmpty(subTenantDoctorInfoList)) {
                        doctorInfoList.addAll(subTenantDoctorInfoList);
                    }
                }
            } else {
                List<DoctorInfoClientDTO> tenantDoctorInfoList = getDoctorInfoListByDocIds(tenantType, doctorIds);
                if (CollectionUtil.isNotEmpty(tenantDoctorInfoList)) {
                    doctorInfoList.addAll(tenantDoctorInfoList);
                }
            }
        }
        if (CollectionUtil.isEmpty(doctorInfoList)) {
            return null;
        }
        Map<Long, DoctorInfoClientDTO> doctorInfoMap = new HashMap<>();
        for (DoctorInfoClientDTO item : doctorInfoList) {
            doctorInfoMap.put(item.getDocId(), item);
        }
        return doctorInfoMap;
    }

    /**
     * 医生信息批量查询
     */
    private List<DoctorInfoClientDTO> getDoctorInfoListByDocIds(String tenantType, List<Long> doctorIdList) {
        if (CollectionUtils.isEmpty(doctorIdList)) {
            return null;
        }
        DoctorListClientParam param = new DoctorListClientParam();
        param.setDoctorIdSet(Sets.newHashSet(doctorIdList));
        param.setTenantId(tenantType);
        param.setPageIndex(1);
        param.setPageSize(100);
        param.setStatus(-1);
        return doctorSearchRpc.queryDoctorInfoByEsParam(param);
    }

    /**
     * 补充医生信息
     */
    private void fillDoctorInfo(List<SessionInfoDTO> sessionInfoList, Map<Long, DoctorInfoClientDTO> doctorInfoMap) {
        if (CollectionUtil.isEmpty(sessionInfoList) || MapUtils.isEmpty(doctorInfoMap)) {
            return;
        }
        // Map<teamId, DoctorTeamPageDTO>
        Map<String, DoctorTeamPageDTO> docTeamInfoCache = new HashMap<>();
        for (SessionInfoDTO item : sessionInfoList) {
            if (Objects.equals(item.getDataType(), 1)) {
                fillVipSessionDoctorInfo(item, doctorInfoMap.get(item.getDoctorId()));
            }
            if (Objects.equals(item.getDataType(), 2)) {
                fillSessionDoctorInfo(item, doctorInfoMap.get(item.getDoctorId()), docTeamInfoCache);
            }
        }
    }

    /**
     * 补全私人医生会话医生信息
     */
    private void fillVipSessionDoctorInfo(SessionInfoDTO vipSession, DoctorInfoClientDTO doctorInfo) {
        if (Objects.isNull(vipSession) || Objects.isNull(doctorInfo)) {
            return;
        }
        vipSession.setHospital(doctorInfo.getHospitalName());
        vipSession.setDoctorTitle(doctorInfo.getDocTitleName());
        vipSession.setDoctorPortrait(doctorInfo.getDocHeadPic());
        vipSession.setDoctorName(doctorInfo.getDocName());
        vipSession.setDepartment(doctorInfo.getDepartName());
        vipSession.setStatus(doctorInfo.getStatus());
    }

    /**
     * 补全普通会话医生信息
     */
    private void fillSessionDoctorInfo(SessionInfoDTO session, DoctorInfoClientDTO doctorInfo, Map<String, DoctorTeamPageDTO> docTeamInfoCache) {
        if (Objects.isNull(session) || Objects.isNull(doctorInfo)) {
            return;
        }
        session.setHospital(doctorInfo.getHospitalName());
        session.setDoctorTitle(doctorInfo.getDocTitleName());
        session.setDoctorPortrait(doctorInfo.getDocHeadPic());
        session.setDoctorName(doctorInfo.getDocName());
        session.setDepartment(doctorInfo.getDepartName());
        session.setStatus(doctorInfo.getStatus());
        if (CollectionUtil.isNotEmpty(doctorInfo.getProfessionInfoList()) && doctorInfo.getProfessionInfoList().get(0) != null) {
            session.setProfessionType(doctorInfo.getProfessionInfoList().get(0).getProfessionType());
        }
        // 判断是否有团队id 如果有就查询，替换医生头像和 名称
        if (StringUtil.isNotBlank(session.getTeamId())) {
            String teamId = session.getTeamId();
            DoctorTeamPageDTO doctorTeamPageDTO = docTeamInfoCache.get(teamId);
            if (doctorTeamPageDTO == null) {
                DoctorTeamQueryParam doctorTeamQueryParam = new DoctorTeamQueryParam();
                doctorTeamQueryParam.setTeamId(Long.parseLong(teamId));
                doctorTeamQueryParam.setHaveMember(false);
                doctorTeamQueryParam.setCreater(true);
                doctorTeamQueryParam.setLeadingExpert(true);
                try {
                    doctorTeamPageDTO = doctorTeamService.getDoctorTeamBaseInfo(doctorTeamQueryParam);
                } catch (Exception e) {
                    log.error("SessionListFillDoctorInfoFassImpl#fillSessionDoctorInfo -> getDoctorTeamBaseInfo has error", e);
                }
            }
            if (doctorTeamPageDTO != null && doctorTeamPageDTO.getDoctorTeamDTO() != null) {
                docTeamInfoCache.put(teamId, doctorTeamPageDTO);
                session.setDoctorPortrait(doctorTeamPageDTO.getDoctorTeamDTO().getTeamLogoPic());
            }
        }
        resetDoctorInfo(session);
    }

    /**
     * 重新设置医生信息
     */
    private void resetDoctorInfo(SessionInfoDTO sessionInfoDTO) {
        Integer diagType = sessionInfoDTO.getDiagType();
        Integer sidStyle = sessionInfoDTO.getSidStyle();
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagType)) {
            // 单聊订单
            sessionInfoDTO.setDoctorName("健康管家");
            // 默认头像
            sessionInfoDTO.setDoctorPortrait("jfs/t1/109201/3/13227/28761/5e9ea8c1E0fc575c6/dd2262f0ceb73f85.png");
        } else if (
                DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                        || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                        || (sidStyle != null && DongDongSIdUtil.isGroupSidStyle(sidStyle))
        ) {
            // 群聊订单
            sessionInfoDTO.setDoctorName(sessionInfoDTO.getDoctorName() + "医生团队");
        }
    }

    /**
     * 补充医生在线情况、对医生Pin进行加密
     */
    private void fillDoctorOnLineStatus(List<SessionInfoDTO> sessionInfoList, Map<Long, DoctorInfoClientDTO> doctorInfoMap) {
        if (CollectionUtil.isEmpty(sessionInfoList) || MapUtils.isEmpty(doctorInfoMap)) {
            return;
        }
        // 兼职医生在线状态
        List<Long> partTimeDoctorIdList = doctorInfoMap.values().stream().filter(item -> {
            return Objects.equals(1, item.getJobType());
        }).map(DoctorInfoClientDTO::getDocId).collect(Collectors.toList());
        // 全职医生在线状态
        List<Long> fullTimeDoctorIdList = doctorInfoMap.values().stream().filter(item -> {
            return Objects.equals(2, item.getJobType());
        }).map(DoctorInfoClientDTO::getDocId).collect(Collectors.toList());
        Map<Long, Boolean> doctorOnlineMap = queryDoctorIsOnline(partTimeDoctorIdList, fullTimeDoctorIdList);
        if (MapUtils.isEmpty(doctorOnlineMap)) {
            return;
        }
        for (SessionInfoDTO item : sessionInfoList) {
            item.setHasOnline(Objects.equals(Boolean.TRUE, doctorOnlineMap.get(item.getDoctorId())));
            item.setDoctorPin(encryptUTF8(item.getDoctorPin()));
        }
    }

    /**
     * 查询医生在线状态
     */
    private Map<Long, Boolean> queryDoctorIsOnline(List<Long> partTimeDoctorIdList, List<Long> fullTimeDoctorIdList) {
        if (CollectionUtil.isEmpty(partTimeDoctorIdList) && CollectionUtil.isEmpty(fullTimeDoctorIdList)) {
            return null;
        }
        Map<Long, Boolean> dataMap = new HashMap<>();
        // 兼职
        if (CollectionUtil.isNotEmpty(partTimeDoctorIdList)) {
            Map<Long, Boolean> partOnLineMap = activeDoctorExportRpc.queryDcotorActive(partTimeDoctorIdList);
            if (MapUtils.isNotEmpty(partOnLineMap)) {
                dataMap.putAll(partOnLineMap);
            }
        }
        // 全职
        if (CollectionUtil.isNotEmpty(fullTimeDoctorIdList)) {
            Map<Long, Boolean> fullOnLineMap = doctorWorkStatusExportServiceRpc.queryDcotorActive(fullTimeDoctorIdList);
            if (MapUtils.isNotEmpty(fullOnLineMap)) {
                dataMap.putAll(fullOnLineMap);
            }
        }
        return dataMap;
    }

    /**
     * 医生pin加密
     */
    private String encryptUTF8(String str) {
        try {
            byte[] decData = RsaUtil.encryptByPublicKey(str.getBytes(), SessionListConstants.RSA_PUBLIC_PATIENTCENTER);
            return EncodeUtil.encodeBase64(decData);
        } catch (Exception e) {
            log.error("SessionListFillDoctorInfoFassImpl#encryptUTF8 -> encryptUTF8 error!", e);
        }
        return null;
    }

}