package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class GetExpertStudioDiseaseListScriptTest {
    @InjectMocks
    private GetExpertStudioDiseaseListScript script;

    @Mock
    private DuccUtil duccUtil;
    @Mock
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;
    @Mock
    private JimRedisService jimRedisService;

    List<DoctorInfoClientDTO> doctorDtoList = new ArrayList<>();

    @Before
    public void initDoctorRpcRes() {
//        List<DoctorInfoClientDTO> doctorDtoList = new ArrayList<>();
        DoctorInfoClientDTO dto = new DoctorInfoClientDTO();
        doctorDtoList.add(dto);
        dto.setDocName("刘涛");
        dto.setDocHeadPic("jfs/t1/181565/2/1018/37188/60861312Ebc109072/331d54835e43b4bf.jpg");
        dto.setDocId(285911630411L);
        dto.setHospitalName("空军军医大学唐都医院");
        dto.setDocTitleName("副主任医师");
        List<DoctorServiceInfoClientDTO> doctorServiceInfoList = new ArrayList<>();
        dto.setDoctorServiceInfoList(doctorServiceInfoList);

        DoctorServiceInfoClientDTO s1 = new DoctorServiceInfoClientDTO();
        s1.setJdPrice(BigDecimal.valueOf(90));
        s1.setOnSellStatus(8);
        s1.setServiceTypeId(1);
        s1.setBusinessTypeId(0);
        s1.setSceneCode("basic");
        DoctorServiceInfoClientDTO s2 = new DoctorServiceInfoClientDTO();
        s2.setJdPrice(BigDecimal.valueOf(79));
        s2.setOnSellStatus(8);
        s2.setServiceTypeId(2);
        s2.setBusinessTypeId(0);
        s2.setSceneCode("basic");
        DoctorServiceInfoClientDTO s3 = new DoctorServiceInfoClientDTO();
        s3.setJdPrice(BigDecimal.valueOf(95));
        s3.setOnSellStatus(8);
        s3.setServiceTypeId(3);
        s3.setBusinessTypeId(0);
        s3.setSceneCode("basic");
        doctorServiceInfoList.add(s1);
        doctorServiceInfoList.add(s2);
        doctorServiceInfoList.add(s3);
    }

    @Test
    public void testRunWithoutCache() {
        Mockito.when(jimRedisService.get(Mockito.any())).thenReturn(null);
        Mockito.when(duccUtil.getStringConfig(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn("{\"subtitle\":\"知名专家·专治疑难杂症\",\"cornerImg\":\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/107567/17/44344/3548/64f584ebF4ad3594e/a71dde846069e3f1.png\",\"title\":\"专家工作室5\",\"diseaseList\":[{\"diseaseName\":\"黄褐斑\",\"doctorList\":[{\"committee\":\"上海市药理学会皮肤药理专业委员会副主任委员\",\"doctorId\":285911630411,\"studioName\":\"刘涛黄褐斑工作室\",\"url\":\"https://pro.m.jd.com/mall/active/vJkkNTYGnx94xnsd3DSHBGYAAAv/index.html\"}]},{\"diseaseName\":\"梅毒\",\"doctorList\":[{\"committee\":\"中华医学会皮肤性病学分会青委会委员\",\"doctorId\":259010976644,\"studioName\":\"应作霖梅毒工作室\",\"url\":\"https://pro.m.jd.com/mall/active/TVHzXfdK644EBwqyzB4XhgvaVPY/index.html\"}]},{\"diseaseName\":\"疣&HPV\",\"doctorList\":[{\"committee\":\"中国性病艾滋病防治协会理事\",\"doctorId\":269311201330,\"studioName\":\"高广程HPV工作室\",\"url\":\"https://pro.m.jd.com/mall/active/vUdx6XKwatzuSjDXC1Ac73GfRZm/index.html?babelChannel=ttt3\"},{\"committee\":\"中国医师协会皮肤科医师分会委员\",\"doctorId\":264311081889,\"studioName\":\"伦文辉疣&HPV工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3tt1WggVCDdA5t5Wo4bUggiERGQQ/index.html\"},{\"committee\":\"中华医学会皮肤性病学分会学组委员\",\"doctorId\":267311135845,\"studioName\":\"吴焱HPV工作室\",\"url\":\"https://pro.m.jd.com/mall/active/33wVUGrfDkqGnCBbPvFDaAnQibjE/index.html\"},{\"committee\":\"北京整合医学会皮肤科分会委员\",\"doctorId\":178910128806,\"studioName\":\"徐宏俊疣工作室\",\"url\":\"https://pro.m.jd.com/mall/active/27fNmszs5tMrBzU3SJWULA6USmLM/index.html\"}]},{\"diseaseName\":\"痤疮\",\"doctorList\":[{\"committee\":\"中国医师协会皮肤科医师分会常委\",\"doctorId\":268611182314,\"studioName\":\"王秀丽重度痤疮工作室\",\"url\":\"https://pro.m.jd.com/mall/active/4GYxEw5US1CNbzpudC3odpALbubd/index.html\"},{\"committee\":\"中华预防医学会皮肤性病防控专委会常委\",\"doctorId\":266711122029,\"studioName\":\"吕雪莲痤疮工作室\",\"url\":\"https://pro.m.jd.com/mall/active/42nTY1M8z5pL7zYBQ1UcHquBKWaE/index.html\"},{\"doctorId\":165610043637,\"studioName\":\"王晓彦痤疮工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3ThFq8VBrDaRWy52YhMrb7q2ydN1/index.html\"},{\"committee\":\"中国整形美容协会激光美容分会委员\",\"doctorId\":274111279723,\"studioName\":\"朱小华痤疮工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3RnnUTbyWV4DQ1uVUZ1RAu1CeYVC/index.html\"},{\"committee\":\"中国医师协会玫瑰痤疮专业委员会委员\",\"doctorId\":369213625301,\"studioName\":\"吴意平痤疮工作室\",\"url\":\"https://pro.m.jd.com/mall/active/29VPxYS9WNVF1n8Z4t9SxP7Q8Lqr/index.html\"},{\"committee\":\"湖南省整形美容协会皮肤激光美容分会委员\",\"doctorId\":335112502757,\"studioName\":\"张静痤疮工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3sdUDYxPyLq1NoyYYWh1i7JfTLnF/index.html\"}]},{\"diseaseName\":\"白癜风\",\"doctorList\":[{\"doctorId\":361913350751,\"studioName\":\"马东来白癜风工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3hb2e6XxD2vqVxMGSFWh8ArUXeG2/index.html\"},{\"doctorId\":364613587378,\"studioName\":\"邢嬛白癜风工作室\",\"url\":\"https://pro.m.jd.com/mall/active/2fzZ3NYE2SbR8akFpRfxsN9CNa1p/index.html\"},{\"committee\":\"上海市药理学会皮肤药理专业委员会副主任委员\",\"doctorId\":250710836710,\"studioName\":\"吴建华白癜风工作室\",\"url\":\"https://pro.m.jd.com/mall/active/RtjqKmCo5osASVfJumC3d8ZEwQo/index.html\"}]},{\"diseaseName\":\"眼周皮肤病\",\"doctorList\":[{\"committee\":\"中国临床肿瘤学会黑色素瘤专家委员会专家委员\",\"doctorId\":293711787616,\"studioName\":\"彭洋眼周皮肤病工作室\",\"url\":\"https://pro.m.jd.com/mall/active/L7BHvKdvritk87KL6AyQjm6W62f/index.html\"}]},{\"diseaseName\":\"过敏性皮炎\",\"doctorList\":[{\"committee\":\"中华医学会皮肤性病学分会真菌病学组委员\",\"doctorId\":365313600412,\"studioName\":\"王英过敏性皮炎工作室\",\"url\":\"https://pro.m.jd.com/mall/active/4JK9oATdnJaHoiia7u8CYz7r7HPo/index.html\"}]},{\"diseaseName\":\"鲜红癍痣\",\"doctorList\":[{\"committee\":\"国际血管瘤和脉管畸形研究学会委员\",\"doctorId\":268811187046,\"studioName\":\"张斌鲜红斑痣工作室\",\"url\":\"https://pro.m.jd.com/mall/active/4RFZb8P6nrDxY1Hr3VBpE7yXwjho/index.html\"}]},{\"diseaseName\":\"小儿皮肤肿物\",\"doctorList\":[{\"committee\":\"中国优生优育协会儿童皮肤专业委员会主任委员\",\"doctorId\":176910113707,\"studioName\":\"刘晓雁小儿皮肤肿物工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3JJ3sMaevzL5fuAzfoAthP3nKjkV/index.html\"}]},{\"diseaseName\":\"脱发\",\"doctorList\":[{\"committee\":\"中国中药协会皮肤病药物研究专业委员会委员\",\"doctorId\":290111729609,\"studioName\":\"付兰芹雄性激素脱发工作室\",\"url\":\"https://pro.m.jd.com/mall/active/CuuSYitCC7RagnD4KX48XqiNKVQ/index.html\"},{\"committee\":\"国家自然科学基金评审专家\",\"doctorId\":361813350739,\"studioName\":\"刘原君毛发疾病工作室\",\"url\":\"https://pro.m.jd.com/mall/active/nv6ZGmYzfwhA8n4PsVuXcgmhL59/index.html\"}]},{\"diseaseName\":\"银屑病\",\"doctorList\":[{\"committee\":\"中国中西医结合学会皮肤病分会激光美容专业委员\",\"doctorId\":267711154815,\"studioName\":\"张春玲银屑病工作室\",\"url\":\"https://pro.m.jd.com/mall/active/eCTMy3qbKUSWovGWkgaJGVnV7Qm/index.html\"},{\"committee\":\"中国中西医结合学会皮肤性病学分会免疫学组委员\",\"doctorId\":365913599764,\"studioName\":\"邢晓婧银屑病工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3kueK7YhzKyr64vSDDGukMaYCoLe/index.html\"},{\"committee\":\"中华医学会皮肤性病学分会银屑病研究中心专家\",\"doctorId\":281011450050,\"studioName\":\"关欣银屑病工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3VJsCzgsPjQGFVwiVQWxRJs9S9fq/index.html\"},{\"committee\":\"北京围手术期医学研究会皮肤修复与医学美容专委会委员\",\"doctorId\":300811953633,\"studioName\":\"李春婷银屑病工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3XwqKiZYAy12hqjghSNYJ6AWbKdn/index.html\"}]},{\"diseaseName\":\"小儿毛发甲病\",\"doctorList\":[{\"committee\":\"中华医学会皮肤性病学分会毛发病学组委员\",\"doctorId\":366713611031,\"studioName\":\"孙玉娟小儿毛发甲病工作室\",\"url\":\"https://pro.m.jd.com/mall/active/2WdJabi1rzyZZvpuM2kyKxSiBrKt/index.html\"}]},{\"diseaseName\":\"神经性皮炎\",\"doctorList\":[{\"doctorId\":365313595640,\"studioName\":\"陶苏江神经性皮炎工作室\",\"url\":\"https://pro.m.jd.com/mall/active/Xk8QKvRiUK974D8NpMku34vAVxo/index.html\"}]},{\"diseaseName\":\"生殖器疱疹\",\"doctorList\":[{\"committee\":\"上海松江区皮肤科学会副主任委员\",\"doctorId\":363813579652,\"studioName\":\"王官清生殖器疱疹工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3mrQi46AiUmCELNkDxUZ7v1yziaL/index.html\"}]},{\"diseaseName\":\"玫瑰痤疮\",\"doctorList\":[{\"committee\":\"中国医师协会皮肤科医师分会青年委员会副主任委员\",\"doctorId\":363613586040,\"studioName\":\"李吉玫瑰痤疮工作室\",\"url\":\"https://pro.m.jd.com/mall/active/VgC5xhP2TxYqnqvx4JMHrERU421/index.html\"}]},{\"diseaseName\":\"湿疹\",\"doctorList\":[{\"committee\":\"北京医师协会皮肤性病专业委员会理事\",\"doctorId\":288211691602,\"studioName\":\"狄梅湿疹工作室\",\"url\":\"https://pro.m.jd.com/mall/active/3QCpXN9AjG2y3jgLoLPj3UConcX/index.html\"},{\"committee\":\"中华医学会皮肤性病学分会免疫学组委员\",\"doctorId\":363913579304,\"studioName\":\"夏育民湿疹工作室\",\"url\":\"https://pro.m.jd.com/mall/active/4ZAEF81ea1S8MH9gyidogND5epbQ/index.html\"}]},{\"diseaseName\":\"特应性皮炎\",\"doctorList\":[{\"committee\":\"重医附属儿童医院皮肤专业临床专家\",\"doctorId\":311012115885,\"studioName\":\"李红梅特应性皮炎工作室\",\"url\":\"https://pro.m.jd.com/mall/active/4V78YoVYM3BTGmtDDCprK31DuTpg/index.html\"}]},{\"diseaseName\":\"面部年轻化\",\"doctorList\":[{\"committee\":\"国际整形外科、组织工程学会会员\",\"doctorId\":331312426890,\"studioName\":\"柴岗面部年轻化工作室\",\"url\":\"https://pro.m.jd.com/mall/active/moxx7hLSUzqnHj5AYXPo6vJi257/index.html\"}]},{\"diseaseName\":\"小儿湿疹\",\"doctorList\":[{\"committee\":\"中国优生优育协会儿童皮肤专业组成员\",\"doctorId\":267211122436,\"studioName\":\"李倩小儿湿疹工作室\",\"url\":\"https://pro.m.jd.com/mall/active/4GaTBAu1qgsT9Y8UQ55Bm3cZdMXC/index.html\"}]},{\"diseaseName\":\"瘢痕\",\"doctorList\":[{\"committee\":\"中华医学会整形外科学分会数字化学组委员\",\"doctorId\":364513602559,\"studioName\":\"张艳瘢痕工作室\",\"url\":\"https://pro.m.jd.com/mall/active/2rXJ3uNsj9gNoJNaDKeEW2UPNiBT/index.html\"}]}]}");

        Mockito.when(doctorInfoSearchExportClientServiceRpc.queryDoctorInfoByIdList(Mockito.any())).thenReturn(doctorDtoList);

        Binding binding = new Binding();
        binding.setVariable("tenantId", "JD8888");
        binding.setVariable("lineCode", "dermatology");
//        binding.setVariable("diseaseName", "黄褐斑");
        Object res = script.run(binding);
        System.out.println(JsonUtil.toJSONString(res));
        String expectRes = "{\"diseaseNameList\":[\"黄褐斑\"]}";
        Assert.assertEquals(expectRes, JsonUtil.toJSONString(res));
    }

    @Test
    public void testRunWithCache() {
        Mockito.when(jimRedisService.get(Mockito.any())).thenReturn("{\"diseaseNameList\":[\"黄褐斑\"]}");

        Binding binding = new Binding();
        binding.setVariable("tenantId", "JD8888");
        binding.setVariable("lineCode", "dermatology");
//        binding.setVariable("diseaseName", "黄褐斑");
        Object res = script.run(binding);
        System.out.println(JsonUtil.toJSONString(res));
        String expectRes = "{\"diseaseNameList\":[\"黄褐斑\"]}";
        Assert.assertEquals(expectRes, JsonUtil.toJSONString(res));
    }

}