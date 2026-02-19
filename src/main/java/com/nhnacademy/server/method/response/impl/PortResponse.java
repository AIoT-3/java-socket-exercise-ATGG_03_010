/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.server.method.response.impl;

import com.nhnacademy.server.method.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Slf4j
public class PortResponse implements Response {
    private final static String METHOD = "port";

    @Override
    public String getMethod() {
        return METHOD;
    }

    @Override
    public String execute(String value) {
        /* TODO#1 OS로부터 오픈되어 있는 Prot를 조회후 반환 합니다.
         - value(port) 에 값이 존재 하지 않는다면 열려있는 모든 port를 반환 합니다.
         - value(port) 값이 존재 한다면 해당 port에 해당되는 값을 반환 합니다.
         - 다음과 같은 형식으로 반환 됩니다.
        TCP *:49742
        TCP *:49742
        TCP *:7000
        TCP *:7000
        TCP *:5000
        TCP *:5000
        TCP *:7797
        TCP *:7797
        TCP *:55920
        TCP 127.0.0.1:16105
        TCP 127.0.0.1:16115
        TCP 127.0.0.1:16107
        TCP 127.0.0.1:16117
        TCP *:19875
        TCP 127.0.0.1:19876
        TCP 127.0.0.1:63342
        TCP 127.0.0.1:52304
        TCP *:8888
        TCP 127.0.0.1:64120
        TCP 127.0.0.1:3376
        TCP 127.0.0.1:62451
        TCP 127.0.0.1:64913
        */

        StringBuilder sb = new StringBuilder();

        try{ // "lsof -n -i" 이 명령어는 포트 번호를 서비스 이름으로 바꿔서 보여주는거라 숫자 포트를 찾고 싶어도 결과가 영어로 나오면 못찾는 문제 있음 그래서 뒤에 -P 붙여줘야함
            Process process = Runtime.getRuntime().exec("lsof -n -i -P"); // 이러면 포트 번호 무조건 숫자로 보여줌
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))){
                String line;

                while ((line = reader.readLine()) != null){
                    if (line.contains("(LISTEN)")){
                        continue; // lsof -i 명령어를 치면 모든 네트워크 활동이 다 나오는데 LISTEN 채팅 서버 포트만 빼고 나머지는 건너뛰기 해주는 코드
                    }

                    String[] values = line.split("\\s+"); // 공백을 기준으로 데이터 나눠주는 코드

                    if(values.length < 9){
                        continue; // 데이터 충분한지 확인해주는 안전장치
                    }

                    String p = values[7];
                    String a = values[8];

                    String result = p + " " + a;

                    if(StringUtils.isEmpty(value)){
                        // 검색어가 없다면 모든 포트 정보 담음
                        sb.append(result).append(System.lineSeparator()); // 이렇게 작성하면 윈도우를 쓰던 맥을 쓰던 그거에 맞는 줄바꿈 기호 알아서 넣어줌
                    } else { // 수정) 검색어가 있다면 포트 정보인 a 에서만 찾게 해줌 <- 기존에는 줄 전체에서 검색해서 오탐할 가능성 있었음
                        if(a.contains(value)){
                            sb.append(result).append(System.lineSeparator());
                        }
                    }
                }
            }
        } catch (IOException e){
            throw new RuntimeException(e);
        }

        return sb.toString();
    }
}
