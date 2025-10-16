package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.DynamicInformationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.DynamicInformationParam;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.PageComponentV3DTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicinformationbuildserviceV2impl.BuildFavorableInformationV2Impl;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicinformationbuildserviceV2impl.BuildHealthServiceInformationV2Impl;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicinformationbuildserviceV2impl.BuildPhysicalPurchaseInformationV2Impl;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dynamicinformationbuildserviceV2impl.BuildRecentDiagInfoListV2Impl;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagIngNewExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import com.jd.newnethp.trade.center.identify.export.dto.DiagIngInfo;
import com.jdh.nethp.evaluate.client.dto.SimpleEvaluationDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/10/23 21:59
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DynamicInformationExportTest {
    @Mock
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;
    @Mock
    private UserInfoSDKService userInfoSDKService;
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Mock
    private DiagIngNewExportRpc diagIngNewExportRpc;
    @InjectMocks
    private BuildFavorableInformationV2Impl buildFavorableInformationV2Impl;
    @InjectMocks
    private BuildPhysicalPurchaseInformationV2Impl buildPhysicalPurchaseInformationV2Impl;
    @InjectMocks
    private BuildRecentDiagInfoListV2Impl buildRecentDiagInfoListV2Impl;
    @InjectMocks
    private BuildHealthServiceInformationV2Impl buildHealthServiceInformationV2Impl;
    //好评信息
    @Test
    public void favorableInformation(){
        PowerMockito.when(doctorEvaluationRemoteService.getLast30GoodEvaluation(Mockito.any(),Mockito.any())).thenReturn(getLast30GoodEvaluation());
        PowerMockito.when(userInfoSDKService.getUserInfoByPinsV2(Mockito.any(),Mockito.any())).thenReturn(getUserInfoByPinsV2());
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);

        PageComponentV3DTO pageComponentV3DTO = getFavorableInformationPageComponentV3DTO();
        DynamicInformationParam dynamicInformationParam = getParam();
        DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO = getDynamicInformationConfigV3DTO();
        DynamicInformationDTO dynamicInformationDTO = new DynamicInformationDTO();

        List<String> strings = buildFavorableInformationV2Impl.dynamicInformationBuild(dynamicInformationDTO,pageComponentV3DTO, dynamicInformationConfigV3DTO,dynamicInformationParam);
        System.out.println(strings);
        System.out.println("dynamicInformationDTO="+JsonUtil.toJSONString(dynamicInformationDTO));
    }

    //构建实物信息
    @Test
    public void physicalPurchaseInformation(){
        PowerMockito.when(userInfoSDKService.getUserInfoByPinsV2(Mockito.any(),Mockito.any())).thenReturn(getPhysicalPurchaseInformationUserInfoByPinsV2());

        PageComponentV3DTO pageComponentV3DTO = getHealthServiceInformationPageComponentV3DTO();
        DynamicInformationParam dynamicInformationParam = getParam();
        DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO = getDynamicInformationConfigV3DTO();
        List<String> strings = buildPhysicalPurchaseInformationV2Impl.dynamicInformationBuild(new DynamicInformationDTO(),pageComponentV3DTO,dynamicInformationConfigV3DTO, dynamicInformationParam);
        System.out.println(strings.size());
        System.out.println(strings);
        Assert.assertNotNull(strings);
    }

    //构建服务信息
    @Test
    public void healthServiceInformation(){
        PowerMockito.when(diagIngNewExportRpc.queryDiagIngNew(Mockito.any())).thenReturn(queryDiagIngNew());
        PowerMockito.when(userInfoSDKService.getUserInfoByPinsV2(Mockito.any(),Mockito.any())).thenReturn(getHealthServiceInformationUserInfoByPinsV2());
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn("{}");

        PageComponentV3DTO pageComponentV3DTO = getHealthServiceInformationPageComponentV3DTO();
        DynamicInformationParam dynamicInformationParam = getParam();
        DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO = getDynamicInformationConfigV3DTO();
        DynamicInformationDTO dynamicInformationDTO = new DynamicInformationDTO();
        List<String> strings = buildHealthServiceInformationV2Impl.dynamicInformationBuild(dynamicInformationDTO,pageComponentV3DTO, dynamicInformationConfigV3DTO,dynamicInformationParam);
        System.out.println(strings.size());
        System.out.println("dynamicInformationDTO="+JsonUtil.toJSONString(dynamicInformationDTO));
        Assert.assertNotNull(strings);
    }



    //查医生最近的问诊单
    @Test
    public void recentDiagInfoInformation(){
        PowerMockito.when(diagInfoQueryExportRpc.getDoctorDiagList(Mockito.any())).thenReturn(getDoctorDiagList());
        PowerMockito.when(userInfoSDKService.getUserInfoByPinsV2(Mockito.any(),Mockito.any())).thenReturn(getRecentDiagInfoInformationUserInfoByPinsV2());

        PageComponentV3DTO pageComponentV3DTO = getRecentDiagInfoInformationPageComponentV3DTO();
        DynamicInformationParam dynamicInformationParam = getParam();
        DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO = getDynamicInformationConfigV3DTO();
        List<String> strings = buildRecentDiagInfoListV2Impl.dynamicInformationBuild(new DynamicInformationDTO(),pageComponentV3DTO,dynamicInformationConfigV3DTO, dynamicInformationParam);
        System.out.println(strings);
        Assert.assertNotNull(strings);
    }





    public Map<String, String> getUserInfoByPinsV2(){
        String aa = "{\"15110015569_p\":\"jd151100feo\",\"lzhn933\":\"u_di33amcit9u8\",\"wdNogHjejysGlFR\":\"ogHjejysGlFR\",\"15199625155_p\":\"VINOtheKOBE\",\"13513645655_p\":\"jd135136smx\"}";
        Map<String, String> pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<Map<String, String>>() {});
        return pageComponentDTO;
    }


    public List<SimpleEvaluationDTO> getLast30GoodEvaluation(){
        String aa = "[{\"businessId\":80363239922660,\"compositeScore\":5.0,\"created\":1677465113000,\"diagOrderId\":260316136977,\"doctorId\":356613247356,\"doctorName\":\"倪渭\",\"evaluationId\":1113187875665672,\"tenantId\":\"JD8888\",\"userPin\":\"15199625155_p\"},{\"businessId\":80363239892459,\"compositeScore\":5.0,\"created\":1677465113000,\"diagOrderId\":260293714137,\"doctorId\":277711351311,\"doctorName\":\"尹会娟\",\"evaluationId\":1113187876979719,\"tenantId\":\"JD8888\",\"userPin\":\"lzhn933\"},{\"businessId\":80363239885860,\"compositeScore\":5.0,\"created\":1677465113000,\"diagOrderId\":261586506701,\"doctorId\":299611930771,\"doctorName\":\"刘丽丽\",\"evaluationId\":1113187878552576,\"tenantId\":\"JD8888\",\"userPin\":\"wdNogHjejysGlFR\"},{\"businessId\":2209710259280647,\"compositeScore\":5.0,\"created\":1677465138000,\"diagOrderId\":260178271286,\"doctorId\":355513039761,\"doctorName\":\"申楠楠\",\"evaluationId\":1113188082992009,\"tenantId\":\"JD8888\",\"userPin\":\"15110015569_p\"},{\"businessId\":80363239896303,\"compositeScore\":5.0,\"created\":1677465139000,\"diagOrderId\":261641307201,\"doctorId\":359013280767,\"doctorName\":\"虞曦宇\",\"evaluationId\":1113188087702407,\"tenantId\":\"JD8888\",\"userPin\":\"13513645655_p\"},{\"businessId\":22097240008822,\"compositeScore\":5.0,\"created\":1677464518000,\"diagOrderId\":260270551999,\"doctorId\":296611855641,\"doctorName\":\"曹娜\",\"evaluationId\":1113183003365377,\"tenantId\":\"JD8888\",\"userPin\":\"wdNSTOweUeBEMBV\"},{\"businessId\":22097239848666,\"compositeScore\":5.0,\"created\":1677464850000,\"diagOrderId\":260313616978,\"doctorId\":280211421341,\"doctorName\":\"王梅萍\",\"evaluationId\":1113185718269702,\"tenantId\":\"JD8888\",\"userPin\":\"a2353515\"},{\"businessId\":22097239851346,\"compositeScore\":5.0,\"created\":1677463699000,\"diagOrderId\":260178934359,\"doctorId\":270011215266,\"doctorName\":\"赵勇军\",\"evaluationId\":1113176290727940,\"tenantId\":\"JD8888\",\"userPin\":\"jd_xMPJSgCjkBED\"},{\"businessId\":22097239884355,\"compositeScore\":5.0,\"created\":1677465151000,\"diagOrderId\":261638725987,\"doctorId\":356113278863,\"doctorName\":\"王喜龙\",\"evaluationId\":1113188184294401,\"tenantId\":\"JD8888\",\"userPin\":\"18633902995_p\"},{\"businessId\":22097239853106,\"compositeScore\":5.0,\"created\":1677463634000,\"diagOrderId\":260305448696,\"doctorId\":303111974420,\"doctorName\":\"郑敏仔\",\"evaluationId\":1113175759558409,\"tenantId\":\"JD8888\",\"userPin\":\"jd_aSASPMzwTkEx\"},{\"businessId\":2209710259408401,\"compositeScore\":5.0,\"created\":1677465172000,\"diagOrderId\":260316208240,\"doctorId\":269311189724,\"doctorName\":\"王彬\",\"evaluationId\":1113188359267201,\"tenantId\":\"JD8888\",\"userPin\":\"jd_7b4b6ef817390\"},{\"businessId\":80363239906587,\"compositeScore\":5.0,\"created\":1677463610000,\"diagOrderId\":261638770595,\"doctorId\":354013020889,\"doctorName\":\"段福平\",\"evaluationId\":1113175560099840,\"tenantId\":\"JD8888\",\"userPin\":\"jd_QDlnOOjuBqjy\"},{\"businessId\":80362233049625,\"compositeScore\":5.0,\"created\":1677465179000,\"diagOrderId\":260262248058,\"doctorId\":350312768472,\"doctorName\":\"赵云\",\"evaluationId\":1113188417528706,\"tenantId\":\"JD8888\",\"userPin\":\"nanyangbcy\"},{\"businessId\":80363239565021,\"compositeScore\":5.0,\"created\":1677465181000,\"diagOrderId\":261638260770,\"doctorId\":250810849717,\"doctorName\":\"李春义\",\"evaluationId\":1113188436080900,\"tenantId\":\"JD8888\",\"userPin\":\"jd_uuhfvHLlBUDv\"},{\"businessId\":2209610213162839,\"compositeScore\":5.0,\"created\":1677465186000,\"diagOrderId\":260228672829,\"doctorId\":350912765830,\"doctorName\":\"李义凯\",\"evaluationId\":1113188471650560,\"tenantId\":\"JD8888\",\"userPin\":\"caihe1984212\"},{\"businessId\":80363239766765,\"compositeScore\":5.0,\"created\":1677465188000,\"diagOrderId\":260179264692,\"doctorId\":300811959263,\"doctorName\":\"倪健\",\"evaluationId\":1113188487182593,\"tenantId\":\"JD8888\",\"userPin\":\"jd_fkTZFXjLBrXC\"},{\"businessId\":8036310246152984,\"compositeScore\":5.0,\"created\":1677465192000,\"diagOrderId\":261637678345,\"doctorId\":306912051709,\"doctorName\":\"李至兵\",\"evaluationId\":1113188522072070,\"tenantId\":\"JD8888\",\"userPin\":\"jd_7df7ea122411d\"},{\"businessId\":22093217319641,\"compositeScore\":5.0,\"created\":1677465193000,\"diagOrderId\":260143338033,\"doctorId\":292311770420,\"doctorName\":\"胡瑞义\",\"evaluationId\":1113188533696513,\"tenantId\":\"JD8888\",\"userPin\":\"0634麒麟\"},{\"businessId\":22097239219793,\"compositeScore\":5.0,\"created\":1677465195000,\"diagOrderId\":260281813211,\"doctorId\":331212428888,\"doctorName\":\"王肖彬\",\"evaluationId\":1113188545160192,\"tenantId\":\"JD8888\",\"userPin\":\"jd_78aa8989bfcc5\"},{\"businessId\":80363239907299,\"compositeScore\":5.0,\"created\":1677465196000,\"diagOrderId\":260179607445,\"doctorId\":337312553292,\"doctorName\":\"韩永峰\",\"evaluationId\":1113188551145737,\"tenantId\":\"JD8888\",\"userPin\":\"jd_77c610af1087d\"},{\"businessId\":80363239917912,\"compositeScore\":5.0,\"created\":1677465207000,\"diagOrderId\":260271586109,\"doctorId\":270111211017,\"doctorName\":\"白菊\",\"evaluationId\":1113188648911880,\"tenantId\":\"JD8888\",\"userPin\":\"高建士\"},{\"businessId\":22097239925924,\"compositeScore\":5.0,\"created\":1677465208000,\"diagOrderId\":261638714595,\"doctorId\":301911956248,\"doctorName\":\"殷红霞\",\"evaluationId\":1113188655412998,\"tenantId\":\"JD8888\",\"userPin\":\"jd_41202df806b1d\"},{\"businessId\":80363239953741,\"compositeScore\":5.0,\"created\":1677465211000,\"diagOrderId\":261648803083,\"doctorId\":356113268051,\"doctorName\":\"高成林\",\"evaluationId\":1113188677900041,\"tenantId\":\"JD8888\",\"userPin\":\"姹紫嫣红917\"},{\"businessId\":80363240126562,\"compositeScore\":5.0,\"created\":1677465118000,\"diagOrderId\":260272640029,\"doctorId\":329912395470,\"doctorName\":\"张玉贺\",\"evaluationId\":1113187914381315,\"tenantId\":\"JD8888\",\"userPin\":\"jd_BavTKkjdDnHc\"},{\"businessId\":22097239996425,\"compositeScore\":5.0,\"created\":1677463712000,\"diagOrderId\":261638792963,\"doctorId\":336712543254,\"doctorName\":\"渠秀娟\",\"evaluationId\":1113176395290889,\"tenantId\":\"JD8888\",\"userPin\":\"jd_68b1374ccd285\"},{\"businessId\":8036310258291801,\"compositeScore\":5.0,\"created\":1677465215000,\"diagOrderId\":261641385793,\"doctorId\":360113255584,\"doctorName\":\"李琳\",\"evaluationId\":1113188710035463,\"tenantId\":\"JD8888\",\"userPin\":\"jd_nZPjriiyibTx\"},{\"businessId\":22095228483506,\"compositeScore\":5.0,\"created\":1677465218000,\"diagOrderId\":260194439036,\"doctorId\":329512408281,\"doctorName\":\"蒲典\",\"evaluationId\":1113188735596545,\"tenantId\":\"JD8888\",\"userPin\":\"jd_4ea235fc66d94\"},{\"businessId\":22097239864550,\"compositeScore\":5.0,\"created\":1677464222000,\"diagOrderId\":260268412350,\"doctorId\":316712213738,\"doctorName\":\"李闺琴\",\"evaluationId\":1113180574660360,\"tenantId\":\"JD8888\",\"userPin\":\"口欠牛\"},{\"businessId\":22097238069325,\"compositeScore\":5.0,\"created\":1677465225000,\"diagOrderId\":261629007201,\"doctorId\":241210688244,\"doctorName\":\"高彬彬\",\"evaluationId\":1113188789650308,\"tenantId\":\"JD8888\",\"userPin\":\"jd_GlsmMAhUqCOL\"},{\"businessId\":2209710258590794,\"compositeScore\":5.0,\"created\":1677465237000,\"diagOrderId\":260177842070,\"doctorId\":251010853986,\"doctorName\":\"张炫炜\",\"evaluationId\":1113188890326792,\"tenantId\":\"JD8888\",\"userPin\":\"linbo411\"}]";
        List<SimpleEvaluationDTO> last30GoodEvaluation = JsonUtil.parseObject(aa, new TypeReference<List<SimpleEvaluationDTO>>() {});
        return last30GoodEvaluation;
    }


    public DynamicInformationParam getParam(){
        String aa = "{\"pageFrom\":\"testPage\",\"param\":{\"doctorId\":172410071603},\"tenantType\":\"JD8888\",\"userPin\":\"ZSDLC\"}";
        DynamicInformationParam pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<DynamicInformationParam>() {});
        return pageComponentDTO;
    }
    public PageComponentV3DTO getPhysicalPurchaseInformationPageComponentV3DTO(){
        String aa = "{\n" +
                "    \"componentName\": \"physicalPurchaseInformationV2\",\n" +
                "    \"information\": \"{nickName}{physicalPurchaseData}\",\n" +
                "    \"informationSize\": 10,\n" +
                "    \"key\": [\n" +
                "      \"physicalPurchaseData\"\n" +
                "    ],\n" +
                "    \"maskMap\": {\n" +
                "      \"commonMask\": {\n" +
                "        \"maskStart\": 1,\n" +
                "        \"maskEnd\": 1,\n" +
                "        \"startNum\": 3\n" +
                "      },\n" +
                "      \"doctorName\": {\n" +
                "        \"maskStart\": 1,\n" +
                "        \"maskEnd\": 0,\n" +
                "        \"startNum\": 0\n" +
                "      }\n" +
                "    }\n" +
                "  }";
        PageComponentV3DTO pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<PageComponentV3DTO>() {});
        return pageComponentDTO;
    }
    public PageComponentV3DTO getHealthServiceInformationPageComponentV3DTO(){
        String aa = "{\n" +
                "    \"componentName\": \"healthServiceInformationV2\",\n" +
                "    \"information\": \"{nickName}下单了{serviceName}\",\n" +
                "    \"informationSize\": 12,\n" +
                "    \"key\": [\n" +
                "      \"doctorName\",\n" +
                "      \"serviceName\"\n" +
                "    ],\n" +
                "    \"maskMap\": {\n" +
                "      \"commonMask\": {\n" +
                "        \"maskStart\": 1,\n" +
                "        \"maskEnd\": 1,\n" +
                "        \"startNum\": 3\n" +
                "      },\n" +
                "      \"doctorName\": {\n" +
                "        \"maskStart\": 1,\n" +
                "        \"maskEnd\": 0,\n" +
                "        \"startNum\": 0\n" +
                "      }\n" +
                "    }\n" +
                "  }";
        PageComponentV3DTO pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<PageComponentV3DTO>() {});
        return pageComponentDTO;
    }
    public PageComponentV3DTO getFavorableInformationPageComponentV3DTO(){
        String aa = "{\n" +
                "    \"componentName\": \"favorableInformationV2\",\n" +
                "    \"information\": \"{nickName}给了{doctorName}医生好评\",\n" +
                "    \"informationSize\": 5,\n" +
                "    \"key\": [\n" +
                "      \"doctorName\"\n" +
                "    ],\n" +
                "    \"maskMap\": {\n" +
                "      \"commonMask\": {\n" +
                "        \"maskStart\": 1,\n" +
                "        \"maskEnd\": 1,\n" +
                "        \"startNum\": 3\n" +
                "      },\n" +
                "      \"doctorName\": {\n" +
                "        \"maskStart\": 1,\n" +
                "        \"maskEnd\": 0,\n" +
                "        \"startNum\": 0\n" +
                "      }\n" +
                "    }\n" +
                "  }";
        PageComponentV3DTO pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<PageComponentV3DTO>() {});
        return pageComponentDTO;
    }

    public PageComponentV3DTO getRecentDiagInfoInformationPageComponentV3DTO(){
        String aa = "{\n" +
                "    \"componentName\": \"recentDiagInfoInformationV2\",\n" +
                "    \"information\": \"{time}前{nickName}咨询过医生\",\n" +
                "    \"informationSize\": 12,\n" +
                "    \"startShowNum\": 2,\n" +
                "    \"key\": [\n" +
                "    ],\n" +
                "    \"maskMap\": {\n" +
                "      \"commonMask\": {\n" +
                "        \"maskStart\": 1,\n" +
                "        \"maskEnd\": 0,\n" +
                "        \"startNum\": 2\n" +
                "      }\n" +
                "    }\n" +
                "  }";
        PageComponentV3DTO pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<PageComponentV3DTO>() {});
        return pageComponentDTO;
    }

    public DynamicInformationConfigV3DTO getDynamicInformationConfigV3DTO(){
        String aa = "{\n" +
                "    \"defaultNickName\":\"jd666\",\n" +
                "    \"serviceType\":{\n" +
                "        \"0\":\"图文咨询\",\n" +
                "        \"1\":\"图文咨询\",\n" +
                "        \"3\":\"电话咨询\"\n" +
                "    },\n" +
                "    \"userPins\":[\n" +
                "        \"u_539ffb122e42d\",\n" +
                "        \"jd_6aae71c3b92a4\",\n" +
                "        \"jd_pTjLfOCxFPuF\",\n" +
                "        \"小鱼_zouy\",\n" +
                "        \"116789844-122436\",\n" +
                "        \"183143492-96681451\",\n" +
                "        \"jd_5c176f971c752\",\n" +
                "        \"shenyiyao\",\n" +
                "        \"jd_KsfmSTzfuVdy\",\n" +
                "        \"墨子峰\",\n" +
                "        \"jd_6de2057f2f3eb\",\n" +
                "        \"jd_711c8bc34fc60\",\n" +
                "        \"jd_vWgSkHycrMbB\",\n" +
                "        \"1234567890ace\",\n" +
                "        \"jd_UlIOaXXioJAh\",\n" +
                "        \"jd_7bcff2f106055\",\n" +
                "        \"915718229_m\",\n" +
                "        \"java部落\",\n" +
                "        \"文苑四舍的未然\",\n" +
                "        \"804197416_m\",\n" +
                "        \"jd_SookOYmpTlMS\",\n" +
                "        \"jd_7fc22bc4bd5c6\",\n" +
                "        \"jd_gyUihABbyvXc\",\n" +
                "        \"wdSrFneJTAEKSg\",\n" +
                "        \"jd_4fd1088e04b9c\",\n" +
                "        \"nannanls\",\n" +
                "        \"jd_unlpWojNKpzs\",\n" +
                "        \"jd_52dd80452fb95\",\n" +
                "        \"jd_CrrydHnikqyh\",\n" +
                "        \"jd_HGZsjEpTMqCc\",\n" +
                "        \"238703274-245235\"\n" +
                "    ],\n" +
                "    \"dynamicParam\":{\n" +
                "        \"serviceName\":[\n" +
                "            \"图文咨询\",\n" +
                "            \"电话问诊\"\n" +
                "        ],\n" +
                "        \"physicalPurchaseData\":[\n" +
                "            \"刚完成了听力测评\",\n" +
                "            \"刚购买了999感冒灵\",\n" +
                "            \"刚获得了8000健康能量\",\n" +
                "            \"刚完成了AI肤质评测\",\n" +
                "            \"刚完成体质测评\",\n" +
                "            \"刚购买了汤臣倍健蛋白粉\",\n" +
                "            \"刚完成了免疫力测评\",\n" +
                "            \"刚购买了东阿阿胶\",\n" +
                "            \"刚购买了swisse泡腾片\",\n" +
                "            \"刚购买了防晒口罩\",\n" +
                "            \"刚购买了儿童口罩10只装\",\n" +
                "            \"刚购买了swisse护肝片\",\n" +
                "            \"刚获得了汪氏蜂蜜\",\n" +
                "            \"刚购买了善存维c片\",\n" +
                "            \"刚购买了免洗凝胶\",\n" +
                "            \"刚购买了大麦养生茶\",\n" +
                "            \"刚购买了N95口罩\",\n" +
                "            \"刚购买了薄荷21天代餐\"\n" +
                "        ],\n" +
                "        \"doctorName\":[\n" +
                "            \"张明林\",\n" +
                "            \"邹余\",\n" +
                "            \"高相峰\",\n" +
                "            \"朱冰花\",\n" +
                "            \"黄行\",\n" +
                "            \"沈益瑶\",\n" +
                "            \"林万盛\",\n" +
                "            \"赵峰\",\n" +
                "            \"朱明贵\",\n" +
                "            \"许彬\",\n" +
                "            \"苗珣\",\n" +
                "            \"计相坤\",\n" +
                "            \"李丽婷\",\n" +
                "            \"郭凯琳\",\n" +
                "            \"张帆\",\n" +
                "            \"任明\",\n" +
                "            \"乔忠祥\",\n" +
                "            \"王莉\",\n" +
                "            \"王屹\",\n" +
                "            \"刘江山\",\n" +
                "            \"李胜男\",\n" +
                "            \"汪微\",\n" +
                "            \"庞金宝\",\n" +
                "            \"范鹏\",\n" +
                "            \"王艳伟\",\n" +
                "            \"吴柏钊\",\n" +
                "            \"陶聪\",\n" +
                "            \"马双亮\"\n" +
                "        ]\n" +
                "    }\n" +
                "}";
        DynamicInformationConfigV3DTO pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<DynamicInformationConfigV3DTO>() {});
        return pageComponentDTO;
    }




    public Map<String, String> getPhysicalPurchaseInformationUserInfoByPinsV2(){
        String aa = "{\"jd_SookOYmpTlMS\":\"jd_SookOYmpTlMS\",\"u_539ffb122e42d\":\"jd_0006441\",\"wdSrFneJTAEKSg\":\"李仙女不会上天\",\"jd_gyUihABbyvXc\":\"jd_gyUihABbyvXc\",\"jd_unlpWojNKpzs\":\"jd_unlpWojNKpzs\",\"238703274-245235\":\"360BUY5\",\"nannanls\":\"nannanls\",\"804197416_m\":\"804197416_m\",\"jd_CrrydHnikqyh\":\"jd_CrrydHnikqyh\",\"jd_KsfmSTzfuVdy\":\"凤_b633\"}";
        Map<String, String> pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<Map<String, String>>() {});
        return pageComponentDTO;
    }

    public  List<CriticalDiagInfo> getDoctorDiagList(){
        String aa = "[{\"diagId\":22094223174710,\"diagType\":10000,\"orderTime\":1677222076000,\"userPin\":\"jd_50deb4f605d9d\"},{\"diagId\":22094222720681,\"diagType\":10000,\"orderTime\":1677213897000,\"userPin\":\"jd_vVcDvcOUtWdY\"},{\"diagId\":22094222564154,\"diagType\":10000,\"orderTime\":1677213790000,\"userPin\":\"jd_54a7dd301602a\"},{\"diagId\":2209410144122049,\"diagType\":10000,\"orderTime\":1677213538000,\"userPin\":\"jd_664ec2fccbaee\"},{\"diagId\":2209410144355795,\"diagType\":10000,\"orderTime\":1677213425000,\"userPin\":\"孩子他妈43\"},{\"diagId\":22094222461975,\"diagType\":10000,\"orderTime\":1677211904000,\"userPin\":\"retimetal\"},{\"diagId\":2209410142742275,\"diagType\":10000,\"orderTime\":1677210437000,\"userPin\":\"jd_7abd7c78062e3\"},{\"diagId\":2209410141590115,\"diagType\":10000,\"orderTime\":1677208423000,\"userPin\":\"jd_TprKltSeIsIu\"},{\"diagId\":2209410141521759,\"diagType\":10000,\"orderTime\":1677208310000,\"userPin\":\"shl8023521\"},{\"diagId\":22094222180021,\"diagType\":10000,\"orderTime\":1677207201000,\"userPin\":\"zhaofengyu\"},{\"diagId\":22094221977850,\"diagType\":10000,\"orderTime\":1677206585000,\"userPin\":\"windbooklee\"},{\"diagId\":22094222019608,\"diagType\":10000,\"orderTime\":1677206302000,\"userPin\":\"jd_5749c3d9a6d1f\"},{\"diagId\":2209410140235492,\"diagType\":10000,\"orderTime\":1677206137000,\"userPin\":\"啰啰与嗦嗦\"},{\"diagId\":2209410139769177,\"diagType\":10000,\"orderTime\":1677206002000,\"userPin\":\"jd_4371b564e23cf\"},{\"diagId\":22094221926012,\"diagType\":10000,\"orderTime\":1677205271000,\"userPin\":\"jd_TuISpXrAJdxO\"},{\"diagId\":22094221886044,\"diagType\":10000,\"orderTime\":1677204884000,\"userPin\":\"jd_6633a276da541\"},{\"diagId\":22094221882460,\"diagType\":10000,\"orderTime\":1677204843000,\"userPin\":\"everychenn\"},{\"diagId\":22094221671471,\"diagType\":10000,\"orderTime\":1677203050000,\"userPin\":\"jd_59e3d147e2080\"},{\"diagId\":2209410134821507,\"diagType\":10000,\"orderTime\":1677197011000,\"userPin\":\"jd_4466d720b26a6\"},{\"diagId\":2209410131886337,\"diagType\":10000,\"orderTime\":1677181946000,\"userPin\":\"jd_5ac83eb3455d3\"}]";
        List<CriticalDiagInfo> last30GoodEvaluation = JsonUtil.parseObject(aa, new TypeReference<List<CriticalDiagInfo>>() {});
        return last30GoodEvaluation;
    }

    public Map<String, String> getRecentDiagInfoInformationUserInfoByPinsV2(){
        String aa = "{\"retimetal\":\"retimetal\",\"shl8023521\":\"shl8023521\",\"everychenn\":\"everychen\",\"jd_4371b564e23cf\":\"Mercury_cool\",\"jd_6633a276da541\":\"jd_176333com\",\"jd_5ac83eb3455d3\":\"jd_5ac83eb3455d3\",\"jd_5749c3d9a6d1f\":\"Sophie_Pig\",\"jd_TuISpXrAJdxO\":\"jd_TuISpXrAJdxO\",\"孩子他妈43\":\"孩子他妈43Oim\",\"啰啰与嗦嗦\":\"啰啰与嗦嗦\",\"jd_664ec2fccbaee\":\"樱空释690\",\"jd_TprKltSeIsIu\":\"jd_TprKltSeIsIu\",\"jd_50deb4f605d9d\":\"吴昊仔\",\"jd_54a7dd301602a\":\"jd_132882iny\",\"zhaofengyu\":\"赵逢雨\",\"jd_4466d720b26a6\":\"jd_4466d720b26a6\",\"jd_59e3d147e2080\":\"不约儿童的小鹏子\",\"jd_7abd7c78062e3\":\"jd_lmc1992\",\"windbooklee\":\"子宸他爸爸\",\"jd_vVcDvcOUtWdY\":\"jd_vVcDvcOUtWdY\"}";
        Map<String, String> pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<Map<String, String>>() {});
        return pageComponentDTO;
    }

    public  ArrayList<DiagIngInfo> queryDiagIngNew(){
        String aa = "[{\"serviceType\":1,\"userPin\":\"jd_XJEJsxvxapRu\"},{\"serviceType\":4,\"userPin\":\"jd_50996da6bb373\"},{\"serviceType\":1,\"userPin\":\"JRSD_GTQhb5021\"},{\"serviceType\":1,\"userPin\":\"TokyoBeijing\"},{\"serviceType\":1,\"userPin\":\"toukuyu\"},{\"serviceType\":1,\"userPin\":\"jd_KcjnqkIcTICL\"},{\"serviceType\":1,\"userPin\":\"lin13840985965\"},{\"serviceType\":1,\"userPin\":\"jd_4d280fe59a0f0\"},{\"serviceType\":1,\"userPin\":\"15848607019\"},{\"serviceType\":1,\"userPin\":\"jd_OUyVvSQBoZoR\"},{\"serviceType\":1,\"userPin\":\"13023239998_p\"},{\"serviceType\":1,\"userPin\":\"jd_4232785b4161b\"}]";
        ArrayList<DiagIngInfo> diagIngInfos = JsonUtil.parseObject(aa, new TypeReference<ArrayList<DiagIngInfo>>() {});
        return diagIngInfos;
    }

    public Map<String, String> getHealthServiceInformationUserInfoByPinsV2(){
        String aa = "{\"15848607019\":\"martins2012\",\"jd_4232785b4161b\":\"jd_4232785b4161b\",\"jd_XJEJsxvxapRu\":\"yu929731630\",\"jd_KcjnqkIcTICL\":\"jd_KcjnqkIcTICL\",\"TokyoBeijing\":\"TokyoBeijing\",\"jd_4d280fe59a0f0\":\"jd_4d280fe59a0f0\",\"jd_50996da6bb373\":\"jd_157549mts\",\"JRSD_GTQhb5021\":\"JRSD_GTQhb5021\",\"jd_OUyVvSQBoZoR\":\"Lucas881\",\"lin13840985965\":\"lin138*****965\",\"13023239998_p\":\"懵豚\",\"toukuyu\":\"toukuyu\"}";
        Map<String, String> pageComponentDTO = JsonUtil.parseObject(aa, new TypeReference<Map<String, String>>() {});
        return pageComponentDTO;
    }

}
