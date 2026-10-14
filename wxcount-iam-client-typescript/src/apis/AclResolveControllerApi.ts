/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type ResolveBatchRequest,
    ResolveBatchRequestFromJSON,
    ResolveBatchRequestToJSON,
} from '../models/ResolveBatchRequest';
import {
    type ResolveRequest,
    ResolveRequestFromJSON,
    ResolveRequestToJSON,
} from '../models/ResolveRequest';
import {
    type ResolveResponse,
    ResolveResponseFromJSON,
    ResolveResponseToJSON,
} from '../models/ResolveResponse';
import {
    type ResolveViewsRequest,
    ResolveViewsRequestFromJSON,
    ResolveViewsRequestToJSON,
} from '../models/ResolveViewsRequest';
import {
    type ResolveViewsResponse,
    ResolveViewsResponseFromJSON,
    ResolveViewsResponseToJSON,
} from '../models/ResolveViewsResponse';
import {
    type VisibleCategoriesRequest,
    VisibleCategoriesRequestFromJSON,
    VisibleCategoriesRequestToJSON,
} from '../models/VisibleCategoriesRequest';
import {
    type VisibleCategoriesResponse,
    VisibleCategoriesResponseFromJSON,
    VisibleCategoriesResponseToJSON,
} from '../models/VisibleCategoriesResponse';

export interface AclResolveControllerApiAclResolveBatchCheckRequest {
    resolveBatchRequest: ResolveBatchRequest;
}

export interface AclResolveControllerApiAclResolveCheckRequest {
    resolveRequest: ResolveRequest;
}

export interface AclResolveControllerApiAclResolveViewsRequest {
    resolveViewsRequest: ResolveViewsRequest;
}

export interface AclResolveControllerApiAclResolveVisibleCategoriesRequest {
    visibleCategoriesRequest: VisibleCategoriesRequest;
}

export class AclResolveControllerApi extends runtime.BaseAPI {

    async aclResolveBatchCheckRequestOpts(requestParameters: AclResolveControllerApiAclResolveBatchCheckRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['resolveBatchRequest'] == null) {
            throw new runtime.RequiredError(
                'resolveBatchRequest',
                'Required parameter "resolveBatchRequest" was null or undefined when calling aclResolveBatchCheck().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/resolve-batch`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: ResolveBatchRequestToJSON(requestParameters['resolveBatchRequest']),
        };
    }

    async aclResolveBatchCheckRaw(requestParameters: AclResolveControllerApiAclResolveBatchCheckRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<Array<ResolveResponse>>> {
        const requestOptions = await this.aclResolveBatchCheckRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => jsonValue.map(ResolveResponseFromJSON));
    }

    async aclResolveBatchCheck(requestParameters: AclResolveControllerApiAclResolveBatchCheckRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<Array<ResolveResponse>> {
        const response = await this.aclResolveBatchCheckRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async aclResolveCheckRequestOpts(requestParameters: AclResolveControllerApiAclResolveCheckRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['resolveRequest'] == null) {
            throw new runtime.RequiredError(
                'resolveRequest',
                'Required parameter "resolveRequest" was null or undefined when calling aclResolveCheck().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/resolve`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: ResolveRequestToJSON(requestParameters['resolveRequest']),
        };
    }

    async aclResolveCheckRaw(requestParameters: AclResolveControllerApiAclResolveCheckRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<ResolveResponse>> {
        const requestOptions = await this.aclResolveCheckRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => ResolveResponseFromJSON(jsonValue));
    }

    async aclResolveCheck(requestParameters: AclResolveControllerApiAclResolveCheckRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<ResolveResponse> {
        const response = await this.aclResolveCheckRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async aclResolveViewsRequestOpts(requestParameters: AclResolveControllerApiAclResolveViewsRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['resolveViewsRequest'] == null) {
            throw new runtime.RequiredError(
                'resolveViewsRequest',
                'Required parameter "resolveViewsRequest" was null or undefined when calling aclResolveViews().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/resolve-views`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: ResolveViewsRequestToJSON(requestParameters['resolveViewsRequest']),
        };
    }

    async aclResolveViewsRaw(requestParameters: AclResolveControllerApiAclResolveViewsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<ResolveViewsResponse>> {
        const requestOptions = await this.aclResolveViewsRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => ResolveViewsResponseFromJSON(jsonValue));
    }

    async aclResolveViews(requestParameters: AclResolveControllerApiAclResolveViewsRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<ResolveViewsResponse> {
        const response = await this.aclResolveViewsRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async aclResolveVisibleCategoriesRequestOpts(requestParameters: AclResolveControllerApiAclResolveVisibleCategoriesRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['visibleCategoriesRequest'] == null) {
            throw new runtime.RequiredError(
                'visibleCategoriesRequest',
                'Required parameter "visibleCategoriesRequest" was null or undefined when calling aclResolveVisibleCategories().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/acl/visible-categories`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: VisibleCategoriesRequestToJSON(requestParameters['visibleCategoriesRequest']),
        };
    }

    async aclResolveVisibleCategoriesRaw(requestParameters: AclResolveControllerApiAclResolveVisibleCategoriesRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<VisibleCategoriesResponse>> {
        const requestOptions = await this.aclResolveVisibleCategoriesRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => VisibleCategoriesResponseFromJSON(jsonValue));
    }

    async aclResolveVisibleCategories(requestParameters: AclResolveControllerApiAclResolveVisibleCategoriesRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<VisibleCategoriesResponse> {
        const response = await this.aclResolveVisibleCategoriesRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
