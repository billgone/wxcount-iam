/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type AclCascadeResponse,
    AclCascadeResponseFromJSON,
    AclCascadeResponseToJSON,
} from '../models/AclCascadeResponse';
import {
    type AclInternalResourceRequest,
    AclInternalResourceRequestFromJSON,
    AclInternalResourceRequestToJSON,
} from '../models/AclInternalResourceRequest';
import {
    type AclInvalidateInstanceChainRequest,
    AclInvalidateInstanceChainRequestFromJSON,
    AclInvalidateInstanceChainRequestToJSON,
} from '../models/AclInvalidateInstanceChainRequest';
import {
    type AclInvalidateOwnerChainRequest,
    AclInvalidateOwnerChainRequestFromJSON,
    AclInvalidateOwnerChainRequestToJSON,
} from '../models/AclInvalidateOwnerChainRequest';
import {
    type AclInvalidateViewRequest,
    AclInvalidateViewRequestFromJSON,
    AclInvalidateViewRequestToJSON,
} from '../models/AclInvalidateViewRequest';
import {
    type SysAdminResolveResponse,
    SysAdminResolveResponseFromJSON,
    SysAdminResolveResponseToJSON,
} from '../models/SysAdminResolveResponse';

export interface AclInternalControllerApiAclInternalCascadeRestoreRequest {
    aclInternalResourceRequest: AclInternalResourceRequest;
}

export interface AclInternalControllerApiAclInternalCascadeSoftDeleteRequest {
    aclInternalResourceRequest: AclInternalResourceRequest;
}

export interface AclInternalControllerApiAclInternalInvalidateCategoryAclViewChangedRequest {
    aclInvalidateViewRequest: AclInvalidateViewRequest;
}

export interface AclInternalControllerApiAclInternalInvalidateInstanceChainChangedRequest {
    aclInvalidateInstanceChainRequest: AclInvalidateInstanceChainRequest;
}

export interface AclInternalControllerApiAclInternalInvalidateOwnerChainChangedRequest {
    aclInvalidateOwnerChainRequest: AclInvalidateOwnerChainRequest;
}

export interface AclInternalControllerApiAclInternalInvalidateResourceDeletedRequest {
    aclInternalResourceRequest: AclInternalResourceRequest;
}

export interface AclInternalControllerApiAclInternalInvalidateResourceRestoredRequest {
    aclInternalResourceRequest: AclInternalResourceRequest;
}

export class AclInternalControllerApi extends runtime.BaseAPI {

    async aclInternalCascadeRestoreRequestOpts(requestParameters: AclInternalControllerApiAclInternalCascadeRestoreRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclInternalResourceRequest'] == null) {
            throw new runtime.RequiredError(
                'aclInternalResourceRequest',
                'Required parameter "aclInternalResourceRequest" was null or undefined when calling aclInternalCascadeRestore().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/internal/cascade/restore`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclInternalResourceRequestToJSON(requestParameters['aclInternalResourceRequest']),
        };
    }

    async aclInternalCascadeRestoreRaw(requestParameters: AclInternalControllerApiAclInternalCascadeRestoreRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<AclCascadeResponse>> {
        const requestOptions = await this.aclInternalCascadeRestoreRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => AclCascadeResponseFromJSON(jsonValue));
    }

