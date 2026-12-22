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

import java.util.List;

import com.cloud.domain.dao.DomainDao;
import com.cloud.utils.db.SearchCriteria;

/**
 * Translates a {@link ListingScope} into query parameters. The {@link com.cloud.utils.db.SearchBuilder} that originates
 * the criteria must declare both {@link #ACCOUNT_IDS} and {@link #DOMAIN_IDS} conditions with the IN operator.
 */
public final class ListingScopeSearchHelper {
    public static final String ACCOUNT_IDS = "scopeAccountIds";
    public static final String DOMAIN_IDS = "scopeDomainIds";

    private ListingScopeSearchHelper() {
    }

    public static <T> void applyScope(SearchCriteria<T> sc, ListingScope scope, DomainDao domainDao) {
        switch (scope.getKind()) {
            case ALL:
                break;
            case ACCOUNTS:
                sc.setParameters(ACCOUNT_IDS, scope.getAccountIds().toArray());
                break;
            case DOMAIN:
                sc.setParameters(DOMAIN_IDS, scope.getDomainId());
                break;
            case DOMAIN_TREE:
                List<Long> domainIds = domainDao.getDomainAndChildrenIds(scope.getDomainId());
                // An unset condition is skipped, so an empty result must not remove the domain filter.
                sc.setParameters(DOMAIN_IDS, domainIds.isEmpty() ? new Object[] {scope.getDomainId()} : domainIds.toArray());
                break;
            case NONE:
                // There is no condition that matches nothing, so the caller must not query at all.
                throw new IllegalStateException("An empty listing scope must not be queried.");
            default:
                throw new IllegalStateException(String.format("Unsupported listing scope [%s].", scope.getKind()));
        }
    }
}
