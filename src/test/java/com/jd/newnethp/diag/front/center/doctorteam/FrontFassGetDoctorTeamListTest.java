package com.jd.newnethp.diag.front.center.doctorteam;

import com.jd.material.jsf.data.theme.pack.PackRuleInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamMemberDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO;
import com.jd.newnethp.diag.front.center.service.rpc.teamquery.NethpTeamQueryClientRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamMemberDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @className: FrontFassGetDoctorTeamList
 * @description: 查询专家团队列表
 * @author: guoyi11
 * @date: 2023/5/17
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class FrontFassGetDoctorTeamListTest extends SingletonScript {

//    {\"pageSize\":200,\"pageNo\":1,\"doctorStateList\":[2],\"doctorId\":\"302511969404\",\"teamType\":1,\"scriptScene\":\"GetDoctorTeamList\"
    @Test
    public void Test() {
        Binding binding = new Binding();
        binding.setVariable("pageSize",200);
        binding.setVariable("pageNo",1);
        binding.setVariable("doctorId",302511969404L);
        binding.setVariable("teamType",1);

        System.out.println("******" + run(binding));
    }


    private  String  baseTeamStr = "{\n" +
            "        \"teamName\":\"消化健康\",\n" +
            "        \"teamIntro\":\"团队成员均拥有硕士学历，多年临床经验\",\n" +
            "        \"currentDoctorState\":2,\n" +
            "        \"secondDepartId\":7300075,\n" +
            "        \"skuPrice\":88,\n" +
            "        \"teamLogoPic\":\"jfs/t1/89363/30/28113/118508/62864016Ece1232d6/47f367989ea71330.png,jfs/t1/161256/32/15441/62288/6062c267Ead012c4b/493952ec12346343.jpg\",\n" +
            "        \"createDoctorName\":\"王满\",\n" +
            "        \"memberSize\":2,\n" +
            "        \"teamGoodat\":\"擅长消化道肿瘤，早癌，炎症性肠病，胰腺疾病等的诊治。\",\n" +
            "        \"teamId\":146511966646,\n" +
            "        \"currentDoctorIsLeading\":1,\n" +
            "        \"secondDepartName\":\"消化内科\",\n" +
            "        \"createDoctorId\":302511969404,\n" +
            "        \"currentIsCreate\":1,\n" +
            "        \"teamType\":1,\n" +
            "        \"skuId\":9660578\n" +
            "    }";

    private String listTeamStr = "{\n" +
            "                        \"departmentName\":\"内科\",\n" +
            "                        \"doctorState\":1,\n" +
            "                        \"hospitalName\":\"中国医学科学院北京协和医院\",\n" +
            "                        \"doctorSex\":1,\n" +
            "                        \"isLeadingExpert\":0,\n" +
            "                        \"doctorName\":\"测试xubin23-1\",\n" +
            "                        \"isCreater\":0,\n" +
            "                        \"doctorHeadPic\":\"jfs/t1/126699/24/26074/90836/62456784E4d5e2f0c/df28b30883d7d600.jpg\",\n" +
            "                        \"doctorId\":295811834465,\n" +
            "                        \"hospitalId\":15010071604,\n" +
            "                        \"teamId\":1133858348601735,\n" +
            "                        \"doctorTitleId\":1,\n" +
            "                        \"secondDepartName\":\"呼吸内科\",\n" +
            "                        \"doctorPin\":\"1234567890ace\",\n" +
            "                        \"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamMemberDTO\",\n" +
            "                        \"inviteTime\":1680146172000\n" +
            "                    }";

    private com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO> getList() {
        com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO> doctorPageListPage = new Pagination<>();
        List<NethpTeamDTO> list = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            NethpTeamDTO teamDTO = new NethpTeamDTO();

            NethpTeamInfoDTO  nethpTeamInfoDTO=JsonUtil.parseObject(baseTeamStr,NethpTeamInfoDTO.class);
            NethpTeamMemberDTO dto=JsonUtil.parseObject(listTeamStr,NethpTeamMemberDTO.class);
             teamDTO.setNethpTeamInfoDTO(nethpTeamInfoDTO);
             teamDTO.setTeamMemberDTOS(Arrays.asList(dto));
            list.add(teamDTO);
        }
        doctorPageListPage.setData(list);
        doctorPageListPage.setPageSize(20);
        doctorPageListPage.setPageNo(1);
        doctorPageListPage.setTotalCount(10);
        System.out.println("8888888----" + JsonUtil.toJSONString(list));
        return doctorPageListPage;
    }

    /** logger*/
    private Logger logger = LogUtil.getLogger(getClass());

