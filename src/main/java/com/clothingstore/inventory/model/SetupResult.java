package com.clothingstore.inventory.model;

/**
 * The outcome of creating the owner account: the new {@link User}, plus the
 * one-time recovery code in plain text so the UI can show it to the owner
 * once. The code is never stored in plain text -- only its hash is kept -- so
 * this is the only moment it can be displayed.
 */
public record SetupResult(User user, String recoveryCode) {}
