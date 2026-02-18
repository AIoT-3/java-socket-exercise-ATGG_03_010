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

package com.nhnacademy.client.event.subject;

import com.nhnacademy.client.event.observer.Observer;

public interface Subject {
    void register(EventType eventType, Observer observer);
    void remove(EventType eventType, Observer observer);
    void notifyObservers(EventType eventType, String message);

    default void sendMessage(String message){
        notifyObservers(EventType.SEND,message);
    }

    default void receiveMessage(String message){
        notifyObservers(EventType.RECV,message); // RECV에 해당하는 옵저버 뭐야? 라 물어보면서 메시지 전달
        // RECV와 해당 옵저버의 이벤트 타입이 일치하는지 확인
    }
}
