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

package com.nhnacademy.http.service;

import com.nhnacademy.http.request.HttpRequest;
import com.nhnacademy.http.response.HttpResponse;
import com.nhnacademy.http.util.ResponseUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

@Slf4j
public class MethodNotAllowedService implements HttpService{

    /*TODO#5 MethodNotAllowdService 구현
        - index.html->doGet() 구현되어 있습니다. -> POST 요청을 하면 405 method not allowd 응답 합니다.
        - httpStatusCode : 405
        - Description: Method Not Allowed
        - /resources/405.html 응답 합니다.

        [해석]
        - 다른 서비스들은 doGet()/doPost()를 override 하지만, 이 서비스는 service() 자체를 override 합니다.
          -> GET이든 POST든 "어떤 메서드로 와도" 무조건 405 페이지를 응답해야 하기 때문입니다.
          -> 만약 doGet()만 override 했다면 POST로 들어온 요청에서 또 405 예외가 터져 응답을 못 보냅니다.
        - body는 /405.html(ResponseUtils.DEFAULT_405), 상태 줄은 "HTTP/1.0 405 Method Not Allowed" 입니다.
     */

    @Override
    public void service(HttpRequest httpRequest, HttpResponse httpResponse) {
        //Body-설정
        //요청 경로와 상관없이 항상 /405.html 을 응답합니다.
        String responseBody = null;
        try {
            responseBody = ResponseUtils.tryGetBodyFromFile(ResponseUtils.DEFAULT_405);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //Header-설정
        //status code 405 -> "HTTP/1.0 405 Method Not Allowed"
        String responseHeader = ResponseUtils.createResponseHeader(
                ResponseUtils.HttpStatus.METHOD_NOT_ALLOWED.getCode(),
                "UTF-8",
                responseBody.getBytes(StandardCharsets.UTF_8).length
        );

        //PrintWriter 응답
        try(PrintWriter bufferedWriter = httpResponse.getWriter();){
            bufferedWriter.write(responseHeader);
            bufferedWriter.write(responseBody);
            bufferedWriter.flush();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
