package com.jd.newnethp.diag.front.center.locallife;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivitySkuInfoDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.LocalLifeServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail.DoctorServiceLowestPriceImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/25 11:15
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class LocalLifeTest {
    @Mock
    private DeductionInfoRpc deductionInfoRpc;
    @Mock
    private DuccUtil duccUtil;
    @InjectMocks
    private DoctorServiceLowestPriceImpl doctorServiceLowestPriceImpl;
    @InjectMocks
    private LocalLifeServiceImpl localLifeServiceImpl;

    @Test
    public void duplicateRemovalDoctorIds(){

        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(1L);
        doctorIds.add(4L);
        doctorIds.add(4L);
        doctorIds.add(3L);
        List<Long> longs = localLifeServiceImpl.duplicateRemovalDoctorIds(doctorIds);
        Assert.assertTrue(longs.size() == 3);
    }

    @Test
    public void priceRevision(){

        String aa ="{\n" +
                "    \"doctorDetailConfig\":{\n" +
                "        \"doctorHead\":{\n" +
                "            \"doctorServiceDataConfig\":{\n" +
                "                \"showFlag\":\"true\",\n" +
                "                \"showActivityFlag\":\"true\"\n" +
                "            },\n" +
                "            \"tag\":[\n" +
                "                {\n" +
                "                    \"tagContent\":\"三甲\",\n" +
                "                    \"showRule\":\"compareString('${doctor.hospitalGradeId}','3')\",\n" +
                "                    \"showRuleNew\":\"strEq(doctor.hospitalGradeId,'3')\",\n" +
                "                    \"tagType\":1,\n" +
                "                    \"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAB4AAAAkCAMAAACpD3pbAAAAeFBMVEUAAAAfifkfiPkgifkgiPkgiPkfiPkfifgfifkiivgji/8lj/8ykf8fiPggifkgifkgifkhjPogifggifkfiPgfifgfifkhiPggivofifkhi/gjiPskjPkgj/8gifggiPghivsfiPj1+PuKwPlrsPnw9vuOw/nr8/uztbwJAAAAIXRSTlMA+/WG+PHu6rElHRQK5dfSrDHh2MOcj3RgWU06KhDCuT2EXN+NAAAAy0lEQVQ4y6XTyQ6DIBSF4aPYOg8dnLUtOL3/G7YhGsUCLvw3hHwhdwFgW00eD1JDVlClNuXZaRWI5heOSTeZTuEv5uZPKumZuz8kEVUWEVBtejZgCPu+13HPWK/hjrFuu7dgnWDziM0TfJl5HJjQMM584evEdk0L605fOctnc76eYPuIIx3HIDom8Cz1fVseQNSvhQAIYqoo5r/BC+UaeuA1d5neG8z5zr86PtZKW8SwhFCbGSsaWYt9brJo4kLW7c2H3qDq80oEPOoLqaFpFzHlFfoAAAAASUVORK5CYII=\"\n" +
                "                },\n" +
                "                {\n" +
                "                    \"tagContent\":\"可开方\",\n" +
                "                    \"showRule\":\"compareString('${doctor.fastRx}','true')\",\n" +
                "                    \"showRuleNew\":\"strEq(doctor.fastRx,'true')\",\n" +
                "                    \"tagType\":1,\n" +
                "                    \"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAhCAMAAABkz+JgAAAAtFBMVEUAAAAgifkfivofivkji/4fiPggifkii/sgiPkgifkgifkfifofiPkfifkeifkhivogifogivkwr/8giPkfifkfiPgfifofifkgifkgifkgiPkhifspj/8rlf8kkv8giPkgi/sgiv8fiPj1+PsukPjx9/vV6Put0vqCvPpQovnu9fve7PvF3/q21/qHvvp6uPpssflgqvlbqPg1lfjj7/vh7vu82vufy/qQxPllrflLn/kpjfhGXmxNAAAAInRSTlMAgL+JIeeyNfnwevje18xmXk0F0MW/taSGdlhFGQwHn0AYagQ+EwAAATNJREFUOMvN0tlSwkAQheEegwmJ7DuIqKcjmwoI7r7/e9lNMmZxSm79Ciah+GvSlYQSHe8cJdVeQAUeHMJpoTmHS5MSoyr+VquQJCdEhJOMNkTHcsfMLzHEcs0LPZ4RmWLzxGIvJ3s5zt0N4jXzEjg8M999uhr1wLw4rrxFqenY5k2v8S7JI2wzAiK9e4FttvL3h3zv45/GB5q6eLZZsUwinxUSfboNdYuJnN+kzRcLnTs1mA2AOhE15Id9pHPOhhGNuixtaSq557mww2RkEI0asDZ2GOtiTKmJL3ult3qTC7pehXJaUAd+zZJ6h0p8qF2c7RJQ2VUXRS2i35GfL8I2ObVqsIYyrNusfa1BbWwLt+TlpP/QTJvGGG36xkSXziQIkTd0NT0UuXaqlprIOW2mOPk368VaThNW3n4AAAAASUVORK5CYII=\"\n" +
                "                },\n" +
                "                {\n" +
                "                    \"tagContent\":\"不可开方\",\n" +
                "                    \"showRule\":\"compareString('${doctor.fastRx}','false')\",\n" +
                "                    \"showRuleNew\":\"strEq(doctor.fastRx,'false')\",\n" +
                "                    \"tagType\":5,\n" +
                "                    \"tagBackgroundUrl\":\"\"\n" +
                "                }\n" +
                "            ]\n" +
                "        },\n" +
                "        \"floor\":[\n" +
                "            \"doctorHead\",\n" +
                "            \"lowestPrice\"\n" +
                "        ]\n" +
                "    },\n" +
                "    \"doctorModuleList\":[\n" +
                "        \"doctorHead\",\n" +
                "        \"lowestPrice\"\n" +
                "    ],\n" +
                "    \"pin\":\"彭德满\"\n" +
                "}";

        DoctorDetailModuleDTO doctorDetailModuleDTO = JsonUtil.parseObject(aa, DoctorDetailModuleDTO.class);

        String aaaaa= "{\n" +
                "    \"doctorActivity\":[\n" +
                "        {\n" +
                "            \"doctorId\":311112118325,\n" +
                "            \"doctorSkuLists\":[\n" +
                "                {\n" +
                "                    \"activityId\":942017204795522,\n" +
                "                    \"activityName\":\"纽迪希亚义诊\",\n" +
                "                    \"activityPrice\":0,\n" +
                "                    \"activityType\":1,\n" +
                "                    \"deadTime\":1659196800000,\n" +
                "                    \"doctorActivityScope\":\"小儿皮肤科\",\n" +
                "                    \"effectiveTime\":1656604800000,\n" +
                "                    \"relationSku\":9320943,\n" +
                "                    \"remainingNum\":0,\n" +
                "                    \"roundTimes\":10,\n" +
                "                    \"skuId\":9816054\n" +
                "                }\n" +
                "            ]\n" +
                "        }\n" +
                "    ],\n" +
                "    \"doctorId\":311112118325,\n" +
                "    \"pin\":\"ZSDLC\",\n" +
                "    \"status\":-1\n" +
                "}";

        QueryDoctorDetailParam queryDoctorDetailParam = JsonUtil.parseObject(aaaaa, QueryDoctorDetailParam.class);

        Long doctorId = 311112118325L;
        BigDecimal lowestJdPrice = new BigDecimal(0.1);

        BigDecimal bigDecimal = doctorServiceLowestPriceImpl.priceRevision(doctorId, lowestJdPrice, doctorDetailModuleDTO,queryDoctorDetailParam);
        Assert.assertTrue(bigDecimal.compareTo(lowestJdPrice) < 0);
    }

    @Test
    public void reorderingDoctorDetailResponses(){

        List<Long> doctorIds = new ArrayList<>();

        doctorIds.add(335612515613L);
        doctorIds.add(285611606412L);

        String aaaaaa = "[\n" +
                "    {\n" +
                "        \"departmentId\":3,\n" +
                "        \"doctorId\":285611606412,\n" +
                "        \"doctorPin\":\"810514769_m\",\n" +
                "        \"doctorProfession\":true,\n" +
                "        \"doctorServiceDataList\":[\n" +
                "            {\n" +
                "                \"content\":\"100%\",\n" +
                "                \"title\":\"好评率\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"content\":\"220\",\n" +
                "                \"title\":\"接诊人数\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"content\":\"30\",\n" +
                "                \"title\":\"平均等待\",\n" +
                "                \"unit\":\"分钟\"\n" +
                "            }\n" +
                "        ],\n" +
                "        \"doctorTagList\":[\n" +
                "            {\n" +
                "                \"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAB4AAAAkCAMAAACpD3pbAAAAeFBMVEUAAAAfifkfiPkgifkgiPkgiPkfiPkfifgfifkiivgji/8lj/8ykf8fiPggifkgifkgifkhjPogifggifkfiPgfifgfifkhiPggivofifkhi/gjiPskjPkgj/8gifggiPghivsfiPj1+PuKwPlrsPnw9vuOw/nr8/uztbwJAAAAIXRSTlMA+/WG+PHu6rElHRQK5dfSrDHh2MOcj3RgWU06KhDCuT2EXN+NAAAAy0lEQVQ4y6XTyQ6DIBSF4aPYOg8dnLUtOL3/G7YhGsUCLvw3hHwhdwFgW00eD1JDVlClNuXZaRWI5heOSTeZTuEv5uZPKumZuz8kEVUWEVBtejZgCPu+13HPWK/hjrFuu7dgnWDziM0TfJl5HJjQMM584evEdk0L605fOctnc76eYPuIIx3HIDom8Cz1fVseQNSvhQAIYqoo5r/BC+UaeuA1d5neG8z5zr86PtZKW8SwhFCbGSsaWYt9brJo4kLW7c2H3qDq80oEPOoLqaFpFzHlFfoAAAAASUVORK5CYII=\",\n" +
                "                \"tagContent\":\"三甲\",\n" +
                "                \"tagSort\":0,\n" +
                "                \"tagType\":1\n" +
                "            },\n" +
                "            {\n" +
                "                \"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAhCAMAAABkz+JgAAAAtFBMVEUAAAAgifkfivofivkji/4fiPggifkii/sgiPkgifkgifkfifofiPkfifkeifkhivogifogivkwr/8giPkfifkfiPgfifofifkgifkgifkgiPkhifspj/8rlf8kkv8giPkgi/sgiv8fiPj1+PsukPjx9/vV6Put0vqCvPpQovnu9fve7PvF3/q21/qHvvp6uPpssflgqvlbqPg1lfjj7/vh7vu82vufy/qQxPllrflLn/kpjfhGXmxNAAAAInRSTlMAgL+JIeeyNfnwevje18xmXk0F0MW/taSGdlhFGQwHn0AYagQ+EwAAATNJREFUOMvN0tlSwkAQheEegwmJ7DuIqKcjmwoI7r7/e9lNMmZxSm79Ciah+GvSlYQSHe8cJdVeQAUeHMJpoTmHS5MSoyr+VquQJCdEhJOMNkTHcsfMLzHEcs0LPZ4RmWLzxGIvJ3s5zt0N4jXzEjg8M999uhr1wLw4rrxFqenY5k2v8S7JI2wzAiK9e4FttvL3h3zv45/GB5q6eLZZsUwinxUSfboNdYuJnN+kzRcLnTs1mA2AOhE15Id9pHPOhhGNuixtaSq557mww2RkEI0asDZ2GOtiTKmJL3ult3qTC7pehXJaUAd+zZJ6h0p8qF2c7RJQ2VUXRS2i35GfL8I2ObVqsIYyrNusfa1BbWwLt+TlpP/QTJvGGG36xkSXziQIkTd0NT0UuXaqlprIOW2mOPk368VaThNW3n4AAAAASUVORK5CYII=\",\n" +
                "                \"tagContent\":\"可开方\",\n" +
                "                \"tagSort\":0,\n" +
                "                \"tagType\":1\n" +
                "            }\n" +
                "        ],\n" +
                "        \"famous\":false,\n" +
                "        \"fastRx\":true,\n" +
                "        \"hospitalId\":15010074458,\n" +
                "        \"hospitalName\":\"国家电网公司北京电力医院\",\n" +
                "        \"imageUrl\":\"jfs/t1/157614/31/4946/62663/601254ccEf22159cc/15a5631bd8e655cb.jpg\",\n" +
                "        \"isStar\":false,\n" +
                "        \"lowestJdPrice\":49,\n" +
                "        \"name\":\"郭正飞\",\n" +
                "        \"professionName\":\"医生\",\n" +
                "        \"professionType\":1,\n" +
                "        \"riskDoctor\":0,\n" +
                "        \"secondDepartId\":7300025,\n" +
                "        \"secondDepartName\":\"泌尿外科\",\n" +
                "        \"sectionName\":\"泌尿外科\",\n" +
                "        \"star\":false,\n" +
                "        \"status\":1,\n" +
                "        \"teacherId\":3,\n" +
                "        \"teacherTitle\":\"主治医师\",\n" +
                "        \"tenantId\":\"JD8888\"\n" +
                "    },\n" +
                "    {\n" +
                "        \"departmentId\":69,\n" +
                "        \"doctorId\":335612515613,\n" +
                "        \"doctorPin\":\"jd_7bcff2f106055\",\n" +
                "        \"doctorProfession\":true,\n" +
                "        \"doctorServiceDataList\":[\n" +
                "            {\n" +
                "                \"content\":\"100%\",\n" +
                "                \"title\":\"好评率\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"content\":\"2\",\n" +
                "                \"title\":\"接诊人数\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"content\":\"15\",\n" +
                "                \"title\":\"平均等待\",\n" +
                "                \"unit\":\"分钟\"\n" +
                "            }\n" +
                "        ],\n" +
                "        \"doctorTagList\":[\n" +
                "            {\n" +
                "                \"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAB4AAAAkCAMAAACpD3pbAAAAeFBMVEUAAAAfifkfiPkgifkgiPkgiPkfiPkfifgfifkiivgji/8lj/8ykf8fiPggifkgifkgifkhjPogifggifkfiPgfifgfifkhiPggivofifkhi/gjiPskjPkgj/8gifggiPghivsfiPj1+PuKwPlrsPnw9vuOw/nr8/uztbwJAAAAIXRSTlMA+/WG+PHu6rElHRQK5dfSrDHh2MOcj3RgWU06KhDCuT2EXN+NAAAAy0lEQVQ4y6XTyQ6DIBSF4aPYOg8dnLUtOL3/G7YhGsUCLvw3hHwhdwFgW00eD1JDVlClNuXZaRWI5heOSTeZTuEv5uZPKumZuz8kEVUWEVBtejZgCPu+13HPWK/hjrFuu7dgnWDziM0TfJl5HJjQMM584evEdk0L605fOctnc76eYPuIIx3HIDom8Cz1fVseQNSvhQAIYqoo5r/BC+UaeuA1d5neG8z5zr86PtZKW8SwhFCbGSsaWYt9brJo4kLW7c2H3qDq80oEPOoLqaFpFzHlFfoAAAAASUVORK5CYII=\",\n" +
                "                \"tagContent\":\"三甲\",\n" +
                "                \"tagSort\":0,\n" +
                "                \"tagType\":1\n" +
                "            },\n" +
                "            {\n" +
                "                \"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAhCAMAAABkz+JgAAAAtFBMVEUAAAAgifkfivofivkji/4fiPggifkii/sgiPkgifkgifkfifofiPkfifkeifkhivogifogivkwr/8giPkfifkfiPgfifofifkgifkgifkgiPkhifspj/8rlf8kkv8giPkgi/sgiv8fiPj1+PsukPjx9/vV6Put0vqCvPpQovnu9fve7PvF3/q21/qHvvp6uPpssflgqvlbqPg1lfjj7/vh7vu82vufy/qQxPllrflLn/kpjfhGXmxNAAAAInRSTlMAgL+JIeeyNfnwevje18xmXk0F0MW/taSGdlhFGQwHn0AYagQ+EwAAATNJREFUOMvN0tlSwkAQheEegwmJ7DuIqKcjmwoI7r7/e9lNMmZxSm79Ciah+GvSlYQSHe8cJdVeQAUeHMJpoTmHS5MSoyr+VquQJCdEhJOMNkTHcsfMLzHEcs0LPZ4RmWLzxGIvJ3s5zt0N4jXzEjg8M999uhr1wLw4rrxFqenY5k2v8S7JI2wzAiK9e4FttvL3h3zv45/GB5q6eLZZsUwinxUSfboNdYuJnN+kzRcLnTs1mA2AOhE15Id9pHPOhhGNuixtaSq557mww2RkEI0asDZ2GOtiTKmJL3ult3qTC7pehXJaUAd+zZJ6h0p8qF2c7RJQ2VUXRS2i35GfL8I2ObVqsIYyrNusfa1BbWwLt+TlpP/QTJvGGG36xkSXziQIkTd0NT0UuXaqlprIOW2mOPk368VaThNW3n4AAAAASUVORK5CYII=\",\n" +
                "                \"tagContent\":\"可开方\",\n" +
                "                \"tagSort\":0,\n" +
                "                \"tagType\":1\n" +
                "            }\n" +
                "        ],\n" +
                "        \"famous\":false,\n" +
                "        \"fastRx\":true,\n" +
                "        \"hospitalId\":15710708402,\n" +
                "        \"hospitalName\":\"中国医学科学院北京协和医院西院\",\n" +
                "        \"imageUrl\":\"jfs/t1/189883/3/25800/99909/62a7e96dEaa880bc7/d1a8543c1417c078.jpg\",\n" +
                "        \"isStar\":false,\n" +
                "        \"lowestJdPrice\":0,\n" +
                "        \"name\":\"测试老王\",\n" +
                "        \"professionName\":\"医生\",\n" +
                "        \"professionType\":1,\n" +
                "        \"riskDoctor\":0,\n" +
                "        \"secondDepartId\":7300087,\n" +
                "        \"secondDepartName\":\"精神科\",\n" +
                "        \"sectionName\":\"精神科\",\n" +
                "        \"star\":false,\n" +
                "        \"status\":1,\n" +
                "        \"teacherId\":1,\n" +
                "        \"teacherTitle\":\"主任医师\",\n" +
                "        \"tenantId\":\"JD8888\"\n" +
                "    }\n" +
                "]";
        List<DoctorDetailConfigDTO> doctorDetailConfigDTOS = JsonUtil.parseArray(aaaaaa, DoctorDetailConfigDTO.class);

        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        List<DoctorDetailConfigDTO> doctorDetailConfigDTOS1 = localLifeServiceImpl.reorderingDoctorDetailResponses(doctorIds, doctorDetailConfigDTOS);

        Assert.assertTrue(doctorDetailConfigDTOS1.get(0).getDoctorId().equals(335612515613L));
    }



}
