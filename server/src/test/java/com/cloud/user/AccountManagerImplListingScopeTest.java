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

package com.cloud.user;

import java.util.List;

import org.apache.cloudstack.acl.ListingRequest;
import org.apache.cloudstack.acl.ListingScope;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import com.cloud.domain.Domain;
import com.cloud.domain.DomainVO;
import com.cloud.exception.InvalidParameterValueException;
import com.cloud.exception.PermissionDeniedException;
import com.cloud.projects.Project;

public class AccountManagerImplListingScopeTest extends AccountManagentImplTestBase {

    private static final long CALLER_ID = 10L;
    private static final long CALLER_DOMAIN_ID = 2L;
    private static final long DOMAIN_ID = 3L;
    private static final long ACCOUNT_ID = 20L;
    private static final long PROJECT_ID = 30L;
    private static final long PROJECT_ACCOUNT_ID = 31L;

    private void mockCaller(Account.Type type) {
        Mockito.lenient().when(callingAccount.getType()).thenReturn(type);
        Mockito.lenient().when(callingAccount.getId()).thenReturn(CALLER_ID);
        Mockito.lenient().when(callingAccount.getDomainId()).thenReturn(CALLER_DOMAIN_ID);
    }

    private void mockAccessibleDomain() {
        DomainVO domain = Mockito.mock(DomainVO.class);
        Mockito.when(_domainDao.findById(DOMAIN_ID)).thenReturn(domain);
        Mockito.doNothing().when(accountManagerImpl).checkAccess(callingAccount, (Domain) domain);
    }

    private ListingScope resolve(String accountName, Long domainId, Long projectId, boolean recursive, boolean listAll) {
        return accountManagerImpl.resolveListingScope(callingAccount, new ListingRequest(accountName, domainId, projectId, recursive, listAll));
    }

    @Test(expected = InvalidParameterValueException.class)
    public void accountAndProjectCannotBeInformedTogether() {
        resolve("account", null, PROJECT_ID, false, false);
    }

    @Test(expected = InvalidParameterValueException.class)
    public void unknownDomainIsRejected() {
        resolve(null, DOMAIN_ID, null, false, false);
    }

    @Test(expected = PermissionDeniedException.class)
    public void inaccessibleDomainIsRejected() {
        DomainVO domain = Mockito.mock(DomainVO.class);
        Mockito.when(_domainDao.findById(DOMAIN_ID)).thenReturn(domain);
        Mockito.doThrow(new PermissionDeniedException("denied")).when(accountManagerImpl).checkAccess(callingAccount, (Domain) domain);

        resolve(null, DOMAIN_ID, null, false, false);
    }

    @Test
    public void callerSeesOnlyItsOwnResourcesByDefault() {
        for (Account.Type type : new Account.Type[] {Account.Type.NORMAL, Account.Type.ADMIN, Account.Type.DOMAIN_ADMIN}) {
            mockCaller(type);
            Assert.assertEquals(ListingScope.account(CALLER_ID), resolve(null, null, null, true, false));
        }
    }

    @Test
    public void listAllDependsOnTheCallerType() {
        mockCaller(Account.Type.ADMIN);
        Assert.assertEquals(ListingScope.all(), resolve(null, null, null, false, true));
        mockCaller(Account.Type.READ_ONLY_ADMIN);
        Assert.assertEquals(ListingScope.all(), resolve(null, null, null, false, true));
        mockCaller(Account.Type.DOMAIN_ADMIN);
        Assert.assertEquals(ListingScope.domainTree(CALLER_DOMAIN_ID), resolve(null, null, null, false, true));
        mockCaller(Account.Type.RESOURCE_DOMAIN_ADMIN);
        Assert.assertEquals(ListingScope.domainTree(CALLER_DOMAIN_ID), resolve(null, null, null, false, true));
        mockCaller(Account.Type.NORMAL);
        Assert.assertEquals(ListingScope.account(CALLER_ID), resolve(null, null, null, false, true));
    }

    @Test
    public void adminListsTheInformedDomain() {
        mockCaller(Account.Type.DOMAIN_ADMIN);
        mockAccessibleDomain();

        Assert.assertEquals(ListingScope.domain(DOMAIN_ID), resolve(null, DOMAIN_ID, null, false, true));
        Assert.assertEquals(ListingScope.domainTree(DOMAIN_ID), resolve(null, DOMAIN_ID, null, true, false));
    }

    @Test
    public void normalUserInformingADomainStillSeesOnlyItsOwnResources() {
        mockCaller(Account.Type.NORMAL);
        mockAccessibleDomain();

        Assert.assertEquals(ListingScope.account(CALLER_ID), resolve(null, DOMAIN_ID, null, true, true));
    }

    @Test
    public void informedAccountIsNotWidenedByRecursiveOrListAll() {
        mockCaller(Account.Type.ADMIN);
        AccountVO account = Mockito.mock(AccountVO.class);
        Mockito.when(account.getId()).thenReturn(ACCOUNT_ID);
        Mockito.when(_accountDao.findActiveAccount("account", CALLER_DOMAIN_ID)).thenReturn(account);
        Mockito.doNothing().when(accountManagerImpl).checkAccess(callingAccount, null, false, account);

        Assert.assertEquals(ListingScope.account(ACCOUNT_ID), resolve("account", null, null, true, true));
    }

    @Test(expected = InvalidParameterValueException.class)
    public void unknownAccountIsRejected() {
        mockCaller(Account.Type.ADMIN);
        resolve("account", null, null, false, false);
    }

    @Test
    public void informedProjectRestrictsToTheProjectAccount() {
        Project project = Mockito.mock(Project.class);
        Mockito.when(project.getProjectAccountId()).thenReturn(PROJECT_ACCOUNT_ID);
        Mockito.when(_projectMgr.getProject(PROJECT_ID)).thenReturn(project);
        Mockito.when(_projectMgr.canAccessProjectAccount(callingAccount, PROJECT_ACCOUNT_ID)).thenReturn(true);

        Assert.assertEquals(ListingScope.account(PROJECT_ACCOUNT_ID), resolve(null, null, PROJECT_ID, true, true));
    }

    @Test(expected = PermissionDeniedException.class)
    public void inaccessibleProjectIsRejected() {
        Project project = Mockito.mock(Project.class);
        Mockito.when(_projectMgr.getProject(PROJECT_ID)).thenReturn(project);

        resolve(null, null, PROJECT_ID, false, false);
    }

    @Test
    public void allProjectsListsNothingWhenTheCallerHasNone() {
        mockCaller(Account.Type.NORMAL);
        Mockito.when(_projectMgr.listPermittedProjectAccounts(CALLER_ID)).thenReturn(List.of(), List.of(PROJECT_ACCOUNT_ID));

        Assert.assertEquals(ListingScope.none(), resolve(null, null, -1L, false, false));
        Assert.assertEquals(ListingScope.account(PROJECT_ACCOUNT_ID), resolve(null, null, -1L, false, false));
    }
}
