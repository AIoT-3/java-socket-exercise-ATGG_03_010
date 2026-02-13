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

package com.nhnacademy.server.runnable;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

@Slf4j
public class MessageServer implements Runnable {

    private static final int DEFAULT_PORT = 8888;
    private final int port;
    private final ServerSocket serverSocket;

    public MessageServer() {
        // TODO#1-1 기본 생성자를 초기화 합니다. port 지정이 안된다면 DEFAULT_PORT(8888)를 사용 합니다.
        this(DEFAULT_PORT);
    }

    public MessageServer(int port) {
        // TODO#1-2 port <0 이면 IllegalArgumentException이 발생 합니다.
        // [참고] 소켓 바인딩(bind) 과정에서 포트번호를 0으로 설정하면, 운영체제(OS)가 자동으로 비어 있는 포트 번호를 선택해 바인딩해줍니다.
        if(port < 0){
            throw new IllegalArgumentException(); // 잘못된 인자 던질 때
        }
        // TODO#1-3 port를 초기화 합니다.
        this.port = port;

        // TODO#1-4 port를 이용해서 serverSocket을 생성 합니다.
        try{ // 여기서 IOException 던지는 이유 서버를 여는거니까 변수 많이 발생하니까 처리 해줘야 오류 덜남?
            serverSocket = new ServerSocket(port);
        } catch(IOException e){
            throw new RuntimeException();
        }

    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {

            // TODO#1-5 client가 serverSocket에 연결될 때 까지 대기 합니다.
            try (Socket client = serverSocket.accept();
                 // 클라이언트가 Socket으로 접속 시도할 때까지 대기
                    // TODO#1-6 client로 부터 전달 되는 stream 데이터를 처리하기 위해서 BufferedReader를 초기화 합니다.
                    BufferedReader clientIn = new BufferedReader(new InputStreamReader(client.getInputStream()));
                    // 클라이언트가 보내는 문자 읽기 위해 사용               기계어 문자로 번역      소켓에서 데이터가 들어오는 구멍 찾기
                    /*
                     * TODO#1-7 server가 client에게 응답하기 위해서 PrintWriter를 이용해서 메시지를 전송 합니다.
                     * PrintWriter를 초기화 합니다.
                     * printWriter 객체를 생성할 때 autoFlush에 대한 설정이 있습니다.(아래 링크를 참조 합니다.)
                     * https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/io/
                     * PrintWriter.html
                     */ // BufferedOutputSt
                    PrintWriter clientOut = new PrintWriter(client.getOutputStream(), false)) {
                // autoFlush true면 println("안녕") 하면 바로 보냄 false라면 clientOut.flush()라 명령해야 한번에 다 보냄
                /*
                 * TODO#1-8 cleint의 address(IP), PORT 를 로그로 출력 합니다.
                 * - client socket을 이용해서 inetAddress를 구합니다.
                 * - InetAddress를 이용해서 address를 구합니다.
                 * - client socket을 이용해서 port를 구합니다.
                 */
                                                // 소켓에서 IP 주소와 관련된 모든 정보가 담긴 객체 InetAddress 꺼냄
                InetAddress inetAddress = client.getInetAddress();
                String address = inetAddress.getHostAddress(); // ip주소만 가져와 String으로 바꿈
                int port = client.getPort(); // 클라이언트쪽의 포트 번호 알아내는 코드
                log.debug("ip:{},port:{}", address, port);

                // recvMessage는 clent가 server로 전송하는 message를 받기 위한 변수 입니다.
                String recvMessage = null;

                /*
                 * TODO#1-9 (recvMessage = clientIn.readLine()) != null 아니면 즉 cleint 전송 받은
                 * message null 아니면
                 * client로부터 전송 받은 recvMessage를 다시 client에게 전송 합니다.
                 * - while 조건을 수정 하세요
                 * - printWriter의 println() method를 이용해서 client에게 message를 전송 합니다.
                 */ // 클라이언트가 보낸 메시지 받아서 저장
                while ((recvMessage = clientIn.readLine()) != null) {
                    log.debug("[server]recv-message:{}",recvMessage);

                    clientOut.println(recvMessage);
                    clientOut.flush(); // 클라이언트가 보낸 메시지 다시 클라이언트에게 전송
                }
            } catch (Exception e) {
                log.debug("{}", e.getMessage());
                if (e instanceof InterruptedIOException) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }// end method
}