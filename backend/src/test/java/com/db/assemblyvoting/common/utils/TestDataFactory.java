package com.db.assemblyvoting.common.utils;

import net.datafaker.Faker;

public final class TestDataFactory {

    private static final Faker FAKER = new Faker();

    private TestDataFactory() {
    }

    public static String generateValidCpf() {
        return FAKER.cpf().valid().replaceAll("\\D", "");
    }
}