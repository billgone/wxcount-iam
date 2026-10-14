/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface EventSubscriptionResponse {

    callbackUrl?: string;

    eventTypes?: Array<string>;

    id?: string;

    status?: string;
}

export function instanceOfEventSubscriptionResponse(value: object): value is EventSubscriptionResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function EventSubscriptionResponseFromJSON(json: any): EventSubscriptionResponse {
    return EventSubscriptionResponseFromJSONTyped(json, false);
}

export function EventSubscriptionResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): EventSubscriptionResponse {
    if (json == null) {
        return json;
    }
    return {

        'callbackUrl': json['callbackUrl'] == null ? undefined : json['callbackUrl'],
        'eventTypes': json['eventTypes'] == null ? undefined : json['eventTypes'],
        'id': json['id'] == null ? undefined : json['id'],
        'status': json['status'] == null ? undefined : json['status'],
    };
}

export function EventSubscriptionResponseToJSON(json: any): EventSubscriptionResponse {
    return EventSubscriptionResponseToJSONTyped(json, false);
}

export function EventSubscriptionResponseToJSONTyped(value?: EventSubscriptionResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'callbackUrl': value['callbackUrl'],
        'eventTypes': value['eventTypes'],
        'id': value['id'],
        'status': value['status'],
    };
}
