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
public class IndexHttpService implements HttpService{
    /*TODO#2 /index.html을  처리하는 HttpService 입니다.
        - doGet()method를 구현 합니다.

        [해석]
        - GET /index.html 요청이 오면 /resources/index.html 파일을 읽어서 200 OK로 응답합니다.
        - doGet()만 override 했으므로, POST 요청이 오면 HttpService의 default doPost()가
          "405 - Method Not Allowd" RuntimeException을 던집니다.
        - 응답 순서 : (1) body를 만든다 -> (2) body 길이로 header를 만든다 -> (3) header + body 를 write 한다.
    */

    @Override
    public void doGet(HttpRequest httpRequest, HttpResponse httpResponse) {

        //Body-설정
        //requestURI(ex: /index.html)에 해당하는 resources 하위 파일을 읽어서 문자열로 만듭니다.
        String responseBody = null;
        try {
            responseBody = ResponseUtils.tryGetBodyFromFile(httpRequest.getRequestURI());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //Header-설정
        //Content-Length는 "문자 수"가 아니라 "byte 수" 입니다. 한글은 UTF-8에서 3byte 이므로 UTF-8 기준 byte 길이를 사용합니다.
        String responseHeader = ResponseUtils.createResponseHeader(
                ResponseUtils.HttpStatus.OK.getCode(),
                "UTF-8",
                responseBody.getBytes(StandardCharsets.UTF_8).length
        );

        //PrintWriter 응답
        //httpResponse.getWriter()는 client socket의 OutputStream을 감싼 PrintWriter 입니다.
        //header -> body 순서로 쓰고 flush()로 버퍼를 비워 실제로 client에게 전송합니다.
        //try-with-resources 이므로 블록을 빠져나가면 PrintWriter(=socket 출력 스트림)가 close 됩니다.
        try(PrintWriter bufferedWriter = httpResponse.getWriter()){
            bufferedWriter.write(responseHeader);
            bufferedWriter.write(responseBody);
            bufferedWriter.flush();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
