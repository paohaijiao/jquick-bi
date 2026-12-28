/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.paohaijiao.bi.store.auth;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * PBKDF2 加盐散列。存储格式包含算法、迭代次数、盐与散列值。
 */
public final class JQuickPasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    private static final String PREFIX = "PBKDF2";

    private static final int ITERATIONS = 60000;

    private static final int SALT_BYTES = 16;

    private static final int KEY_BITS = 256;

    private static final SecureRandom RANDOM = new SecureRandom();

    private JQuickPasswordHasher() {
    }

    /**
     * 生成密码散列串
     */
    public static String hash(String password) {
        if (password == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "密码不能为 null");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password.toCharArray(), salt, ITERATIONS);
        return PREFIX + "$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(derived);
    }

    /**
     * 校验明文密码与散列串
     */
    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            if (iterations <= 0) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            byte[] actual = derive(password.toCharArray(), salt, iterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (RuntimeException failure) {
            return false;
        }
    }

    /**
     * 判断字符串是否为受支持的散列格式。
     *
     * @param stored 散列串
     * @return 格式正确返回 true
     */
    public static boolean isHashed(String stored) {
        if (stored == null) {
            return false;
        }
        String[] parts = stored.split("\\$");
        return parts.length == 4 && PREFIX.equals(parts[0]);
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (Exception failure) {
            throw JQuickBIException.of(JQuickErrorCode.AUTH_FAILED, "密码散列计算失败: " + failure.getMessage(), failure);
        } finally {
            spec.clearPassword();
        }
    }
}