    async aclInternalCascadeRestore(requestParameters: AclInternalControllerApiAclInternalCascadeRestoreRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<AclCascadeResponse> {
        const response = await this.aclInternalCascadeRestoreRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async aclInternalCascadeSoftDeleteRequestOpts(requestParameters: AclInternalControllerApiAclInternalCascadeSoftDeleteRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclInternalResourceRequest'] == null) {
            throw new runtime.RequiredError(
                'aclInternalResourceRequest',
                'Required parameter "aclInternalResourceRequest" was null or undefined when calling aclInternalCascadeSoftDelete().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/internal/cascade/soft-delete`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclInternalResourceRequestToJSON(requestParameters['aclInternalResourceRequest']),
        };
    }

    async aclInternalCascadeSoftDeleteRaw(requestParameters: AclInternalControllerApiAclInternalCascadeSoftDeleteRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<AclCascadeResponse>> {
        const requestOptions = await this.aclInternalCascadeSoftDeleteRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => AclCascadeResponseFromJSON(jsonValue));
    }

    async aclInternalCascadeSoftDelete(requestParameters: AclInternalControllerApiAclInternalCascadeSoftDeleteRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<AclCascadeResponse> {
        const response = await this.aclInternalCascadeSoftDeleteRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async aclInternalInvalidateCategoryAclViewChangedRequestOpts(requestParameters: AclInternalControllerApiAclInternalInvalidateCategoryAclViewChangedRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclInvalidateViewRequest'] == null) {
            throw new runtime.RequiredError(
                'aclInvalidateViewRequest',
                'Required parameter "aclInvalidateViewRequest" was null or undefined when calling aclInternalInvalidateCategoryAclViewChanged().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/internal/invalidate/category-acl-view-changed`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclInvalidateViewRequestToJSON(requestParameters['aclInvalidateViewRequest']),
        };
    }

    async aclInternalInvalidateCategoryAclViewChangedRaw(requestParameters: AclInternalControllerApiAclInternalInvalidateCategoryAclViewChangedRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclInternalInvalidateCategoryAclViewChangedRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclInternalInvalidateCategoryAclViewChanged(requestParameters: AclInternalControllerApiAclInternalInvalidateCategoryAclViewChangedRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclInternalInvalidateCategoryAclViewChangedRaw(requestParameters, initOverrides);
    }

    async aclInternalInvalidateInstanceChainChangedRequestOpts(requestParameters: AclInternalControllerApiAclInternalInvalidateInstanceChainChangedRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclInvalidateInstanceChainRequest'] == null) {
            throw new runtime.RequiredError(
                'aclInvalidateInstanceChainRequest',
                'Required parameter "aclInvalidateInstanceChainRequest" was null or undefined when calling aclInternalInvalidateInstanceChainChanged().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/internal/invalidate/resource-instance-chain-changed`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclInvalidateInstanceChainRequestToJSON(requestParameters['aclInvalidateInstanceChainRequest']),
        };
    }

    async aclInternalInvalidateInstanceChainChangedRaw(requestParameters: AclInternalControllerApiAclInternalInvalidateInstanceChainChangedRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclInternalInvalidateInstanceChainChangedRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclInternalInvalidateInstanceChainChanged(requestParameters: AclInternalControllerApiAclInternalInvalidateInstanceChainChangedRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclInternalInvalidateInstanceChainChangedRaw(requestParameters, initOverrides);
    }

    async aclInternalInvalidateOwnerChainChangedRequestOpts(requestParameters: AclInternalControllerApiAclInternalInvalidateOwnerChainChangedRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclInvalidateOwnerChainRequest'] == null) {
            throw new runtime.RequiredError(
                'aclInvalidateOwnerChainRequest',
                'Required parameter "aclInvalidateOwnerChainRequest" was null or undefined when calling aclInternalInvalidateOwnerChainChanged().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/internal/invalidate/resource-owner-chain-changed`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclInvalidateOwnerChainRequestToJSON(requestParameters['aclInvalidateOwnerChainRequest']),
        };
    }

    async aclInternalInvalidateOwnerChainChangedRaw(requestParameters: AclInternalControllerApiAclInternalInvalidateOwnerChainChangedRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclInternalInvalidateOwnerChainChangedRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclInternalInvalidateOwnerChainChanged(requestParameters: AclInternalControllerApiAclInternalInvalidateOwnerChainChangedRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclInternalInvalidateOwnerChainChangedRaw(requestParameters, initOverrides);
    }

    async aclInternalInvalidateResourceDeletedRequestOpts(requestParameters: AclInternalControllerApiAclInternalInvalidateResourceDeletedRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclInternalResourceRequest'] == null) {
            throw new runtime.RequiredError(
                'aclInternalResourceRequest',
                'Required parameter "aclInternalResourceRequest" was null or undefined when calling aclInternalInvalidateResourceDeleted().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/internal/invalidate/resource-deleted`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclInternalResourceRequestToJSON(requestParameters['aclInternalResourceRequest']),
        };
    }

    async aclInternalInvalidateResourceDeletedRaw(requestParameters: AclInternalControllerApiAclInternalInvalidateResourceDeletedRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclInternalInvalidateResourceDeletedRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclInternalInvalidateResourceDeleted(requestParameters: AclInternalControllerApiAclInternalInvalidateResourceDeletedRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclInternalInvalidateResourceDeletedRaw(requestParameters, initOverrides);
    }

    async aclInternalInvalidateResourceRestoredRequestOpts(requestParameters: AclInternalControllerApiAclInternalInvalidateResourceRestoredRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['aclInternalResourceRequest'] == null) {
            throw new runtime.RequiredError(
                'aclInternalResourceRequest',
                'Required parameter "aclInternalResourceRequest" was null or undefined when calling aclInternalInvalidateResourceRestored().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/internal/invalidate/resource-restored`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: AclInternalResourceRequestToJSON(requestParameters['aclInternalResourceRequest']),
        };
    }

    async aclInternalInvalidateResourceRestoredRaw(requestParameters: AclInternalControllerApiAclInternalInvalidateResourceRestoredRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.aclInternalInvalidateResourceRestoredRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async aclInternalInvalidateResourceRestored(requestParameters: AclInternalControllerApiAclInternalInvalidateResourceRestoredRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.aclInternalInvalidateResourceRestoredRaw(requestParameters, initOverrides);
    }

    async aclInternalSysAdminResolveRequestOpts(): Promise<runtime.RequestOpts> {
        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/acl/internal/sys-admin`;

        return {
            path: urlPath,
            method: 'GET',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async aclInternalSysAdminResolveRaw(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<SysAdminResolveResponse>> {
        const requestOptions = await this.aclInternalSysAdminResolveRequestOpts();
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => SysAdminResolveResponseFromJSON(jsonValue));
    }

    async aclInternalSysAdminResolve(initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<SysAdminResolveResponse> {
        const response = await this.aclInternalSysAdminResolveRaw(initOverrides);
        return await response.value();
    }

}
