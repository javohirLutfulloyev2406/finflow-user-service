package com.finflow.user.enums;

public enum PermissionAction {

    // CRUD
    CREATE,
    READ,
    UPDATE,
    DELETE,
    MANAGE,

    // Banking-specific
    TRANSFER,       // pul o'tkazish
    FREEZE,         // hisobni muzlatish
    UNFREEZE,       // muzlatishni ochish
    APPROVE,        // to'lovni tasdiqlash
    REJECT,         // to'lovni rad etish
    EXPORT,         // hisobot eksport qilish
    VIEW_BALANCE,   // balansni ko'rish
    VIEW_STATEMENT  // bank bayonotini ko'rish
}