//    @Autowired
    @Mock
    private NethpTeamQueryClientRpc nethpTeamQueryClientRpc;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetDoctorTeamList->run={}", JsonUtil.toJSONString(binding));
        Map param = binding.getVariables();
        NethpTeamListQueryParam queryParam = JsonUtil.parseObject(JsonUtil.toJSONString(param),NethpTeamListQueryParam.class);

        logger.info("DoctorTeamServiceImpl->getDoctorPageList->queryParam={}", JsonUtil.toJSONString(queryParam));
        Map<String,Object> result = new HashMap<>();
        PowerMockito.when(nethpTeamQueryClientRpc.getDoctorPageList(Mockito.any())).thenReturn(getList());
        com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO> doctorPageListPage = nethpTeamQueryClientRpc.getDoctorPageList(queryParam);
        if (Objects.isNull(doctorPageListPage) || Objects.isNull(doctorPageListPage.getData())) {
            return null;
        }
        List<DoctorTeamPageDTO> doctorTeamPageDTOList = new ArrayList<>();
        for (NethpTeamDTO nethpTeam : doctorPageListPage.getData()) {
            doctorTeamPageDTOList.add(this.buildDoctorTeamPage(nethpTeam, queryParam.getDoctorId()));
        }
        //团队列表中，先展示创建的，再展示加入的
        doctorTeamPageDTOList = doctorTeamPageDTOList.stream().sorted(Comparator.comparing(DoctorTeamPageDTO::getOwnerTeamSortFlag).reversed()).collect(Collectors.toList());

        result.put("data",doctorTeamPageDTOList);
        result.put("pageNo",doctorPageListPage.getPageNo());
        result.put("pageSize",doctorPageListPage.getPageSize());
        result.put("totalCount",doctorPageListPage.getTotalCount());

        logger.info("DoctorTeamServiceImpl->getDoctorPageList->result={}", JsonUtil.toJSONString(result));
        return result;

    }


    /**
     * 构建专家团队信息
     *
     * @param nethpTeam team info
     * @return result
     */
    private DoctorTeamPageDTO buildDoctorTeamPage(NethpTeamDTO nethpTeam,Long doctorId) {
        DoctorTeamPageDTO doctorTeamPage = new DoctorTeamPageDTO();
        // 转换团队基本信息
        if (Objects.nonNull(nethpTeam.getNethpTeamInfoDTO())) {
            doctorTeamPage.setDoctorTeamDTO(this.convertDoctorTeam(nethpTeam.getNethpTeamInfoDTO()));
        }
        // 转换团队信息
        List<DoctorTeamMemberDTO> memberList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(nethpTeam.getTeamMemberDTOS())) {
            for (NethpTeamMemberDTO teamMember : nethpTeam.getTeamMemberDTOS()) {
                memberList.add(this.convertDoctorTeamMember(teamMember));
            }
            doctorTeamPage.setDoctorTeamMemberDTOList(memberList);
        }
        //0 代表非自己创建的团 1 代表是自己创建的团队
        if (doctorId.equals(doctorTeamPage.getDoctorTeamDTO().getCreateDoctorId())) {
            doctorTeamPage.setOwnerTeamSortFlag(1);
        }

        return doctorTeamPage;
    }

    /**
     * 转换团队成员集合
     *
     * @param teamMember 原对象
     * @return 转换后对象
     */
    private DoctorTeamMemberDTO convertDoctorTeamMember(NethpTeamMemberDTO teamMember) {
        DoctorTeamMemberDTO teamMemberDTO = new DoctorTeamMemberDTO();
        if (Objects.isNull(teamMember)){
            return teamMemberDTO;
        }
        BeanUtil.copyProperties(teamMember, teamMemberDTO);
        return teamMemberDTO;
    }

    /**
     * 转换专家团队基本信息对象
     *
     * @param nethpTeamInfo 原对象
     * @return 转换后对象
     */
    private DoctorTeamDTO convertDoctorTeam(NethpTeamInfoDTO nethpTeamInfo) {
        DoctorTeamDTO teamDTO = new DoctorTeamDTO();
        if (Objects.isNull(nethpTeamInfo)) {
            return teamDTO;
        }
        BeanUtil.copyProperties(nethpTeamInfo, teamDTO);
        return teamDTO;
    }
}
