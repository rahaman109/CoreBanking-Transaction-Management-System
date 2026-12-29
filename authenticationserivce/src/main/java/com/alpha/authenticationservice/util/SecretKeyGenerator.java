package com.alpha.authenticationservice.util;

import io.jsonwebtoken.Jwts;
import java.util.Base64;

public class SecretKeyGenerator {

	public static void main(String[] args) {

		String secretKey = Base64.getEncoder().encodeToString(Jwts.SIG.HS256.key().build().getEncoded());

		System.out.println(secretKey);
	}
}