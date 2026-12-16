package com.db.assemblyvoting.common.utils;

public final class DatabaseConstraintUtils {

    private DatabaseConstraintUtils() {
    }

    public static boolean hasConstraint(Throwable exception, String constraintName) {
        var current = exception;

        while (current != null) {
            if (current.getMessage() != null
                    && current.getMessage().contains(constraintName)) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}