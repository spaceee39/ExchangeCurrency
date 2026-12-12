package com.spaceee39.exchange.Model;

import lombok.Getter;

@Getter
public class Currency {
    private Long id;
    private final String code;
    private final String name;
    private final String sign;


    public Currency(Long id, String code, String name, String sign) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.sign = sign;
    }

    public Currency(String code, String name, String sign) {
        this.code = code;
        this.name = name;
        this.sign = sign;
    }

}

