/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type SyncRequestRequest,
    SyncRequestRequestFromJSON,
    SyncRequestRequestToJSON,
} from '../models/SyncRequestRequest';

export interface SyncRequestControllerApiRequestSyncRequest {
    syncRequestRequest: SyncRequestRequest;
}

export class SyncRequestControllerApi extends runtime.BaseAPI {

    async requestSyncRequestOpts(requestParameters: SyncRequestControllerApiRequestSyncRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['syncRequestRequest'] == null) {
            throw new runtime.RequiredError(
                'syncRequestRequest',
                'Required parameter "syncRequestRequest" was null or undefined when calling requestSync().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/admin/events/sync`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: SyncRequestRequestToJSON(requestParameters['syncRequestRequest']),
        };
    }

    async requestSyncRaw(requestParameters: SyncRequestControllerApiRequestSyncRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.requestSyncRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async requestSync(requestParameters: SyncRequestControllerApiRequestSyncRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.requestSyncRaw(requestParameters, initOverrides);
    }

}
