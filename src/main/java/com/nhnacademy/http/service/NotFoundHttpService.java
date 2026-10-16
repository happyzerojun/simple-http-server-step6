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
public class NotFoundHttpService implements HttpService{
    /*TODO#4 NotFoundHttpService 구현
        - 페이지를 찾을 수 없을 때 /resources/404.html응답 합니다.
        - httpStatusCode : 404
        - Description: Not Found

        [해석]
        - 요청한 파일(ex: /test.html)이 resources에 없을 때 HttpJob이 이 서비스를 선택합니다.
        - requestURI 대신 고정된 /404.html(ResponseUtils.DEFAULT_404)을 읽어서 body로 사용합니다.
        - 상태 줄은 "HTTP/1.0 404 Not Found" 가 되어야 하므로 HttpStatus.NOT_FOUND 코드를 사용합니다.
     */
    @Override
    public void doGet(HttpRequest httpRequest, HttpResponse httpResponse) {
        //Body-설정
        //요청 경로와 상관없이 항상 /404.html 을 응답합니다.
        String responseBody = null;
        try {
            responseBody = ResponseUtils.tryGetBodyFromFile(ResponseUtils.DEFAULT_404);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //Header-설정
        //status code 404 -> "HTTP/1.0 404 Not Found"
        String responseHeader = ResponseUtils.createResponseHeader(
                ResponseUtils.HttpStatus.NOT_FOUND.getCode(),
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
