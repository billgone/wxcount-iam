/* tslint:disable */
/* eslint-disable */

import * as runtime from '../runtime';
import {
    type EventSubscriptionRequest,
    EventSubscriptionRequestFromJSON,
    EventSubscriptionRequestToJSON,
} from '../models/EventSubscriptionRequest';
import {
    type EventSubscriptionResponse,
    EventSubscriptionResponseFromJSON,
    EventSubscriptionResponseToJSON,
} from '../models/EventSubscriptionResponse';

export interface EventSubscriptionControllerApiRegisterRequest {
    eventSubscriptionRequest: EventSubscriptionRequest;
}

export interface EventSubscriptionControllerApiUnregisterRequest {
    callbackUrl: string;
}

export class EventSubscriptionControllerApi extends runtime.BaseAPI {

    async registerRequestOpts(requestParameters: EventSubscriptionControllerApiRegisterRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['eventSubscriptionRequest'] == null) {
            throw new runtime.RequiredError(
                'eventSubscriptionRequest',
                'Required parameter "eventSubscriptionRequest" was null or undefined when calling register().'
            );
        }

        const queryParameters: any = {};

        const headerParameters: runtime.HTTPHeaders = {};

        headerParameters['Content-Type'] = 'application/json';

        let urlPath = `/api/event-subscriptions`;

        return {
            path: urlPath,
            method: 'POST',
            headers: headerParameters,
            query: queryParameters,
            body: EventSubscriptionRequestToJSON(requestParameters['eventSubscriptionRequest']),
        };
    }

    async registerRaw(requestParameters: EventSubscriptionControllerApiRegisterRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<EventSubscriptionResponse>> {
        const requestOptions = await this.registerRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.JSONApiResponse(response, (jsonValue) => EventSubscriptionResponseFromJSON(jsonValue));
    }

    async register(requestParameters: EventSubscriptionControllerApiRegisterRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<EventSubscriptionResponse> {
        const response = await this.registerRaw(requestParameters, initOverrides);
        return await response.value();
    }

    async unregisterRequestOpts(requestParameters: EventSubscriptionControllerApiUnregisterRequest): Promise<runtime.RequestOpts> {
        if (requestParameters['callbackUrl'] == null) {
            throw new runtime.RequiredError(
                'callbackUrl',
                'Required parameter "callbackUrl" was null or undefined when calling unregister().'
            );
        }

        const queryParameters: any = {};

        if (requestParameters['callbackUrl'] != null) {
            queryParameters['callbackUrl'] = requestParameters['callbackUrl'];
        }

        const headerParameters: runtime.HTTPHeaders = {};

        let urlPath = `/api/event-subscriptions`;

        return {
            path: urlPath,
            method: 'DELETE',
            headers: headerParameters,
            query: queryParameters,
        };
    }

    async unregisterRaw(requestParameters: EventSubscriptionControllerApiUnregisterRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<runtime.ApiResponse<void>> {
        const requestOptions = await this.unregisterRequestOpts(requestParameters);
        const response = await this.request(requestOptions, initOverrides);

        return new runtime.VoidApiResponse(response);
    }

    async unregister(requestParameters: EventSubscriptionControllerApiUnregisterRequest, initOverrides?: RequestInit | runtime.InitOverrideFunction): Promise<void> {
        await this.unregisterRaw(requestParameters, initOverrides);
    }

}
