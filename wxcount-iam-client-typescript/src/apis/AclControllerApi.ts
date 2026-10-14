/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type AclBatchRequest,
    AclBatchRequestFromJSON,
    AclBatchRequestToJSON,
} from '../models/AclBatchRequest';
import {
    type AclDenyRequest,
    AclDenyRequestFromJSON,
    AclDenyRequestToJSON,
} from '../models/AclDenyRequest';
import {
    type AclEntryResponse,
    AclEntryResponseFromJSON,
    AclEntryResponseToJSON,
} from '../models/AclEntryResponse';
import {
    type AclGrantRequest,
    AclGrantRequestFromJSON,
    AclGrantRequestToJSON,
} from '../models/AclGrantRequest';
import {
    type AclResolveResponse,
    AclResolveResponseFromJSON,
    AclResolveResponseToJSON,
} from '../models/AclResolveResponse';
import {
    type RoleCreateRequest,
    RoleCreateRequestFromJSON,
    RoleCreateRequestToJSON,
} from '../models/RoleCreateRequest';
import {
    type RoleResponse,
    RoleResponseFromJSON,
    RoleResponseToJSON,
} from '../models/RoleResponse';
import {
    type RoleUpdatePermissionsRequest,
    RoleUpdatePermissionsRequestFromJSON,
    RoleUpdatePermissionsRequestToJSON,
} from '../models/RoleUpdatePermissionsRequest';

export interface AclControllerApiAclBatchOperationRequest {
    aclBatchRequest: AclBatchRequest;
}

export interface AclControllerApiAclClearRequest {
    scopeResourceType: string;
    scopeResourceId: string;
    resourceType: AclClearResourceTypeEnum;
    resourceId: string;
    subjectType: AclClearSubjectTypeEnum;
    subjectId: string;
}

export interface AclControllerApiAclCreateRoleRequest {
    roleCreateRequest: RoleCreateRequest;
}

export interface AclControllerApiAclDeleteRoleRequest {
    id: string;
}

export interface AclControllerApiAclDenyOperationRequest {
    aclDenyRequest: AclDenyRequest;
}

export interface AclControllerApiAclGrantOperationRequest {
    aclGrantRequest: AclGrantRequest;
}

export interface AclControllerApiAclListEntriesRequest {
    resourceType: AclListEntriesResourceTypeEnum;
    resourceId: string;
    scopeResourceType?: string;
    scopeResourceId?: string;
}

export interface AclControllerApiAclResolveRequest {
    resourceType: AclResolveResourceTypeEnum;
    resourceId: string;
    subjectType: AclResolveSubjectTypeEnum;
    subjectId: string;
}

export interface AclControllerApiAclUpdateRolePermissionsRequest {
    id: string;
    roleUpdatePermissionsRequest: RoleUpdatePermissionsRequest;
}

export class AclControllerApi extends runtime.BaseAPI {

    async aclBatchRequestOpts(requestParameters: AclControllerApiAclBatchOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclBatchRequest'] == null) {
            throw new runtime.RequiredError(
                'aclBatchRequest',
                'Required parameter "aclBatchRequest" was null or undefined when calling aclBatch().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/batch`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclBatchRequestToJSON(requestParameters['aclBatchRequest']),
        };
    }

