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

/**
 * The ownership related parameters of a listing API, used to resolve a {@link ListingScope}.
 */
public final class ListingRequest {
    private final String accountName;
    private final Long domainId;
    private final Long projectId;
    private final boolean recursive;
    private final boolean listAll;

    public ListingRequest(String accountName, Long domainId, Long projectId, boolean recursive, boolean listAll) {
        this.accountName = accountName;
        this.domainId = domainId;
        this.projectId = projectId;
        this.recursive = recursive;
        this.listAll = listAll;
    }

    public String getAccountName() {
        return accountName;
    }

    public Long getDomainId() {
        return domainId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public boolean isRecursive() {
        return recursive;
    }

    public boolean isListAll() {
        return listAll;
    }
}
