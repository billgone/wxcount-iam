/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type EvictAclCacheRequest,
    EvictAclCacheRequestFromJSON,
    EvictAclCacheRequestToJSON,
} from '../models/EvictAclCacheRequest';
import {
    type EvictAclCacheResponse,
    EvictAclCacheResponseFromJSON,
    EvictAclCacheResponseToJSON,
} from '../models/EvictAclCacheResponse';

export interface DevtoolsAclCacheControllerApiEvictCacheRequest {
    evictAclCacheRequest: EvictAclCacheRequest;
}

export class DevtoolsAclCacheControllerApi extends runtime.BaseAPI {

    async evictCacheRequestOpts(requestParameters: DevtoolsAclCacheControllerApiEvictCacheRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['evictAclCacheRequest'] == null) {
            throw new runtime.RequiredError(
                'evictAclCacheRequest',
                'Required parameter "evictAclCacheRequest" was null or undefined when calling evictCache().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/devtools/acl/cache/evict`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: EvictAclCacheRequestToJSON(requestParameters['evictAclCacheRequest']),
        };
    }

    async evictCacheRaw(requestParameters: DevtoolsAclCacheControllerApiEvictCacheRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<EvictAclCacheResponse>> {
        const requestOptions = await this.evictCacheRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => EvictAclCacheResponseFromJSON(jsonValue));
    }

    async evictCache(requestParameters: DevtoolsAclCacheControllerApiEvictCacheRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<EvictAclCacheResponse> {
        const response = await this.evictCacheRaw(requestParameters, initOverrides);
        return await response.value();
    }

}
