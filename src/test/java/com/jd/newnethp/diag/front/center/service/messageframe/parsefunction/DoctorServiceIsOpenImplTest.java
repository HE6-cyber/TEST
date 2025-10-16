package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import junit.framework.TestCase;

public class DoctorServiceIsOpenImplTest extends TestCase {

    public void test() {
        String param = "1234,doctorpin";
        int indexOf = param.indexOf(",");
        String param1 = param.substring(0, indexOf);
        String doctorPin = param.substring(indexOf + 1);
        System.out.println(param1);
        System.out.println(doctorPin);
    }
}