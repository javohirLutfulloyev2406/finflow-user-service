package com.finflow.user.enums;

public final class PermissionCodes {

    private PermissionCodes() {}

    // USER
    public static final String USER_CREATE = "USER:CREATE";
    public static final String USER_READ   = "USER:READ";
    public static final String USER_UPDATE = "USER:UPDATE";
    public static final String USER_DELETE = "USER:DELETE";

    // ROLE
    public static final String ROLE_CREATE = "ROLE:CREATE";
    public static final String ROLE_READ   = "ROLE:READ";
    public static final String ROLE_UPDATE = "ROLE:UPDATE";
    public static final String ROLE_DELETE = "ROLE:DELETE";
    public static final String ROLE_MANAGE = "ROLE:MANAGE"; // ← qo'shildi

    // ACCOUNT
    public static final String ACCOUNT_READ   = "ACCOUNT:READ";
    public static final String ACCOUNT_UPDATE = "ACCOUNT:UPDATE";

    // TRANSACTION
    public static final String TRANSACTION_READ   = "TRANSACTION:READ";
    public static final String TRANSACTION_CREATE = "TRANSACTION:CREATE";
}
