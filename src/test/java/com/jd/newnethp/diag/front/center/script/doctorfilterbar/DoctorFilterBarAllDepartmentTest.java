package com.jd.newnethp.diag.front.center.script.doctorfilterbar;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.FilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.TextDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DepartmentService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 获取所有部门
 * @author yaohongwei1
 * @date 2023/5/6 11:00
 */
@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorFilterBarAllDepartmentTest extends SingletonScript {

    @Test
    public void test() {
        Binding binding = new Binding();
        binding.setVariable("tenantId","JD8888");
        binding.setVariable("channel",1);
        binding.setVariable("doctorFilterBarDTO",new DoctorFilterBarDTO());
        System.out.println(JsonUtil.toJSONString(run(binding)));
    }


    @Mock
    private DuccUtil duccUtil;

    @Mock
    private DepartmentService departmentService;

    @Mock
    private DepartmentRpc departmentRpc;

    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    public Object run(Binding binding) {
        logger.info("DoctorFilterBarAllDepartment script->binging={}", JsonUtil.toJSONString(binding));
        Integer channel = null;
        String tenantId = null;

        DoctorFilterBarDTO doctorFilterBarDTO = null;
        if (Objects.nonNull(binding.getVariable("channel"))) {
            channel = (Integer) binding.getVariable("channel");
        }

        if (Objects.nonNull(binding.getVariable("doctorFilterBarDTO"))) {
            doctorFilterBarDTO = (DoctorFilterBarDTO) binding.getVariable("doctorFilterBarDTO");
        }
        //租户
        if (Objects.nonNull(binding.getVariable("tenantId"))) {
            tenantId = (String) binding.getVariable("tenantId");
        }

        //支持多租户
        String bar = null;
        if(StringUtils.isNotBlank(tenantId) ) {
            bar = getBarByTenantId(tenantId.trim());
        }
        //默认公域
        if (StringUtils.isEmpty(bar)) {
            PowerMockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any())).thenReturn(getBar());
            bar = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_LIST_FILTER_BAR);
        }
        if (StringUtils.isEmpty(bar)) {
            return doctorFilterBarDTO;
        }


        JSONObject barJson = JsonUtil.parseObject(bar);
        // 所有部门
        List<AllDepartmentDTO> allDepartment = null;
        if (StringUtils.isNotBlank(tenantId) ) {
            allDepartment  = getAllDepartmentByTenantId(tenantId);
        }else {
            //原有逻辑
            allDepartment = getAllDepartment();
        }

        List<TextDTO> doctorSortBar = JsonUtil.parseArray(barJson.getString("doctorSortBar"), TextDTO.class);
        FilterBarDTO doctorFilterBar = JsonUtil.parseObject(barJson.getString("doctorFilterBar"), FilterBarDTO.class);
        if (channel != null && channel == 7 && !ObjectUtils.isEmpty(doctorFilterBar) && !ObjectUtils.isEmpty(doctorFilterBar.getServiceTypes())) {
            doctorFilterBar.getServiceTypes().remove(1);
        }
        List<TextDTO> hospitalSortBar = JsonUtil.parseArray(barJson.getString("hospitalSortBar"), TextDTO.class);
        FilterBarDTO hospitalFilterBar = JsonUtil.parseObject(barJson.getString("hospitalFilterBar"), FilterBarDTO.class);

        doctorFilterBarDTO.setDepartment(allDepartment);
        doctorFilterBarDTO.setDoctorSortBar(doctorSortBar);
        doctorFilterBarDTO.setHospitalSortBar(hospitalSortBar);
        doctorFilterBarDTO.setHospitalFilterBar(hospitalFilterBar);
        logger.info("DoctorFilterBarAllDepartment doctorFilterBar={}", JsonUtil.toJSONString(doctorFilterBar));
        doctorFilterBarDTO.setDoctorFilterBar(doctorFilterBar);

        logger.info("DoctorFilterBarAllDepartment doctorFilterBarDTO={}", JsonUtil.toJSONString(doctorFilterBarDTO));
        return doctorFilterBarDTO;
    }



    /**
     * 所有部门
     *
     * @return
     */
    private List<AllDepartmentDTO> getAllDepartment() {
        // 所有部门
        List<AllDepartmentDTO> allDepartment = departmentService.getAllDepartment();
        Optional.ofNullable(allDepartment).ifPresent(a -> {
            long i = -1;
            for (AllDepartmentDTO allDepartmentDTO : a) {
                if (CollectionUtils.isEmpty(allDepartmentDTO.getSubDepartList())) {
                    continue;
                }
                allDepartmentDTO.getSubDepartList().add(0,new AllDepartmentDTO.Builder().id(i--).departName("全部科室").build());

            }
            a.add(0,new AllDepartmentDTO.Builder().id(0L).departName("科室")
                    .subDepartList(Lists.newArrayList(new AllDepartmentDTO.Builder().id(0L).departName("全部科室").build()))
                    .build());
        });
        // 添加全部部门标签
        return allDepartment;
    }

    /**
     * 根据租户查询科室
     * @param tenantId
     * @return
     */
    private List<AllDepartmentDTO> getAllDepartmentByTenantId(String  tenantId) {
        // 所有部门
        TenantLineDepartQuery tenantLineDepartQuery = new TenantLineDepartQuery();
        tenantLineDepartQuery.setTenantCode(tenantId);
        tenantLineDepartQuery.setPatientVisible(1);
        PowerMockito.when(departmentRpc.queryTenantLineDepartsByQuery(Mockito.any())).thenReturn(getqueryTenantLineDepartsByQuery());
        List<TenantLineDepartClientDTO> tenantLineDepartClientDTOS = departmentRpc.queryTenantLineDepartsByQuery(tenantLineDepartQuery);
        List<AllDepartmentDTO> allDepartment = new ArrayList<>();
        if (CollectionUtil.isEmpty(tenantLineDepartClientDTOS)) {
            return null;
        }
        for (TenantLineDepartClientDTO departmentDTO : tenantLineDepartClientDTOS) {
            allDepartment.add(buildAllDepartmentDTOFromTenantLineDepartClientDTO(departmentDTO));
        }

        Optional.ofNullable(allDepartment).ifPresent(a -> {
            long i = -1;
            for (AllDepartmentDTO allDepartmentDTO : a) {
                if (CollectionUtils.isEmpty(allDepartmentDTO.getSubDepartList())) {
                    continue;
                }
                allDepartmentDTO.getSubDepartList().add(0,new AllDepartmentDTO.Builder().id(i--).departName("全部科室").build());

            }
            a.add(0,new AllDepartmentDTO.Builder().id(0L).departName("科室")
                    .subDepartList(Lists.newArrayList(new AllDepartmentDTO.Builder().id(0L).departName("全部科室").build()))
                    .build());
        });
        // 添加全部部门标签
        return allDepartment;
    }


    /**
     * 构建转换对象
     * @param tenantLineDepartClientDTO
     * @return departmentDTO
     */
    private AllDepartmentDTO buildAllDepartmentDTOFromTenantLineDepartClientDTO(TenantLineDepartClientDTO tenantLineDepartClientDTO) {
        if (tenantLineDepartClientDTO == null) {
            return null;
        }

        AllDepartmentDTO allDepartmentDTO = new AllDepartmentDTO();
        allDepartmentDTO.setId(tenantLineDepartClientDTO.getId());
        allDepartmentDTO.setDepartName(tenantLineDepartClientDTO.getDepartName());
        allDepartmentDTO.setDepartLevel(tenantLineDepartClientDTO.getDepartLevel());
        List<TenantLineDepartClientDTO> subList = tenantLineDepartClientDTO.getSubDepartList();

        if (!CollectionUtil.isEmpty(subList)) {
            List<AllDepartmentDTO> allDepartmentSubList = new ArrayList<>();
            allDepartmentDTO.setSubDepartList(allDepartmentSubList);
            for (TenantLineDepartClientDTO dto : subList) {
                allDepartmentSubList.add(buildAllDepartmentDTOFromTenantLineDepartClientDTO(dto));
            }
        }
        return allDepartmentDTO;

    }

    /**
     * 根据租户获取搜索栏配置
     * @param tenantId
     * @return
     */
    private String getBarByTenantId(String tenantId) {
        JSONObject jsonObject = JSONObject.parseObject(getBarConfig());
        String  tenantIdStr = jsonObject.getString(tenantId);
        logger.info("getBarByTenantId-tenantIdStr={}", tenantIdStr);
        return tenantIdStr;
    }


    private String getBarConfig() {
        return "{\"JD1000\":{\"doctorSortBar\":[{\"value\":1,\"name\":\"综合排序\"},{\"value\":2,\"name\":\"接诊人次优先\"},{\"value\":3,\"name\":\"好评优先\"},{\"value\":5,\"name\":\"响应速度优先\"}],\"doctorFilterBar\":{\"hospitalGrade\":\"三甲医院\",\"famous\":\"名医\",\"openRx\":\"可处方\",\"local\":\"本地\",\"serviceTypes\":[{\"value\":1,\"name\":\"图文问诊\"},{\"value\":3,\"name\":\"电话问诊\"},{\"value\":2,\"name\":\"视频问诊\"}],\"doctorTitles\":[{\"value\":1,\"name\":\"主任医师\"},{\"value\":2,\"name\":\"副主任医师\"},{\"value\":3,\"name\":\"主治医师\"},{\"value\":4,\"name\":\"住院医师\"}],\"numberRanges\":[{\"min\":0,\"max\":30,\"name\":\"0-30\"},{\"min\":31,\"max\":60,\"name\":\"31-60\"},{\"min\":61,\"max\":100,\"name\":\"61-100\"},{\"min\":100,\"name\":\"100以上\"}]},\"hospitalSortBar\":[{\"value\":1,\"name\":\"综合排序\"},{\"value\":2,\"name\":\"离我最近\"}],\"hospitalFilterBar\":{\"publicHospital\":\"公立医院\",\"register\":\"可挂号\",\"hospitalGrade\":\"三甲医院\"}}}";
    }

    private List<TenantLineDepartClientDTO> getqueryTenantLineDepartsByQuery() {
        String a = "{\"code\":\"0000\",\"data\":[{\"departLevel\":1,\"departName\":\"内科\",\"diseaseDesc\":\"糖尿病、高血压、高血脂、胃炎、冠心病\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/222303/4/15075/7318/625594e5E15e26bf7/3951c0d6c4fe7c90.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/102039/39/12684/3878/5e4d46daE53cc21b1/ef89f5967768c3e8.png\",\"id\":33,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"内分泌科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300078,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"消化内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300075,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"呼吸内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300072,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"神经内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300074,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"普通内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300106,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"心血管内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300073,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"老年病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300080,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"风湿免疫科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300079,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"血液科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300077,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"肾病内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300076,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"感染内科\",\"diseaseDesc\":\"新冠患者诊疗\",\"doctorVisible\":1,\"hot\":0,\"id\":7300241,\"parentId\":33,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"中医科\",\"diseaseDesc\":\"中医内、外、妇、男、儿全人群全方位综合调理治疗\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/147706/35/26660/4596/6255a5a7E2ca1a21e/3eed1ca7bcf2cc1c.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/96997/28/12530/3197/5e4d4609E25e1577e/005c109b003502c9.png\",\"id\":13,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"中医男科\",\"diseaseDesc\":\"中医男科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300224,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300037,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医儿科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300041,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医皮肤科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300043,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医骨科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300040,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医呼吸科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300133,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医妇产科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300039,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医消化科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300132,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300105,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医眼科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300038,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医肛肠科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300131,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医心身医学科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300126,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医神经内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300136,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医肝胆科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300127,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医肿瘤科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300044,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医心内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300135,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"针灸推拿科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300042,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医内分泌科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300114,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医乳腺科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300128,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医治未病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300112,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医耳鼻喉科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300130,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医康复科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300103,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医肾病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300113,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医周围血管病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300125,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医泌尿科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300129,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医风湿免疫科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300134,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医血液科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300137,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"中医老年病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300123,\"parentId\":13,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"皮肤性病科\",\"diseaseDesc\":\"尖锐湿疣、淋病、梅毒、痤疮、毛囊炎、带状疱疹\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/205625/19/21078/7954/6255a5c1E0388a9ee/d6e776a9c18e9d20.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/102687/6/12715/4814/5e4d4696E1cedc884/203f2b063ee4d8b1.png\",\"id\":4,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"皮肤科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300035,\"parentId\":4,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"性病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300036,\"parentId\":4,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿皮肤科\",\"diseaseDesc\":\"小儿皮肤常见疾病\",\"doctorVisible\":1,\"hot\":0,\"id\":7300239,\"parentId\":4,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"儿科\",\"diseaseDesc\":\"鹅口疮、小儿哮喘、小儿支气管炎、小儿腹泻\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/150238/39/25955/8785/6255a5caE12cc95e1/15efcb74845cb940.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/109853/3/6384/5064/5e4d467bEc7b40d62/1092bee3d7bf73e8.png\",\"id\":5,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"小儿内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300016,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿呼吸科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300121,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿消化科\",\"diseaseDesc\":\"小儿消化科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300203,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"新生儿科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300015,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿神经内科\",\"diseaseDesc\":\"小儿神经内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300204,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿血液科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300018,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿心脏科\",\"diseaseDesc\":\"小儿心脏科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300205,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿内分泌科\",\"diseaseDesc\":\"小儿内分泌科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300207,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿肾病科\",\"diseaseDesc\":\"小儿肾病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300206,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿免疫科\",\"diseaseDesc\":\"小儿免疫科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300208,\"parentId\":5,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"妇产科\",\"diseaseDesc\":\"月经不调、阴道炎、盆腔炎、不孕、子宫肌瘤、妊高症\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/111288/5/20468/5642/6255a5d5E2dc8e45e/7078a749b064c14d.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/105530/34/12730/3423/5e4d46adEfd64ff72/b0c261ed6f5498e8.png\",\"id\":6,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"妇科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300084,\"parentId\":6,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"产科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300085,\"parentId\":6,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"生殖健康与不孕症科\",\"diseaseDesc\":\"生殖健康与不孕症科\\n\",\"doctorVisible\":1,\"hot\":0,\"id\":7300086,\"parentId\":6,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"计划生育科\",\"diseaseDesc\":\"计划生育科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300202,\"parentId\":6,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"外科\",\"diseaseDesc\":\"胆结石、静脉曲张、胰腺炎、肾结石\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/150031/25/25278/6370/6255a5e5Ecf78d37f/b97a016e94110693.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/90467/4/12724/3403/5e4d4645Edc0c3834/87dee8366fa2a4a2.png\",\"id\":3,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"泌尿外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300025,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"普通外科\",\"diseaseDesc\":\"普通外科\\n\",\"doctorVisible\":1,\"hot\":0,\"id\":7300026,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"肛肠科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300032,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"乳腺外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300030,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"神经外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300027,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"胸外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300029,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"肝胆外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300024,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"心血管外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300028,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"整形外科\",\"diseaseDesc\":\"整形外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300201,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"烧伤科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300034,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"甲状腺外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300033,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"胃肠外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300104,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"血管外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300031,\"parentId\":3,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"男科\",\"diseaseDesc\":\"阳痿、早泄、勃起功能障碍、前列腺炎\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/89306/38/26149/6953/6255a5eeEe88388fe/f148126b9b9887de.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/87674/35/12704/4123/5e4d46c3E0d728902/ef34a0dbfdd93ac2.png\",\"id\":34,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"男科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300070,\"parentId\":34,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"骨科\",\"diseaseDesc\":\"颈椎病、腰间盘突出、骨质增生、肩周炎、关节炎\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/219576/15/8573/6477/6255a5fcE19ac0541/fc2fd2718047e518.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/105599/1/12850/4061/5e4d45e7Ee47a64f7/6ecc878a21f56a0f.png\",\"id\":11,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"足踝外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300119,\"parentId\":11,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"创伤科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300091,\"parentId\":11,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"关节科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300089,\"parentId\":11,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"脊柱科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300090,\"parentId\":11,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"手外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300122,\"parentId\":11,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"骨科\",\"diseaseDesc\":\"骨科综合\",\"doctorVisible\":1,\"hot\":0,\"id\":7300227,\"parentId\":11,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"精神心理科\",\"diseaseDesc\":\"癔症、焦虑症、强迫症、恐怖症、抑郁症、心理咨询\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/221094/27/14436/4892/6255a605E7b8f51a5/daaebee5290bb9c8.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/85235/38/12758/4708/5e4d465fE02dadf8b/608a8515021500bc.png\",\"id\":69,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"临床心理科\",\"diseaseDesc\":\"临床心理科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300088,\"parentId\":69,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"精神科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300087,\"parentId\":69,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"青少年儿童心理科\",\"diseaseDesc\":\"青少年儿童心理科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300222,\"parentId\":69,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"营养科\",\"diseaseDesc\":\"减重、提高免疫力、营养补充\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/125990/14/27418/5877/6255a613Ee4b86ccd/201d64cfc38fea8e.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/186546/7/20812/5326/612c4d64E8e6d88b5/a72b361014e5cdca.png\",\"id\":83,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"营养科\",\"diseaseDesc\":\"营养科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300228,\"parentId\":83,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"全科\",\"diseaseDesc\":\"慢病护理、疾病预防、全科室综合健康管理\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/99381/32/25638/5483/6255a61dE933e343f/d856bba7ff139b4b.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/193316/7/20790/5213/612c859bE7275876d/9e88f4498e03183f.png\",\"id\":85,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"全科\",\"diseaseDesc\":\"全科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300230,\"parentId\":85,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"耳鼻咽喉头颈外科\",\"diseaseDesc\":\"鼻炎、鼻窦炎、慢性咽炎、扁桃体炎\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/215779/28/17120/6473/6255a625E05e8a6cf/0a6f734960edb26c.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/96143/31/12698/3889/5e4d4628Ec0f1d152/3d06b1d261053993.png\",\"id\":7,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"耳鼻咽喉科\",\"diseaseDesc\":\"耳鼻咽喉科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300046,\"parentId\":7,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"头颈外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300047,\"parentId\":7,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿耳鼻咽喉科\",\"diseaseDesc\":\"小儿耳鼻咽喉科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300220,\"parentId\":7,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"眼科\",\"diseaseDesc\":\"白内障、青光眼、眼睑病、结膜炎、干眼症\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/210622/18/20518/7424/6255a630Ec89aa57e/32ae5c0df75ebb4c.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/84726/30/12614/4192/5e4d45baE08383fd9/d2aa74dae9d32e69.png\",\"id\":2,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"眼科\",\"diseaseDesc\":\"眼科综合科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300216,\"parentId\":2,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"眼底科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300048,\"parentId\":2,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"视光中心\",\"doctorVisible\":1,\"hot\":0,\"id\":7300052,\"parentId\":2,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"角膜科\",\"diseaseDesc\":\"角膜炎 角膜变性\",\"doctorVisible\":1,\"hot\":0,\"id\":7300217,\"parentId\":2,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"青光眼科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300049,\"parentId\":2,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"白内障科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300051,\"parentId\":2,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿眼科\",\"diseaseDesc\":\"小儿眼科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300219,\"parentId\":2,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"眼整形科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300053,\"parentId\":2,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"眼外伤科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300050,\"parentId\":2,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"口腔科\",\"diseaseDesc\":\"牙周炎、龋齿、牙颌畸形、牙髓炎、口腔粘膜白斑\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/217169/16/16543/7261/6255a63dE4e1a85e0/928eda1ad26467c7.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/90202/20/12512/4282/5e4d456eEce290b41/8012a62943a45cdf.png\",\"id\":68,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"口腔综合科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300110,\"parentId\":68,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"牙周科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300059,\"parentId\":68,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"颌面外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300054,\"parentId\":68,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"牙体牙髓科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300058,\"parentId\":68,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"口腔修复科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300055,\"parentId\":68,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"儿童口腔科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300061,\"parentId\":68,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"种植科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300057,\"parentId\":68,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"正畸科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300056,\"parentId\":68,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"口腔黏膜科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300060,\"parentId\":68,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"小儿外科\",\"diseaseDesc\":\"疝气、血管瘤、外伤、先天性心脏病、包皮过长、包茎、先天畸形\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/112243/34/23834/4733/6255a646Ea8305c12/bb966460f1efbd84.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/200959/38/1183/4849/61138cb1Efac46a58/7fe3f3f688d098a2.png\",\"id\":81,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"小儿外科\",\"diseaseDesc\":\"小儿外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300211,\"parentId\":81,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿骨科\",\"diseaseDesc\":\"小儿骨科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300213,\"parentId\":81,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿泌尿科\",\"diseaseDesc\":\"小儿泌尿科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300214,\"parentId\":81,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿心胸外科\",\"diseaseDesc\":\"小儿心胸外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300212,\"parentId\":81,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿神经外科\",\"diseaseDesc\":\"小儿神经外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300215,\"parentId\":81,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"儿童保健科\",\"diseaseDesc\":\"儿童生长发育、身高、体重、微量元素、语言、心理发育等方面的线上咨询与私人医生服务\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/223650/34/9581/8143/6255a665E3ebbbc74/e86f232a96a484d1.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/192608/35/20951/7480/612c7edbE4938188f/594b5c00e25348b2.png\",\"id\":80,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"小儿保健科\",\"diseaseDesc\":\"小儿保健科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300209,\"parentId\":80,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"小儿康复科\",\"diseaseDesc\":\"小儿康复科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300210,\"parentId\":80,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"肿瘤科\",\"diseaseDesc\":\"宫颈癌、胃癌、乳腺癌、肺癌、淋巴癌\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/131413/8/27412/8501/6255a65eE8ec29a71/d1f1ea1f4f9e6ef9.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/105848/36/12864/5092/5e4d459cEb15b2a7a/552993d1ffb49898.png\",\"id\":12,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"肿瘤内科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300081,\"parentId\":12,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"肿瘤外科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300082,\"parentId\":12,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"肿瘤妇科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300144,\"parentId\":12,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"骨肿瘤科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300145,\"parentId\":12,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"介入与放疗中心\",\"doctorVisible\":1,\"hot\":0,\"id\":7300083,\"parentId\":12,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"中西医结合科\",\"diseaseDesc\":\"内科疑难杂病、老年慢性疾病、中医体质调理\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/182107/31/23151/4798/6255a670E043298dd/4aec90d201a39f69.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/204432/7/3722/4738/612c822dE479af73d/946a185dcc2f0207.png\",\"id\":82,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"中西医结合科\",\"diseaseDesc\":\"中西医结合科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300226,\"parentId\":82,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"预防保健科\",\"diseaseDesc\":\"疫苗接种\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/105091/39/28181/5077/6255a69cE3a070bb8/253a98b36dd3b78f.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/195254/18/15745/5917/610792c1Ea90c2695/cc6b38d04cf6d490.png\",\"id\":86,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"预防保健科\",\"diseaseDesc\":\"疫苗接种\",\"doctorVisible\":1,\"hot\":0,\"id\":7300231,\"parentId\":86,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"医学影像科\",\"diseaseDesc\":\"影像诊断、CT/PETCT、MRI、超声、核医学\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/104481/4/28272/6820/6255a6b0E8e50bdc0/bd38a29dbd7c6d00.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/197699/36/5576/6475/612c8718E7087c3b3/8b50ced710b74a9e.png\",\"id\":87,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"放射科\",\"diseaseDesc\":\"放射科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300232,\"parentId\":87,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"超声科\",\"diseaseDesc\":\"超声科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300233,\"parentId\":87,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"核医学科\",\"diseaseDesc\":\"核医学科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300234,\"parentId\":87,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"医疗美容科\",\"diseaseDesc\":\"眼眉整形、口唇整形、鼻整形、吸脂、除皱美容\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/135152/36/20766/9186/6255a6baEe337d302/4c0454f96d6b881e.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/86293/40/12880/5072/5e4d4556Ecfe19d49/398e650137faf478.png\",\"id\":7300097,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"医疗美容科\",\"diseaseDesc\":\"医疗美容科\\n\",\"doctorVisible\":1,\"hot\":0,\"id\":7300099,\"parentId\":7300097,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"康复医学科\",\"diseaseDesc\":\"神经康复、运动康复、肿瘤康复、呼吸康复\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/92206/30/25739/4892/6255a6c6E4fb41682/d3013ff4f79f3239.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/201467/35/4037/5419/612c8560E1f6924e9/1027144025788d95.png\",\"id\":84,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"康复医学科\",\"diseaseDesc\":\"康复医学科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300229,\"parentId\":84,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"药学门诊\",\"diseaseDesc\":\"用药指导及咨询\",\"doctorVisible\":1,\"hot\":0,\"iconUrl\":\"jfs/t1/110098/5/28722/2797/62a1924fEb150a407/2ef6c55b17fad31c.png\",\"id\":91,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"药学门诊\",\"diseaseDesc\":\"用药咨询和用药指导\",\"doctorVisible\":1,\"hot\":0,\"id\":7300240,\"parentId\":91,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"疼痛科\",\"diseaseDesc\":\"疼痛、癌痛、神经痛、骨痛、腰腿痛\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/221644/20/15273/6753/6255a6d1Ed7055387/c58fbe1403f0c481.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/191573/36/20777/6533/612c4dc9Ecd950682/e67b69c9dd0c728e.png\",\"id\":89,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"疼痛科\",\"diseaseDesc\":\"疼痛科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300236,\"parentId\":89,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"传染科\",\"diseaseDesc\":\"病毒性肝炎、肝硬化、肝纤维化等各类肝病\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/129513/14/23099/7938/6255a6dbE52005de2/7304d328ffb90230.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/220549/18/6147/4997/61a5cc14Ec435659c/82d869002b2520ad.png\",\"id\":90,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"传染科\",\"diseaseDesc\":\"传染科常见疾病\",\"doctorVisible\":1,\"hot\":0,\"id\":7300238,\"parentId\":90,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"肝病科\",\"diseaseDesc\":\"肝病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300237,\"parentId\":90,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"病理科\",\"diseaseDesc\":\"病理诊断、软组织病理、病理报告解读\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/211288/12/20448/2948/6255a6e5E2e6d335d/082603efa397df46.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/194944/18/19861/5569/612617ecE1c381eee/00f23db77d488f01.png\",\"id\":88,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"病理科\",\"diseaseDesc\":\"病理报告解读\",\"doctorVisible\":1,\"hot\":0,\"id\":7300235,\"parentId\":88,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":1,\"departName\":\"其他科\",\"diseaseDesc\":\"感染科、营养科、康复科\",\"doctorVisible\":1,\"extAttr\":\"{\\\"fastDiagIcon\\\":\\\"jfs/t1/112367/26/20239/5637/6255a70eEcdb15a0c/d1658123f5d8ae94.png\\\"}\",\"hot\":0,\"iconUrl\":\"jfs/t1/85425/35/12791/3763/5e4d4501E3545a357/dbcd064a4e24249c.png\",\"id\":35,\"parentId\":0,\"patientVisible\":1,\"state\":1,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"结核病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300064,\"parentId\":35,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"急诊科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300120,\"parentId\":35,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"运动医学科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300068,\"parentId\":35,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"药剂科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300117,\"parentId\":35,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"护理咨询\",\"doctorVisible\":1,\"hot\":0,\"id\":7300115,\"parentId\":35,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"健康管理科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300116,\"parentId\":35,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"职业地方病科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300069,\"parentId\":35,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"麻醉科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300142,\"parentId\":35,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118},{\"departLevel\":2,\"departName\":\"高压氧科\",\"doctorVisible\":1,\"hot\":0,\"id\":7300065,\"parentId\":35,\"patientVisible\":1,\"state\":1,\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"tenantCode\":\"JD8888\",\"tenantLineId\":702188025370118}],\"msg\":\"OK\",\"success\":true}";
        JSONObject jsonObject = JSONObject.parseObject(a);
        JSONArray jsonArray = jsonObject.getJSONArray("data");
        List<TenantLineDepartClientDTO> list = jsonArray.toJavaList(TenantLineDepartClientDTO.class);
        return list;
    }

    private String getBar() {
        return "{\n" +
                "  \"doctorSortBar\": [\n" +
                "    {\n" +
                "      \"value\": 1,\n" +
                "      \"name\": \"综合排序\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"value\": 2,\n" +
                "      \"name\": \"接诊人次优先\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"value\": 3,\n" +
                "      \"name\": \"好评优先\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"value\": 5,\n" +
                "      \"name\": \"响应速度优先\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"doctorFilterBar\": {\n" +
                "    \"hospitalGrade\": \"三甲医院\",\n" +
                "    \"famous\": \"名医\",\n" +
                "    \"openRx\": \"可处方\",\n" +
                "    \"local\": \"本地\",\n" +
                "    \"strongRec\": \"力荐\",\n" +
                "    \"selfEmployedDoc\": \"自营医生\",\n" +
                "    \"serviceTypes\": [\n" +
                "      {\n" +
                "        \"value\": 1,\n" +
                "        \"name\": \"图文问诊\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"value\": 1009,\n" +
                "        \"name\": \"限次图文\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"value\": 3,\n" +
                "        \"name\": \"电话问诊\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"value\": 19,\n" +
                "        \"name\": \"门诊加号\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"value\": 8,\n" +
                "        \"name\": \"私人医生\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"value\": 2,\n" +
                "        \"name\": \"视频问诊\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"value\": 13,\n" +
                "        \"name\": \"团队问诊\"\n" +
                "      }\n" +
                "    ],\n" +
                "    \"doctorTitles\": [\n" +
                "      {\n" +
                "        \"value\": 1,\n" +
                "        \"name\": \"主任医师\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"value\": 2,\n" +
                "        \"name\": \"副主任医师\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"value\": 3,\n" +
                "        \"name\": \"主治医师\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"value\": 4,\n" +
                "        \"name\": \"住院医师\"\n" +
                "      }\n" +
                "    ],\n" +
                "    \"numberRanges\": [\n" +
                "      {\n" +
                "        \"min\": 0,\n" +
                "        \"max\": 30,\n" +
                "        \"name\": \"0-30\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"min\": 31,\n" +
                "        \"max\": 60,\n" +
                "        \"name\": \"31-60\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"min\": 61,\n" +
                "        \"max\": 100,\n" +
                "        \"name\": \"61-100\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"min\": 100,\n" +
                "        \"name\": \"100以上\"\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  \"hospitalSortBar\": [\n" +
                "    {\n" +
                "      \"value\": 1,\n" +
                "      \"name\": \"综合排序\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"value\": 2,\n" +
                "      \"name\": \"离我最近\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"hospitalFilterBar\": {\n" +
                "    \"publicHospital\": \"公立医院\",\n" +
                "    \"register\": \"可挂号\",\n" +
                "    \"hospitalGrade\": \"三甲医院\"\n" +
                "  }\n" +
                "}";
    }
}
