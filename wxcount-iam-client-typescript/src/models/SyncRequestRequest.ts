/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface SyncRequestRequest {

    scope?: string;

    tenantCode?: string;
}

export function instanceOfSyncRequestRequest(value: object): value is SyncRequestRequest {
    const v = value as Record<string, unknown>;
    return true;
}

export function SyncRequestRequestFromJSON(json: any): SyncRequestRequest {
    return SyncRequestRequestFromJSONTyped(json, false);
}

export function SyncRequestRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): SyncRequestRequest {
    if (json == null) {
        return json;
    }
    return {

        'scope': json['scope'] == null ? undefined : json['scope'],
        'tenantCode': json['tenantCode'] == null ? undefined : json['tenantCode'],
    };
}

export function SyncRequestRequestToJSON(json: any): SyncRequestRequest {
    return SyncRequestRequestToJSONTyped(json, false);
}

export function SyncRequestRequestToJSONTyped(value?: SyncRequestRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'scope': value['scope'],
        'tenantCode': value['tenantCode'],
    };
}
