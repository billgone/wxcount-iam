/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface EventSubscriptionRequest {

    callbackUrl?: string;

    eventTypes?: Array<string>;
}

export function instanceOfEventSubscriptionRequest(value: object): value is EventSubscriptionRequest {
    const v = value as Record<string, unknown>;
    return true;
}

export function EventSubscriptionRequestFromJSON(json: any): EventSubscriptionRequest {
    return EventSubscriptionRequestFromJSONTyped(json, false);
}

export function EventSubscriptionRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): EventSubscriptionRequest {
    if (json == null) {
        return json;
    }
    return {

        'callbackUrl': json['callbackUrl'] == null ? undefined : json['callbackUrl'],
        'eventTypes': json['eventTypes'] == null ? undefined : json['eventTypes'],
    };
}

export function EventSubscriptionRequestToJSON(json: any): EventSubscriptionRequest {
    return EventSubscriptionRequestToJSONTyped(json, false);
}

export function EventSubscriptionRequestToJSONTyped(value?: EventSubscriptionRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'callbackUrl': value['callbackUrl'],
        'eventTypes': value['eventTypes'],
    };
}
