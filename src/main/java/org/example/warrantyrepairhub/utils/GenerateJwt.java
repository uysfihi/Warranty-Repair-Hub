package org.example.warrantyrepairhub.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;


public class GenerateJwt {
    public static void main(String[] args) {
        System.out.println(
                Encoders.BASE64.encode(
                        Jwts.SIG.HS256.key().build().getEncoded()
                )
        );
    }
}
