package com.jd.newnethp.diag.front.center.doctorteam;

import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.pop.nethp.base.export.dto.DoctorTeamDTO;
import com.jd.pop.nethp.base.export.dto.DoctorTeamMemberDTO;
import com.jd.pop.nethp.base.export.dto.DoctorTeamPageDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamMemberDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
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
public class DoctorTeamTest {

    @Test
    public void testGetDoctorTeamBaseInfo() {
        NethpTeamDTO nethpTeam = new NethpTeamDTO();
        // 团队信息
        NethpTeamInfoDTO nethpTeamInfo = new NethpTeamInfoDTO();
        nethpTeamInfo.setTeamId(666L);
        nethpTeamInfo.setDoctorId(111L);
        nethpTeamInfo.setTeamIntro("团队简介A");
        nethpTeamInfo.setTeamName("团队简介A");
        nethpTeamInfo.setSkuPrice(BigDecimal.valueOf(12.3));
        nethpTeam.setNethpTeamInfoDTO(nethpTeamInfo);
        // 团队成员
        List<NethpTeamMemberDTO> nethpTeamMembers = new ArrayList<>();
        NethpTeamMemberDTO nethpTeamMember1 = new NethpTeamMemberDTO();
        nethpTeamMember1.setDoctorId(111L);
        nethpTeamMember1.setTeamId(666L);
        nethpTeamMember1.setDoctorName("张三");
        nethpTeamMember1.setHospitalName("医院1");
        nethpTeamMembers.add(nethpTeamMember1);
        NethpTeamMemberDTO nethpTeamMember2 = new NethpTeamMemberDTO();
        nethpTeamMember2.setDoctorId(222L);
        nethpTeamMember2.setTeamId(777L);
        nethpTeamMember2.setDoctorName("李四");
        nethpTeamMember1.setHospitalName("医院2");
        nethpTeamMembers.add(nethpTeamMember2);
        nethpTeam.setTeamMemberDTOS(nethpTeamMembers);

        System.out.println("befor = "+ JsonUtil.toJSONString(nethpTeam));

        DoctorTeamPageDTO doctorTeamPageDTO = new DoctorTeamPageDTO();
        BeanUtil.copyProperties(nethpTeam, doctorTeamPageDTO);

        System.out.println("result = "+ JsonUtil.toJSONString(doctorTeamPageDTO));

        // 转换团队信息对象
        DoctorTeamDTO doctorTeamDTO = new DoctorTeamDTO();
        BeanUtil.copyProperties(nethpTeamInfo, doctorTeamDTO);
        doctorTeamPageDTO.setDoctorTeamDTO(doctorTeamDTO);
        // 转换成员列表对象
        List<DoctorTeamMemberDTO> doctorTeamMemberDTOList = new ArrayList<>();
        nethpTeamMembers.forEach(nethpTeamMember -> {
            DoctorTeamMemberDTO doctorTeamMember = new DoctorTeamMemberDTO();
            BeanUtil.copyProperties(nethpTeamMember, doctorTeamMember);
            doctorTeamMemberDTOList.add(doctorTeamMember);
        });
        doctorTeamPageDTO.setDoctorTeamMemberDTOList(doctorTeamMemberDTOList);

        System.out.println("last result = "+JsonUtil.toJSONString(doctorTeamPageDTO));
    }
}
