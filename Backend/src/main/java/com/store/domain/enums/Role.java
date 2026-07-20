package com.store.domain.enums;

/**
 * User role enumeration for authorization
 * - USER: Regular customer (browse, purchase)
 * - PROVIDER: Business partner (manage own products)
 * - ADMIN: Platform administrator (manage catalog, users)
 * - SUPER_ADMIN: System owner (create admins/providers, full access)
 */
public enum Role {
    USER,
    PROVIDER,
    ADMIN,
    SUPER_ADMIN
}
