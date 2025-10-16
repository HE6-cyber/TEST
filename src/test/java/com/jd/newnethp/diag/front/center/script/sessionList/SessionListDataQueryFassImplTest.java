package com.jd.newnethp.diag.front.center.script.sessionList;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.fastjson.JSON;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.BusinessLineEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListConstants;
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListDuccConstants;
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListUmpKeyConstants;
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionInfoDTO;
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionListRequestParam;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO;
import com.jd.newnethp.in.diag.export.im.dto.CurrentParamLimitDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.order.purchase.config.domain.RequestParam;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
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
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 会话列表数据查询
 * @author chenweixu3
 * @date 2023/5/11 5:50 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({ MockUtil.class})
@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
public class SessionListDataQueryFassImplTest extends SingletonScript {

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
        Map<String, Object> param = new HashMap<>();
        param.put("context", context);
        param.put("beanConfig", beanConfig);
        final Binding binding = new Binding(param);
        run(binding);
        System.out.println(JsonUtil.toJSONString(context.getProcessResultData().get("SessionListDataQueryFassImpl")));
    }

    private final Logger log = LoggerFactory.getLogger(getClass());
    /**
     * 查询会员信息会员类型集合
     */
    private static final List<Integer> ALLOWED_MEMBER_TYPES = new ArrayList<>();
    /**
     * 查询会员信息额外参数
     */
    private static final Map<String, Object> QUERY_EXTEND_PARAM = new HashMap<>();

    static {
        ALLOWED_MEMBER_TYPES.add(2);
        ALLOWED_MEMBER_TYPES.add(4);
        QUERY_EXTEND_PARAM.put("createdTime", "desc");
    }

    @Mock
    private DuccUtil duccUtil;
    @Mock
    private MemberInfoExportRpc memberInfoExportRpc;
    @Mock
    private ImDiagQueryExportRpc imDiagQueryExportRpc;
    @Mock
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Mock
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, SessionListDuccConstants.TENANT_TYPE_MAPPING_KEY, "")).thenReturn(getTENANT_TYPE_MAPPING_KEY());
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, SessionListDuccConstants.TENANT_TYPE_MAPPING, "")).thenReturn(getTENANT_TYPE_MAPPING());
        PowerMockito.when(memberInfoExportRpc.queryMultiDimensionByCondition(Mockito.any())).thenReturn(queryMultiDimensionByCondition());
        PowerMockito.when(patientInfoQueryExportServiceRpc.queryPatientInfoList(Mockito.anyString())).thenReturn(queryPatientInfoList());
        PowerMockito.when(imDiagQueryExportRpc.queryCurrentSessionList(Mockito.any())).thenReturn(queryCurrentSessionList());
        PowerMockito.when(imDiagQueryExportRpc.queryCurrentSessionList(Mockito.any())).thenReturn(queryCurrentSessionList());
        PowerMockito.when(diagInfoQueryExportRpc.queryNethpDiagInfoList(Mockito.any())).thenReturn(queryNethpDiagInfoListA());
        CallerInfo callerInfo = UmpUtil.getInstance().start("ListDataQuerier.sessionList.SessionListDataQueryFassImpl");
        try {
            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            log.debug("SessionListDataQueryFassImpl#ListDataQuery -> beanConfig={}, context={}", JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
            SessionListRequestParam requestParam = (SessionListRequestParam) context.getContextParam().get("requestParam");
            // 查询私人医生会话列表
            List<SessionInfoDTO> vipSessionList = queryPrivateDoctorSessionList(requestParam);
            log.debug("SessionListDataQueryFassImpl#ListDataQuery -> vipSessionList={}", JsonUtil.toJSONString(vipSessionList));
            // 查询会话列表
            List<SessionInfoDTO> sessionList = querySessionList(requestParam, vipSessionList);
            log.debug("SessionListDataQueryFassImpl#ListDataQuery -> sessionList={}", JsonUtil.toJSONString(sessionList));
            // 合并结果将查询结果转换后放入上下文
            List<SessionInfoDTO> resultData = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(vipSessionList)) {
                resultData.addAll(vipSessionList);
            }
            if (CollectionUtil.isNotEmpty(sessionList)) {
                resultData.addAll(sessionList);
            }
            putProcessResultData(context, beanConfig.getBeanName(), resultData);
            log.debug("SessionListDataQueryFassImpl#ListDataQuery -> resultData={}", JsonUtil.toJSONString(resultData));
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            throw t;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    private String getTENANT_TYPE_MAPPING_KEY() {
        return "{\n" +
                "  \"JD8888\": {\n" +
                "    \"venderId\": 8888,\n" +
                "    \"name\": \"京东自营\"\n" +
                "  },\n" +
                "  \"POP10213162\": {\n" +
                "    \"venderId\": 10213162,\n" +
                "    \"name\": \"南开\"\n" +
                "  },\n" +
                "  \"JD1111\": {\n" +
                "    \"venderId\": 8888,\n" +
                "    \"name\": \"人民日报\"\n" +
                "  },\n" +
                "  \"JD1112\": {\n" +
                "    \"venderId\": 8888,\n" +
                "    \"name\": \"泰康保险\"\n" +
                "  },\n" +
                "  \"JD1000\": {\n" +
                "    \"venderId\": 1000354767,\n" +
                "    \"name\": \"银发通·阿尔兹海默病关爱中心\"\n" +
                "  },\n" +
                "  \"JD1113\": {\n" +
                "    \"venderId\": 8888,\n" +
                "    \"name\": \"泰康保险\"\n" +
                "  },\n" +
                "  \"PET1000\": {\n" +
                "    \"venderId\": 1000376962,\n" +
                "    \"name\": \"宠物医院\"\n" +
                "  },\n" +
                "  \"JD10333666\": {\n" +
                "    \"venderId\": 10333666,\n" +
                "    \"name\": \"预发公私域打通\"\n" +
                "  },\n" +
                "  \"JD11801266\": {\n" +
                "    \"venderId\": 11801266,\n" +
                "    \"name\": \"莲藕健康\"\n" +
                "  },\n" +
                "  \"JD11801265\": {\n" +
                "    \"venderId\": 11801265,\n" +
                "    \"name\": \"桃子健康\"\n" +
                "  },\n" +
                "  \"JD11801465\": {\n" +
                "    \"venderId\": 11801465,\n" +
                "    \"name\": \"广二院\"\n" +
                "  },\n" +
                "  \"JD11734513\": {\n" +
                "    \"venderId\": 11734513,\n" +
                "    \"name\": \"鼎康慈桦\"\n" +
                "  }\n" +
                "}";
    }

    private String getTENANT_TYPE_MAPPING() {
        return "{\n" +
                "  \"JD8888\": \"JD8888,JD10333666,JD11801266,JD11801265,JD11801465,JD11734513\"\n" +
                "}";
    }

    private List<MemberInfoDTO> queryMultiDimensionByCondition() {
        String s = "[\n" +
                "        {\n" +
                "            \"businessField\":\"{\\\"businessScene\\\":496,\\\"doctorServiceSkuId\\\":100052762746,\\\"orderId\\\":271508524436,\\\"servicePackageConfigId\\\":138542642626561,\\\"servicePackageId\\\":138777895370753}\",\n" +
                "            \"createdTime\":1684739429000,\n" +
                "            \"diagId\":2218113559688125,\n" +
                "            \"doctorId\":311412132771,\n" +
                "            \"doctorPin\":\"小鱼_zouy\",\n" +
                "            \"index\":1,\n" +
                "            \"memberEndTime\":1687363200000,\n" +
                "            \"memberStartTime\":1684739429000,\n" +
                "            \"memberType\":4,\n" +
                "            \"modifyTime\":1684739429000,\n" +
                "            \"offset\":0,\n" +
                "            \"page\":1,\n" +
                "            \"pageSize\":10,\n" +
                "            \"patientId\":12695162761937,\n" +
                "            \"patientPin\":\"hyxinren211\",\n" +
                "            \"startRow\":0,\n" +
                "            \"status\":1\n" +
                "        }\n" +
                "    ]";
        return JsonUtil.parseObject(s, new TypeReference<List<MemberInfoDTO>>(){});
    }

    private List<PatientBaseInfoDTO> queryPatientInfoList() {
        String s = "[{\"age\":\"29岁\",\"birthday\":\"1993-06-15\",\"channel\":3,\"created\":1684489925000,\"id\":26990834,\"patientId\":12695162761937,\"patientName\":\"测试邹余\",\"patientNameMask\":\"*试邹余\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TKAqckKqvwRw7eAR3f66SHoj4oq4=\",\"phoneMask\":\"185****5305\",\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":1,\"verifyType\":0},{\"age\":\"33岁\",\"birthday\":\"1989-12-06\",\"channel\":3,\"created\":1684135518000,\"id\":26909595,\"patientId\":12691162418337,\"patientName\":\"何星\",\"patientNameMask\":\"*星\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TUSbe6+YhpBKzeTIH2Tlv19rULj4=\",\"phoneMask\":\"185****5305\",\"sex\":1,\"userPin\":\"hyxinren211\",\"verifyStatus\":3,\"verifyType\":1},{\"age\":\"32岁\",\"birthday\":\"1991-01-01\",\"channel\":3,\"created\":1684223430000,\"id\":26930482,\"patientId\":12692162521198,\"patientName\":\"测试啊\",\"patientNameMask\":\"*试啊\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TL8drYcex0zTTXESy+ppeYYNks+g=\",\"phoneMask\":\"185****5305\",\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":1,\"verifyType\":0},{\"age\":\"2个月13天\",\"birthday\":\"2023-03-10\",\"channel\":3,\"created\":1683726920000,\"id\":26821067,\"patientId\":12686161897572,\"patientName\":\"测试测试\",\"patientNameMask\":\"*试测试\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TNmPCJbMP1QnNJE89inIE4wUHcrY=\",\"phoneMask\":\"185****5305\",\"relation\":4,\"relationDetail\":0,\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":1,\"verifyType\":0},{\"age\":\"33岁\",\"birthday\":\"1989-12-06\",\"channel\":3,\"created\":1683369680000,\"id\":26739274,\"patientId\":12682161745523,\"patientName\":\"何星\",\"patientNameMask\":\"*星\",\"phone\":\"131****3728\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TN65qiDirFOvOriJPNzDIHb0Bq1c=\",\"phoneMask\":\"131****3728\",\"sex\":1,\"userPin\":\"hyxinren211\",\"verifyStatus\":3,\"verifyType\":1},{\"age\":\"11岁\",\"birthday\":\"2012-03-28\",\"channel\":3,\"created\":1679314393000,\"id\":25717938,\"patientId\":12635157159767,\"patientName\":\"邱晨曦\",\"patientNameMask\":\"*晨曦\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TnkLYHJa82H6lGcnhdRDpZ7KrGTo=\",\"phoneMask\":\"185****5305\",\"relation\":5,\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":3,\"verifyType\":1},{\"age\":\"33岁\",\"birthday\":\"1990-01-01\",\"channel\":16,\"created\":1681167676000,\"id\":26253298,\"patientId\":12657159801849,\"patientName\":\"测试\",\"patientNameMask\":\"*试\",\"phone\":\"132****5353\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TQvzYIbTsd4E8N055P9R9orNPuQI=\",\"phoneMask\":\"132****5353\",\"relation\":5,\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":1,\"verifyType\":0},{\"age\":\"52岁\",\"birthday\":\"1970-05-25\",\"channel\":3,\"created\":1656468309000,\"id\":16524927,\"patientId\":12371120516428,\"patientName\":\"我是邹余\",\"patientNameMask\":\"*是邹余\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TtpXEXMTCfv7asZ2adi3W4HtwsJg=\",\"phoneMask\":\"185****5305\",\"relation\":4,\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":2,\"verifyType\":1},{\"age\":\"2岁7个月\",\"birthday\":\"2020-10-08\",\"channel\":3,\"created\":1679366383000,\"id\":25732012,\"patientId\":12636157159481,\"patientName\":\"王科润\",\"patientNameMask\":\"*科润\",\"phone\":\"136****6666\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TnuPN4qDZdUVnfOlIw1karWH7gB8=\",\"phoneMask\":\"136****6666\",\"relation\":4,\"sex\":1,\"userPin\":\"hyxinren211\",\"verifyStatus\":3,\"verifyType\":1},{\"age\":\"19岁\",\"birthday\":\"2004-05-01\",\"channel\":3,\"created\":1676947205000,\"id\":24756404,\"patientId\":12608152875651,\"patientName\":\"胡晓佳\",\"patientNameMask\":\"*晓佳\",\"phone\":\"132****2222\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TY/eJ16aBT0PnWEiTn3fFJh3t03Y=\",\"phoneMask\":\"132****2222\",\"relation\":4,\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":3,\"verifyType\":1},{\"age\":\"5岁\",\"birthday\":\"2017-07-01\",\"channel\":1,\"created\":1677844734000,\"height\":\"\",\"id\":25102042,\"patientId\":12618155210062,\"patientName\":\"六岁以下\",\"patientNameMask\":\"*岁以下\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TIqzGD8nkCRbZWdTIPmqX5hUGfzY=\",\"phoneMask\":\"185****5305\",\"relation\":2,\"sex\":1,\"userPin\":\"hyxinren211\",\"verifyStatus\":1,\"verifyType\":0,\"weight\":\"\"},{\"age\":\"16岁\",\"birthday\":\"2007-04-13\",\"channel\":1,\"created\":1644229547000,\"id\":14019621,\"patientId\":12229101521939,\"patientName\":\"董明森\",\"patientNameMask\":\"*明森\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TBB7jzb98MPi68+pqXElpCcSDw+w=\",\"phoneMask\":\"185****5305\",\"relation\":4,\"sex\":1,\"userPin\":\"hyxinren211\",\"verifyStatus\":3,\"verifyType\":1},{\"age\":\"25岁\",\"birthday\":\"1997-11-25\",\"channel\":3,\"created\":1676432203000,\"id\":24628522,\"patientId\":12602152875625,\"patientName\":\"李鑫\",\"patientNameMask\":\"*鑫\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TDR7F3+9lAD8s4U84bO/5n6+2Slc=\",\"phoneMask\":\"185****5305\",\"relation\":4,\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":3,\"verifyType\":1},{\"age\":\"31岁\",\"birthday\":\"1991-10-21\",\"channel\":3,\"created\":1657248461000,\"id\":16667727,\"patientId\":58183626264577,\"patientName\":\"付玮祎\",\"patientNameMask\":\"*玮祎\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9T26mTENRv59IzmMbAc4SIOr5D2Fk=\",\"phoneMask\":\"185****5305\",\"relation\":5,\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":3,\"verifyType\":1},{\"age\":\"33岁\",\"birthday\":\"1990-01-01\",\"channel\":3,\"created\":1667479561000,\"id\":18690274,\"patientId\":63547669758977,\"patientName\":\"测试验证六\",\"patientNameMask\":\"*试验证六\",\"phone\":\"134****4444\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TOI/BR6YBl81bGnYclxOGMlrc1iQ=\",\"phoneMask\":\"134****4444\",\"relation\":4,\"sex\":1,\"userPin\":\"hyxinren211\",\"verifyStatus\":1,\"verifyType\":0},{\"age\":\"31岁\",\"birthday\":\"1992-1-1\",\"channel\":3,\"created\":1660701159000,\"id\":17294931,\"patientId\":12420124058136,\"patientName\":\"线上回归测试二\",\"patientNameMask\":\"*上回归测试二\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9T+56KwWcOi1USe7XTvFs160OK5wY=\",\"phoneMask\":\"185****5305\",\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":1,\"verifyType\":0},{\"age\":\"31岁\",\"birthday\":\"1992-01-01\",\"channel\":1,\"created\":1656579629000,\"height\":\"\",\"id\":16548705,\"patientId\":12372121071373,\"patientName\":\"测试验证呢\",\"patientNameMask\":\"*试验证呢\",\"phone\":\"185****5305\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TunyUxKAibTWwAGZ17zPrbnSr1CA=\",\"phoneMask\":\"185****5305\",\"relation\":4,\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":1,\"verifyType\":0,\"weight\":\"\"},{\"age\":\"37岁\",\"birthday\":\"1986-04-26\",\"channel\":1,\"created\":1652320792000,\"id\":15709809,\"patientId\":55600108537857,\"patientName\":\"冯红云\",\"patientNameMask\":\"*红云\",\"phone\":\"132****2222\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TFa21mTXFQCcXACI2Xi0HrkLrwQI=\",\"phoneMask\":\"132****2222\",\"relation\":5,\"sex\":2,\"userPin\":\"hyxinren211\",\"verifyStatus\":2,\"verifyType\":1}]";
        return JsonUtil.parseObject(s, new TypeReference<List<PatientBaseInfoDTO>>(){});
    }

    private List<CurrentContentDTO> queryCurrentSessionList() {
        String s = "[{\"beneficialId\":138777895371137,\"businessScene\":497,\"currentContent\":\"图文问诊\",\"currentTime\":1684741772984,\"department\":\"精神科\",\"diagDeadLine\":1687363200000,\"diagId\":2218113560860864,\"diagType\":10000,\"doctorName\":\"测试zouyu11-12345678\",\"doctorPortrait\":\"jfs/t1/93264/8/34033/36410/63969b4cE16dc82ff/465e8d0f0ed55692.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"小鱼_zouy\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hasAtToReply\":false,\"hospital\":\"测试互联网医院0222\",\"jdhLabelName\":\"京东医生\",\"mid\":296072601,\"packageName\":\"私人医生\",\"patientName\":\"测试邹余\",\"patientSex\":2,\"pid\":\"12695162761937\",\"prefix\":\"我\",\"relationId\":51401731118937,\"sid\":\"1060003998791\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":70,\"currentContent\":\"服务已开始\",\"currentTime\":1684741251793,\"department\":\"中医内科\",\"diagId\":2218113560031448,\"diagType\":10008,\"doctorName\":\"测试wanglixin29-3\",\"doctorPortrait\":\"jfs/t1/93330/5/34242/61157/64674fd3Fa35a7286/cd9d707239fc8365.jpg\",\"doctorTitle\":\"三级心理咨询师\",\"dpin\":\"jd_fgikunsrfwwg\",\"firstUnRead\":1684741251793,\"firstUnReply\":1684741251793,\"firstUnreadMid\":296235025,\"hasAtToReply\":false,\"hospital\":\"首都医科大学附属北京同仁医院亦庄分院\",\"jdhLabelName\":\"健康咨询\",\"mid\":296235025,\"patientName\":\"测试邹余\",\"patientSex\":2,\"pid\":\"12695162761937\",\"prefix\":\"系统消息\",\"relationId\":51403730731376,\"sid\":\"1060004004673\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":496,\"currentContent\":\"服务已取消\",\"currentTime\":1684741150667,\"department\":\"呼吸内科\",\"diagId\":2218113559688213,\"diagType\":10030,\"doctorName\":\"测试wanglixin29-2\",\"doctorPortrait\":\"jfs/t1/180188/16/11741/62226/60dad270Ede9805a0/c22010113d879903.jpg\",\"doctorTitle\":\"三级心理咨询师\",\"dpin\":\"jd_ubcdlijgaeal\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"首都医科大学附属北京同仁医院\",\"jdhLabelName\":\"健康咨询\",\"mid\":296235408,\"patientName\":\"测试邹余\",\"patientSex\":2,\"pid\":\"12695162761937\",\"prefix\":\"系统消息\",\"relationId\":51403731090129,\"sid\":\"dyf2-a85dac8b53157ba3445a3401c3e7a81c\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":496,\"currentContent\":\"处方审核通过，您可一键预约药品，用药期间如有不适请及时线下就诊\",\"currentTime\":1684739942010,\"department\":\"精神科\",\"diagId\":2218113559688125,\"diagType\":10030,\"doctorName\":\"测试zouyu11-12345678\",\"doctorPortrait\":\"jfs/t1/93264/8/34033/36410/63969b4cE16dc82ff/465e8d0f0ed55692.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"小鱼_zouy\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"测试互联网医院0222\",\"jdhLabelName\":\"京东医生\",\"mid\":296232709,\"patientName\":\"测试邹余\",\"patientSex\":2,\"pid\":\"12695162761937\",\"prefix\":\"系统消息\",\"relationId\":51403731051375,\"sid\":\"dyf2-8f425529a4f240443c35b0bf10094c84\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":203,\"currentContent\":\"明年\",\"currentTime\":1684463274804,\"department\":\"精神科\",\"diagId\":80444706119618,\"diagType\":10004,\"doctorName\":\"测试zouyu11-12345678\",\"doctorPortrait\":\"jfs/t1/93264/8/34033/36410/63969b4cE16dc82ff/465e8d0f0ed55692.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"小鱼_zouy\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"测试互联网医院0222\",\"jdhLabelName\":\"京东医生\",\"mid\":295634860,\"patientAgeString\":\"33岁\",\"patientName\":\"何星\",\"patientSex\":1,\"pid\":\"12691162418337\",\"prefix\":\"测试zouyu11-12345678\",\"relationId\":51396726037628,\"sid\":\"dyf2-1c21e92cfb30189aa794a0b6e191e322\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":67,\"currentContent\":\"您有新消息\",\"currentTime\":1684684906285,\"department\":\"性病科\",\"diagId\":21666778948771,\"diagType\":10000,\"doctorName\":\"测试liuzhanhui123456\",\"doctorPortrait\":\"jfs/t1/149405/7/29400/101375/632196ceEcb1b295f/5f7854a7ec6c137b.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"丹小依\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"首都医科大学附属北京同仁医院\",\"mid\":251754527,\"patientName\":\"邹一\",\"patientSex\":1,\"pid\":\"1211887599894\",\"prefix\":\"测试liuzhanhui123456\",\"relationId\":50888242265622,\"sid\":\"dyf2-4324d721da6d3a422242967d2ca81dcc\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":68,\"currentContent\":\"服务已结束，后续如您有任何病情变化或不适，请及时上线咨询或线下医院就诊。\",\"currentTime\":1684671605157,\"department\":\"心血管内科\",\"diagId\":22179712279770,\"diagType\":30000,\"doctorName\":\"测试芝芝\",\"doctorPortrait\":\"jfs/t1/138778/15/27736/77226/62cfc9a3E11a78a5a/f3f5559ad7483f66.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"jd_scntsljjdqky\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"北京妇产医院\",\"jdhLabelName\":\"京东医生\",\"mid\":296067954,\"patientName\":\"测试邹余\",\"patientSex\":2,\"pid\":\"12695162761937\",\"prefix\":\"系统消息\",\"relationId\":51401730731232,\"sid\":\"dyf2-04b7b2b31aa3852255bd54a7722ce7c4\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":496,\"currentContent\":\"用药提醒\",\"currentTime\":1684589331304,\"department\":\"心血管内科\",\"diagId\":2217813462633917,\"diagType\":10030,\"doctorName\":\"测试liuyangzhi6\",\"doctorPortrait\":\"jfs/t1/165508/4/25788/137934/62c2a520E2806965a/3362e17e75475db9.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"13522505057_p\",\"firstUnRead\":1684589331304,\"firstUnReply\":1684589331304,\"firstUnreadMid\":295990604,\"hospital\":\"中国医学科学院北京协和医院\",\"jdhLabelName\":\"京东医生\",\"mid\":295990604,\"patientName\":\"测试邹余\",\"patientSex\":2,\"pid\":\"12695162761937\",\"prefix\":\"医生\",\"relationId\":51400728739076,\"sid\":\"dyf2-6dbba849a80a6cf11725618e0204e3e0\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":127,\"currentContent\":\"请详细描述您的问题，您共有5次提问机会\",\"currentTime\":1684575066840,\"department\":\"心血管内科\",\"diagId\":2217913494595536,\"diagType\":10000,\"doctorName\":\"测试芝芝\",\"doctorPortrait\":\"jfs/t1/138778/15/27736/77226/62cfc9a3E11a78a5a/f3f5559ad7483f66.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"jd_scntsljjdqky\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"北京妇产医院\",\"jdhLabelName\":\"京东医生\",\"mid\":296069417,\"patientName\":\"何星\",\"patientSex\":1,\"pid\":\"12682161745523\",\"prefix\":\"系统消息\",\"relationId\":51401731044421,\"sid\":\"dyf2-0182c9fa347f255f8cb7085303910675\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":67,\"currentContent\":\"随访计划卡片\",\"currentTime\":1684548986739,\"diagId\":22072126972566,\"diagType\":10000,\"dpin\":\"小鱼_zouy\",\"firstUnRead\":1684548986739,\"firstUnReply\":1684548986739,\"firstUnreadMid\":296043387,\"jdhLabelName\":\"京东医生\",\"mid\":296043387,\"patientName\":\"测试验证六\",\"patientSex\":1,\"pid\":\"63547669758977\",\"prefix\":\"系统消息\",\"relationId\":51207480247693,\"sid\":\"1060001196475\",\"sidStyle\":10,\"unReadNum\":1,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":70,\"currentContent\":\"有罪猪猪最桌子\",\"currentTime\":1684496471016,\"department\":\"心血管内科\",\"diagId\":22178707796133,\"diagType\":10008,\"doctorName\":\"测试liuyangzhi6\",\"doctorPortrait\":\"jfs/t1/165508/4/25788/137934/62c2a520E2806965a/3362e17e75475db9.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"13522505057_p\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"中国医学科学院北京协和医院\",\"jdhLabelName\":\"京东医生\",\"mid\":295988311,\"patientAgeString\":\"33岁\",\"patientName\":\"何星\",\"patientSex\":1,\"pid\":\"12691162418337\",\"prefix\":\"我\",\"relationId\":51400728919446,\"sid\":\"dyf2-0b355b3b44184ffc0b08e2ac2f7bc378\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":496,\"currentContent\":\"服务已结束，后续如您有任何病情变化或不适，请及时上线咨询或线下医院就诊。\",\"currentTime\":1684495490772,\"department\":\"中医男科\",\"diagId\":2217813463584115,\"diagType\":10030,\"doctorName\":\"测试敬博\",\"doctorPortrait\":\"jfs/t1/117287/21/36220/64726/6454cf37F95385b98/47c1505922e52314.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"jd_75c849d58db2d\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"北京医院\",\"jdhLabelName\":\"京东医生\",\"mid\":295984387,\"patientName\":\"测试邹余\",\"patientSex\":2,\"pid\":\"12695162761937\",\"prefix\":\"系统消息\",\"relationId\":51400728797486,\"sid\":\"dyf2-89748c584362e8c82be51dafc4e070b3\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":215,\"currentContent\":\"处方被驳回，已通知医生重新开方\",\"currentTime\":1684463553721,\"department\":\"中医内科\",\"diagId\":2214712367334397,\"diagType\":10004,\"doctorName\":\"测试chengang69\",\"doctorPortrait\":\"jfs/t1/191686/12/6005/40306/60b5d342E0bb774d3/4ddaebc17a5ca9ef.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"764276959_m\",\"firstUnRead\":1684463553721,\"firstUnReply\":1684463553721,\"firstUnreadMid\":293212092,\"hospital\":\"北京积水潭医院\",\"jdhLabelName\":\"京东医生\",\"mid\":293212092,\"patientName\":\"何星\",\"patientSex\":1,\"pid\":\"12610154070901\",\"prefix\":\"系统消息\",\"relationId\":51368688942327,\"sid\":\"dyf2-763b1ccaba3909a55454fa6d98f7ebc9\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":68,\"currentContent\":\"服务已结束，后续如您有任何病情变化或不适，请及时上线咨询或线下医院就诊。\",\"currentTime\":1684431855176,\"department\":\"中医内科\",\"diagId\":2217813440987068,\"diagType\":30000,\"doctorName\":\"测试zouyu11-1\",\"doctorPortrait\":\"jfs/t1/217578/18/27431/96642/642c1557Fb2411dff/2439b924ad39e320.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"jd_shmjfwywlhpc\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"其他医院\",\"jdhLabelName\":\"京东医生\",\"mid\":295630153,\"patientName\":\"何星\",\"patientSex\":1,\"pid\":\"12691162418337\",\"prefix\":\"系统消息\",\"relationId\":51396726121201,\"sid\":\"dyf2-7901e67a9b837976ae2f4cd920fc7d6d\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":68,\"currentContent\":\"ki\",\"currentTime\":1684325169285,\"department\":\"中医内科\",\"diagId\":2217613389064791,\"diagType\":30000,\"doctorName\":\"测试zouyu11-1\",\"doctorPortrait\":\"jfs/t1/217578/18/27431/96642/642c1557Fb2411dff/2439b924ad39e320.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"jd_shmjfwywlhpc\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hospital\":\"其他医院\",\"jdhLabelName\":\"京东医生\",\"mid\":295740205,\"patientAgeString\":\"32岁\",\"patientName\":\"测试啊\",\"patientSex\":2,\"pid\":\"12692162521198\",\"prefix\":\"测试zouyu11-1\",\"relationId\":51397727490814,\"sid\":\"dyf2-da8a7b259fde0ee72d9dba67cdd515ab\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":318,\"currentContent\":\"随访计划卡片\",\"currentTime\":1684308767522,\"diagId\":220528941604353,\"diagType\":10000,\"dpin\":\"小鱼_zouy\",\"firstUnRead\":1684308767522,\"firstUnReply\":1684308767522,\"firstUnreadMid\":295221183,\"hasAtToReply\":false,\"jdhLabelName\":\"健康咨询\",\"mid\":295221183,\"patientName\":\"冯红云\",\"patientSex\":2,\"pid\":\"55600108537857\",\"prefix\":\"系统消息\",\"relationId\":51242514543709,\"sid\":\"1060001592283\",\"sidStyle\":10,\"unReadNum\":1,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":68,\"currentContent\":\"服务已结束，后续如您有任何病情变化或不适，请及时上线咨询或线下医院就诊。\",\"currentTime\":1684304744363,\"department\":\"中医内科\",\"diagId\":2217613380478596,\"diagType\":30000,\"doctorName\":\"测试汪小豆\",\"doctorPortrait\":\"jfs/t1/210922/18/29205/103908/639855c2E6b45485f/ef87118e3fd69a6d.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"jd_52dd80452fb95\",\"firstUnRead\":1684304744363,\"firstUnReply\":1684304744363,\"firstUnreadMid\":295788498,\"hasAtToReply\":false,\"hospital\":\"北京医院\",\"jdhLabelName\":\"京东医生\",\"mid\":295788498,\"patientName\":\"测试啊\",\"patientSex\":2,\"pid\":\"12692162521198\",\"prefix\":\"系统消息\",\"relationId\":51398727854020,\"sid\":\"1060003987051\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":68,\"currentContent\":\"图文问诊\",\"currentTime\":1684233620520,\"department\":\"精神科\",\"diagId\":2216512990478074,\"diagType\":30000,\"doctorName\":\"测试zouyu11-12345678\",\"doctorPortrait\":\"jfs/t1/93264/8/34033/36410/63969b4cE16dc82ff/465e8d0f0ed55692.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"小鱼_zouy\",\"firstUnRead\":1684233620520,\"firstUnReply\":1684233620520,\"firstUnreadMid\":294864147,\"hospital\":\"测试互联网医院0222\",\"jdhLabelName\":\"京东医生\",\"mid\":294864147,\"patientName\":\"何星\",\"patientSex\":1,\"pid\":\"12682161745523\",\"prefix\":\"医生\",\"relationId\":51387717265620,\"sid\":\"dyf2-3970c0c014cafbea7c4aad25827679ef\",\"sidStyle\":2,\"tenantType\":\"JD8888\",\"unReadNum\":1,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessScene\":68,\"currentContent\":\"服务已取消\",\"currentTime\":1684144802159,\"department\":\"中医内科\",\"diagId\":2217413317112542,\"diagType\":30000,\"doctorName\":\"测试汪小豆\",\"doctorPortrait\":\"jfs/t1/210922/18/29205/103908/639855c2E6b45485f/ef87118e3fd69a6d.jpg\",\"doctorTitle\":\"主任医师\",\"dpin\":\"jd_52dd80452fb95\",\"firstUnRead\":0,\"firstUnReply\":0,\"firstUnreadMid\":0,\"hasAtToReply\":false,\"hospital\":\"北京医院\",\"jdhLabelName\":\"京东医生\",\"mid\":295633843,\"patientName\":\"测试啊测试\",\"patientSex\":1,\"pid\":\"12691162418337\",\"prefix\":\"系统消息\",\"relationId\":51396726108834,\"sid\":\"1060003980659\",\"sidStyle\":10,\"tenantType\":\"JD8888\",\"unReadNum\":0,\"userPin\":\"hyxinren211\",\"venderId\":8888}]";
        return JsonUtil.parseObject(s, new TypeReference<List<CurrentContentDTO>>(){});
    }

    private Pagination<QueryDiagListDTO> queryNethpDiagInfoListA() {
        String s = "{\"data\":[{\"businessData\":\"{\\\"departmentName\\\":\\\"全科\\\",\\\"patientName\\\":\\\"测试邹余\\\",\\\"diseaseQuestion\\\":\\\"工资制我也想日我路在新领域中冷些酒呀我路走里呀\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"departmentCode\\\":7300230,\\\"serviceTemplateId\\\":\\\"138542642626561\\\",\\\"triageId\\\":\\\"9Fq5O_DHYj7GSvY7HinnM\\\",\\\"submitSkuNum\\\":1}\",\"businessIdentification\":\"0000000000\",\"businessStatus\":0,\"businessType\":30,\"cancelCode\":0,\"cancelStatus\":0,\"channel\":2,\"created\":1684738122000,\"diagLimitTimes\":0,\"diagType\":10030,\"diagnoseStatus\":1,\"diseaseDesc\":\"工资制我也想日我路在新领域中冷些酒呀我路走里呀\",\"diseasePic\":\"http://image.healthjd.com/nethpim/jfs/t1/66609/34/25991/64464/646b1045F02809f8f/e934fae6888b4ce4.jpg,http://image.healthjd.com/nethpim/jfs/t1/121440/8/26846/82352/646b1046F6c4c4bca/07995940011c6bd7.png,http://image.healthjd.com/nethpim/jfs/t1/107524/8/33183/141921/646b1046F53a6057b/23abd94dfcffeb30.png,http://image.healthjd.com/nethpim/jfs/t1/105052/31/19593/115471/646b1047Ff1fe072e/c77f6e91ead34853.png,http://image.healthjd.com/nethpim/jfs/t1/175868/32/37360/78722/646b1047Ff24c99b7/cc9a6662ed7fa893.png,http://image.healthjd.com/nethpim/jfs/t1/205525/33/22124/210287/646b1048F21e58911/d889f2a87e997594.png\",\"docPrice\":1.000000,\"doctorId\":311412132771,\"doctorName\":\"测试zouyu11-12345678\",\"doctorPin\":\"小鱼_zouy\",\"evaluated\":false,\"firstDepartmentCode\":69,\"firstDepartmentName\":\"精神心理科\",\"hasRx\":false,\"hospitalCode\":16211954401,\"hospitalName\":\"测试互联网医院0222\",\"id\":342944570,\"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":496,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1023338},{\\\"affiliationName\\\":\\\"南昌妙正信息技术有限公司（大众养生网）\\\",\\\"affiliation\\\":436,\\\"id\\\":1400725}],\\\"doctorPartnerData\\\":{},\\\"initialLimitTimes\\\":0,\\\"isTrade\\\":12,\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CSZY\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"preTriageBusinessData\\\":{\\\"triageDepCode\\\":\\\"7300230\\\"},\\\"price\\\":1.00,\\\"productId\\\":100052762746,\\\"sceneCode\\\":\\\"privateDoctorNew1\\\",\\\"sid\\\":\\\"dyf2-8f425529a4f240443c35b0bf10094c84\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\"innerBusinessDataInfo\":{\"autoReferral\":1,\"businessGraySign\":\"00000000\",\"businessScene\":496,\"customerTags\":[24],\"doctorAffiliationList\":[{\"affiliationName\":\"京东互医\",\"affiliation\":3,\"id\":1023338},{\"affiliationName\":\"南昌妙正信息技术有限公司（大众养生网）\",\"affiliation\":436,\"id\":1400725}],\"doctorPartnerData\":{},\"initialLimitTimes\":0,\"isTrade\":12,\"patientInitials\":\"C\",\"patientPinyin\":\"CSZY\",\"payTimeOut\":900,\"persistenceType\":\"1\",\"preTriageBusinessData\":{\"triageDepCode\":\"7300230\"},\"price\":1.00,\"productId\":100052762746,\"sceneCode\":\"privateDoctorNew1\",\"sid\":\"dyf2-8f425529a4f240443c35b0bf10094c84\",\"sidStyle\":2,\"submitOrgId\":\"0\"},\"modified\":1684738295000,\"needRx\":false,\"orderDueSum\":1.000000,\"orderId\":271508524436,\"orderSettlePrice\":0.000000,\"orderSum\":1.000000,\"orderTime\":\"2023-05-22 14:48:42\",\"orderType\":135,\"patientAgeString\":\"29岁\",\"patientBirthday\":\"1993-06-15\",\"patientId\":12695162761937,\"patientName\":\"测试邹余\",\"patientPhone\":\"18508135305\",\"patientSex\":2,\"payStatus\":82,\"payTime\":\"2023-05-22 14:51:36\",\"payType\":4,\"platformDiagId\":2218113559688125,\"rxStatus\":0,\"secondDepartmentCode\":7300087,\"secondDepartmentName\":\"精神科\",\"serviceType\":1,\"skuId\":100052762746,\"status\":1,\"subsystemDiagSource\":1,\"tenantType\":\"JD8888\",\"topicType\":2,\"userPin\":\"hyxinren211\",\"venderId\":8888},{\"businessData\":\"{\\\"departmentName\\\":\\\"全科\\\",\\\"patientName\\\":\\\"*试验证\\\",\\\"diseaseQuestion\\\":\\\"所以我随心所欲一生一世这是真真切切\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"departmentCode\\\":7300230,\\\"serviceTemplateId\\\":\\\"138542642626561\\\",\\\"triageId\\\":\\\"q1Gxb9h2dMbSfrUYlIAuN\\\",\\\"submitSkuNum\\\":1}\",\"businessIdentification\":\"0000000000\",\"businessStatus\":0,\"businessType\":30,\"cancelCode\":11,\"cancelReason\":\"支付超时系统自动取消\",\"cancelReasonCode\":43,\"cancelStatus\":42,\"cancelTime\":1684738077000,\"channel\":2,\"created\":1684737175000,\"diagLimitTimes\":0,\"diagType\":10030,\"diagnoseStatus\":1,\"diseaseDesc\":\"所以我随心所欲一生一世这是真真切切\",\"diseasePic\":\"http://image.healthjd.com/nethpim/jfs/t1/113422/27/33370/47105/646b0c90Fd6e4d864/0991119cb960e1af.png,http://image.healthjd.com/nethpim/jfs/t1/140979/31/36791/156402/646b0c90F992364d1/388c5fdc6801468f.png,http://image.healthjd.com/nethpim/jfs/t1/96364/16/33026/102968/646b0c90F8acfed7e/6c453a3048391435.png,http://image.healthjd.com/nethpim/jfs/t1/123056/16/36891/187925/646b0c91Fa066646d/677062057b57d7e3.png,http://image.healthjd.com/nethpim/jfs/t1/97369/31/34804/274189/646b0c91F048cdf8a/d8654452aae56794.png,http://image.healthjd.com/nethpim/jfs/t1/205900/29/35574/254705/646b0c91F813c446f/4cdc422735b0c9f7.png,http://image.healthjd.com/nethpim/jfs/t1/127048/32/32320/152716/646b0c91F7c6afb30/ccaaccfa2a0d0c3a.png,http://image.healthjd.com/nethpim/jfs/t1/182615/15/25619/238872/646b0c92F37c64c5d/a2eaf0d5143a57e5.png,http://image.healthjd.com/nethpim/jfs/t1/196822/12/35338/92886/646b0c92Fe41b2516/dd23d51af4d4bb22.png\",\"docPrice\":1.000000,\"doctorId\":311412132771,\"doctorName\":\"测试zouyu11-12345678\",\"doctorPin\":\"小鱼_zouy\",\"evaluated\":false,\"firstDepartmentCode\":69,\"firstDepartmentName\":\"精神心理科\",\"hasRx\":false,\"hospitalCode\":16211954401,\"hospitalName\":\"测试互联网医院0222\",\"id\":342938643,\"innerBusinessData\":\"{\\\"sidStyle\\\":2,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":100052762746,\\\"patientInitials\\\":\\\"C\\\",\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1023338},{\\\"affiliationName\\\":\\\"南昌妙正信息技术有限公司（大众养生网）\\\",\\\"affiliation\\\":436,\\\"id\\\":1400725}],\\\"doctorPartnerData\\\":{},\\\"preTriageBusinessData\\\":{\\\"triageDepCode\\\":\\\"7300230\\\"},\\\"submitOrgId\\\":\\\"0\\\",\\\"sid\\\":\\\"dyf2-59cfdcab06f949f36c854099e1b15f97\\\",\\\"businessScene\\\":496,\\\"sceneCode\\\":\\\"privateDoctorNew1\\\",\\\"businessGraySign\\\":\\\"00000000\\\",\\\"isTrade\\\":12,\\\"patientPinyin\\\":\\\"CSYZ\\\",\\\"payTimeOut\\\":900,\\\"autoReferral\\\":1,\\\"customerTags\\\":[],\\\"initialLimitTimes\\\":0}\",\"innerBusinessDataInfo\":{\"autoReferral\":1,\"businessGraySign\":\"00000000\",\"businessScene\":496,\"customerTags\":[],\"doctorAffiliationList\":[{\"affiliationName\":\"京东互医\",\"affiliation\":3,\"id\":1023338},{\"affiliationName\":\"南昌妙正信息技术有限公司（大众养生网）\",\"affiliation\":436,\"id\":1400725}],\"doctorPartnerData\":{},\"initialLimitTimes\":0,\"isTrade\":12,\"patientInitials\":\"C\",\"patientPinyin\":\"CSYZ\",\"payTimeOut\":900,\"persistenceType\":\"1\",\"preTriageBusinessData\":{\"triageDepCode\":\"7300230\"},\"productId\":100052762746,\"sceneCode\":\"privateDoctorNew1\",\"sid\":\"dyf2-59cfdcab06f949f36c854099e1b15f97\",\"sidStyle\":2,\"submitOrgId\":\"0\"},\"modified\":1684738077000,\"needRx\":false,\"orderDueSum\":1.000000,\"orderId\":271507258037,\"orderSettlePrice\":0.000000,\"orderSum\":1.000000,\"orderTime\":\"2023-05-22 14:32:55\",\"orderType\":135,\"patientAgeString\":\"31岁\",\"patientBirthday\":\"1992-01-01\",\"patientId\":12484128421121,\"patientName\":\"测试验证\",\"patientPhone\":\"18500135305\",\"patientSex\":2,\"payStatus\":81,\"payType\":4,\"platformDiagId\":2218113559010590,\"rxStatus\":0,\"secondDepartmentCode\":7300087,\"secondDepartmentName\":\"精神科\",\"serviceType\":1,\"skuId\":100052762746,\"status\":1,\"subsystemDiagSource\":1,\"tenantType\":\"JD8888\",\"topicType\":2,\"userPin\":\"hyxinren105\",\"venderId\":8888}],\"nextPage\":1,\"offset\":0,\"pageNo\":1,\"pageSize\":10,\"previousPage\":1,\"totalCount\":2,\"totalPage\":1}";
        return JsonUtil.parseObject(s, new TypeReference<Pagination<QueryDiagListDTO>>(){});
    }

    /**
     * 查询全部私人医生数据
     */
    private List<SessionInfoDTO> queryPrivateDoctorSessionList(SessionListRequestParam requestParam) {
        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setQueryType(2);
        memberInfoQueryDTO.setPatientPin(requestParam.getUserPin());
        memberInfoQueryDTO.setMemberTypeList(ALLOWED_MEMBER_TYPES);
        memberInfoQueryDTO.setQueryExtendParam(QUERY_EXTEND_PARAM);
        List<MemberInfoDTO> memberInfoDTOList = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);
        if (CollectionUtil.isEmpty(memberInfoDTOList)) {
            return null;
        }
        // 查询userPin名下患者列表
        // 过滤掉权益私人医生pid被删除的会员信息
        List<PatientBaseInfoDTO> patientBaseInfoDTOS = patientInfoQueryExportServiceRpc.queryPatientInfoList(requestParam.getUserPin());
        List<Long> userPinPidList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(patientBaseInfoDTOS)) {
            patientBaseInfoDTOS.forEach(item -> {
                userPinPidList.add(item.getPatientId());
            });
        }
        Iterator<MemberInfoDTO> iterator = memberInfoDTOList.iterator();
        while (iterator.hasNext()) {
            MemberInfoDTO memberInfoDTO = iterator.next();
            if (Objects.equals(memberInfoDTO.getMemberType(), 4) && !userPinPidList.contains(memberInfoDTO.getPatientId())) {
                iterator.remove();
            }
        }
        List<MemberInfoDTO> resultMemberInfoDTOList =  new ArrayList<>();
        Map<String, List<MemberInfoDTO>> beneficialMemberInfoDTOMap = new HashMap<>();
        for (MemberInfoDTO memberInfoVO : memberInfoDTOList) {
            // 私人医生
            if (Objects.equals(memberInfoVO.getMemberType(), 2)) {
                resultMemberInfoDTOList.add(memberInfoVO);
            }
            // 权益私人医生
            if (Objects.equals(memberInfoVO.getMemberType(), 4)) {
                String mapKey = memberInfoVO.getPatientId() + "_" + memberInfoVO.getDoctorPin();
                if (beneficialMemberInfoDTOMap.containsKey(mapKey)) {
                    List<MemberInfoDTO> beneficialMemberInfoList = beneficialMemberInfoDTOMap.get(mapKey);
                    beneficialMemberInfoList.add(memberInfoVO);
                    beneficialMemberInfoDTOMap.put(mapKey, beneficialMemberInfoList);
                } else {
                    List<MemberInfoDTO> beneficialMemberInfoList = new ArrayList<>();
                    beneficialMemberInfoList.add(memberInfoVO);
                    beneficialMemberInfoDTOMap.put(mapKey, beneficialMemberInfoList);
                }
            }
        }
        // 权益私人医生数据合并（以pid&dpin为基准合并数据）
        if (MapUtil.isNotEmpty(beneficialMemberInfoDTOMap)) {
            for (List<MemberInfoDTO> memberInfoList : beneficialMemberInfoDTOMap.values()) {
                // 有效性为：系统当前时间在生效数据中最小开始时间和最大结束时间之间
                Date now = new Date();
                Date minStart = memberInfoList.stream().map(MemberInfoDTO::getMemberStartTime).min(Comparator.naturalOrder()).get();
                Date maxEnd = memberInfoList.stream().map(MemberInfoDTO::getMemberEndTime).max(Comparator.naturalOrder()).get();
                if (now.before(minStart) || now.after(maxEnd)) {
                    continue;
                }
                // 返回的diagId为：当前生效中的权益私人医生问诊单
                for (MemberInfoDTO memberInfoDTO : memberInfoList) {
                    if (now.after(memberInfoDTO.getMemberStartTime()) && now.before(memberInfoDTO.getMemberEndTime())) {
                        // 重新赋值开始结束时间：以生效数据中最小开始时间到最大结束时间展示
                        memberInfoDTO.setMemberStartTime(minStart);
                        memberInfoDTO.setMemberEndTime(maxEnd);
                        resultMemberInfoDTOList.add(memberInfoDTO);
                        break;
                    }
                }
            }

        }
        // 补全相关信息构建SessionInfoDTO
        List<SessionInfoDTO> vipSessionInfoList = buildVipSessionInfo(requestParam, resultMemberInfoDTOList);
        fillDataFromDiagInfo(vipSessionInfoList);
        // 私人医生会话列表数据过滤（按请求页数和商户id-逻辑迁移自患者中心）
        filterVipSessionByPageNum(requestParam, vipSessionInfoList);
        // 将会员信息按创建时间倒序排序
        vipSessionInfoList.sort(new Comparator<SessionInfoDTO>() {
            @Override
            public int compare(SessionInfoDTO s1, SessionInfoDTO s2) {
                return (int) (s2.getPayTime() - s1.getPayTime());
            }
        });
        return vipSessionInfoList;
    }

    /**
     * 构建私人医生会话信息
     */
    private List<SessionInfoDTO> buildVipSessionInfo(SessionListRequestParam requestParam, List<MemberInfoDTO> memberInfoDTOList) {
        List<SessionInfoDTO> vipSessionInfoList = new ArrayList<>();
        if (CollectionUtil.isEmpty(memberInfoDTOList)) {
            return vipSessionInfoList;
        }
        for (MemberInfoDTO memberInfoDTO : memberInfoDTOList) {
            SessionInfoDTO sessionInfoDTO = new SessionInfoDTO();
            sessionInfoDTO.setDataType(1);
            sessionInfoDTO.setDiagId(memberInfoDTO.getDiagId());
            sessionInfoDTO.setPatientId(Objects.nonNull(memberInfoDTO.getPatientId()) ? memberInfoDTO.getPatientId().toString() : null);
            sessionInfoDTO.setDoctorPin(memberInfoDTO.getDoctorPin());
            sessionInfoDTO.setExpireTime(memberInfoDTO.getMemberEndTime().getTime());
            sessionInfoDTO.setDiagLimitTimes(memberInfoDTO.getMemberEndTime().getTime() - System.currentTimeMillis());
            sessionInfoDTO.setStatus(memberInfoDTO.getStatus());
            vipSessionInfoList.add(sessionInfoDTO);
        }
        return vipSessionInfoList;
    }

    /**
     * 按请求页数和商户id过滤私人医生数据
     */
    private void filterVipSessionByPageNum(SessionListRequestParam requestParam, List<SessionInfoDTO> vipSessionInfoList) {
        if (CollectionUtil.isEmpty(vipSessionInfoList)) {
            return;
        }

        Iterator<SessionInfoDTO> venderIdIterator = vipSessionInfoList.iterator();
        while (venderIdIterator.hasNext()) {
            SessionInfoDTO next = venderIdIterator.next();
            JSONObject tenantTypeModel = getTenantTypeMappingByTenantId(requestParam.getTenantType());
            if (Objects.nonNull(tenantTypeModel) && Objects.nonNull(tenantTypeModel.getLong("venderId")) && !Objects.equals(tenantTypeModel.getLong("venderId"), next.getVenderId())) {
                venderIdIterator.remove();
            }
        }
        Integer pageNum = requestParam.getPageNum();
        Integer pageSize = Objects.isNull(requestParam.getPageSize()) ? SessionListConstants.DEFAULT_SESSION_LIST_PAGE_SIZE : requestParam.getPageSize();
        // 计算开始结束位置(第一页从0开始)
        int startNum = pageNum * pageSize;
        int endNum = ((pageNum + 1) * pageSize) - 1;
        Iterator<SessionInfoDTO> indexIterator = vipSessionInfoList.iterator();
        int index = 0;
        while (indexIterator.hasNext()) {
            indexIterator.next();
            if (index < startNum) {
                indexIterator.remove();
            }
            if (index > endNum) {
                indexIterator.remove();
            }
            index++;
        }
    }

    /**
     * 迁移自患者中心
     */
    private JSONObject getTenantTypeMappingByTenantId(String tenantId) {
        JSONObject tenantTypeModel = null;
        try {
            String tenantTypeMapping = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, SessionListDuccConstants.TENANT_TYPE_MAPPING_KEY, "");
            if (!StringUtil.isBlank(tenantTypeMapping)) {
                Map tenantTypeMap = JsonUtil.parseObject(tenantTypeMapping, new TypeReference<Map>(){});
                log.info("tenantTypeMap val={}",JsonUtil.toJSONString(tenantTypeMap));
                if (MapUtils.isEmpty(tenantTypeMap)) {
                    return null;
                }
                Object tenantObj = tenantTypeMap.get(tenantId);
                log.info("find tenantInfo val={}", JSON.toJSONString(tenantObj));
                if (tenantObj!=null) {
                    tenantTypeModel = JsonUtil.parseObject(tenantObj.toString());
                    log.info("find object value={}",JsonUtil.toJSONString(tenantTypeModel));
                }
            }
        } catch (Exception e) {
            log.info("获取标签异常.....",e);
        }
        return tenantTypeModel;
    }

    /**
     * 按分页数据查询会话列表
     */
    private List<SessionInfoDTO> querySessionList(SessionListRequestParam requestParam, List<SessionInfoDTO> vipSessionList) {
        int vipNum = CollectionUtil.isNotEmpty(vipSessionList) ? vipSessionList.size() : 0;
        Integer pageSize = Objects.isNull(requestParam.getPageSize()) ? SessionListConstants.DEFAULT_SESSION_LIST_PAGE_SIZE : requestParam.getPageSize();
        if (vipNum >= pageSize) {
            return null;
        }
        Integer pageNum = requestParam.getPageNum();
        String userPin = requestParam.getUserPin();
        String tenantType = requestParam.getTenantType();
        List<String> tenantTypeList = getTenantTypeList(tenantType);
        // 计算开始结束位置(第一页从0开始)
        int startNum = pageNum * pageSize;
        int endNum = ((pageNum + 1) * pageSize) - 1;
        CurrentParamLimitDTO paramLimitDTO = new CurrentParamLimitDTO();
        paramLimitDTO.setApp(SessionListConstants.QUERY_SESSION_CONTENT_TO_PATIENT);
        paramLimitDTO.setStartNum(startNum);
        paramLimitDTO.setEndNum(endNum);
        paramLimitDTO.setPin(userPin);
        paramLimitDTO.setTenantTypes(new ArrayList<>(tenantTypeList));
        List<CurrentContentDTO> currentContentDTOList = imDiagQueryExportRpc.queryCurrentSessionList(paramLimitDTO);
        if (CollectionUtil.isEmpty(currentContentDTOList)) {
            return null;
        }
        // 会话列表数据过滤（移除置顶的私人医生会话）
        filterCurrentContentDTOList(currentContentDTOList, vipSessionList);
        // 补全相关信息构建SessionInfoDTO
        List<SessionInfoDTO> currentSessionList = buildSessionInfo(currentContentDTOList);
        fillDataFromDiagInfo(currentSessionList);
        return currentSessionList;
    }

    /**
     * 迁移自患者中心
     */
    private List<String> getTenantTypeList(String tenantType) {
        List<String> tenantTypeList = new ArrayList<>();
        String tenantTypeMapping = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, SessionListDuccConstants.TENANT_TYPE_MAPPING, "");
        log.info("tenantIdStr val={}",tenantTypeMapping);
        Map tenantMap = JsonUtil.parseObject(tenantTypeMapping, Map.class);
        log.info("tenantMap val={},tenantType val={}", com.alibaba.fastjson.JSON.toJSONString(tenantMap),tenantType);
        if (!tenantMap.containsKey(tenantType)) {
            return Collections.singletonList(tenantType);
        }
        Object tenantIdsStr = tenantMap.get(tenantType);
        if (tenantIdsStr != null) {
            String[] splitTenant = tenantIdsStr.toString().split(",");
            tenantTypeList.addAll(Arrays.asList(splitTenant));
        }
        return tenantTypeList;
    }

    /**
     * 过滤会话列表数据
     */
    private void filterCurrentContentDTOList(List<CurrentContentDTO> currentContentDTOList, List<SessionInfoDTO> vipSessionList) {
        // 基本数据缺失过滤
        if (CollectionUtil.isEmpty(currentContentDTOList)) {
            return;
        }
        currentContentDTOList.removeIf(next -> Objects.isNull(next) || Objects.isNull(next.getRelationId()) || StringUtil.isEmpty(next.getDpin()));
        // 排除私人医生
        if (CollectionUtil.isEmpty(vipSessionList)) {
            return;
        }
        Map<String, Integer> vipSessionMap = new HashMap<>();
        int dataIndex = 0;
        for (SessionInfoDTO item : vipSessionList) {
            String key = getVipMapKey(item.getVenderId(), item.getPatientId(), item.getDoctorPin(), item.getDiagId());
            vipSessionMap.put(key, dataIndex);
            dataIndex++;
        }
        Iterator<CurrentContentDTO> iterator = currentContentDTOList.iterator();
        while (iterator.hasNext()) {
            CurrentContentDTO next = iterator.next();
            String key = getVipMapKey(next.getVenderId(), next.getPid(), next.getDpin(), next.getDiagId());
            Integer index = vipSessionMap.get(key);
            if (Objects.nonNull(index)) {
                SessionInfoDTO vipSession = vipSessionList.get(index);
                if (Objects.nonNull(vipSession)) {
                    // 补未读数量
                    vipSession.setUnReadNum(Objects.nonNull(next.getUnReadNum()) ? next.getUnReadNum() : 0L);
                    vipSession.setLastChatTime(next.getCurrentTime());
                    iterator.remove();
                }
            }

        }
    }

    /**
     * 拼接mapKey
     */
    private String getVipMapKey(Long venderId, String pid, String dpin, Long diagId) {
        return (Objects.isNull(venderId) ? VenderIdEnum.JINGDONG.getId() : venderId).toString() +
                (Objects.isNull(pid) ? "" : pid) +
                (Objects.isNull(dpin) ? "" : dpin) +
                (Objects.isNull(diagId) ? "" : diagId);
    }

    /**
     * 构建会话信息
     */
    private List<SessionInfoDTO> buildSessionInfo(List<CurrentContentDTO> currentContentDTOList) {
        List<SessionInfoDTO> sessionDTOList = new ArrayList<>();
        if (CollectionUtil.isEmpty(currentContentDTOList)) {
            return sessionDTOList;
        }
        for (CurrentContentDTO currentContentDTO : currentContentDTOList) {
            SessionInfoDTO sessionInfoDTO = new SessionInfoDTO();
            sessionInfoDTO.setDataType(2);
            sessionInfoDTO.setPatientId(currentContentDTO.getPid());
            sessionInfoDTO.setPatientName(currentContentDTO.getPatientName());
            sessionInfoDTO.setLastChatTime(currentContentDTO.getCurrentTime());
            sessionInfoDTO.setRolePrefix(currentContentDTO.getPrefix());
            sessionInfoDTO.setLastContent(currentContentDTO.getCurrentContent());
            sessionInfoDTO.setSid(currentContentDTO.getSid());
            sessionInfoDTO.setRelationId(currentContentDTO.getRelationId().toString());
            sessionInfoDTO.setVenderId(Objects.nonNull(currentContentDTO.getVenderId()) ? currentContentDTO.getVenderId() : VenderIdEnum.JINGDONG.getId());
            sessionInfoDTO.setTenantType(Objects.nonNull(currentContentDTO.getTenantType()) ? currentContentDTO.getTenantType() : TenantTypeEnum.JD_JD.getCode());
            sessionInfoDTO.setUnReadNum(currentContentDTO.getUnReadNum());
            sessionInfoDTO.setDiagId(currentContentDTO.getDiagId());
            sessionInfoDTO.setDoctorName(currentContentDTO.getDoctorName());
            sessionInfoDTO.setHospital(currentContentDTO.getHospital());
            sessionInfoDTO.setDepartment(currentContentDTO.getDepartment());
            sessionInfoDTO.setDoctorPin(currentContentDTO.getDpin());
            sessionInfoDTO.setSidStyle(currentContentDTO.getSidStyle());
            sessionInfoDTO.setDiagType(currentContentDTO.getDiagType());
            sessionInfoDTO.setTeamId(currentContentDTO.getTeamId());
            sessionInfoDTO.setDiagDeadLine(currentContentDTO.getDiagDeadLine());
            sessionInfoDTO.setBeneficialId(currentContentDTO.getBeneficialId());
            sessionInfoDTO.setBeneficialName(currentContentDTO.getBeneficialName());
            sessionInfoDTO.setPackageName(currentContentDTO.getPackageName());
            sessionInfoDTO.setDoctorPortrait(currentContentDTO.getDoctorPortrait());
            sessionDTOList.add(sessionInfoDTO);
        }
        return sessionDTOList;
    }

    /**
     * 根据查询问诊单数据补全相关数据
     */
    private void fillDataFromDiagInfo(List<SessionInfoDTO> sessionInfoDTOList) {
        if (CollectionUtil.isEmpty(sessionInfoDTOList)) {
            return;
        }
        Set<Long> diagIdSet = new HashSet<>();
        sessionInfoDTOList.forEach(item -> {
            if (Objects.nonNull(item.getDiagId())) {
                diagIdSet.add(item.getDiagId());
            }
        });
        if (CollectionUtil.isEmpty(diagIdSet)) {
            return;
        }
        Map<Long, QueryDiagListDTO> diagListDTOMap = null;
        try {
            diagListDTOMap = batchQueryDiagInfo(diagIdSet);
        } catch (Exception e) {
            log.error("SessionListDataQueryFassImpl#fillDataFromDiagInfo -> batchQueryDiagInfo has error", e);
            Profiler.businessAlarm(SessionListUmpKeyConstants.SESSION_LIST_QUERY_DIAG_INFO_ERROR, "SessionListDataQueryFassImpl查询问诊单信息失败,logId=" + MDC.get(SystemConstant.RX_LOGID));
        }
        if (MapUtils.isEmpty(diagListDTOMap)) {
            return;
        }
        for (SessionInfoDTO sessionInfoDTO : sessionInfoDTOList) {
            if (!diagListDTOMap.containsKey(sessionInfoDTO.getDiagId())) {
                continue;
            }
            QueryDiagListDTO diagInfo = diagListDTOMap.get(sessionInfoDTO.getDiagId());
            sessionInfoDTO.setDoctorId(Objects.nonNull(diagInfo.getReceptionDoctorId()) ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId());
            sessionInfoDTO.setPatientId(Objects.nonNull(diagInfo.getPatientId()) ? diagInfo.getPatientId().toString() : "");
            sessionInfoDTO.setPatientName(diagInfo.getPatientName());
            sessionInfoDTO.setCancelStatus(diagInfo.getCancelStatus());
            try {
                String payTime = diagInfo.getPayTime();
                if (StringUtil.isNotBlank(payTime)) {
                    Date payTimeDate = DateUtil.parseDateWithPatterns(payTime, "yyyy-MM-dd HH:mm:ss");
                    sessionInfoDTO.setPayTime(Objects.nonNull(payTimeDate) ? payTimeDate.getTime() : null);
                }
            } catch (Exception e) {
                log.error("SessionListDataQueryFassImpl#fillDataFromDiagInfo -> parse payTime has error", e);
            }
            sessionInfoDTO.setVenderId(diagInfo.getVenderId());
            sessionInfoDTO.setTenantType(diagInfo.getTenantType());
        }

    }

    /**
     * 批量查询问诊单信息
     */
    private Map<Long, QueryDiagListDTO> batchQueryDiagInfo(Set<Long> diagIdSet) {
        List<Long> diagIdList = new ArrayList<>(diagIdSet);
        QueryEsListParam param = new QueryEsListParam();
        List<QueryDiagListDTO> diagDataList = new ArrayList<>() ;
        if (diagIdList.size() > 100) {
            int pageNum = (int)Math.ceil(diagIdList.size() * 1.0 / 100);
            for (int i = 0; i < pageNum; i++) {
                int count = i + 1;
                int toIndex = count * 2;
                if (count == pageNum) {
                    toIndex = diagIdList.size();
                }
                int fromIndex = i * 2;
                List<Long> diagIds = diagIdList.subList(fromIndex, toIndex);
                param.setPageIndex(1);
                param.setPageSize(100);
                param.setDiagIds(diagIds);
                diagDataList.addAll(queryNethpDiagInfoList(param));
            }
        } else {
            param.setPageIndex(1);
            param.setPageSize(100);
            param.setDiagIds(diagIdList);
            diagDataList.addAll(queryNethpDiagInfoList(param));
        }
        return convertDiagListDTO2Map(diagDataList);
    }

    private Collection<? extends QueryDiagListDTO> queryNethpDiagInfoList(QueryEsListParam param) {
        Pagination<QueryDiagListDTO> queryDiagListDTOPagination = diagInfoQueryExportRpc.queryNethpDiagInfoList(param);
        if (Objects.isNull(queryDiagListDTOPagination) || CollectionUtil.isEmpty(queryDiagListDTOPagination.getData())) {
            return new ArrayList<>();
        }
        return queryDiagListDTOPagination.getData();
    }

    private Map<Long, QueryDiagListDTO> convertDiagListDTO2Map(List<QueryDiagListDTO> diagDataList) {
        Map<Long, QueryDiagListDTO> diagListDTOMap = new HashMap<>();
        for (QueryDiagListDTO diagData : diagDataList) {
            if (diagData.getPlatformDiagId() != null) {
                diagListDTOMap.put(diagData.getPlatformDiagId(), diagData);
            }
        }
        return diagListDTOMap;
    }

    private void putProcessResultData(ListBaseContext context, String queryBean, List<SessionInfoDTO> sessionInfoDTOList) {
        if (CollectionUtil.isEmpty(sessionInfoDTOList)) {
            log.info("SessionListDataQueryFassImpl#putProcessResultData -> dataList is empty");
            return;
        }
        List<Object> result = new ArrayList<>(sessionInfoDTOList);
        context.putProcessResultData(queryBean, result);
    }

}