    async aclBatchRaw(requestParameters: AclControllerApiAclBatchOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclBatchRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclBatch(requestParameters: AclControllerApiAclBatchOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclBatchRaw(requestParameters, initOverrides);
    }

    async aclClearRequestOpts(requestParameters: AclControllerApiAclClearRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['scopeResourceType'] == null) {
            throw new runtime.RequiredError(
                'scopeResourceType',
                'Required parameter "scopeResourceType" was null or undefined when calling aclClear().'
            );
        }

        if (requestParameters['scopeResourceId'] == null) {
            throw new runtime.RequiredError(
                'scopeResourceId',
                'Required parameter "scopeResourceId" was null or undefined when calling aclClear().'
            );
        }

        if (requestParameters['resourceType'] == null) {
            throw new runtime.RequiredError(
                'resourceType',
                'Required parameter "resourceType" was null or undefined when calling aclClear().'
            );
        }

        if (requestParameters['resourceId'] == null) {
            throw new runtime.RequiredError(
                'resourceId',
                'Required parameter "resourceId" was null or undefined when calling aclClear().'
            );
        }

        if (requestParameters['subjectType'] == null) {
            throw new runtime.RequiredError(
                'subjectType',
                'Required parameter "subjectType" was null or undefined when calling aclClear().'
            );
        }

        if (requestParameters['subjectId'] == null) {
            throw new runtime.RequiredError(
                'subjectId',
                'Required parameter "subjectId" was null or undefined when calling aclClear().'
            );
        }

        const queryParameters: any = {};

        if (requestParameters['scopeResourceType'] != null) {
            queryParameters['scopeResourceType'] = requestParameters['scopeResourceType'];
        }

        if (requestParameters['scopeResourceId'] != null) {
            queryParameters['scopeResourceId'] = requestParameters['scopeResourceId'];
        }

        if (requestParameters['resourceType'] != null) {
            queryParameters['resourceType'] = requestParameters['resourceType'];
        }

        if (requestParameters['resourceId'] != null) {
            queryParameters['resourceId'] = requestParameters['resourceId'];
        }

        if (requestParameters['subjectType'] != null) {
            queryParameters['subjectType'] = requestParameters['subjectType'];
        }

        if (requestParameters['subjectId'] != null) {
            queryParameters['subjectId'] = requestParameters['subjectId'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/acl/clear`;

        return {
            path: urlPath,
            method: 'DELETE',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async aclClearRaw(requestParameters: AclControllerApiAclClearRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclClearRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclClear(requestParameters: AclControllerApiAclClearRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclClearRaw(requestParameters, initOverrides);
    }

    async aclCreateRoleRequestOpts(requestParameters: AclControllerApiAclCreateRoleRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['roleCreateRequest'] == null) {
            throw new runtime.RequiredError(
                'roleCreateRequest',
                'Required parameter "roleCreateRequest" was null or undefined when calling aclCreateRole().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/roles`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: RoleCreateRequestToJSON(requestParameters['roleCreateRequest']),
        };
    }

    async aclCreateRoleRaw(requestParameters: AclControllerApiAclCreateRoleRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<RoleResponse>> {
        const requestOptions = await this.aclCreateRoleRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => RoleResponseFromJSON(jsonValue));
    }

    async aclCreateRole(requestParameters: AclControllerApiAclCreateRoleRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<RoleResponse> {
        const response = await this.aclCreateRoleRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async aclDeleteRoleRequestOpts(requestParameters: AclControllerApiAclDeleteRoleRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling aclDeleteRole().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/roles/{id}`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'DELETE',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async aclDeleteRoleRaw(requestParameters: AclControllerApiAclDeleteRoleRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclDeleteRoleRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclDeleteRole(requestParameters: AclControllerApiAclDeleteRoleRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclDeleteRoleRaw(requestParameters, initOverrides);
    }

    async aclDenyRequestOpts(requestParameters: AclControllerApiAclDenyOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclDenyRequest'] == null) {
            throw new runtime.RequiredError(
                'aclDenyRequest',
                'Required parameter "aclDenyRequest" was null or undefined when calling aclDeny().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/deny`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclDenyRequestToJSON(requestParameters['aclDenyRequest']),
        };
    }

    async aclDenyRaw(requestParameters: AclControllerApiAclDenyOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclDenyRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclDeny(requestParameters: AclControllerApiAclDenyOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclDenyRaw(requestParameters, initOverrides);
    }

    async aclGrantRequestOpts(requestParameters: AclControllerApiAclGrantOperationRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclGrantRequest'] == null) {
            throw new runtime.RequiredError(
                'aclGrantRequest',
                'Required parameter "aclGrantRequest" was null or undefined when calling aclGrant().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/grant`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclGrantRequestToJSON(requestParameters['aclGrantRequest']),
        };
    }

    async aclGrantRaw(requestParameters: AclControllerApiAclGrantOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclGrantRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclGrant(requestParameters: AclControllerApiAclGrantOperationRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclGrantRaw(requestParameters, initOverrides);
    }

    async aclListEntriesRequestOpts(requestParameters: AclControllerApiAclListEntriesRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['resourceType'] == null) {
            throw new runtime.RequiredError(
                'resourceType',
                'Required parameter "resourceType" was null or undefined when calling aclListEntries().'
            );
        }

        if (requestParameters['resourceId'] == null) {
            throw new runtime.RequiredError(
                'resourceId',
                'Required parameter "resourceId" was null or undefined when calling aclListEntries().'
            );
        }

        const queryParameters: any = {};

        if (requestParameters['scopeResourceType'] != null) {
            queryParameters['scopeResourceType'] = requestParameters['scopeResourceType'];
        }

        if (requestParameters['scopeResourceId'] != null) {
            queryParameters['scopeResourceId'] = requestParameters['scopeResourceId'];
        }

        if (requestParameters['resourceType'] != null) {
            queryParameters['resourceType'] = requestParameters['resourceType'];
        }

        if (requestParameters['resourceId'] != null) {
            queryParameters['resourceId'] = requestParameters['resourceId'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/acl`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async aclListEntriesRaw(requestParameters: AclControllerApiAclListEntriesRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<AclEntryResponse>>> {
        const requestOptions = await this.aclListEntriesRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(AclEntryResponseFromJSON));
    }

    async aclListEntries(requestParameters: AclControllerApiAclListEntriesRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<AclEntryResponse>> {
        const response = await this.aclListEntriesRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async aclListRolesRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/iam/roles`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async aclListRolesRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<RoleResponse>>> {
        const requestOptions = await this.aclListRolesRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(RoleResponseFromJSON));
    }

    async aclListRoles(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<RoleResponse>> {
        const response = await this.aclListRolesRaw(initOverrides);
        return await response.value();
    }

    async aclResolveRequestOpts(requestParameters: AclControllerApiAclResolveRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['resourceType'] == null) {
            throw new runtime.RequiredError(
                'resourceType',
                'Required parameter "resourceType" was null or undefined when calling aclResolve().'
            );
        }

        if (requestParameters['resourceId'] == null) {
            throw new runtime.RequiredError(
                'resourceId',
                'Required parameter "resourceId" was null or undefined when calling aclResolve().'
            );
        }

        if (requestParameters['subjectType'] == null) {
            throw new runtime.RequiredError(
                'subjectType',
                'Required parameter "subjectType" was null or undefined when calling aclResolve().'
            );
        }

        if (requestParameters['subjectId'] == null) {
            throw new runtime.RequiredError(
                'subjectId',
                'Required parameter "subjectId" was null or undefined when calling aclResolve().'
            );
        }

        const queryParameters: any = {};

        if (requestParameters['resourceType'] != null) {
            queryParameters['resourceType'] = requestParameters['resourceType'];
        }

        if (requestParameters['resourceId'] != null) {
            queryParameters['resourceId'] = requestParameters['resourceId'];
        }

        if (requestParameters['subjectType'] != null) {
            queryParameters['subjectType'] = requestParameters['subjectType'];
        }

        if (requestParameters['subjectId'] != null) {
            queryParameters['subjectId'] = requestParameters['subjectId'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/acl/resolve`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async aclResolveRaw(requestParameters: AclControllerApiAclResolveRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<AclResolveResponse>> {
        const requestOptions = await this.aclResolveRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => AclResolveResponseFromJSON(jsonValue));
    }

    async aclResolve(requestParameters: AclControllerApiAclResolveRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<AclResolveResponse> {
        const response = await this.aclResolveRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async aclUpdateRolePermissionsRequestOpts(requestParameters: AclControllerApiAclUpdateRolePermissionsRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['id'] == null) {
            throw new runtime.RequiredError(
                'id',
                'Required parameter "id" was null or undefined when calling aclUpdateRolePermissions().'
            );
        }

        if (requestParameters['roleUpdatePermissionsRequest'] == null) {
            throw new runtime.RequiredError(
                'roleUpdatePermissionsRequest',
                'Required parameter "roleUpdatePermissionsRequest" was null or undefined when calling aclUpdateRolePermissions().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/iam/roles/{id}/permissions`;
        urlPath = urlPath.replace('{id}', encodeURIComponent(String(requestParameters['id'])));

        return {
            path: urlPath,
            method: 'PUT',
            headers: headerParameters,
            query: queryParameters,
            body: RoleUpdatePermissionsRequestToJSON(requestParameters['roleUpdatePermissionsRequest']),
        };
    }

    async aclUpdateRolePermissionsRaw(requestParameters: AclControllerApiAclUpdateRolePermissionsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclUpdateRolePermissionsRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclUpdateRolePermissions(requestParameters: AclControllerApiAclUpdateRolePermissionsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclUpdateRolePermissionsRaw(requestParameters, initOverrides);
    }

}

export const AclClearResourceTypeEnum = {
    IamUser: 'IAM_USER',
    IamTeam: 'IAM_TEAM',
    IamPosition: 'IAM_POSITION',
    IamRole: 'IAM_ROLE',
    KbCategory: 'KB_CATEGORY',
    SysConfig: 'SYS_CONFIG',
    Oauth2Client: 'OAUTH2_CLIENT'
} as const;
export type AclClearResourceTypeEnum = typeof AclClearResourceTypeEnum[keyof typeof AclClearResourceTypeEnum];

export const AclClearSubjectTypeEnum = {
    User: 'USER',
    Team: 'TEAM',
    Client: 'CLIENT'
} as const;
export type AclClearSubjectTypeEnum = typeof AclClearSubjectTypeEnum[keyof typeof AclClearSubjectTypeEnum];

export const AclListEntriesResourceTypeEnum = {
    IamUser: 'IAM_USER',
    IamTeam: 'IAM_TEAM',
    IamPosition: 'IAM_POSITION',
    IamRole: 'IAM_ROLE',
    KbCategory: 'KB_CATEGORY',
    SysConfig: 'SYS_CONFIG',
    Oauth2Client: 'OAUTH2_CLIENT'
} as const;
export type AclListEntriesResourceTypeEnum = typeof AclListEntriesResourceTypeEnum[keyof typeof AclListEntriesResourceTypeEnum];

export const AclResolveResourceTypeEnum = {
    IamUser: 'IAM_USER',
    IamTeam: 'IAM_TEAM',
    IamPosition: 'IAM_POSITION',
    IamRole: 'IAM_ROLE',
    KbCategory: 'KB_CATEGORY',
    SysConfig: 'SYS_CONFIG',
    Oauth2Client: 'OAUTH2_CLIENT'
} as const;
export type AclResolveResourceTypeEnum = typeof AclResolveResourceTypeEnum[keyof typeof AclResolveResourceTypeEnum];

export const AclResolveSubjectTypeEnum = {
    User: 'USER',
    Team: 'TEAM',
    Client: 'CLIENT'
} as const;
export type AclResolveSubjectTypeEnum = typeof AclResolveSubjectTypeEnum[keyof typeof AclResolveSubjectTypeEnum];
