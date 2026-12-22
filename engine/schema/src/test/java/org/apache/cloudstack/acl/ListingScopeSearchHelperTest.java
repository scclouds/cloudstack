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

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import com.cloud.domain.dao.DomainDao;
import com.cloud.utils.db.SearchCriteria;

@RunWith(MockitoJUnitRunner.class)
public class ListingScopeSearchHelperTest {

    @Mock
    private SearchCriteria<Object> sc;
    @Mock
    private DomainDao domainDao;

    @Test
    public void allSetsNoParameter() {
        ListingScopeSearchHelper.applyScope(sc, ListingScope.all(), domainDao);
        Mockito.verifyNoInteractions(sc);
    }

    @Test
    public void accountsAndDomainSetTheirParameters() {
        ListingScopeSearchHelper.applyScope(sc, ListingScope.accounts(List.of(1L, 2L)), domainDao);
        ListingScopeSearchHelper.applyScope(sc, ListingScope.domain(3L), domainDao);

        Mockito.verify(sc).setParameters(ListingScopeSearchHelper.ACCOUNT_IDS, 1L, 2L);
        Mockito.verify(sc).setParameters(ListingScopeSearchHelper.DOMAIN_IDS, 3L);
    }

    @Test
    public void domainTreeIsExpanded() {
        Mockito.when(domainDao.getDomainAndChildrenIds(3L)).thenReturn(List.of(3L, 4L));
        ListingScopeSearchHelper.applyScope(sc, ListingScope.domainTree(3L), domainDao);

        Mockito.verify(sc).setParameters(ListingScopeSearchHelper.DOMAIN_IDS, 3L, 4L);
    }

    @Test
    public void emptyDomainTreeKeepsTheDomainFilter() {
        ListingScopeSearchHelper.applyScope(sc, ListingScope.domainTree(3L), domainDao);

        Mockito.verify(sc).setParameters(ListingScopeSearchHelper.DOMAIN_IDS, 3L);
    }

    @Test
    public void emptyScopeCannotBeQueried() {
        Assert.assertThrows(IllegalStateException.class, () -> ListingScopeSearchHelper.applyScope(sc, ListingScope.none(), domainDao));
        Mockito.verifyNoInteractions(sc);
    }

    @Test
    public void emptyAccountScopeCannotBeCreated() {
        Assert.assertThrows(IllegalArgumentException.class, () -> ListingScope.accounts(List.of()));
    }
}
