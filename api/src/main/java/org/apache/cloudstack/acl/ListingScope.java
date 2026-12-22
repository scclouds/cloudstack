// Licensed to the Apache Software Foundation (ASF) under one
// or more contributor license agreements.  See the NOTICE file
// distributed with this work for additional information
// regarding copyright ownership.  The ASF licenses this file
// to you under the Apache License, Version 2.0 (the
// "License"); you may not use this file except in compliance
// with the License.  You may obtain a copy of the License at
//
//   http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing,
// software distributed under the License is distributed on an
// "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
// KIND, either express or implied.  See the License for the
// specific language governing permissions and limitations
// under the License.

package org.apache.cloudstack.acl;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * Describes which resources a caller may see in a listing. It only states the business decision; translating it into a
 * query is a responsibility of the data access layer.
 */
public final class ListingScope {
    public enum Kind {
        /** Nothing is visible; the listing is empty. */
        NONE,
        /** No ownership restriction. */
        ALL,
        /** Resources of a domain and all of its subdomains. */
        DOMAIN_TREE,
        /** Resources of a single domain, without its subdomains. */
        DOMAIN,
        /** Resources owned by specific accounts (including project accounts). */
        ACCOUNTS
    }

    private final Kind kind;
    private final Long domainId;
    private final Set<Long> accountIds;

    private ListingScope(Kind kind, Long domainId, Set<Long> accountIds) {
        this.kind = kind;
        this.domainId = domainId;
        this.accountIds = accountIds;
    }

    public static ListingScope none() {
        return new ListingScope(Kind.NONE, null, Collections.emptySet());
    }

    public static ListingScope all() {
        return new ListingScope(Kind.ALL, null, Collections.emptySet());
    }

    public static ListingScope domain(Long domainId) {
        Objects.requireNonNull(domainId, "The domain ID of a listing scope cannot be null.");
        return new ListingScope(Kind.DOMAIN, domainId, Collections.emptySet());
    }

    public static ListingScope domainTree(Long domainId) {
        Objects.requireNonNull(domainId, "The domain ID of a listing scope cannot be null.");
        return new ListingScope(Kind.DOMAIN_TREE, domainId, Collections.emptySet());
    }

    /**
     * @throws IllegalArgumentException if no account is informed, as an empty filter must never widen the listing.
     */
    public static ListingScope accounts(Collection<Long> accountIds) {
        if (accountIds == null || accountIds.isEmpty() || accountIds.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("An account listing scope requires at least one account ID.");
        }
        return new ListingScope(Kind.ACCOUNTS, null, Collections.unmodifiableSet(new LinkedHashSet<>(accountIds)));
    }

    public static ListingScope account(Long accountId) {
        return accounts(Collections.singletonList(accountId));
    }

    public Kind getKind() {
        return kind;
    }

    public Long getDomainId() {
        return domainId;
    }

    public Set<Long> getAccountIds() {
        return accountIds;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ListingScope)) {
            return false;
        }
        ListingScope that = (ListingScope) other;
        return kind == that.kind && Objects.equals(domainId, that.domainId) && accountIds.equals(that.accountIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, domainId, accountIds);
    }

    @Override
    public String toString() {
        return ReflectionToStringBuilder.toString(this, ToStringStyle.JSON_STYLE);
    }
}
